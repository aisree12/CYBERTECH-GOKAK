export interface Env {
  DB: D1Database;
  MEDIA_BUCKET: R2Bucket;
  ALLOWED_ORIGIN: string;
  ADMIN_BOOTSTRAP_SECRET?: string;
  ENVIRONMENT?: string;
}

const JSON_HEADERS = (origin: string) => ({
  'Content-Type': 'application/json; charset=utf-8',
  ...(origin ? { 'Access-Control-Allow-Origin': origin } : {}),
  'Access-Control-Allow-Methods': 'GET, POST, PATCH, DELETE, OPTIONS',
  'Access-Control-Allow-Headers': 'Content-Type, Authorization',
  'Access-Control-Max-Age': '600',
  'Cache-Control': 'no-store',
  'Vary': 'Origin',
  'X-Content-Type-Options': 'nosniff',
  'Referrer-Policy': 'no-referrer',
});

function jsonResponse(data: unknown, status = 200, origin = ''): Response {
  return new Response(JSON.stringify(data), { status, headers: JSON_HEADERS(origin) });
}

async function sha256Hex(input: string): Promise<string> {
  const buf = new TextEncoder().encode(input);
  const digest = await crypto.subtle.digest('SHA-256', buf);
  return Array.from(new Uint8Array(digest))
    .map((b) => b.toString(16).padStart(2, '0'))
    .join('');
}

async function hashPasswordPbkdf2(password: string, saltHex: string): Promise<string> {
  const enc = new TextEncoder();
  const keyMaterial = await crypto.subtle.importKey('raw', enc.encode(password), 'PBKDF2', false, ['deriveBits']);
  const bits = await crypto.subtle.deriveBits(
    { name: 'PBKDF2', salt: enc.encode(saltHex), iterations: 100_000, hash: 'SHA-256' },
    keyMaterial,
    256
  );
  return Array.from(new Uint8Array(bits))
    .map((b) => b.toString(16).padStart(2, '0'))
    .join('');
}

function randomHex(bytes = 16): string {
  const arr = new Uint8Array(bytes);
  crypto.getRandomValues(arr);
  return Array.from(arr)
    .map((b) => b.toString(16).padStart(2, '0'))
    .join('');
}

async function hashTicketPin(referenceId: string, pin: string): Promise<string> {
  const salt = randomHex(16);
  const hash = await hashPasswordPbkdf2(referenceId + ':' + pin, salt);
  return 'P2:' + salt + ':' + hash;
}

async function verifyTicketPin(referenceId: string, pin: string, stored: string): Promise<boolean> {
  if (stored.startsWith('P2:')) {
    const parts = stored.split(':');
    if (parts.length !== 3 || !parts[1] || !parts[2]) return false;
    return (await hashPasswordPbkdf2(referenceId + ':' + pin, parts[1])) === parts[2];
  }
  return (await sha256Hex(referenceId + ':' + pin)) === stored;
}

async function checkRateLimit(db: D1Database, key: string, maxRequests: number, windowSeconds: number): Promise<boolean> {
  const now = Math.floor(Date.now() / 1000);
  const existing = await db.prepare('SELECT request_count, window_start_epoch FROM rate_limits WHERE bucket_key = ?')
    .bind(key)
    .first<{ request_count: number; window_start_epoch: number }>();

  if (!existing || now - existing.window_start_epoch > windowSeconds) {
    await db.prepare('INSERT OR REPLACE INTO rate_limits (bucket_key, request_count, window_start_epoch) VALUES (?, 1, ?)')
      .bind(key, now)
      .run();
    return true;
  }
  if (existing.request_count >= maxRequests) {
    return false;
  }
  await db.prepare('UPDATE rate_limits SET request_count = request_count + 1 WHERE bucket_key = ?')
    .bind(key)
    .run();
  return true;
}

async function requireAdmin(request: Request, env: Env): Promise<{ userId: string; username: string; role: string } | null> {
  const auth = request.headers.get('Authorization') || '';
  if (!auth.startsWith('Bearer ')) return null;
  const rawToken = auth.slice(7).trim();
  if (!rawToken) return null;
  const tokenHash = await sha256Hex(rawToken);
  const row = await env.DB.prepare(
    `SELECT s.admin_user_id, u.username, r.role_name, s.expires_at
     FROM admin_sessions s
     JOIN admin_users u ON u.id = s.admin_user_id
     JOIN admin_roles r ON r.id = u.role_id
     WHERE s.token_hash = ? AND u.is_active = 1`
  )
    .bind(tokenHash)
    .first<{ admin_user_id: string; username: string; role_name: string; expires_at: string }>();

  if (!row) return null;
  if (new Date(row.expires_at).getTime() < Date.now()) {
    await env.DB.prepare('DELETE FROM admin_sessions WHERE token_hash = ?').bind(tokenHash).run();
    return null;
  }
  return { userId: row.admin_user_id, username: row.username, role: row.role_name };
}

