# CYBERTECH – GOKAK: Deployment, Security, Backup & Rollback Guide

## 1. Backend Deployment (Cloudflare Workers + D1 + R2)

```bash
cd backend
npm install

# 1. Create D1 Database & R2 Bucket (Free Tier)
npx wrangler d1 create cybertech_gokak_db
npx wrangler r2 bucket create cybertech-gokak-media

# 2. Update database_id in backend/wrangler.toml, then apply migrations:
npx wrangler d1 migrations apply cybertech_gokak_db --remote

# 3. Set bootstrap secret (NEVER commit secrets to GitHub)
npx wrangler secret put ADMIN_BOOTSTRAP_SECRET

# 4. Deploy Worker API
npx wrangler deploy
```

Before deploying, edit `backend/wrangler.toml` and replace `https://YOUR-PAGES-PROJECT.pages.dev` with the exact deployed website origin. Multiple origins may be comma-separated (for example, production Pages URL plus a custom domain). Do not use `*`. Native Android requests without an `Origin` header remain supported.

### Initialize Owner Admin Account (One-Time)

Use a private terminal and enter the secret/password only there; never paste them into GitHub or a chat. Bootstrap is rate-limited, requires a username of 3–40 safe characters and a password of at least 12 characters, and can succeed only once.

PowerShell example (prompts keep the secret and password out of command history):
```powershell
$worker = "https://YOUR_WORKER_URL"
$bootstrapSecret = Read-Host "Bootstrap secret"
$username = Read-Host "Choose admin username"
$securePassword = Read-Host "Choose a strong admin password" -AsSecureString
$password = [System.Net.NetworkCredential]::new("", $securePassword).Password
$payload = @{ bootstrapSecret = $bootstrapSecret; username = $username; password = $password } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri "$worker/api/admin/bootstrap" -ContentType "application/json" -Body $payload
Remove-Variable bootstrapSecret, password, securePassword, payload
```

## 2. Configure Central Phone Number & API URL
1. Open the Android app (`Contact -> Admin Operations Dashboard -> Settings`) OR the Web Admin tab.
2. Enter your **Cloudflare Workers API URL**, **Official Call Number**, and **Official WhatsApp Number**.
3. Sign in with your Admin credentials and tap **Save Central Settings**.
   - Never hardcode phone numbers across screens; all Call Now and WhatsApp links read from this central setting.

## 3. Website & PWA Deployment (Cloudflare Pages)
```bash
npx wrangler pages deploy web --project-name=cybertech-gokak
```
- The PWA service worker (`web/sw.js`) caches only public static assets and public catalogue responses; `/api/admin/*` and `/api/tickets/*` are explicitly excluded from public caches.

## 4. Android APK Build & Verification
```bash
gradle assembleDebug
gradle :app:testDebugUnitTest
```
- Direct APK distribution works immediately; Google Play publishing requires your Play Console registration and release keystore (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD` via environment/Secrets).

## 5. Database Backup & Rollback
- **Export D1 Backup**:
  `npx wrangler d1 export cybertech_gokak_db --remote --output=backup-$(date +%F).sql`
- **Rollback Worker**:
  `npx wrangler rollback`
- **Security Rules Enforced**:
  - PBKDF2-SHA256 (100,000 iterations) + random salt per admin user and new service-ticket PIN.
  - Existing pre-upgrade SHA-256 ticket PIN hashes remain temporarily verifiable for compatibility; new tickets use PBKDF2.
  - Parameterized SQL queries across every D1 endpoint.
  - Login rate limiting (`rate_limits` table) & audit logging (`audit_logs` table).
  - Ticket lookup and quotation approval require the six-digit verification PIN; the mobile-number last-four fallback is disabled.
  - Ticket lookup and approval attempts are rate-limited.
  - CORS accepts only exact origins configured in `ALLOWED_ORIGIN`; requests without an Origin header (native Android clients) are supported.
  - Admin logout revokes the server-side session; non-owner roles are restricted to their route groups.
  - Quotation edits before repair begins clear any previous customer approval; quotation changes are blocked after repair starts.
  - Chargeable repairs require recorded customer quotation approval (`customer_approved = 1`).