async function logAudit(db: D1Database, actor: string, action: string, targetId: string, metadata: unknown = {}) {
  await db.prepare('INSERT INTO audit_logs (id, actor, action, target_id, metadata_json) VALUES (?, ?, ?, ?, ?)')
    .bind(crypto.randomUUID(), actor, action, targetId, JSON.stringify(metadata))
    .run();
}

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    const configuredOrigins = (env.ALLOWED_ORIGIN || '').split(',').map((value) => value.trim().replace(/\/$/, '')).filter(Boolean);
    const requestOrigin = (request.headers.get('Origin') || '').trim().replace(/\/$/, '');
    if (requestOrigin && !configuredOrigins.includes(requestOrigin)) {
      return new Response('Origin not allowed', { status: 403, headers: { 'Vary': 'Origin', 'X-Content-Type-Options': 'nosniff', 'Cache-Control': 'no-store' } });
    }
    const origin = requestOrigin;
    if (request.method === 'OPTIONS') return new Response(null, { status: 204, headers: JSON_HEADERS(origin) });

    const url = new URL(request.url);
    const path = url.pathname;
    const clientIp = request.headers.get('CF-Connecting-IP') || 'unknown';

    try {
      // 1. Health & Public Bootstrap
      if (path === '/api/health' && request.method === 'GET') {
        return jsonResponse({ ok: true, service: 'CYBERTECH-GOKAK-API' }, 200, origin);
      }

      if (path === '/api/bootstrap' && request.method === 'GET') {
        const settingsRows = await env.DB.prepare('SELECT setting_key, setting_value FROM app_settings').all<{ setting_key: string; setting_value: string }>();
        const settingsMap: Record<string, string> = {};
        for (const row of settingsRows.results || []) settingsMap[row.setting_key] = row.setting_value;

        const productsRows = await env.DB.prepare(
          'SELECT * FROM products WHERE is_archived = 0 AND is_approved = 1 ORDER BY is_featured DESC, updated_at DESC LIMIT 100'
        ).all<any>();

        const updatesRows = await env.DB.prepare(
          'SELECT * FROM tech_updates WHERE is_published = 1 ORDER BY published_date DESC LIMIT 30'
        ).all<any>();

        return jsonResponse(
          {
            settings: {
              businessName: settingsMap['business_name'] || 'CYBERTECH – GOKAK',
              phoneNumber: settingsMap['phone_number'] || '',
              whatsappNumber: settingsMap['whatsapp_number'] || '',
              email: settingsMap['email'] || '',
              addressEn: settingsMap['address_en'] || '',
              addressKn: settingsMap['address_kn'] || '',
              workingHours: settingsMap['working_hours'] || '',
            },
            products: (productsRows.results || []).map((p) => ({
              id: p.id,
              name: p.name,
              nameKn: p.name_kn,
              brand: p.brand,
              model: p.model,
              categoryId: p.category_id,
              simpleSummaryEn: p.simple_summary_en,
              simpleSummaryKn: p.simple_summary_kn,
              specs: JSON.parse(p.specs_json || '{}'),
              priceInr: p.price_inr,
              discountPriceInr: p.discount_price_inr,
              isEstimate: Boolean(p.is_estimate),
              availabilityStatus: p.availability_status,
              warrantyInfo: p.warranty_info,
              isFeatured: Boolean(p.is_featured),
            })),
            techUpdates: (updatesRows.results || []).map((u) => ({
              id: u.id,
              topic: u.topic,
              headlineEn: u.headline_en,
              headlineKn: u.headline_kn,
              summaryEn: u.summary_en,
              summaryKn: u.summary_kn,
              technicalDetailEn: u.technical_detail_en,
              publishedDate: u.published_date,
              sourceName: u.source_name,
              indiaAvailability: u.india_availability,
              linkedActionRoute: u.linked_action_route,
            })),
          },
          200,
          origin
        );
      }

      // 2. Customer Enquiry & Service Ticket Submission (No login required!)
      if (path === '/api/enquiries' && request.method === 'POST') {
        const allowed = await checkRateLimit(env.DB, `enq:${clientIp}`, 20, 600);
        if (!allowed) return jsonResponse({ ok: false, message: 'Too many requests. Please try again shortly.' }, 429, origin);

        const body = await request.json<any>();
        const customerName = String(body.customerName || '').trim();
        const mobile = String(body.mobileNumber || '').replace(/\D/g, '');
        const village = String(body.village || '').trim();
        const enquiryType = String(body.enquiryType || 'GENERAL').trim();
        const title = String(body.title || 'Enquiry').trim();

        if (!customerName || mobile.length < 10 || !village) {
          return jsonResponse({ ok: false, message: 'Valid name, 10-digit mobile number, and village are required.' }, 400, origin);
        }

        const customerId = crypto.randomUUID();
        const enquiryId = crypto.randomUUID();
        const isService = enquiryType === 'SERVICE_TICKET';
        const seqNum = Math.floor(10000 + Math.random() * 89999);
        const year = new Date().getUTCFullYear();
        const referenceId = isService ? `CTG-SRV-${year}-${seqNum}` : `CTG-ENQ-${year}-${seqNum}`;
        const pinBytes = crypto.getRandomValues(new Uint8Array(4));
        const pin = String(100000 + (new DataView(pinBytes.buffer).getUint32(0, false) % 900000));

        await env.DB.prepare('INSERT INTO customers (id, name, mobile_number, village) VALUES (?, ?, ?, ?)')
          .bind(customerId, customerName, mobile, village)
          .run();

        await env.DB.prepare(
          'INSERT INTO enquiries (id, reference_id, customer_id, enquiry_type, title, details_json, source_platform) VALUES (?, ?, ?, ?, ?, ?, ?)'
        )
          .bind(enquiryId, referenceId, customerId, enquiryType, title, String(body.detailsJson || '{}'), String(body.sourcePlatform || 'ANDROID'))
          .run();

        if (isService) {
          const pinHash = await hashTicketPin(referenceId, pin);
          const ticketId = crypto.randomUUID();
          await env.DB.prepare(
            `INSERT INTO service_tickets
             (id, reference_id, verification_code_hash, mobile_last4, enquiry_id, customer_id, device_type, problem_title, brand_model, urgency, service_preference, status_code)
             VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)`
          )
            .bind(
              ticketId,
              referenceId,
              pinHash,
              '',
              enquiryId,
              customerId,
              String(body.deviceType || 'Device'),
              String(body.problemTitle || title),
              String(body.brandModel || ''),
              String(body.urgency || 'Normal'),
              String(body.servicePreference || 'Visit CYBERTECH')
            )
            .run();

          await env.DB.prepare('INSERT INTO service_ticket_updates (id, ticket_id, status_code, note) VALUES (?, ?, 1, ?)')
            .bind(crypto.randomUUID(), ticketId, 'Service request received.')
            .run();
        }

        return jsonResponse(
          {
            ok: true,
            referenceId,
            verificationCode: isService ? pin : null,
            message: 'Enquiry securely stored in CYBERTECH database.',
          },
          201,
          origin
        );
      }

      // 3. Privacy-Conscious Service Ticket Lookup (Requires ref + verification PIN or mobile last 4)
      if (path === '/api/tickets/lookup' && request.method === 'GET') {
        const allowed = await checkRateLimit(env.DB, `tlookup:${clientIp}`, 12, 900);
        if (!allowed) return jsonResponse({ error: 'Rate limit exceeded' }, 429, origin);

        const ref = (url.searchParams.get('ref') || '').trim().toUpperCase();
        const code = (url.searchParams.get('code') || '').trim();
        if (!ref || !/^\d{6}$/.test(code)) return jsonResponse({ error: 'Reference ID and six-digit verification PIN required' }, 400, origin);
        const perTicketAllowed = await checkRateLimit(env.DB, `tlookup-ref:${clientIp}:${ref}`, 8, 900);
        if (!perTicketAllowed) return jsonResponse({ error: 'Too many attempts for this ticket. Try again later.' }, 429, origin);

        const ticket = await env.DB.prepare(
          `SELECT t.*, c.name as customer_name, c.village
           FROM service_tickets t JOIN customers c ON c.id = t.customer_id
           WHERE UPPER(t.reference_id) = ?`
        )
          .bind(ref)
          .first<any>();

        if (!ticket) return jsonResponse({ error: 'Ticket not found' }, 404, origin);

        const pinMatches = await verifyTicketPin(ticket.reference_id, code, ticket.verification_code_hash);
        if (!pinMatches) {
          return jsonResponse({ error: 'Verification code did not match' }, 403, origin);
        }

        return jsonResponse(
          {
            referenceId: ticket.reference_id,
            customerName: ticket.customer_name,
            deviceType: ticket.device_type,
            problemTitle: ticket.problem_title,
            brandModel: ticket.brand_model,
            urgency: ticket.urgency,
            servicePreference: ticket.service_preference,
            village: ticket.village,
            statusCode: ticket.status_code,
            diagnosisNotes: ticket.diagnosis_notes,
            quotationAmountInr: ticket.quotation_amount_inr,
            customerApproved: Boolean(ticket.customer_approved),
            approvalTimestamp: ticket.approval_timestamp,
            completedWorkNotes: ticket.completed_work_notes,
            warrantyNotes: ticket.warranty_notes,
            createdAt: ticket.created_at,
            updatedAt: ticket.updated_at,
          },
          200,
          origin
        );
      }

      // 4. Customer Quotation Approval (Mandatory before chargeable repair)
      if (path === '/api/tickets/approve' && request.method === 'POST') {
        const allowed = await checkRateLimit(env.DB, `tapprove:${clientIp}`, 8, 900);
        if (!allowed) return jsonResponse({ error: 'Too many approval attempts. Try again later.' }, 429, origin);
        const body = await request.json<any>();
        const ref = String(body.referenceId || '').trim().toUpperCase();
        const code = String(body.verificationCode || '').trim();
        if (!ref || !/^\d{6}$/.test(code)) return jsonResponse({ error: 'Reference ID and six-digit verification PIN required' }, 400, origin);
        const perTicketAllowed = await checkRateLimit(env.DB, `tapprove-ref:${clientIp}:${ref}`, 5, 900);
        if (!perTicketAllowed) return jsonResponse({ error: 'Too many approval attempts for this ticket. Try again later.' }, 429, origin);
        const ticket = await env.DB.prepare('SELECT * FROM service_tickets WHERE UPPER(reference_id) = ?').bind(ref).first<any>();
        if (!ticket) return jsonResponse({ error: 'Ticket not found' }, 404, origin);

        const pinMatches = await verifyTicketPin(ticket.reference_id, code, ticket.verification_code_hash);
        if (!pinMatches) {
          return jsonResponse({ error: 'Unauthorized approval attempt' }, 403, origin);
        }

        if (!ticket.quotation_amount_inr || Number(ticket.quotation_amount_inr) <= 0) return jsonResponse({ error: 'There is no chargeable quotation awaiting approval.' }, 409, origin);
        if (ticket.customer_approved) {
          const current = await env.DB.prepare(
            `SELECT t.*, c.name as customer_name, c.village
             FROM service_tickets t JOIN customers c ON c.id = t.customer_id WHERE t.id = ?`
          ).bind(ticket.id).first<any>();
          return jsonResponse({
            referenceId: current.reference_id, customerName: current.customer_name,
            deviceType: current.device_type, problemTitle: current.problem_title, brandModel: current.brand_model,
            urgency: current.urgency, servicePreference: current.service_preference, village: current.village,
            statusCode: current.status_code, diagnosisNotes: current.diagnosis_notes,
            quotationAmountInr: current.quotation_amount_inr, customerApproved: Boolean(current.customer_approved),
            approvalTimestamp: current.approval_timestamp, completedWorkNotes: current.completed_work_notes,
            warrantyNotes: current.warranty_notes, createdAt: current.created_at, updatedAt: current.updated_at,
          }, 200, origin);
        }
        const nowIso = new Date().toISOString();
        await env.DB.prepare(
          `UPDATE service_tickets
           SET customer_approved = 1, approval_timestamp = ?, status_code = 6, updated_at = ?
           WHERE id = ?`
        )
          .bind(nowIso, nowIso, ticket.id)
          .run();

        await env.DB.prepare('INSERT INTO service_ticket_updates (id, ticket_id, status_code, note, updated_by) VALUES (?, ?, 6, ?, ?)')
          .bind(crypto.randomUUID(), ticket.id, 'Customer approved quotation; repair authorized.', 'CUSTOMER')
          .run();

        const updated = await env.DB.prepare(
          `SELECT t.*, c.name as customer_name, c.village
           FROM service_tickets t JOIN customers c ON c.id = t.customer_id
           WHERE t.id = ?`
        ).bind(ticket.id).first<any>();

        return jsonResponse(
          {
            referenceId: updated.reference_id,
            customerName: updated.customer_name,
            deviceType: updated.device_type,
            problemTitle: updated.problem_title,
            brandModel: updated.brand_model,
            urgency: updated.urgency,
            servicePreference: updated.service_preference,
            village: updated.village,
            statusCode: updated.status_code,
            diagnosisNotes: updated.diagnosis_notes,
            quotationAmountInr: updated.quotation_amount_inr,
            customerApproved: true,
            approvalTimestamp: updated.approval_timestamp,
            completedWorkNotes: updated.completed_work_notes,
            warrantyNotes: updated.warranty_notes,
            createdAt: updated.created_at,
            updatedAt: updated.updated_at,
          },
          200,
          origin
        );
      }

      // 5. One-Time Admin Bootstrap (Uses Wrangler Secret ADMIN_BOOTSTRAP_SECRET — no hardcoded passwords)
      if (path === '/api/admin/bootstrap' && request.method === 'POST') {
        const allowed = await checkRateLimit(env.DB, `bootstrap:${clientIp}`, 5, 3600);
        if (!allowed) return jsonResponse({ ok: false, message: 'Bootstrap rate limit reached. Try again later.' }, 429, origin);
        const body = await request.json<any>();
        const username = String(body.username || '').trim();
        const password = String(body.password || '');
        if (!/^[A-Za-z0-9._-]{3,40}$/.test(username) || password.length < 12 || password.length > 256) return jsonResponse({ ok: false, message: 'Username must be 3–40 characters and password must be at least 12 characters.' }, 400, origin);
        if (!env.ADMIN_BOOTSTRAP_SECRET || body.bootstrapSecret !== env.ADMIN_BOOTSTRAP_SECRET) {
          return jsonResponse({ ok: false, message: 'Forbidden' }, 403, origin);
        }
        const existingCount = await env.DB.prepare('SELECT COUNT(*) as cnt FROM admin_users').first<{ cnt: number }>();
        if ((existingCount?.cnt || 0) > 0) {
          return jsonResponse({ ok: false, message: 'Admin user already initialized' }, 409, origin);
        }
        const salt = randomHex(16);
        const hash = await hashPasswordPbkdf2(password, salt);
        await env.DB.prepare('INSERT INTO admin_users (id, username, password_hash, password_salt, role_id) VALUES (?, ?, ?, ?, ?)')
          .bind(crypto.randomUUID(), username, hash, salt, 'role_owner')
          .run();
        return jsonResponse({ ok: true, message: 'Owner admin account created.' }, 201, origin);
      }

      // 6. Admin Login (Rate Limited + PBKDF2 Verified)
      if (path === '/api/admin/login' && request.method === 'POST') {
        const allowed = await checkRateLimit(env.DB, `admlogin:${clientIp}`, 8, 900);
        if (!allowed) return jsonResponse({ ok: false, message: 'Too many login attempts. Wait 15 minutes.' }, 429, origin);

        const body = await request.json<any>();
        const username = String(body.username || '').trim();
        const password = String(body.password || '');

        const user = await env.DB.prepare(
          `SELECT u.*, r.role_name FROM admin_users u JOIN admin_roles r ON r.id = u.role_id WHERE u.username = ? AND u.is_active = 1`
        )
          .bind(username)
          .first<any>();

        if (!user) return jsonResponse({ ok: false, message: 'Invalid credentials' }, 401, origin);

        const computed = await hashPasswordPbkdf2(password, user.password_salt);
        if (computed !== user.password_hash) {
          return jsonResponse({ ok: false, message: 'Invalid credentials' }, 401, origin);
        }

        const rawToken = randomHex(32);
        const tokenHash = await sha256Hex(rawToken);
        const expiresAt = new Date(Date.now() + 24 * 60 * 60 * 1000).toISOString();
        await env.DB.prepare('INSERT INTO admin_sessions (token_hash, admin_user_id, expires_at) VALUES (?, ?, ?)')
          .bind(tokenHash, user.id, expiresAt)
          .run();

        await logAudit(env.DB, username, 'ADMIN_LOGIN', user.id);
        return jsonResponse({ ok: true, token: rawToken, username: user.username, role: user.role_name }, 200, origin);
      }

      // 7. Protected Admin Routes
      if (path.startsWith('/api/admin/')) {
        const admin = await requireAdmin(request, env);
        if (!admin) return jsonResponse({ error: 'Unauthorized' }, 401, origin);

        if (path === '/api/admin/logout' && request.method === 'POST') {
          const rawToken = (request.headers.get('Authorization') || '').slice(7).trim();
          if (rawToken) await env.DB.prepare('DELETE FROM admin_sessions WHERE token_hash = ?').bind(await sha256Hex(rawToken)).run();
          return jsonResponse({ ok: true }, 200, origin);
        }
        const technicianRoute = path === '/api/admin/tickets' || path.startsWith('/api/admin/tickets/');
        const salesRoute = path === '/api/admin/products' || path.startsWith('/api/admin/products/') || path === '/api/admin/enquiries' || path.startsWith('/api/admin/enquiries/');
        if (admin.role !== 'OWNER' &&
          ((path === '/api/admin/settings' || path === '/api/admin/tech-updates' || path.startsWith('/api/admin/tech-updates/')) ||
           (admin.role === 'TECHNICIAN' && !technicianRoute && path !== '/api/admin/analytics') ||
           (admin.role === 'SALES' && !salesRoute && path !== '/api/admin/analytics'))) {
          return jsonResponse({ error: 'Your admin role does not have permission for this operation.' }, 403, origin);
        }

        if (path === '/api/admin/analytics' && request.method === 'GET') {
          const enqCount = await env.DB.prepare('SELECT COUNT(*) as c FROM enquiries').first<{ c: number }>();
          const openTickets = await env.DB.prepare('SELECT COUNT(*) as c FROM service_tickets WHERE status_code < 8').first<{ c: number }>();
          const pendingQuotes = await env.DB.prepare('SELECT COUNT(*) as c FROM service_tickets WHERE status_code IN (4,5)').first<{ c: number }>();
          const inProg = await env.DB.prepare('SELECT COUNT(*) as c FROM service_tickets WHERE status_code IN (6,7)').first<{ c: number }>();
          const completed = await env.DB.prepare('SELECT COUNT(*) as c FROM service_tickets WHERE status_code >= 8').first<{ c: number }>();
          const prodEnq = await env.DB.prepare("SELECT COUNT(*) as c FROM enquiries WHERE enquiry_type IN ('PRODUCT','PC_BUILD','LAPTOP')").first<{ c: number }>();
          const devLeads = await env.DB.prepare("SELECT COUNT(*) as c FROM enquiries WHERE enquiry_type IN ('MOBILE_APP','WEBSITE')").first<{ c: number }>();

          return jsonResponse(
            {
              newEnquiries: enqCount?.c || 0,
              pendingQuotations: pendingQuotes?.c || 0,
              openServiceTickets: openTickets?.c || 0,
              jobsInProgress: inProg?.c || 0,
              completedJobs: completed?.c || 0,
              productEnquiries: prodEnq?.c || 0,
              digitalDevLeads: devLeads?.c || 0,
            },
            200,
            origin
          );
        }

        if (path === '/api/admin/settings' && request.method === 'GET') {
          const rows = await env.DB.prepare('SELECT setting_key, setting_value FROM app_settings').all<{ setting_key: string; setting_value: string }>();
          const values: Record<string, string> = {};
          for (const row of rows.results || []) values[row.setting_key] = row.setting_value;
          return jsonResponse({
            businessName: values.business_name || 'CYBERTECH – GOKAK',
            phoneNumber: values.phone_number || '',
            whatsappNumber: values.whatsapp_number || '',
            email: values.email || '',
            addressEn: values.address_en || '',
            addressKn: values.address_kn || '',
            workingHours: values.working_hours || '',
          }, 200, origin);
        }

        if (path === '/api/admin/products' && request.method === 'GET') {
          const rows = await env.DB.prepare(
            'SELECT * FROM products WHERE is_archived = 0 ORDER BY updated_at DESC LIMIT 200'
          ).all<any>();
          return jsonResponse((rows.results || []).map((p) => ({
            id: p.id, name: p.name, nameKn: p.name_kn, brand: p.brand, model: p.model,
            categoryId: p.category_id, simpleSummaryEn: p.simple_summary_en,
            simpleSummaryKn: p.simple_summary_kn, specs: JSON.parse(p.specs_json || '{}'),
            priceInr: p.price_inr, discountPriceInr: p.discount_price_inr,
            isEstimate: Boolean(p.is_estimate), availabilityStatus: p.availability_status,
            warrantyInfo: p.warranty_info, isFeatured: Boolean(p.is_featured),
          })), 200, origin);
        }

        if (path === '/api/admin/products' && request.method === 'POST') {
          const p = await request.json<any>();
          const clean = (value: unknown, max: number, fallback = '') => String(value ?? fallback).trim().slice(0, max);
          const name = clean(p.name, 120);
          const categoryId = clean(p.categoryId, 40, 'accessories');
          if (!name) return jsonResponse({ error: 'Product name is required.' }, 400, origin);
          const category = await env.DB.prepare('SELECT id FROM product_categories WHERE id = ? AND is_active = 1').bind(categoryId).first<{ id: string }>();
          if (!category) return jsonResponse({ error: 'Choose a valid active product category.' }, 400, origin);
          const price = p.priceInr === '' || p.priceInr == null ? null : Number(p.priceInr);
          const discount = p.discountPriceInr === '' || p.discountPriceInr == null ? null : Number(p.discountPriceInr);
          if ((price !== null && (!Number.isSafeInteger(price) || price < 0)) || (discount !== null && (!Number.isSafeInteger(discount) || discount < 0))) {
            return jsonResponse({ error: 'Product prices must be non-negative whole amounts in INR.' }, 400, origin);
          }
          if (price !== null && discount !== null && discount > price) return jsonResponse({ error: 'Discount price cannot exceed the regular price.' }, 400, origin);
          const specs = p.specs && typeof p.specs === 'object' && !Array.isArray(p.specs) ? JSON.stringify(p.specs) : '{}';
          if (specs.length > 12000) return jsonResponse({ error: 'Product specifications are too long.' }, 400, origin);
          const productId = clean(p.id, 80) || crypto.randomUUID();
          await env.DB.prepare(
            `INSERT INTO products
             (id, category_id, name, name_kn, brand, model, simple_summary_en, simple_summary_kn, specs_json, price_inr, discount_price_inr, is_estimate, availability_status, warranty_info, is_featured, is_approved, is_archived, updated_at)
             VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1, 0, datetime('now'))
             ON CONFLICT(id) DO UPDATE SET
               category_id = excluded.category_id, name = excluded.name, name_kn = excluded.name_kn,
               brand = excluded.brand, model = excluded.model, simple_summary_en = excluded.simple_summary_en,
               simple_summary_kn = excluded.simple_summary_kn, specs_json = excluded.specs_json,
               price_inr = excluded.price_inr, discount_price_inr = excluded.discount_price_inr,
               is_estimate = excluded.is_estimate, availability_status = excluded.availability_status,
               warranty_info = excluded.warranty_info, is_featured = excluded.is_featured,
               is_approved = 1, is_archived = 0, updated_at = datetime('now')`
          ).bind(
            productId, categoryId, name, clean(p.nameKn, 120, name), clean(p.brand, 80, 'CYBERTECH'),
            clean(p.model, 100, 'To be confirmed'), clean(p.simpleSummaryEn, 500, 'Contact CYBERTECH for details'),
            clean(p.simpleSummaryKn, 500, p.simpleSummaryEn || 'ವಿವರಗಳಿಗಾಗಿ ಸಂಪರ್ಕಿಸಿ'), specs, price, discount,
            p.isEstimate ? 1 : 0, clean(p.availabilityStatus, 120, 'Confirm with CYBERTECH'),
            clean(p.warrantyInfo, 160, 'Confirmed on quotation'), p.isFeatured ? 1 : 0
          ).run();
          await logAudit(env.DB, admin.username, 'UPSERT_PRODUCT', productId);
          return jsonResponse({ ok: true, id: productId }, 200, origin);
        }

        if (path.startsWith('/api/admin/products/') && request.method === 'DELETE') {
          const id = decodeURIComponent(path.slice('/api/admin/products/'.length));
          const result = await env.DB.prepare(
            "UPDATE products SET is_archived = 1, updated_at = datetime('now') WHERE id = ? AND is_archived = 0"
          ).bind(id).run();
          if (!result.meta.changes) return jsonResponse({ error: 'Product not found.' }, 404, origin);
          await logAudit(env.DB, admin.username, 'ARCHIVE_PRODUCT', id);
          return jsonResponse({ ok: true }, 200, origin);
        }

        if (path === '/api/admin/enquiries' && request.method === 'GET') {
          const rows = await env.DB.prepare(
            `SELECT e.id, e.reference_id, e.enquiry_type, e.title, e.details_json, e.status,
                    e.source_platform, e.created_at, e.updated_at,
                    c.name AS customer_name, c.mobile_number, c.village
             FROM enquiries e JOIN customers c ON c.id = e.customer_id
             ORDER BY e.created_at DESC LIMIT 200`
          ).all<any>();
          return jsonResponse((rows.results || []).map((e) => ({
            id: e.id, referenceId: e.reference_id, enquiryType: e.enquiry_type, title: e.title,
            details: JSON.parse(e.details_json || '{}'), status: e.status, sourcePlatform: e.source_platform,
            createdAt: e.created_at, updatedAt: e.updated_at, customerName: e.customer_name,
            mobileNumber: e.mobile_number, village: e.village,
          })), 200, origin);
        }

        if (path.startsWith('/api/admin/enquiries/') && request.method === 'PATCH') {
          const ref = decodeURIComponent(path.slice('/api/admin/enquiries/'.length)).toUpperCase();
          const body = await request.json<any>();
          const status = String(body.status || '').trim().toUpperCase();
          if (!['NEW', 'CONTACTED', 'IN_PROGRESS', 'QUOTED', 'CLOSED'].includes(status)) {
            return jsonResponse({ error: 'Choose a valid enquiry follow-up status.' }, 400, origin);
          }
          const result = await env.DB.prepare(
            "UPDATE enquiries SET status = ?, updated_at = datetime('now') WHERE UPPER(reference_id) = ?"
          ).bind(status, ref).run();
          if (!result.meta.changes) return jsonResponse({ error: 'Enquiry not found.' }, 404, origin);
          await logAudit(env.DB, admin.username, 'UPDATE_ENQUIRY_STATUS', ref, { status });
          return jsonResponse({ ok: true, referenceId: ref, status }, 200, origin);
        }

        if (path === '/api/admin/tickets' && request.method === 'GET') {
          const rows = await env.DB.prepare(
            `SELECT t.*, c.name AS customer_name, c.mobile_number, c.village
             FROM service_tickets t JOIN customers c ON c.id = t.customer_id
             ORDER BY t.created_at DESC LIMIT 200`
          ).all<any>();
          return jsonResponse((rows.results || []).map((t) => ({
            referenceId: t.reference_id, customerName: t.customer_name, mobileNumber: t.mobile_number,
            village: t.village, deviceType: t.device_type, problemTitle: t.problem_title,
            brandModel: t.brand_model, urgency: t.urgency, servicePreference: t.service_preference,
            statusCode: t.status_code, diagnosisNotes: t.diagnosis_notes,
            quotationAmountInr: t.quotation_amount_inr, customerApproved: Boolean(t.customer_approved),
            completedWorkNotes: t.completed_work_notes, warrantyNotes: t.warranty_notes,
            createdAt: t.created_at, updatedAt: t.updated_at,
          })), 200, origin);
        }

        if (path === '/api/admin/tech-updates' && request.method === 'GET') {
          const rows = await env.DB.prepare(
            `SELECT u.*, s.name AS trusted_source_name
             FROM tech_updates u LEFT JOIN tech_update_sources s ON s.id = u.source_id
             ORDER BY u.published_date DESC, u.created_at DESC LIMIT 200`
          ).all<any>();
          return jsonResponse((rows.results || []).map((u) => ({
            id: u.id, topic: u.topic, headlineEn: u.headline_en, headlineKn: u.headline_kn,
            summaryEn: u.summary_en, summaryKn: u.summary_kn, technicalDetailEn: u.technical_detail_en,
            publishedDate: u.published_date, sourceName: u.source_name,
            indiaAvailability: u.india_availability, linkedActionRoute: u.linked_action_route,
            isPublished: Boolean(u.is_published), trustedSourceName: u.trusted_source_name || '',
          })), 200, origin);
        }

        if (path === '/api/admin/tech-updates' && request.method === 'POST') {
          const u = await request.json<any>();
          const clean = (value: unknown, max: number) => String(value ?? '').trim().slice(0, max);
          const topic = clean(u.topic, 80), headline = clean(u.headlineEn, 180);
          const summary = clean(u.summaryEn, 700), detail = clean(u.technicalDetailEn, 5000);
          const source = clean(u.sourceName, 120), availability = clean(u.indiaAvailability, 240);
          if (!topic || !headline || !summary || !detail || !source || !availability) {
            return jsonResponse({ error: 'Topic, English headline, summary, technical detail, source and India availability are required.' }, 400, origin);
          }
          const date = clean(u.publishedDate, 10) || new Date().toISOString().slice(0, 10);
          if (!/^\d{4}-\d{2}-\d{2}$/.test(date) || Number.isNaN(Date.parse(date))) {
            return jsonResponse({ error: 'Publish date must use YYYY-MM-DD.' }, 400, origin);
          }
          const route = clean(u.linkedActionRoute, 30) || 'products';
          if (!['products', 'services', 'cctv', 'digital', 'pcbuilder', 'home', 'updates'].includes(route)) {
            return jsonResponse({ error: 'Choose a valid website action route.' }, 400, origin);
          }
          const id = clean(u.id, 80) || crypto.randomUUID();
          await env.DB.prepare(
            `INSERT INTO tech_updates
             (id, topic, headline_en, headline_kn, summary_en, summary_kn, technical_detail_en, published_date, source_name, india_availability, linked_action_route, is_published)
             VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
             ON CONFLICT(id) DO UPDATE SET topic = excluded.topic, headline_en = excluded.headline_en,
               headline_kn = excluded.headline_kn, summary_en = excluded.summary_en, summary_kn = excluded.summary_kn,
               technical_detail_en = excluded.technical_detail_en, published_date = excluded.published_date,
               source_name = excluded.source_name, india_availability = excluded.india_availability,
               linked_action_route = excluded.linked_action_route, is_published = excluded.is_published`
          ).bind(
            id, topic, headline, clean(u.headlineKn, 180) || headline,
            summary, clean(u.summaryKn, 700) || summary, detail, date, source, availability,
            route, u.isPublished ? 1 : 0
          ).run();
          await logAudit(env.DB, admin.username, 'UPSERT_TECH_UPDATE', id, { isPublished: Boolean(u.isPublished) });
          return jsonResponse({ ok: true, id }, 200, origin);
        }

        if (path.startsWith('/api/admin/tech-updates/') && request.method === 'DELETE') {
          const id = decodeURIComponent(path.slice('/api/admin/tech-updates/'.length));
          const result = await env.DB.prepare('UPDATE tech_updates SET is_published = 0 WHERE id = ?').bind(id).run();
          if (!result.meta.changes) return jsonResponse({ error: 'Tech update not found.' }, 404, origin);
          await logAudit(env.DB, admin.username, 'UNPUBLISH_TECH_UPDATE', id);
          return jsonResponse({ ok: true }, 200, origin);
        }

        if (path === '/api/admin/settings' && request.method === 'POST') {
          const body = await request.json<any>();
          const clean = (value: unknown, max: number) => String(value ?? '').trim().slice(0, max);
          const phone = clean(body.phoneNumber, 24), whatsapp = clean(body.whatsappNumber, 24), email = clean(body.email, 254);
          if ((phone && !/^[+0-9 ()-]{7,24}$/.test(phone)) || (whatsapp && !/^[+0-9 ()-]{7,24}$/.test(whatsapp)) || (email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email))) {
            return jsonResponse({ error: 'Please enter valid phone, WhatsApp and email details.' }, 400, origin);
          }
          const pairs: Array<[string, string]> = [
            ['business_name', clean(body.businessName || 'CYBERTECH – GOKAK', 100)],
            ['phone_number', phone], ['whatsapp_number', whatsapp], ['email', email],
            ['address_en', clean(body.addressEn, 240)], ['address_kn', clean(body.addressKn, 240)],
            ['working_hours', clean(body.workingHours, 120)],
          ];
          for (const [k, v] of pairs) {
            await env.DB.prepare("INSERT OR REPLACE INTO app_settings (setting_key, setting_value, updated_at) VALUES (?, ?, datetime('now'))")
              .bind(k, v)
              .run();
          }
          await logAudit(env.DB, admin.username, 'UPDATE_SETTINGS', 'app_settings');
          return jsonResponse(body, 200, origin);
        }

        if (path.startsWith('/api/admin/tickets/') && request.method === 'PATCH') {
          const ref = decodeURIComponent(path.replace('/api/admin/tickets/', '')).toUpperCase();
          const body = await request.json<any>();
          const existing = await env.DB.prepare('SELECT * FROM service_tickets WHERE UPPER(reference_id) = ?').bind(ref).first<any>();
          if (!existing) return jsonResponse({ error: 'Ticket not found' }, 404, origin);

          const nextStatus = body.statusCode === undefined ? Number(existing.status_code) : Number(body.statusCode);
          if (!Number.isInteger(nextStatus) || nextStatus < 1 || nextStatus > 9) {
            return jsonResponse({ error: 'Ticket status must be a whole number from 1 to 9.' }, 400, origin);
          }
          const quoteInput = body.quotationAmountInr === undefined ? existing.quotation_amount_inr : body.quotationAmountInr;
          const quoteAmt = quoteInput === '' || quoteInput === null ? null : Number(quoteInput);
          if (quoteAmt !== null && (!Number.isSafeInteger(quoteAmt) || quoteAmt < 0)) {
            return jsonResponse({ error: 'Quotation must be a non-negative whole amount in INR.' }, 400, origin);
          }
          const quoteChanged = body.quotationAmountInr !== undefined && quoteAmt !== (existing.quotation_amount_inr === null ? null : Number(existing.quotation_amount_inr));
          if (quoteChanged && Number(existing.status_code) >= 6) {
            return jsonResponse({ error: 'Quotation cannot be changed after repair has started. Contact the owner to review this ticket.' }, 409, origin);
          }
          const approvalRecorded = quoteChanged ? false : Boolean(existing.customer_approved);
          if (nextStatus === 6 && quoteAmt !== null && quoteAmt > 0 && !approvalRecorded) {
            return jsonResponse(
              { error: 'Repair Approval Policy: customer approval for the current quotation is required before starting chargeable repair.' },
              400,
              origin
            );
          }

          await env.DB.prepare(
            `UPDATE service_tickets
             SET status_code = ?, diagnosis_notes = ?, quotation_amount_inr = ?,
                 customer_approved = ?, approval_timestamp = ?, completed_work_notes = ?, warranty_notes = ?, updated_at = datetime('now')
             WHERE id = ?`
          )
            .bind(
              nextStatus,
              String(body.diagnosisNotes ?? existing.diagnosis_notes).slice(0, 4000),
              quoteAmt,
              approvalRecorded ? 1 : 0,
              quoteChanged ? null : existing.approval_timestamp,
              String(body.completedWorkNotes ?? existing.completed_work_notes).slice(0, 4000),
              String(body.warrantyNotes ?? existing.warranty_notes).slice(0, 2000),
              existing.id
            )
            .run();

          await env.DB.prepare('INSERT INTO service_ticket_updates (id, ticket_id, status_code, note, updated_by) VALUES (?, ?, ?, ?, ?)')
            .bind(crypto.randomUUID(), existing.id, nextStatus, String(body.diagnosisNotes || 'Status updated'), admin.username)
            .run();

          await logAudit(env.DB, admin.username, 'UPDATE_TICKET', ref, { nextStatus, quoteAmt });
          return jsonResponse({ ok: true, referenceId: ref, statusCode: nextStatus }, 200, origin);
        }
      }

      return jsonResponse({ error: 'Not Found' }, 404, origin);
    } catch (err: any) {
      return jsonResponse({ error: err?.message || 'Internal Server Error' }, 500, origin);
    }
  },
};
)) {
    const parts = stored.split('
async function checkRateLimit(db: D1Database, key: string, maxRequests: number, windowSeconds: number): Promise<boolean> {
  const now = Math.floor(Date.now() / 1000);
  const existing = await db.prepare('SELECT request_count, window_start_epoch FROM rate_limits WHERE bucket_key = ?')
    .bind(key)
    .first<{ request_count: number; window_start_epoch: number }>();

  if (!existing || now - existing.window_start_epoch > windowSeconds) {
    await db.prepare('INSERT OR REPLACE INTO rate_limits (bucket_key, request_count, window_start_epoch) VALUES (?, 1, ?)')
      .bind(key, now)
      .run();
    return true;
  }
  if (existing.request_count >= maxRequests) {
    return false;
  }
  await db.prepare('UPDATE rate_limits SET request_count = request_count + 1 WHERE bucket_key = ?')
    .bind(key)
    .run();
  return true;
}

async function requireAdmin(request: Request, env: Env): Promise<{ userId: string; username: string; role: string } | null> {
  const auth = request.headers.get('Authorization') || '';
  if (!auth.startsWith('Bearer ')) return null;
  const rawToken = auth.slice(7).trim();
  if (!rawToken) return null;
  const tokenHash = await sha256Hex(rawToken);
  const row = await env.DB.prepare(
    `SELECT s.admin_user_id, u.username, r.role_name, s.expires_at
     FROM admin_sessions s
     JOIN admin_users u ON u.id = s.admin_user_id
     JOIN admin_roles r ON r.id = u.role_id
     WHERE s.token_hash = ? AND u.is_active = 1`
  )
    .bind(tokenHash)
    .first<{ admin_user_id: string; username: string; role_name: string; expires_at: string }>();

  if (!row) return null;
  if (new Date(row.expires_at).getTime() < Date.now()) {
    await env.DB.prepare('DELETE FROM admin_sessions WHERE token_hash = ?').bind(tokenHash).run();
    return null;
  }
  return { userId: row.admin_user_id, username: row.username, role: row.role_name };
}

async function logAudit(db: D1Database, actor: string, action: string, targetId: string, metadata: unknown = {}) {
  await db.prepare('INSERT INTO audit_logs (id, actor, action, target_id, metadata_json) VALUES (?, ?, ?, ?, ?)')
    .bind(crypto.randomUUID(), actor, action, targetId, JSON.stringify(metadata))
    .run();
}

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    const configuredOrigins = (env.ALLOWED_ORIGIN || '').split(',').map((value) => value.trim().replace(/\/$/, '')).filter(Boolean);
    const requestOrigin = (request.headers.get('Origin') || '').trim().replace(/\/$/, '');
    if (requestOrigin && !configuredOrigins.includes(requestOrigin)) {
      return new Response('Origin not allowed', { status: 403, headers: { 'Vary': 'Origin', 'X-Content-Type-Options': 'nosniff', 'Cache-Control': 'no-store' } });
    }
    const origin = requestOrigin;
    if (request.method === 'OPTIONS') return new Response(null, { status: 204, headers: JSON_HEADERS(origin) });

    const url = new URL(request.url);
    const path = url.pathname;
    const clientIp = request.headers.get('CF-Connecting-IP') || 'unknown';

    try {
      // 1. Health & Public Bootstrap
      if (path === '/api/health' && request.method === 'GET') {
        return jsonResponse({ ok: true, service: 'CYBERTECH-GOKAK-API' }, 200, origin);
      }

      if (path === '/api/bootstrap' && request.method === 'GET') {
        const settingsRows = await env.DB.prepare('SELECT setting_key, setting_value FROM app_settings').all<{ setting_key: string; setting_value: string }>();
        const settingsMap: Record<string, string> = {};
        for (const row of settingsRows.results || []) settingsMap[row.setting_key] = row.setting_value;

        const productsRows = await env.DB.prepare(
          'SELECT * FROM products WHERE is_archived = 0 AND is_approved = 1 ORDER BY is_featured DESC, updated_at DESC LIMIT 100'
        ).all<any>();

        const updatesRows = await env.DB.prepare(
          'SELECT * FROM tech_updates WHERE is_published = 1 ORDER BY published_date DESC LIMIT 30'
        ).all<any>();

        return jsonResponse(
          {
            settings: {
              businessName: settingsMap['business_name'] || 'CYBERTECH – GOKAK',
              phoneNumber: settingsMap['phone_number'] || '',
              whatsappNumber: settingsMap['whatsapp_number'] || '',
              email: settingsMap['email'] || '',
              addressEn: settingsMap['address_en'] || '',
              addressKn: settingsMap['address_kn'] || '',
              workingHours: settingsMap['working_hours'] || '',
            },
            products: (productsRows.results || []).map((p) => ({
              id: p.id,
              name: p.name,
              nameKn: p.name_kn,
              brand: p.brand,
              model: p.model,
              categoryId: p.category_id,
              simpleSummaryEn: p.simple_summary_en,
              simpleSummaryKn: p.simple_summary_kn,
              specs: JSON.parse(p.specs_json || '{}'),
              priceInr: p.price_inr,
              discountPriceInr: p.discount_price_inr,
              isEstimate: Boolean(p.is_estimate),
              availabilityStatus: p.availability_status,
              warrantyInfo: p.warranty_info,
              isFeatured: Boolean(p.is_featured),
            })),
            techUpdates: (updatesRows.results || []).map((u) => ({
              id: u.id,
              topic: u.topic,
              headlineEn: u.headline_en,
              headlineKn: u.headline_kn,
              summaryEn: u.summary_en,
              summaryKn: u.summary_kn,
              technicalDetailEn: u.technical_detail_en,
              publishedDate: u.published_date,
              sourceName: u.source_name,
              indiaAvailability: u.india_availability,
              linkedActionRoute: u.linked_action_route,
            })),
          },
          200,
          origin
        );
      }

      // 2. Customer Enquiry & Service Ticket Submission (No login required!)
      if (path === '/api/enquiries' && request.method === 'POST') {
        const allowed = await checkRateLimit(env.DB, `enq:${clientIp}`, 20, 600);
        if (!allowed) return jsonResponse({ ok: false, message: 'Too many requests. Please try again shortly.' }, 429, origin);

        const body = await request.json<any>();
        const customerName = String(body.customerName || '').trim();
        const mobile = String(body.mobileNumber || '').replace(/\D/g, '');
        const village = String(body.village || '').trim();
        const enquiryType = String(body.enquiryType || 'GENERAL').trim();
        const title = String(body.title || 'Enquiry').trim();

        if (!customerName || mobile.length < 10 || !village) {
          return jsonResponse({ ok: false, message: 'Valid name, 10-digit mobile number, and village are required.' }, 400, origin);
        }

        const customerId = crypto.randomUUID();
        const enquiryId = crypto.randomUUID();
        const isService = enquiryType === 'SERVICE_TICKET';
        const seqNum = Math.floor(10000 + Math.random() * 89999);
        const year = new Date().getUTCFullYear();
        const referenceId = isService ? `CTG-SRV-${year}-${seqNum}` : `CTG-ENQ-${year}-${seqNum}`;
        const pinBytes = crypto.getRandomValues(new Uint8Array(4));
        const pin = String(100000 + (new DataView(pinBytes.buffer).getUint32(0, false) % 900000));

        await env.DB.prepare('INSERT INTO customers (id, name, mobile_number, village) VALUES (?, ?, ?, ?)')
          .bind(customerId, customerName, mobile, village)
          .run();

        await env.DB.prepare(
          'INSERT INTO enquiries (id, reference_id, customer_id, enquiry_type, title, details_json, source_platform) VALUES (?, ?, ?, ?, ?, ?, ?)'
        )
          .bind(enquiryId, referenceId, customerId, enquiryType, title, String(body.detailsJson || '{}'), String(body.sourcePlatform || 'ANDROID'))
          .run();

        if (isService) {
          const pinHash = await hashTicketPin(referenceId, pin);
          const ticketId = crypto.randomUUID();
          await env.DB.prepare(
            `INSERT INTO service_tickets
             (id, reference_id, verification_code_hash, mobile_last4, enquiry_id, customer_id, device_type, problem_title, brand_model, urgency, service_preference, status_code)
             VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)`
          )
            .bind(
              ticketId,
              referenceId,
              pinHash,
              '',
              enquiryId,
              customerId,
              String(body.deviceType || 'Device'),
              String(body.problemTitle || title),
              String(body.brandModel || ''),
              String(body.urgency || 'Normal'),
              String(body.servicePreference || 'Visit CYBERTECH')
            )
            .run();

          await env.DB.prepare('INSERT INTO service_ticket_updates (id, ticket_id, status_code, note) VALUES (?, ?, 1, ?)')
            .bind(crypto.randomUUID(), ticketId, 'Service request received.')
            .run();
        }

        return jsonResponse(
          {
            ok: true,
            referenceId,
            verificationCode: isService ? pin : null,
            message: 'Enquiry securely stored in CYBERTECH database.',
          },
          201,
          origin
        );
      }

      // 3. Privacy-Conscious Service Ticket Lookup (Requires ref + verification PIN or mobile last 4)
      if (path === '/api/tickets/lookup' && request.method === 'GET') {
        const allowed = await checkRateLimit(env.DB, `tlookup:${clientIp}`, 12, 900);
        if (!allowed) return jsonResponse({ error: 'Rate limit exceeded' }, 429, origin);

        const ref = (url.searchParams.get('ref') || '').trim().toUpperCase();
        const code = (url.searchParams.get('code') || '').trim();
        if (!ref || !/^\d{6}$/.test(code)) return jsonResponse({ error: 'Reference ID and six-digit verification PIN required' }, 400, origin);
        const perTicketAllowed = await checkRateLimit(env.DB, `tlookup-ref:${clientIp}:${ref}`, 8, 900);
        if (!perTicketAllowed) return jsonResponse({ error: 'Too many attempts for this ticket. Try again later.' }, 429, origin);

        const ticket = await env.DB.prepare(
          `SELECT t.*, c.name as customer_name, c.village
           FROM service_tickets t JOIN customers c ON c.id = t.customer_id
           WHERE UPPER(t.reference_id) = ?`
        )
          .bind(ref)
          .first<any>();

        if (!ticket) return jsonResponse({ error: 'Ticket not found' }, 404, origin);

        const pinMatches = await verifyTicketPin(ticket.reference_id, code, ticket.verification_code_hash);
        if (!pinMatches) {
          return jsonResponse({ error: 'Verification code did not match' }, 403, origin);
        }

        return jsonResponse(
          {
            referenceId: ticket.reference_id,
            customerName: ticket.customer_name,
            deviceType: ticket.device_type,
            problemTitle: ticket.problem_title,
            brandModel: ticket.brand_model,
            urgency: ticket.urgency,
            servicePreference: ticket.service_preference,
            village: ticket.village,
            statusCode: ticket.status_code,
            diagnosisNotes: ticket.diagnosis_notes,
            quotationAmountInr: ticket.quotation_amount_inr,
            customerApproved: Boolean(ticket.customer_approved),
            approvalTimestamp: ticket.approval_timestamp,
            completedWorkNotes: ticket.completed_work_notes,
            warrantyNotes: ticket.warranty_notes,
            createdAt: ticket.created_at,
            updatedAt: ticket.updated_at,
          },
          200,
          origin
        );
      }

      // 4. Customer Quotation Approval (Mandatory before chargeable repair)
      if (path === '/api/tickets/approve' && request.method === 'POST') {
        const allowed = await checkRateLimit(env.DB, `tapprove:${clientIp}`, 8, 900);
        if (!allowed) return jsonResponse({ error: 'Too many approval attempts. Try again later.' }, 429, origin);
        const body = await request.json<any>();
        const ref = String(body.referenceId || '').trim().toUpperCase();
        const code = String(body.verificationCode || '').trim();
        if (!ref || !/^\d{6}$/.test(code)) return jsonResponse({ error: 'Reference ID and six-digit verification PIN required' }, 400, origin);
        const ticket = await env.DB.prepare('SELECT * FROM service_tickets WHERE UPPER(reference_id) = ?').bind(ref).first<any>();
        if (!ticket) return jsonResponse({ error: 'Ticket not found' }, 404, origin);

        const pinMatches = await verifyTicketPin(ticket.reference_id, code, ticket.verification_code_hash);
        if (!pinMatches) {
          return jsonResponse({ error: 'Unauthorized approval attempt' }, 403, origin);
        }

        if (!ticket.quotation_amount_inr || Number(ticket.quotation_amount_inr) <= 0) return jsonResponse({ error: 'There is no chargeable quotation awaiting approval.' }, 409, origin);
        if (ticket.customer_approved) return jsonResponse({ ok: true, message: 'Quotation was already approved.', referenceId: ticket.reference_id, customerApproved: true }, 200, origin);
        const nowIso = new Date().toISOString();
        await env.DB.prepare(
          `UPDATE service_tickets
           SET customer_approved = 1, approval_timestamp = ?, status_code = 6, updated_at = ?
           WHERE id = ?`
        )
          .bind(nowIso, nowIso, ticket.id)
          .run();

        await env.DB.prepare('INSERT INTO service_ticket_updates (id, ticket_id, status_code, note, updated_by) VALUES (?, ?, 6, ?, ?)')
          .bind(crypto.randomUUID(), ticket.id, 'Customer approved quotation; repair authorized.', 'CUSTOMER')
          .run();

        const updated = await env.DB.prepare(
          `SELECT t.*, c.name as customer_name, c.village
           FROM service_tickets t JOIN customers c ON c.id = t.customer_id
           WHERE t.id = ?`
        ).bind(ticket.id).first<any>();

        return jsonResponse(
          {
            referenceId: updated.reference_id,
            customerName: updated.customer_name,
            deviceType: updated.device_type,
            problemTitle: updated.problem_title,
            brandModel: updated.brand_model,
            urgency: updated.urgency,
            servicePreference: updated.service_preference,
            village: updated.village,
            statusCode: updated.status_code,
            diagnosisNotes: updated.diagnosis_notes,
            quotationAmountInr: updated.quotation_amount_inr,
            customerApproved: true,
            approvalTimestamp: updated.approval_timestamp,
            completedWorkNotes: updated.completed_work_notes,
            warrantyNotes: updated.warranty_notes,
            createdAt: updated.created_at,
            updatedAt: updated.updated_at,
          },
          200,
          origin
        );
      }

      // 5. One-Time Admin Bootstrap (Uses Wrangler Secret ADMIN_BOOTSTRAP_SECRET — no hardcoded passwords)
      if (path === '/api/admin/bootstrap' && request.method === 'POST') {
        const allowed = await checkRateLimit(env.DB, `bootstrap:${clientIp}`, 5, 3600);
        if (!allowed) return jsonResponse({ ok: false, message: 'Bootstrap rate limit reached. Try again later.' }, 429, origin);
        const body = await request.json<any>();
        const username = String(body.username || '').trim();
        const password = String(body.password || '');
        if (!/^[A-Za-z0-9._-]{3,40}$/.test(username) || password.length < 12 || password.length > 256) return jsonResponse({ ok: false, message: 'Username must be 3–40 characters and password must be at least 12 characters.' }, 400, origin);
        if (!env.ADMIN_BOOTSTRAP_SECRET || body.bootstrapSecret !== env.ADMIN_BOOTSTRAP_SECRET) {
          return jsonResponse({ ok: false, message: 'Forbidden' }, 403, origin);
        }
        const existingCount = await env.DB.prepare('SELECT COUNT(*) as cnt FROM admin_users').first<{ cnt: number }>();
        if ((existingCount?.cnt || 0) > 0) {
          return jsonResponse({ ok: false, message: 'Admin user already initialized' }, 409, origin);
        }
        const salt = randomHex(16);
        const hash = await hashPasswordPbkdf2(password, salt);
        await env.DB.prepare('INSERT INTO admin_users (id, username, password_hash, password_salt, role_id) VALUES (?, ?, ?, ?, ?)')
          .bind(crypto.randomUUID(), username, hash, salt, 'role_owner')
          .run();
        return jsonResponse({ ok: true, message: 'Owner admin account created.' }, 201, origin);
      }

      // 6. Admin Login (Rate Limited + PBKDF2 Verified)
      if (path === '/api/admin/login' && request.method === 'POST') {
        const allowed = await checkRateLimit(env.DB, `admlogin:${clientIp}`, 8, 900);
        if (!allowed) return jsonResponse({ ok: false, message: 'Too many login attempts. Wait 15 minutes.' }, 429, origin);

        const body = await request.json<any>();
        const username = String(body.username || '').trim();
        const password = String(body.password || '');

        const user = await env.DB.prepare(
          `SELECT u.*, r.role_name FROM admin_users u JOIN admin_roles r ON r.id = u.role_id WHERE u.username = ? AND u.is_active = 1`
        )
          .bind(username)
          .first<any>();

        if (!user) return jsonResponse({ ok: false, message: 'Invalid credentials' }, 401, origin);

        const computed = await hashPasswordPbkdf2(password, user.password_salt);
        if (computed !== user.password_hash) {
          return jsonResponse({ ok: false, message: 'Invalid credentials' }, 401, origin);
        }

        const rawToken = randomHex(32);
        const tokenHash = await sha256Hex(rawToken);
        const expiresAt = new Date(Date.now() + 24 * 60 * 60 * 1000).toISOString();
        await env.DB.prepare('INSERT INTO admin_sessions (token_hash, admin_user_id, expires_at) VALUES (?, ?, ?)')
          .bind(tokenHash, user.id, expiresAt)
          .run();

        await logAudit(env.DB, username, 'ADMIN_LOGIN', user.id);
        return jsonResponse({ ok: true, token: rawToken, username: user.username, role: user.role_name }, 200, origin);
      }

      // 7. Protected Admin Routes
      if (path.startsWith('/api/admin/')) {
        const admin = await requireAdmin(request, env);
        if (!admin) return jsonResponse({ error: 'Unauthorized' }, 401, origin);

        if (path === '/api/admin/logout' && request.method === 'POST') {
          const rawToken = (request.headers.get('Authorization') || '').slice(7).trim();
          if (rawToken) await env.DB.prepare('DELETE FROM admin_sessions WHERE token_hash = ?').bind(await sha256Hex(rawToken)).run();
          return jsonResponse({ ok: true }, 200, origin);
        }
        const technicianRoute = path === '/api/admin/tickets' || path.startsWith('/api/admin/tickets/');
        const salesRoute = path === '/api/admin/products' || path.startsWith('/api/admin/products/') || path === '/api/admin/enquiries' || path.startsWith('/api/admin/enquiries/');
        if (admin.role !== 'OWNER' &&
          ((path === '/api/admin/settings' || path === '/api/admin/tech-updates' || path.startsWith('/api/admin/tech-updates/')) ||
           (admin.role === 'TECHNICIAN' && !technicianRoute && path !== '/api/admin/analytics') ||
           (admin.role === 'SALES' && !salesRoute && path !== '/api/admin/analytics'))) {
          return jsonResponse({ error: 'Your admin role does not have permission for this operation.' }, 403, origin);
        }

        if (path === '/api/admin/analytics' && request.method === 'GET') {
          const enqCount = await env.DB.prepare('SELECT COUNT(*) as c FROM enquiries').first<{ c: number }>();
          const openTickets = await env.DB.prepare('SELECT COUNT(*) as c FROM service_tickets WHERE status_code < 8').first<{ c: number }>();
          const pendingQuotes = await env.DB.prepare('SELECT COUNT(*) as c FROM service_tickets WHERE status_code IN (4,5)').first<{ c: number }>();
          const inProg = await env.DB.prepare('SELECT COUNT(*) as c FROM service_tickets WHERE status_code IN (6,7)').first<{ c: number }>();
          const completed = await env.DB.prepare('SELECT COUNT(*) as c FROM service_tickets WHERE status_code >= 8').first<{ c: number }>();
          const prodEnq = await env.DB.prepare("SELECT COUNT(*) as c FROM enquiries WHERE enquiry_type IN ('PRODUCT','PC_BUILD','LAPTOP')").first<{ c: number }>();
          const devLeads = await env.DB.prepare("SELECT COUNT(*) as c FROM enquiries WHERE enquiry_type IN ('MOBILE_APP','WEBSITE')").first<{ c: number }>();

          return jsonResponse(
            {
              newEnquiries: enqCount?.c || 0,
              pendingQuotations: pendingQuotes?.c || 0,
              openServiceTickets: openTickets?.c || 0,
              jobsInProgress: inProg?.c || 0,
              completedJobs: completed?.c || 0,
              productEnquiries: prodEnq?.c || 0,
              digitalDevLeads: devLeads?.c || 0,
            },
            200,
            origin
          );
        }

        if (path === '/api/admin/settings' && request.method === 'GET') {
          const rows = await env.DB.prepare('SELECT setting_key, setting_value FROM app_settings').all<{ setting_key: string; setting_value: string }>();
          const values: Record<string, string> = {};
          for (const row of rows.results || []) values[row.setting_key] = row.setting_value;
          return jsonResponse({
            businessName: values.business_name || 'CYBERTECH – GOKAK',
            phoneNumber: values.phone_number || '',
            whatsappNumber: values.whatsapp_number || '',
            email: values.email || '',
            addressEn: values.address_en || '',
            addressKn: values.address_kn || '',
            workingHours: values.working_hours || '',
          }, 200, origin);
        }

        if (path === '/api/admin/products' && request.method === 'GET') {
          const rows = await env.DB.prepare(
            'SELECT * FROM products WHERE is_archived = 0 ORDER BY updated_at DESC LIMIT 200'
          ).all<any>();
          return jsonResponse((rows.results || []).map((p) => ({
            id: p.id, name: p.name, nameKn: p.name_kn, brand: p.brand, model: p.model,
            categoryId: p.category_id, simpleSummaryEn: p.simple_summary_en,
            simpleSummaryKn: p.simple_summary_kn, specs: JSON.parse(p.specs_json || '{}'),
            priceInr: p.price_inr, discountPriceInr: p.discount_price_inr,
            isEstimate: Boolean(p.is_estimate), availabilityStatus: p.availability_status,
            warrantyInfo: p.warranty_info, isFeatured: Boolean(p.is_featured),
          })), 200, origin);
        }

        if (path === '/api/admin/products' && request.method === 'POST') {
          const p = await request.json<any>();
          const clean = (value: unknown, max: number, fallback = '') => String(value ?? fallback).trim().slice(0, max);
          const name = clean(p.name, 120);
          const categoryId = clean(p.categoryId, 40, 'accessories');
          if (!name) return jsonResponse({ error: 'Product name is required.' }, 400, origin);
          const category = await env.DB.prepare('SELECT id FROM product_categories WHERE id = ? AND is_active = 1').bind(categoryId).first<{ id: string }>();
          if (!category) return jsonResponse({ error: 'Choose a valid active product category.' }, 400, origin);
          const price = p.priceInr === '' || p.priceInr == null ? null : Number(p.priceInr);
          const discount = p.discountPriceInr === '' || p.discountPriceInr == null ? null : Number(p.discountPriceInr);
          if ((price !== null && (!Number.isSafeInteger(price) || price < 0)) || (discount !== null && (!Number.isSafeInteger(discount) || discount < 0))) {
            return jsonResponse({ error: 'Product prices must be non-negative whole amounts in INR.' }, 400, origin);
          }
          if (price !== null && discount !== null && discount > price) return jsonResponse({ error: 'Discount price cannot exceed the regular price.' }, 400, origin);
          const specs = p.specs && typeof p.specs === 'object' && !Array.isArray(p.specs) ? JSON.stringify(p.specs) : '{}';
          if (specs.length > 12000) return jsonResponse({ error: 'Product specifications are too long.' }, 400, origin);
          const productId = clean(p.id, 80) || crypto.randomUUID();
          await env.DB.prepare(
            `INSERT INTO products
             (id, category_id, name, name_kn, brand, model, simple_summary_en, simple_summary_kn, specs_json, price_inr, discount_price_inr, is_estimate, availability_status, warranty_info, is_featured, is_approved, is_archived, updated_at)
             VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1, 0, datetime('now'))
             ON CONFLICT(id) DO UPDATE SET
               category_id = excluded.category_id, name = excluded.name, name_kn = excluded.name_kn,
               brand = excluded.brand, model = excluded.model, simple_summary_en = excluded.simple_summary_en,
               simple_summary_kn = excluded.simple_summary_kn, specs_json = excluded.specs_json,
               price_inr = excluded.price_inr, discount_price_inr = excluded.discount_price_inr,
               is_estimate = excluded.is_estimate, availability_status = excluded.availability_status,
               warranty_info = excluded.warranty_info, is_featured = excluded.is_featured,
               is_approved = 1, is_archived = 0, updated_at = datetime('now')`
          ).bind(
            productId, categoryId, name, clean(p.nameKn, 120, name), clean(p.brand, 80, 'CYBERTECH'),
            clean(p.model, 100, 'To be confirmed'), clean(p.simpleSummaryEn, 500, 'Contact CYBERTECH for details'),
            clean(p.simpleSummaryKn, 500, p.simpleSummaryEn || 'ವಿವರಗಳಿಗಾಗಿ ಸಂಪರ್ಕಿಸಿ'), specs, price, discount,
            p.isEstimate ? 1 : 0, clean(p.availabilityStatus, 120, 'Confirm with CYBERTECH'),
            clean(p.warrantyInfo, 160, 'Confirmed on quotation'), p.isFeatured ? 1 : 0
          ).run();
          await logAudit(env.DB, admin.username, 'UPSERT_PRODUCT', productId);
          return jsonResponse({ ok: true, id: productId }, 200, origin);
        }

        if (path.startsWith('/api/admin/products/') && request.method === 'DELETE') {
          const id = decodeURIComponent(path.slice('/api/admin/products/'.length));
          const result = await env.DB.prepare(
            "UPDATE products SET is_archived = 1, updated_at = datetime('now') WHERE id = ? AND is_archived = 0"
          ).bind(id).run();
          if (!result.meta.changes) return jsonResponse({ error: 'Product not found.' }, 404, origin);
          await logAudit(env.DB, admin.username, 'ARCHIVE_PRODUCT', id);
          return jsonResponse({ ok: true }, 200, origin);
        }

        if (path === '/api/admin/enquiries' && request.method === 'GET') {
          const rows = await env.DB.prepare(
            `SELECT e.id, e.reference_id, e.enquiry_type, e.title, e.details_json, e.status,
                    e.source_platform, e.created_at, e.updated_at,
                    c.name AS customer_name, c.mobile_number, c.village
             FROM enquiries e JOIN customers c ON c.id = e.customer_id
             ORDER BY e.created_at DESC LIMIT 200`
          ).all<any>();
          return jsonResponse((rows.results || []).map((e) => ({
            id: e.id, referenceId: e.reference_id, enquiryType: e.enquiry_type, title: e.title,
            details: JSON.parse(e.details_json || '{}'), status: e.status, sourcePlatform: e.source_platform,
            createdAt: e.created_at, updatedAt: e.updated_at, customerName: e.customer_name,
            mobileNumber: e.mobile_number, village: e.village,
          })), 200, origin);
        }

        if (path.startsWith('/api/admin/enquiries/') && request.method === 'PATCH') {
          const ref = decodeURIComponent(path.slice('/api/admin/enquiries/'.length)).toUpperCase();
          const body = await request.json<any>();
          const status = String(body.status || '').trim().toUpperCase();
          if (!['NEW', 'CONTACTED', 'IN_PROGRESS', 'QUOTED', 'CLOSED'].includes(status)) {
            return jsonResponse({ error: 'Choose a valid enquiry follow-up status.' }, 400, origin);
          }
          const result = await env.DB.prepare(
            "UPDATE enquiries SET status = ?, updated_at = datetime('now') WHERE UPPER(reference_id) = ?"
          ).bind(status, ref).run();
          if (!result.meta.changes) return jsonResponse({ error: 'Enquiry not found.' }, 404, origin);
          await logAudit(env.DB, admin.username, 'UPDATE_ENQUIRY_STATUS', ref, { status });
          return jsonResponse({ ok: true, referenceId: ref, status }, 200, origin);
        }

        if (path === '/api/admin/tickets' && request.method === 'GET') {
          const rows = await env.DB.prepare(
            `SELECT t.*, c.name AS customer_name, c.mobile_number, c.village
             FROM service_tickets t JOIN customers c ON c.id = t.customer_id
             ORDER BY t.created_at DESC LIMIT 200`
          ).all<any>();
          return jsonResponse((rows.results || []).map((t) => ({
            referenceId: t.reference_id, customerName: t.customer_name, mobileNumber: t.mobile_number,
            village: t.village, deviceType: t.device_type, problemTitle: t.problem_title,
            brandModel: t.brand_model, urgency: t.urgency, servicePreference: t.service_preference,
            statusCode: t.status_code, diagnosisNotes: t.diagnosis_notes,
            quotationAmountInr: t.quotation_amount_inr, customerApproved: Boolean(t.customer_approved),
            completedWorkNotes: t.completed_work_notes, warrantyNotes: t.warranty_notes,
            createdAt: t.created_at, updatedAt: t.updated_at,
          })), 200, origin);
        }

        if (path === '/api/admin/tech-updates' && request.method === 'GET') {
          const rows = await env.DB.prepare(
            `SELECT u.*, s.name AS trusted_source_name
             FROM tech_updates u LEFT JOIN tech_update_sources s ON s.id = u.source_id
             ORDER BY u.published_date DESC, u.created_at DESC LIMIT 200`
          ).all<any>();
          return jsonResponse((rows.results || []).map((u) => ({
            id: u.id, topic: u.topic, headlineEn: u.headline_en, headlineKn: u.headline_kn,
            summaryEn: u.summary_en, summaryKn: u.summary_kn, technicalDetailEn: u.technical_detail_en,
            publishedDate: u.published_date, sourceName: u.source_name,
            indiaAvailability: u.india_availability, linkedActionRoute: u.linked_action_route,
            isPublished: Boolean(u.is_published), trustedSourceName: u.trusted_source_name || '',
          })), 200, origin);
        }

        if (path === '/api/admin/tech-updates' && request.method === 'POST') {
          const u = await request.json<any>();
          const clean = (value: unknown, max: number) => String(value ?? '').trim().slice(0, max);
          const topic = clean(u.topic, 80), headline = clean(u.headlineEn, 180);
          const summary = clean(u.summaryEn, 700), detail = clean(u.technicalDetailEn, 5000);
          const source = clean(u.sourceName, 120), availability = clean(u.indiaAvailability, 240);
          if (!topic || !headline || !summary || !detail || !source || !availability) {
            return jsonResponse({ error: 'Topic, English headline, summary, technical detail, source and India availability are required.' }, 400, origin);
          }
          const date = clean(u.publishedDate, 10) || new Date().toISOString().slice(0, 10);
          if (!/^\d{4}-\d{2}-\d{2}$/.test(date) || Number.isNaN(Date.parse(date))) {
            return jsonResponse({ error: 'Publish date must use YYYY-MM-DD.' }, 400, origin);
          }
          const route = clean(u.linkedActionRoute, 30) || 'products';
          if (!['products', 'services', 'cctv', 'digital', 'pcbuilder', 'home', 'updates'].includes(route)) {
            return jsonResponse({ error: 'Choose a valid website action route.' }, 400, origin);
          }
          const id = clean(u.id, 80) || crypto.randomUUID();
          await env.DB.prepare(
            `INSERT INTO tech_updates
             (id, topic, headline_en, headline_kn, summary_en, summary_kn, technical_detail_en, published_date, source_name, india_availability, linked_action_route, is_published)
             VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
             ON CONFLICT(id) DO UPDATE SET topic = excluded.topic, headline_en = excluded.headline_en,
               headline_kn = excluded.headline_kn, summary_en = excluded.summary_en, summary_kn = excluded.summary_kn,
               technical_detail_en = excluded.technical_detail_en, published_date = excluded.published_date,
               source_name = excluded.source_name, india_availability = excluded.india_availability,
               linked_action_route = excluded.linked_action_route, is_published = excluded.is_published`
          ).bind(
            id, topic, headline, clean(u.headlineKn, 180) || headline,
            summary, clean(u.summaryKn, 700) || summary, detail, date, source, availability,
            route, u.isPublished ? 1 : 0
          ).run();
          await logAudit(env.DB, admin.username, 'UPSERT_TECH_UPDATE', id, { isPublished: Boolean(u.isPublished) });
          return jsonResponse({ ok: true, id }, 200, origin);
        }

        if (path.startsWith('/api/admin/tech-updates/') && request.method === 'DELETE') {
          const id = decodeURIComponent(path.slice('/api/admin/tech-updates/'.length));
          const result = await env.DB.prepare('UPDATE tech_updates SET is_published = 0 WHERE id = ?').bind(id).run();
          if (!result.meta.changes) return jsonResponse({ error: 'Tech update not found.' }, 404, origin);
          await logAudit(env.DB, admin.username, 'UNPUBLISH_TECH_UPDATE', id);
          return jsonResponse({ ok: true }, 200, origin);
        }

        if (path === '/api/admin/settings' && request.method === 'POST') {
          const body = await request.json<any>();
          const clean = (value: unknown, max: number) => String(value ?? '').trim().slice(0, max);
          const phone = clean(body.phoneNumber, 24), whatsapp = clean(body.whatsappNumber, 24), email = clean(body.email, 254);
          if ((phone && !/^[+0-9 ()-]{7,24}$/.test(phone)) || (whatsapp && !/^[+0-9 ()-]{7,24}$/.test(whatsapp)) || (email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email))) {
            return jsonResponse({ error: 'Please enter valid phone, WhatsApp and email details.' }, 400, origin);
          }
          const pairs: Array<[string, string]> = [
            ['business_name', clean(body.businessName || 'CYBERTECH – GOKAK', 100)],
            ['phone_number', phone], ['whatsapp_number', whatsapp], ['email', email],
            ['address_en', clean(body.addressEn, 240)], ['address_kn', clean(body.addressKn, 240)],
            ['working_hours', clean(body.workingHours, 120)],
          ];
          for (const [k, v] of pairs) {
            await env.DB.prepare("INSERT OR REPLACE INTO app_settings (setting_key, setting_value, updated_at) VALUES (?, ?, datetime('now'))")
              .bind(k, v)
              .run();
          }
          await logAudit(env.DB, admin.username, 'UPDATE_SETTINGS', 'app_settings');
          return jsonResponse(body, 200, origin);
        }

        if (path.startsWith('/api/admin/tickets/') && request.method === 'PATCH') {
          const ref = decodeURIComponent(path.replace('/api/admin/tickets/', '')).toUpperCase();
          const body = await request.json<any>();
          const existing = await env.DB.prepare('SELECT * FROM service_tickets WHERE UPPER(reference_id) = ?').bind(ref).first<any>();
          if (!existing) return jsonResponse({ error: 'Ticket not found' }, 404, origin);

          const nextStatus = body.statusCode === undefined ? Number(existing.status_code) : Number(body.statusCode);
          if (!Number.isInteger(nextStatus) || nextStatus < 1 || nextStatus > 9) {
            return jsonResponse({ error: 'Ticket status must be a whole number from 1 to 9.' }, 400, origin);
          }
          const quoteInput = body.quotationAmountInr === undefined ? existing.quotation_amount_inr : body.quotationAmountInr;
          const quoteAmt = quoteInput === '' || quoteInput === null ? null : Number(quoteInput);
          if (quoteAmt !== null && (!Number.isSafeInteger(quoteAmt) || quoteAmt < 0)) {
            return jsonResponse({ error: 'Quotation must be a non-negative whole amount in INR.' }, 400, origin);
          }
          const quoteChanged = body.quotationAmountInr !== undefined && quoteAmt !== (existing.quotation_amount_inr === null ? null : Number(existing.quotation_amount_inr));
          if (quoteChanged && Number(existing.status_code) >= 6) {
            return jsonResponse({ error: 'Quotation cannot be changed after repair has started. Contact the owner to review this ticket.' }, 409, origin);
          }
          const approvalRecorded = quoteChanged ? false : Boolean(existing.customer_approved);
          if (nextStatus === 6 && quoteAmt !== null && quoteAmt > 0 && !approvalRecorded) {
            return jsonResponse(
              { error: 'Repair Approval Policy: customer approval for the current quotation is required before starting chargeable repair.' },
              400,
              origin
            );
          }

          await env.DB.prepare(
            `UPDATE service_tickets
             SET status_code = ?, diagnosis_notes = ?, quotation_amount_inr = ?,
                 customer_approved = ?, approval_timestamp = ?, completed_work_notes = ?, warranty_notes = ?, updated_at = datetime('now')
             WHERE id = ?`
          )
            .bind(
              nextStatus,
              String(body.diagnosisNotes ?? existing.diagnosis_notes).slice(0, 4000),
              quoteAmt,
              approvalRecorded ? 1 : 0,
              quoteChanged ? null : existing.approval_timestamp,
              String(body.completedWorkNotes ?? existing.completed_work_notes).slice(0, 4000),
              String(body.warrantyNotes ?? existing.warranty_notes).slice(0, 2000),
              existing.id
            )
            .run();

          await env.DB.prepare('INSERT INTO service_ticket_updates (id, ticket_id, status_code, note, updated_by) VALUES (?, ?, ?, ?, ?)')
            .bind(crypto.randomUUID(), existing.id, nextStatus, String(body.diagnosisNotes || 'Status updated'), admin.username)
            .run();

          await logAudit(env.DB, admin.username, 'UPDATE_TICKET', ref, { nextStatus, quoteAmt });
          return jsonResponse({ ok: true, referenceId: ref, statusCode: nextStatus }, 200, origin);
        }
      }

      return jsonResponse({ error: 'Not Found' }, 404, origin);
    } catch (err: any) {
      return jsonResponse({ error: err?.message || 'Internal Server Error' }, 500, origin);
    }
  },
};
);
    if (parts.length !== 3 || !parts[1] || !parts[2]) return false;
    return (await hashPasswordPbkdf2(`${referenceId}:${pin}`, parts[1])) === parts[2];
  }
  return (await sha256Hex(`${referenceId}:${pin}`)) === stored;
}

async function checkRateLimit(db: D1Database, key: string, maxRequests: number, windowSeconds: number): Promise<boolean> {
  const now = Math.floor(Date.now() / 1000);
  const existing = await db.prepare('SELECT request_count, window_start_epoch FROM rate_limits WHERE bucket_key = ?')
    .bind(key)
    .first<{ request_count: number; window_start_epoch: number }>();

  if (!existing || now - existing.window_start_epoch > windowSeconds) {
    await db.prepare('INSERT OR REPLACE INTO rate_limits (bucket_key, request_count, window_start_epoch) VALUES (?, 1, ?)')
      .bind(key, now)
      .run();
    return true;
  }
  if (existing.request_count >= maxRequests) {
    return false;
  }
  await db.prepare('UPDATE rate_limits SET request_count = request_count + 1 WHERE bucket_key = ?')
    .bind(key)
    .run();
  return true;
}

async function requireAdmin(request: Request, env: Env): Promise<{ userId: string; username: string; role: string } | null> {
  const auth = request.headers.get('Authorization') || '';
  if (!auth.startsWith('Bearer ')) return null;
  const rawToken = auth.slice(7).trim();
  if (!rawToken) return null;
  const tokenHash = await sha256Hex(rawToken);
  const row = await env.DB.prepare(
    `SELECT s.admin_user_id, u.username, r.role_name, s.expires_at
     FROM admin_sessions s
     JOIN admin_users u ON u.id = s.admin_user_id
     JOIN admin_roles r ON r.id = u.role_id
     WHERE s.token_hash = ? AND u.is_active = 1`
  )
    .bind(tokenHash)
    .first<{ admin_user_id: string; username: string; role_name: string; expires_at: string }>();

  if (!row) return null;
  if (new Date(row.expires_at).getTime() < Date.now()) {
    await env.DB.prepare('DELETE FROM admin_sessions WHERE token_hash = ?').bind(tokenHash).run();
    return null;
  }
  return { userId: row.admin_user_id, username: row.username, role: row.role_name };
}

async function logAudit(db: D1Database, actor: string, action: string, targetId: string, metadata: unknown = {}) {
  await db.prepare('INSERT INTO audit_logs (id, actor, action, target_id, metadata_json) VALUES (?, ?, ?, ?, ?)')
    .bind(crypto.randomUUID(), actor, action, targetId, JSON.stringify(metadata))
    .run();
}

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    const configuredOrigins = (env.ALLOWED_ORIGIN || '').split(',').map((value) => value.trim().replace(/\/$/, '')).filter(Boolean);
    const requestOrigin = (request.headers.get('Origin') || '').trim().replace(/\/$/, '');
    if (requestOrigin && !configuredOrigins.includes(requestOrigin)) {
      return new Response('Origin not allowed', { status: 403, headers: { 'Vary': 'Origin', 'X-Content-Type-Options': 'nosniff', 'Cache-Control': 'no-store' } });
    }
    const origin = requestOrigin;
    if (request.method === 'OPTIONS') return new Response(null, { status: 204, headers: JSON_HEADERS(origin) });

    const url = new URL(request.url);
    const path = url.pathname;
    const clientIp = request.headers.get('CF-Connecting-IP') || 'unknown';

    try {
      // 1. Health & Public Bootstrap
      if (path === '/api/health' && request.method === 'GET') {
        return jsonResponse({ ok: true, service: 'CYBERTECH-GOKAK-API' }, 200, origin);
      }

      if (path === '/api/bootstrap' && request.method === 'GET') {
        const settingsRows = await env.DB.prepare('SELECT setting_key, setting_value FROM app_settings').all<{ setting_key: string; setting_value: string }>();
        const settingsMap: Record<string, string> = {};
        for (const row of settingsRows.results || []) settingsMap[row.setting_key] = row.setting_value;

        const productsRows = await env.DB.prepare(
          'SELECT * FROM products WHERE is_archived = 0 AND is_approved = 1 ORDER BY is_featured DESC, updated_at DESC LIMIT 100'
        ).all<any>();

        const updatesRows = await env.DB.prepare(
          'SELECT * FROM tech_updates WHERE is_published = 1 ORDER BY published_date DESC LIMIT 30'
        ).all<any>();

        return jsonResponse(
          {
            settings: {
              businessName: settingsMap['business_name'] || 'CYBERTECH – GOKAK',
              phoneNumber: settingsMap['phone_number'] || '',
              whatsappNumber: settingsMap['whatsapp_number'] || '',
              email: settingsMap['email'] || '',
              addressEn: settingsMap['address_en'] || '',
              addressKn: settingsMap['address_kn'] || '',
              workingHours: settingsMap['working_hours'] || '',
            },
            products: (productsRows.results || []).map((p) => ({
              id: p.id,
              name: p.name,
              nameKn: p.name_kn,
              brand: p.brand,
              model: p.model,
              categoryId: p.category_id,
              simpleSummaryEn: p.simple_summary_en,
              simpleSummaryKn: p.simple_summary_kn,
              specs: JSON.parse(p.specs_json || '{}'),
              priceInr: p.price_inr,
              discountPriceInr: p.discount_price_inr,
              isEstimate: Boolean(p.is_estimate),
              availabilityStatus: p.availability_status,
              warrantyInfo: p.warranty_info,
              isFeatured: Boolean(p.is_featured),
            })),
            techUpdates: (updatesRows.results || []).map((u) => ({
              id: u.id,
              topic: u.topic,
              headlineEn: u.headline_en,
              headlineKn: u.headline_kn,
              summaryEn: u.summary_en,
              summaryKn: u.summary_kn,
              technicalDetailEn: u.technical_detail_en,
              publishedDate: u.published_date,
              sourceName: u.source_name,
              indiaAvailability: u.india_availability,
              linkedActionRoute: u.linked_action_route,
            })),
          },
          200,
          origin
        );
      }

      // 2. Customer Enquiry & Service Ticket Submission (No login required!)
      if (path === '/api/enquiries' && request.method === 'POST') {
        const allowed = await checkRateLimit(env.DB, `enq:${clientIp}`, 20, 600);
        if (!allowed) return jsonResponse({ ok: false, message: 'Too many requests. Please try again shortly.' }, 429, origin);

        const body = await request.json<any>();
        const customerName = String(body.customerName || '').trim();
        const mobile = String(body.mobileNumber || '').replace(/\D/g, '');
        const village = String(body.village || '').trim();
        const enquiryType = String(body.enquiryType || 'GENERAL').trim();
        const title = String(body.title || 'Enquiry').trim();

        if (!customerName || mobile.length < 10 || !village) {
          return jsonResponse({ ok: false, message: 'Valid name, 10-digit mobile number, and village are required.' }, 400, origin);
        }

        const customerId = crypto.randomUUID();
        const enquiryId = crypto.randomUUID();
        const isService = enquiryType === 'SERVICE_TICKET';
        const seqNum = Math.floor(10000 + Math.random() * 89999);
        const year = new Date().getUTCFullYear();
        const referenceId = isService ? `CTG-SRV-${year}-${seqNum}` : `CTG-ENQ-${year}-${seqNum}`;
        const pinBytes = crypto.getRandomValues(new Uint8Array(4));
        const pin = String(100000 + (new DataView(pinBytes.buffer).getUint32(0, false) % 900000));

        await env.DB.prepare('INSERT INTO customers (id, name, mobile_number, village) VALUES (?, ?, ?, ?)')
          .bind(customerId, customerName, mobile, village)
          .run();

        await env.DB.prepare(
          'INSERT INTO enquiries (id, reference_id, customer_id, enquiry_type, title, details_json, source_platform) VALUES (?, ?, ?, ?, ?, ?, ?)'
        )
          .bind(enquiryId, referenceId, customerId, enquiryType, title, String(body.detailsJson || '{}'), String(body.sourcePlatform || 'ANDROID'))
          .run();

        if (isService) {
          const pinHash = await hashTicketPin(referenceId, pin);
          const ticketId = crypto.randomUUID();
          await env.DB.prepare(
            `INSERT INTO service_tickets
             (id, reference_id, verification_code_hash, mobile_last4, enquiry_id, customer_id, device_type, problem_title, brand_model, urgency, service_preference, status_code)
             VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)`
          )
            .bind(
              ticketId,
              referenceId,
              pinHash,
              mobile.slice(-4),
              enquiryId,
              customerId,
              String(body.deviceType || 'Device'),
              String(body.problemTitle || title),
              String(body.brandModel || ''),
              String(body.urgency || 'Normal'),
              String(body.servicePreference || 'Visit CYBERTECH')
            )
            .run();

          await env.DB.prepare('INSERT INTO service_ticket_updates (id, ticket_id, status_code, note) VALUES (?, ?, 1, ?)')
            .bind(crypto.randomUUID(), ticketId, 'Service request received.')
            .run();
        }

        return jsonResponse(
          {
            ok: true,
            referenceId,
            verificationCode: isService ? pin : null,
            message: 'Enquiry securely stored in CYBERTECH database.',
          },
          201,
          origin
        );
      }

      // 3. Privacy-Conscious Service Ticket Lookup (Requires ref + verification PIN or mobile last 4)
      if (path === '/api/tickets/lookup' && request.method === 'GET') {
        const allowed = await checkRateLimit(env.DB, `tlookup:${clientIp}`, 12, 900);
        if (!allowed) return jsonResponse({ error: 'Rate limit exceeded' }, 429, origin);

        const ref = (url.searchParams.get('ref') || '').trim().toUpperCase();
        const code = (url.searchParams.get('code') || '').trim();
        if (!ref || !/^\d{6}$/.test(code)) return jsonResponse({ error: 'Reference ID and six-digit verification PIN required' }, 400, origin);
        const perTicketAllowed = await checkRateLimit(env.DB, `tlookup-ref:${clientIp}:${ref}`, 8, 900);
        if (!perTicketAllowed) return jsonResponse({ error: 'Too many attempts for this ticket. Try again later.' }, 429, origin);

        const ticket = await env.DB.prepare(
          `SELECT t.*, c.name as customer_name, c.village
           FROM service_tickets t JOIN customers c ON c.id = t.customer_id
           WHERE UPPER(t.reference_id) = ?`
        )
          .bind(ref)
          .first<any>();

        if (!ticket) return jsonResponse({ error: 'Ticket not found' }, 404, origin);

        const pinMatches = await verifyTicketPin(ticket.reference_id, code, ticket.verification_code_hash);
        if (!pinMatches) {
          return jsonResponse({ error: 'Verification code did not match' }, 403, origin);
        }

        return jsonResponse(
          {
            referenceId: ticket.reference_id,
            customerName: ticket.customer_name,
            deviceType: ticket.device_type,
            problemTitle: ticket.problem_title,
            brandModel: ticket.brand_model,
            urgency: ticket.urgency,
            servicePreference: ticket.service_preference,
            village: ticket.village,
            statusCode: ticket.status_code,
            diagnosisNotes: ticket.diagnosis_notes,
            quotationAmountInr: ticket.quotation_amount_inr,
            customerApproved: Boolean(ticket.customer_approved),
            approvalTimestamp: ticket.approval_timestamp,
            completedWorkNotes: ticket.completed_work_notes,
            warrantyNotes: ticket.warranty_notes,
            createdAt: ticket.created_at,
            updatedAt: ticket.updated_at,
          },
          200,
          origin
        );
      }

      // 4. Customer Quotation Approval (Mandatory before chargeable repair)
      if (path === '/api/tickets/approve' && request.method === 'POST') {
        const allowed = await checkRateLimit(env.DB, `tapprove:${clientIp}`, 8, 900);
        if (!allowed) return jsonResponse({ error: 'Too many approval attempts. Try again later.' }, 429, origin);
        const body = await request.json<any>();
        const ref = String(body.referenceId || '').trim().toUpperCase();
        const code = String(body.verificationCode || '').trim();
        if (!ref || !/^\d{6}$/.test(code)) return jsonResponse({ error: 'Reference ID and six-digit verification PIN required' }, 400, origin);
        const ticket = await env.DB.prepare('SELECT * FROM service_tickets WHERE UPPER(reference_id) = ?').bind(ref).first<any>();
        if (!ticket) return jsonResponse({ error: 'Ticket not found' }, 404, origin);

        const pinMatches = await verifyTicketPin(ticket.reference_id, code, ticket.verification_code_hash);
        if (!pinMatches) {
          return jsonResponse({ error: 'Unauthorized approval attempt' }, 403, origin);
        }

        if (!ticket.quotation_amount_inr || Number(ticket.quotation_amount_inr) <= 0) return jsonResponse({ error: 'There is no chargeable quotation awaiting approval.' }, 409, origin);
        if (ticket.customer_approved) return jsonResponse({ ok: true, message: 'Quotation was already approved.', referenceId: ticket.reference_id, customerApproved: true }, 200, origin);
        const nowIso = new Date().toISOString();
        await env.DB.prepare(
          `UPDATE service_tickets
           SET customer_approved = 1, approval_timestamp = ?, status_code = 6, updated_at = ?
           WHERE id = ?`
        )
          .bind(nowIso, nowIso, ticket.id)
          .run();

        await env.DB.prepare('INSERT INTO service_ticket_updates (id, ticket_id, status_code, note, updated_by) VALUES (?, ?, 6, ?, ?)')
          .bind(crypto.randomUUID(), ticket.id, 'Customer approved quotation; repair authorized.', 'CUSTOMER')
          .run();

        const updated = await env.DB.prepare(
          `SELECT t.*, c.name as customer_name, c.village
           FROM service_tickets t JOIN customers c ON c.id = t.customer_id
           WHERE t.id = ?`
        ).bind(ticket.id).first<any>();

        return jsonResponse(
          {
            referenceId: updated.reference_id,
            customerName: updated.customer_name,
            deviceType: updated.device_type,
            problemTitle: updated.problem_title,
            brandModel: updated.brand_model,
            urgency: updated.urgency,
            servicePreference: updated.service_preference,
            village: updated.village,
            statusCode: updated.status_code,
            diagnosisNotes: updated.diagnosis_notes,
            quotationAmountInr: updated.quotation_amount_inr,
            customerApproved: true,
            approvalTimestamp: updated.approval_timestamp,
            completedWorkNotes: updated.completed_work_notes,
            warrantyNotes: updated.warranty_notes,
            createdAt: updated.created_at,
            updatedAt: updated.updated_at,
          },
          200,
          origin
        );
      }

      // 5. One-Time Admin Bootstrap (Uses Wrangler Secret ADMIN_BOOTSTRAP_SECRET — no hardcoded passwords)
      if (path === '/api/admin/bootstrap' && request.method === 'POST') {
        const allowed = await checkRateLimit(env.DB, `bootstrap:${clientIp}`, 5, 3600);
        if (!allowed) return jsonResponse({ ok: false, message: 'Bootstrap rate limit reached. Try again later.' }, 429, origin);
        const body = await request.json<any>();
        const username = String(body.username || '').trim();
        const password = String(body.password || '');
        if (!/^[A-Za-z0-9._-]{3,40}$/.test(username) || password.length < 12 || password.length > 256) return jsonResponse({ ok: false, message: 'Username must be 3–40 characters and password must be at least 12 characters.' }, 400, origin);
        if (!env.ADMIN_BOOTSTRAP_SECRET || body.bootstrapSecret !== env.ADMIN_BOOTSTRAP_SECRET) {
          return jsonResponse({ ok: false, message: 'Forbidden' }, 403, origin);
        }
        const existingCount = await env.DB.prepare('SELECT COUNT(*) as cnt FROM admin_users').first<{ cnt: number }>();
        if ((existingCount?.cnt || 0) > 0) {
          return jsonResponse({ ok: false, message: 'Admin user already initialized' }, 409, origin);
        }
        const salt = randomHex(16);
        const hash = await hashPasswordPbkdf2(password, salt);
        await env.DB.prepare('INSERT INTO admin_users (id, username, password_hash, password_salt, role_id) VALUES (?, ?, ?, ?, ?)')
          .bind(crypto.randomUUID(), username, hash, salt, 'role_owner')
          .run();
        return jsonResponse({ ok: true, message: 'Owner admin account created.' }, 201, origin);
      }

      // 6. Admin Login (Rate Limited + PBKDF2 Verified)
      if (path === '/api/admin/login' && request.method === 'POST') {
        const allowed = await checkRateLimit(env.DB, `admlogin:${clientIp}`, 8, 900);
        if (!allowed) return jsonResponse({ ok: false, message: 'Too many login attempts. Wait 15 minutes.' }, 429, origin);

        const body = await request.json<any>();
        const username = String(body.username || '').trim();
        const password = String(body.password || '');

        const user = await env.DB.prepare(
          `SELECT u.*, r.role_name FROM admin_users u JOIN admin_roles r ON r.id = u.role_id WHERE u.username = ? AND u.is_active = 1`
        )
          .bind(username)
          .first<any>();

        if (!user) return jsonResponse({ ok: false, message: 'Invalid credentials' }, 401, origin);

        const computed = await hashPasswordPbkdf2(password, user.password_salt);
        if (computed !== user.password_hash) {
          return jsonResponse({ ok: false, message: 'Invalid credentials' }, 401, origin);
        }

        const rawToken = randomHex(32);
        const tokenHash = await sha256Hex(rawToken);
        const expiresAt = new Date(Date.now() + 24 * 60 * 60 * 1000).toISOString();
        await env.DB.prepare('INSERT INTO admin_sessions (token_hash, admin_user_id, expires_at) VALUES (?, ?, ?)')
          .bind(tokenHash, user.id, expiresAt)
          .run();

        await logAudit(env.DB, username, 'ADMIN_LOGIN', user.id);
        return jsonResponse({ ok: true, token: rawToken, username: user.username, role: user.role_name }, 200, origin);
      }

      // 7. Protected Admin Routes
      if (path.startsWith('/api/admin/')) {
        const admin = await requireAdmin(request, env);
        if (!admin) return jsonResponse({ error: 'Unauthorized' }, 401, origin);

        if (path === '/api/admin/logout' && request.method === 'POST') {
          const rawToken = (request.headers.get('Authorization') || '').slice(7).trim();
          if (rawToken) await env.DB.prepare('DELETE FROM admin_sessions WHERE token_hash = ?').bind(await sha256Hex(rawToken)).run();
          return jsonResponse({ ok: true }, 200, origin);
        }
        const technicianRoute = path === '/api/admin/tickets' || path.startsWith('/api/admin/tickets/');
        const salesRoute = path === '/api/admin/products' || path.startsWith('/api/admin/products/') || path === '/api/admin/enquiries' || path.startsWith('/api/admin/enquiries/');
        if (admin.role !== 'OWNER' &&
          ((path === '/api/admin/settings' || path === '/api/admin/tech-updates' || path.startsWith('/api/admin/tech-updates/')) ||
           (admin.role === 'TECHNICIAN' && !technicianRoute && path !== '/api/admin/analytics') ||
           (admin.role === 'SALES' && !salesRoute && path !== '/api/admin/analytics'))) {
          return jsonResponse({ error: 'Your admin role does not have permission for this operation.' }, 403, origin);
        }

        if (path === '/api/admin/analytics' && request.method === 'GET') {
          const enqCount = await env.DB.prepare('SELECT COUNT(*) as c FROM enquiries').first<{ c: number }>();
          const openTickets = await env.DB.prepare('SELECT COUNT(*) as c FROM service_tickets WHERE status_code < 8').first<{ c: number }>();
          const pendingQuotes = await env.DB.prepare('SELECT COUNT(*) as c FROM service_tickets WHERE status_code IN (4,5)').first<{ c: number }>();
          const inProg = await env.DB.prepare('SELECT COUNT(*) as c FROM service_tickets WHERE status_code IN (6,7)').first<{ c: number }>();
          const completed = await env.DB.prepare('SELECT COUNT(*) as c FROM service_tickets WHERE status_code >= 8').first<{ c: number }>();
          const prodEnq = await env.DB.prepare("SELECT COUNT(*) as c FROM enquiries WHERE enquiry_type IN ('PRODUCT','PC_BUILD','LAPTOP')").first<{ c: number }>();
          const devLeads = await env.DB.prepare("SELECT COUNT(*) as c FROM enquiries WHERE enquiry_type IN ('MOBILE_APP','WEBSITE')").first<{ c: number }>();

          return jsonResponse(
            {
              newEnquiries: enqCount?.c || 0,
              pendingQuotations: pendingQuotes?.c || 0,
              openServiceTickets: openTickets?.c || 0,
              jobsInProgress: inProg?.c || 0,
              completedJobs: completed?.c || 0,
              productEnquiries: prodEnq?.c || 0,
              digitalDevLeads: devLeads?.c || 0,
            },
            200,
            origin
          );
        }

        if (path === '/api/admin/settings' && request.method === 'GET') {
          const rows = await env.DB.prepare('SELECT setting_key, setting_value FROM app_settings').all<{ setting_key: string; setting_value: string }>();
          const values: Record<string, string> = {};
          for (const row of rows.results || []) values[row.setting_key] = row.setting_value;
          return jsonResponse({
            businessName: values.business_name || 'CYBERTECH – GOKAK',
            phoneNumber: values.phone_number || '',
            whatsappNumber: values.whatsapp_number || '',
            email: values.email || '',
            addressEn: values.address_en || '',
            addressKn: values.address_kn || '',
            workingHours: values.working_hours || '',
          }, 200, origin);
        }

        if (path === '/api/admin/products' && request.method === 'GET') {
          const rows = await env.DB.prepare(
            'SELECT * FROM products WHERE is_archived = 0 ORDER BY updated_at DESC LIMIT 200'
          ).all<any>();
          return jsonResponse((rows.results || []).map((p) => ({
            id: p.id, name: p.name, nameKn: p.name_kn, brand: p.brand, model: p.model,
            categoryId: p.category_id, simpleSummaryEn: p.simple_summary_en,
            simpleSummaryKn: p.simple_summary_kn, specs: JSON.parse(p.specs_json || '{}'),
            priceInr: p.price_inr, discountPriceInr: p.discount_price_inr,
            isEstimate: Boolean(p.is_estimate), availabilityStatus: p.availability_status,
            warrantyInfo: p.warranty_info, isFeatured: Boolean(p.is_featured),
          })), 200, origin);
        }

        if (path === '/api/admin/products' && request.method === 'POST') {
          const p = await request.json<any>();
          const clean = (value: unknown, max: number, fallback = '') => String(value ?? fallback).trim().slice(0, max);
          const name = clean(p.name, 120);
          const categoryId = clean(p.categoryId, 40, 'accessories');
          if (!name) return jsonResponse({ error: 'Product name is required.' }, 400, origin);
          const category = await env.DB.prepare('SELECT id FROM product_categories WHERE id = ? AND is_active = 1').bind(categoryId).first<{ id: string }>();
          if (!category) return jsonResponse({ error: 'Choose a valid active product category.' }, 400, origin);
          const price = p.priceInr === '' || p.priceInr == null ? null : Number(p.priceInr);
          const discount = p.discountPriceInr === '' || p.discountPriceInr == null ? null : Number(p.discountPriceInr);
          if ((price !== null && (!Number.isSafeInteger(price) || price < 0)) || (discount !== null && (!Number.isSafeInteger(discount) || discount < 0))) {
            return jsonResponse({ error: 'Product prices must be non-negative whole amounts in INR.' }, 400, origin);
          }
          if (price !== null && discount !== null && discount > price) return jsonResponse({ error: 'Discount price cannot exceed the regular price.' }, 400, origin);
          const specs = p.specs && typeof p.specs === 'object' && !Array.isArray(p.specs) ? JSON.stringify(p.specs) : '{}';
          if (specs.length > 12000) return jsonResponse({ error: 'Product specifications are too long.' }, 400, origin);
          const productId = clean(p.id, 80) || crypto.randomUUID();
          await env.DB.prepare(
            `INSERT INTO products
             (id, category_id, name, name_kn, brand, model, simple_summary_en, simple_summary_kn, specs_json, price_inr, discount_price_inr, is_estimate, availability_status, warranty_info, is_featured, is_approved, is_archived, updated_at)
             VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1, 0, datetime('now'))
             ON CONFLICT(id) DO UPDATE SET
               category_id = excluded.category_id, name = excluded.name, name_kn = excluded.name_kn,
               brand = excluded.brand, model = excluded.model, simple_summary_en = excluded.simple_summary_en,
               simple_summary_kn = excluded.simple_summary_kn, specs_json = excluded.specs_json,
               price_inr = excluded.price_inr, discount_price_inr = excluded.discount_price_inr,
               is_estimate = excluded.is_estimate, availability_status = excluded.availability_status,
               warranty_info = excluded.warranty_info, is_featured = excluded.is_featured,
               is_approved = 1, is_archived = 0, updated_at = datetime('now')`
          ).bind(
            productId, categoryId, name, clean(p.nameKn, 120, name), clean(p.brand, 80, 'CYBERTECH'),
            clean(p.model, 100, 'To be confirmed'), clean(p.simpleSummaryEn, 500, 'Contact CYBERTECH for details'),
            clean(p.simpleSummaryKn, 500, p.simpleSummaryEn || 'ವಿವರಗಳಿಗಾಗಿ ಸಂಪರ್ಕಿಸಿ'), specs, price, discount,
            p.isEstimate ? 1 : 0, clean(p.availabilityStatus, 120, 'Confirm with CYBERTECH'),
            clean(p.warrantyInfo, 160, 'Confirmed on quotation'), p.isFeatured ? 1 : 0
          ).run();
          await logAudit(env.DB, admin.username, 'UPSERT_PRODUCT', productId);
          return jsonResponse({ ok: true, id: productId }, 200, origin);
        }

        if (path.startsWith('/api/admin/products/') && request.method === 'DELETE') {
          const id = decodeURIComponent(path.slice('/api/admin/products/'.length));
          const result = await env.DB.prepare(
            "UPDATE products SET is_archived = 1, updated_at = datetime('now') WHERE id = ? AND is_archived = 0"
          ).bind(id).run();
          if (!result.meta.changes) return jsonResponse({ error: 'Product not found.' }, 404, origin);
          await logAudit(env.DB, admin.username, 'ARCHIVE_PRODUCT', id);
          return jsonResponse({ ok: true }, 200, origin);
        }

        if (path === '/api/admin/enquiries' && request.method === 'GET') {
          const rows = await env.DB.prepare(
            `SELECT e.id, e.reference_id, e.enquiry_type, e.title, e.details_json, e.status,
                    e.source_platform, e.created_at, e.updated_at,
                    c.name AS customer_name, c.mobile_number, c.village
             FROM enquiries e JOIN customers c ON c.id = e.customer_id
             ORDER BY e.created_at DESC LIMIT 200`
          ).all<any>();
          return jsonResponse((rows.results || []).map((e) => ({
            id: e.id, referenceId: e.reference_id, enquiryType: e.enquiry_type, title: e.title,
            details: JSON.parse(e.details_json || '{}'), status: e.status, sourcePlatform: e.source_platform,
            createdAt: e.created_at, updatedAt: e.updated_at, customerName: e.customer_name,
            mobileNumber: e.mobile_number, village: e.village,
          })), 200, origin);
        }

        if (path.startsWith('/api/admin/enquiries/') && request.method === 'PATCH') {
          const ref = decodeURIComponent(path.slice('/api/admin/enquiries/'.length)).toUpperCase();
          const body = await request.json<any>();
          const status = String(body.status || '').trim().toUpperCase();
          if (!['NEW', 'CONTACTED', 'IN_PROGRESS', 'QUOTED', 'CLOSED'].includes(status)) {
            return jsonResponse({ error: 'Choose a valid enquiry follow-up status.' }, 400, origin);
          }
          const result = await env.DB.prepare(
            "UPDATE enquiries SET status = ?, updated_at = datetime('now') WHERE UPPER(reference_id) = ?"
          ).bind(status, ref).run();
          if (!result.meta.changes) return jsonResponse({ error: 'Enquiry not found.' }, 404, origin);
          await logAudit(env.DB, admin.username, 'UPDATE_ENQUIRY_STATUS', ref, { status });
          return jsonResponse({ ok: true, referenceId: ref, status }, 200, origin);
        }

        if (path === '/api/admin/tickets' && request.method === 'GET') {
          const rows = await env.DB.prepare(
            `SELECT t.*, c.name AS customer_name, c.mobile_number, c.village
             FROM service_tickets t JOIN customers c ON c.id = t.customer_id
             ORDER BY t.created_at DESC LIMIT 200`
          ).all<any>();
          return jsonResponse((rows.results || []).map((t) => ({
            referenceId: t.reference_id, customerName: t.customer_name, mobileNumber: t.mobile_number,
            village: t.village, deviceType: t.device_type, problemTitle: t.problem_title,
            brandModel: t.brand_model, urgency: t.urgency, servicePreference: t.service_preference,
            statusCode: t.status_code, diagnosisNotes: t.diagnosis_notes,
            quotationAmountInr: t.quotation_amount_inr, customerApproved: Boolean(t.customer_approved),
            completedWorkNotes: t.completed_work_notes, warrantyNotes: t.warranty_notes,
            createdAt: t.created_at, updatedAt: t.updated_at,
          })), 200, origin);
        }

        if (path === '/api/admin/tech-updates' && request.method === 'GET') {
          const rows = await env.DB.prepare(
            `SELECT u.*, s.name AS trusted_source_name
             FROM tech_updates u LEFT JOIN tech_update_sources s ON s.id = u.source_id
             ORDER BY u.published_date DESC, u.created_at DESC LIMIT 200`
          ).all<any>();
          return jsonResponse((rows.results || []).map((u) => ({
            id: u.id, topic: u.topic, headlineEn: u.headline_en, headlineKn: u.headline_kn,
            summaryEn: u.summary_en, summaryKn: u.summary_kn, technicalDetailEn: u.technical_detail_en,
            publishedDate: u.published_date, sourceName: u.source_name,
            indiaAvailability: u.india_availability, linkedActionRoute: u.linked_action_route,
            isPublished: Boolean(u.is_published), trustedSourceName: u.trusted_source_name || '',
          })), 200, origin);
        }

        if (path === '/api/admin/tech-updates' && request.method === 'POST') {
          const u = await request.json<any>();
          const clean = (value: unknown, max: number) => String(value ?? '').trim().slice(0, max);
          const topic = clean(u.topic, 80), headline = clean(u.headlineEn, 180);
          const summary = clean(u.summaryEn, 700), detail = clean(u.technicalDetailEn, 5000);
          const source = clean(u.sourceName, 120), availability = clean(u.indiaAvailability, 240);
          if (!topic || !headline || !summary || !detail || !source || !availability) {
            return jsonResponse({ error: 'Topic, English headline, summary, technical detail, source and India availability are required.' }, 400, origin);
          }
          const date = clean(u.publishedDate, 10) || new Date().toISOString().slice(0, 10);
          if (!/^\d{4}-\d{2}-\d{2}$/.test(date) || Number.isNaN(Date.parse(date))) {
            return jsonResponse({ error: 'Publish date must use YYYY-MM-DD.' }, 400, origin);
          }
          const route = clean(u.linkedActionRoute, 30) || 'products';
          if (!['products', 'services', 'cctv', 'digital', 'pcbuilder', 'home', 'updates'].includes(route)) {
            return jsonResponse({ error: 'Choose a valid website action route.' }, 400, origin);
          }
          const id = clean(u.id, 80) || crypto.randomUUID();
          await env.DB.prepare(
            `INSERT INTO tech_updates
             (id, topic, headline_en, headline_kn, summary_en, summary_kn, technical_detail_en, published_date, source_name, india_availability, linked_action_route, is_published)
             VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
             ON CONFLICT(id) DO UPDATE SET topic = excluded.topic, headline_en = excluded.headline_en,
               headline_kn = excluded.headline_kn, summary_en = excluded.summary_en, summary_kn = excluded.summary_kn,
               technical_detail_en = excluded.technical_detail_en, published_date = excluded.published_date,
               source_name = excluded.source_name, india_availability = excluded.india_availability,
               linked_action_route = excluded.linked_action_route, is_published = excluded.is_published`
          ).bind(
            id, topic, headline, clean(u.headlineKn, 180) || headline,
            summary, clean(u.summaryKn, 700) || summary, detail, date, source, availability,
            route, u.isPublished ? 1 : 0
          ).run();
          await logAudit(env.DB, admin.username, 'UPSERT_TECH_UPDATE', id, { isPublished: Boolean(u.isPublished) });
          return jsonResponse({ ok: true, id }, 200, origin);
        }

        if (path.startsWith('/api/admin/tech-updates/') && request.method === 'DELETE') {
          const id = decodeURIComponent(path.slice('/api/admin/tech-updates/'.length));
          const result = await env.DB.prepare('UPDATE tech_updates SET is_published = 0 WHERE id = ?').bind(id).run();
          if (!result.meta.changes) return jsonResponse({ error: 'Tech update not found.' }, 404, origin);
          await logAudit(env.DB, admin.username, 'UNPUBLISH_TECH_UPDATE', id);
          return jsonResponse({ ok: true }, 200, origin);
        }

        if (path === '/api/admin/settings' && request.method === 'POST') {
          const body = await request.json<any>();
          const clean = (value: unknown, max: number) => String(value ?? '').trim().slice(0, max);
          const phone = clean(body.phoneNumber, 24), whatsapp = clean(body.whatsappNumber, 24), email = clean(body.email, 254);
          if ((phone && !/^[+0-9 ()-]{7,24}$/.test(phone)) || (whatsapp && !/^[+0-9 ()-]{7,24}$/.test(whatsapp)) || (email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email))) {
            return jsonResponse({ error: 'Please enter valid phone, WhatsApp and email details.' }, 400, origin);
          }
          const pairs: Array<[string, string]> = [
            ['business_name', clean(body.businessName || 'CYBERTECH – GOKAK', 100)],
            ['phone_number', phone], ['whatsapp_number', whatsapp], ['email', email],
            ['address_en', clean(body.addressEn, 240)], ['address_kn', clean(body.addressKn, 240)],
            ['working_hours', clean(body.workingHours, 120)],
          ];
          for (const [k, v] of pairs) {
            await env.DB.prepare("INSERT OR REPLACE INTO app_settings (setting_key, setting_value, updated_at) VALUES (?, ?, datetime('now'))")
              .bind(k, v)
              .run();
          }
          await logAudit(env.DB, admin.username, 'UPDATE_SETTINGS', 'app_settings');
          return jsonResponse(body, 200, origin);
        }

        if (path.startsWith('/api/admin/tickets/') && request.method === 'PATCH') {
          const ref = decodeURIComponent(path.replace('/api/admin/tickets/', '')).toUpperCase();
          const body = await request.json<any>();
          const existing = await env.DB.prepare('SELECT * FROM service_tickets WHERE UPPER(reference_id) = ?').bind(ref).first<any>();
          if (!existing) return jsonResponse({ error: 'Ticket not found' }, 404, origin);

          const nextStatus = body.statusCode === undefined ? Number(existing.status_code) : Number(body.statusCode);
          if (!Number.isInteger(nextStatus) || nextStatus < 1 || nextStatus > 9) {
            return jsonResponse({ error: 'Ticket status must be a whole number from 1 to 9.' }, 400, origin);
          }
          const quoteInput = body.quotationAmountInr === undefined ? existing.quotation_amount_inr : body.quotationAmountInr;
          const quoteAmt = quoteInput === '' || quoteInput === null ? null : Number(quoteInput);
          if (quoteAmt !== null && (!Number.isSafeInteger(quoteAmt) || quoteAmt < 0)) {
            return jsonResponse({ error: 'Quotation must be a non-negative whole amount in INR.' }, 400, origin);
          }
          const quoteChanged = body.quotationAmountInr !== undefined && quoteAmt !== (existing.quotation_amount_inr === null ? null : Number(existing.quotation_amount_inr));
          if (quoteChanged && Number(existing.status_code) >= 6) {
            return jsonResponse({ error: 'Quotation cannot be changed after repair has started. Contact the owner to review this ticket.' }, 409, origin);
          }
          const approvalRecorded = quoteChanged ? false : Boolean(existing.customer_approved);
          if (nextStatus === 6 && quoteAmt !== null && quoteAmt > 0 && !approvalRecorded) {
            return jsonResponse(
              { error: 'Repair Approval Policy: customer approval for the current quotation is required before starting chargeable repair.' },
              400,
              origin
            );
          }

          await env.DB.prepare(
            `UPDATE service_tickets
             SET status_code = ?, diagnosis_notes = ?, quotation_amount_inr = ?,
                 customer_approved = ?, approval_timestamp = ?, completed_work_notes = ?, warranty_notes = ?, updated_at = datetime('now')
             WHERE id = ?`
          )
            .bind(
              nextStatus,
              String(body.diagnosisNotes ?? existing.diagnosis_notes).slice(0, 4000),
              quoteAmt,
              approvalRecorded ? 1 : 0,
              quoteChanged ? null : existing.approval_timestamp,
              String(body.completedWorkNotes ?? existing.completed_work_notes).slice(0, 4000),
              String(body.warrantyNotes ?? existing.warranty_notes).slice(0, 2000),
              existing.id
            )
            .run();

          await env.DB.prepare('INSERT INTO service_ticket_updates (id, ticket_id, status_code, note, updated_by) VALUES (?, ?, ?, ?, ?)')
            .bind(crypto.randomUUID(), existing.id, nextStatus, String(body.diagnosisNotes || 'Status updated'), admin.username)
            .run();

          await logAudit(env.DB, admin.username, 'UPDATE_TICKET', ref, { nextStatus, quoteAmt });
          return jsonResponse({ ok: true, referenceId: ref, statusCode: nextStatus }, 200, origin);
        }
      }

      return jsonResponse({ error: 'Not Found' }, 404, origin);
    } catch (err: any) {
      return jsonResponse({ error: err?.message || 'Internal Server Error' }, 500, origin);
    }
  },
};
