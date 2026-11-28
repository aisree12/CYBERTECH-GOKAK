-- CYBERTECH - GOKAK: Complete 29-Table Relational Cloudflare D1 Schema
PRAGMA foreign_keys = ON;

-- 1. Product Categories
CREATE TABLE IF NOT EXISTS product_categories (
    id TEXT PRIMARY KEY,
    name_en TEXT NOT NULL,
    name_kn TEXT NOT NULL,
    sort_order INTEGER NOT NULL DEFAULT 0,
    is_active INTEGER NOT NULL DEFAULT 1
);

-- 2. Products
CREATE TABLE IF NOT EXISTS products (
    id TEXT PRIMARY KEY,
    category_id TEXT NOT NULL REFERENCES product_categories(id),
    name TEXT NOT NULL,
    name_kn TEXT NOT NULL,
    brand TEXT NOT NULL,
    model TEXT NOT NULL,
    simple_summary_en TEXT NOT NULL,
    simple_summary_kn TEXT NOT NULL,
    specs_json TEXT NOT NULL DEFAULT '{}',
    price_inr INTEGER,
    discount_price_inr INTEGER,
    is_estimate INTEGER NOT NULL DEFAULT 1,
    availability_status TEXT NOT NULL DEFAULT 'Confirm with CYBERTECH',
    warranty_info TEXT NOT NULL DEFAULT 'Confirmed on quotation',
    is_featured INTEGER NOT NULL DEFAULT 0,
    is_approved INTEGER NOT NULL DEFAULT 1,
    is_archived INTEGER NOT NULL DEFAULT 0,
    created_at TEXT NOT NULL DEFAULT (datetime('now')),
    updated_at TEXT NOT NULL DEFAULT (datetime('now'))
);
CREATE INDEX IF NOT EXISTS idx_products_category ON products(category_id, is_archived);

-- 3. Product Images (R2 keys)
CREATE TABLE IF NOT EXISTS product_images (
    id TEXT PRIMARY KEY,
    product_id TEXT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    r2_key TEXT NOT NULL,
    alt_text TEXT NOT NULL DEFAULT '',
    sort_order INTEGER NOT NULL DEFAULT 0,
    created_at TEXT NOT NULL DEFAULT (datetime('now'))
);

-- 4. PC Components
CREATE TABLE IF NOT EXISTS pc_components (
    id TEXT PRIMARY KEY,
    component_role TEXT NOT NULL, -- CPU, MOTHERBOARD, RAM, STORAGE, GPU, PSU, CABINET, COOLER, ACCESSORY
    brand TEXT NOT NULL,
    model_name TEXT NOT NULL,
    socket TEXT,
    chipset TEXT,
    ram_type TEXT,
    max_ram_gb INTEGER,
    storage_interface TEXT,
    tdp_watts INTEGER NOT NULL DEFAULT 0,
    length_mm INTEGER,
    form_factor TEXT,
    estimated_price_inr INTEGER,
    is_active INTEGER NOT NULL DEFAULT 1,
    updated_at TEXT NOT NULL DEFAULT (datetime('now'))
);

-- 5. PC Compatibility Rules
CREATE TABLE IF NOT EXISTS pc_compatibility_rules (
    id TEXT PRIMARY KEY,
    rule_code TEXT NOT NULL UNIQUE,
    description TEXT NOT NULL,
    rule_type TEXT NOT NULL, -- SOCKET, RAM_TYPE, PSU_HEADROOM, CLEARANCE, BIOS
    rule_payload_json TEXT NOT NULL,
    is_active INTEGER NOT NULL DEFAULT 1
);

-- 6. PC Builds (Saved customer configurations)
CREATE TABLE IF NOT EXISTS pc_builds (
    id TEXT PRIMARY KEY,
    enquiry_id TEXT REFERENCES enquiries(id),
    tier TEXT NOT NULL,
    budget_range TEXT NOT NULL,
    parts_json TEXT NOT NULL,
    compatibility_verified INTEGER NOT NULL DEFAULT 1,
    estimated_total_inr INTEGER,
    created_at TEXT NOT NULL DEFAULT (datetime('now'))
);

-- 7. Laptops
CREATE TABLE IF NOT EXISTS laptops (
    id TEXT PRIMARY KEY,
    brand TEXT NOT NULL,
    model TEXT NOT NULL,
    usage_category TEXT NOT NULL,
    processor TEXT NOT NULL,
    generation TEXT NOT NULL,
    ram TEXT NOT NULL,
    ssd TEXT NOT NULL,
    display TEXT NOT NULL,
    graphics TEXT NOT NULL,
    os TEXT NOT NULL,
    battery TEXT NOT NULL,
    price_inr INTEGER,
    is_estimate INTEGER NOT NULL DEFAULT 1,
    availability_status TEXT NOT NULL DEFAULT 'Confirm store availability',
    warranty_info TEXT NOT NULL DEFAULT 'Official brand warranty confirmed on quote',
    is_active INTEGER NOT NULL DEFAULT 1,
    updated_at TEXT NOT NULL DEFAULT (datetime('now'))
);

-- 8. CCTV Products
CREATE TABLE IF NOT EXISTS cctv_products (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    brand TEXT NOT NULL,
    camera_type TEXT NOT NULL, -- indoor, outdoor, dome, bullet, ptz, wifi, ip, hd_analog
    resolution TEXT NOT NULL,
    night_vision TEXT NOT NULL,
    audio_support TEXT NOT NULL,
    price_inr INTEGER,
    warranty_info TEXT NOT NULL DEFAULT 'Confirmed on site survey',
    is_active INTEGER NOT NULL DEFAULT 1
);

-- 9. CCTV Packages
CREATE TABLE IF NOT EXISTS cctv_packages (
    id TEXT PRIMARY KEY,
    title_en TEXT NOT NULL,
    title_kn TEXT NOT NULL,
    camera_count_label TEXT NOT NULL,
    specs_json TEXT NOT NULL,
    estimated_price_inr INTEGER,
    is_active INTEGER NOT NULL DEFAULT 1
);

-- 10. Services
CREATE TABLE IF NOT EXISTS services (
    id TEXT PRIMARY KEY,
    device_type TEXT NOT NULL,
    title_en TEXT NOT NULL,
    title_kn TEXT NOT NULL,
    description_en TEXT NOT NULL,
    description_kn TEXT NOT NULL,
    is_high_demand INTEGER NOT NULL DEFAULT 0,
    is_active INTEGER NOT NULL DEFAULT 1
);

-- 11. Customers (Minimal necessary contact info only)
CREATE TABLE IF NOT EXISTS customers (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    mobile_number TEXT NOT NULL,
    village TEXT NOT NULL,
    landmark TEXT DEFAULT '',
    created_at TEXT NOT NULL DEFAULT (datetime('now'))
);
CREATE INDEX IF NOT EXISTS idx_customers_mobile ON customers(mobile_number);

-- 12. Unified Enquiries
CREATE TABLE IF NOT EXISTS enquiries (
    id TEXT PRIMARY KEY,
    reference_id TEXT NOT NULL UNIQUE,
    customer_id TEXT NOT NULL REFERENCES customers(id),
    enquiry_type TEXT NOT NULL, -- PRODUCT, PC_BUILD, LAPTOP, CCTV, SERVICE_TICKET, MOBILE_APP, WEBSITE, GENERAL
    title TEXT NOT NULL,
    details_json TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'NEW',
    source_platform TEXT NOT NULL DEFAULT 'ANDROID', -- ANDROID, WEB, PWA
    created_at TEXT NOT NULL DEFAULT (datetime('now')),
    updated_at TEXT NOT NULL DEFAULT (datetime('now'))
);
CREATE INDEX IF NOT EXISTS idx_enquiries_type_created ON enquiries(enquiry_type, created_at DESC);

-- 13. Service Enquiries
CREATE TABLE IF NOT EXISTS service_enquiries (
    id TEXT PRIMARY KEY,
    enquiry_id TEXT NOT NULL REFERENCES enquiries(id) ON DELETE CASCADE,
    device_type TEXT NOT NULL,
    problem_title TEXT NOT NULL,
    brand_model TEXT DEFAULT '',
    urgency TEXT NOT NULL DEFAULT 'Normal',
    service_preference TEXT NOT NULL DEFAULT 'Visit CYBERTECH',
    attachment_r2_key TEXT
);

-- 14. Service Tickets (Repair Approval Policy Enforced)
CREATE TABLE IF NOT EXISTS service_tickets (
    id TEXT PRIMARY KEY,
    reference_id TEXT NOT NULL UNIQUE, -- CTG-SRV-2026-00001
    verification_code_hash TEXT NOT NULL, -- Salted SHA-256 of 6-digit PIN
    mobile_last4 TEXT NOT NULL,
    enquiry_id TEXT NOT NULL REFERENCES enquiries(id),
    customer_id TEXT NOT NULL REFERENCES customers(id),
    device_type TEXT NOT NULL,
    problem_title TEXT NOT NULL,
    brand_model TEXT DEFAULT '',
    urgency TEXT NOT NULL DEFAULT 'Normal',
    service_preference TEXT NOT NULL DEFAULT 'Visit CYBERTECH',
    status_code INTEGER NOT NULL DEFAULT 1 CHECK (status_code BETWEEN 1 AND 9),
    diagnosis_notes TEXT NOT NULL DEFAULT '',
    quotation_amount_inr INTEGER,
    customer_approved INTEGER NOT NULL DEFAULT 0,
    approval_timestamp TEXT,
    completed_work_notes TEXT NOT NULL DEFAULT '',
    warranty_notes TEXT NOT NULL DEFAULT '',
    created_at TEXT NOT NULL DEFAULT (datetime('now')),
    updated_at TEXT NOT NULL DEFAULT (datetime('now'))
);
CREATE INDEX IF NOT EXISTS idx_tickets_ref ON service_tickets(reference_id);

-- 15. Service Ticket Updates (Timeline history)
CREATE TABLE IF NOT EXISTS service_ticket_updates (
    id TEXT PRIMARY KEY,
    ticket_id TEXT NOT NULL REFERENCES service_tickets(id) ON DELETE CASCADE,
    status_code INTEGER NOT NULL,
    note TEXT NOT NULL,
    updated_by TEXT NOT NULL DEFAULT 'SYSTEM',
    created_at TEXT NOT NULL DEFAULT (datetime('now'))
);

-- 16. Quotations
CREATE TABLE IF NOT EXISTS quotations (
    id TEXT PRIMARY KEY,
    enquiry_id TEXT REFERENCES enquiries(id),
    ticket_id TEXT REFERENCES service_tickets(id),
    total_inr INTEGER NOT NULL,
    is_approved INTEGER NOT NULL DEFAULT 0,
    approved_at TEXT,
    notes TEXT DEFAULT '',
    created_at TEXT NOT NULL DEFAULT (datetime('now'))
);

-- 17. Quotation Items
CREATE TABLE IF NOT EXISTS quotation_items (
    id TEXT PRIMARY KEY,
    quotation_id TEXT NOT NULL REFERENCES quotations(id) ON DELETE CASCADE,
    item_name TEXT NOT NULL,
    qty INTEGER NOT NULL DEFAULT 1,
    unit_price_inr INTEGER NOT NULL
);

-- 18. App Development Leads
CREATE TABLE IF NOT EXISTS app_development_leads (
    id TEXT PRIMARY KEY,
    enquiry_id TEXT NOT NULL REFERENCES enquiries(id) ON DELETE CASCADE,
    app_category TEXT NOT NULL,
    business_purpose TEXT NOT NULL,
    platform_preference TEXT NOT NULL,
    features_json TEXT NOT NULL,
    budget TEXT NOT NULL,
    timeline TEXT NOT NULL,
    follow_up_status TEXT NOT NULL DEFAULT 'NEW'
);

-- 19. Website Development Leads
CREATE TABLE IF NOT EXISTS website_development_leads (
    id TEXT PRIMARY KEY,
    enquiry_id TEXT NOT NULL REFERENCES enquiries(id) ON DELETE CASCADE,
    website_category TEXT NOT NULL,
    business_purpose TEXT NOT NULL,
    pages_estimate TEXT NOT NULL,
    features_json TEXT NOT NULL,
    budget TEXT NOT NULL,
    timeline TEXT NOT NULL,
    follow_up_status TEXT NOT NULL DEFAULT 'NEW'
);

-- 20. Tech Update Sources
CREATE TABLE IF NOT EXISTS tech_update_sources (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    official_url TEXT NOT NULL,
    is_trusted INTEGER NOT NULL DEFAULT 1
);

-- 21. Tech Updates (Requires admin approval before publishing)
CREATE TABLE IF NOT EXISTS tech_updates (
    id TEXT PRIMARY KEY,
    topic TEXT NOT NULL,
    headline_en TEXT NOT NULL,
    headline_kn TEXT NOT NULL,
    summary_en TEXT NOT NULL,
    summary_kn TEXT NOT NULL,
    technical_detail_en TEXT NOT NULL,
    published_date TEXT NOT NULL,
    source_id TEXT REFERENCES tech_update_sources(id),
    source_name TEXT NOT NULL,
    india_availability TEXT NOT NULL,
    linked_action_route TEXT NOT NULL DEFAULT 'products',
    is_published INTEGER NOT NULL DEFAULT 0,
    created_at TEXT NOT NULL DEFAULT (datetime('now'))
);

-- 22. Banners
CREATE TABLE IF NOT EXISTS banners (
    id TEXT PRIMARY KEY,
    title_en TEXT NOT NULL,
    title_kn TEXT NOT NULL,
    subtitle_en TEXT NOT NULL,
    subtitle_kn TEXT NOT NULL,
    action_route TEXT NOT NULL,
    is_active INTEGER NOT NULL DEFAULT 1
);

-- 23. Promotions
CREATE TABLE IF NOT EXISTS promotions (
    id TEXT PRIMARY KEY,
    title_en TEXT NOT NULL,
    title_kn TEXT NOT NULL,
    description_en TEXT NOT NULL,
    valid_until TEXT,
    is_active INTEGER NOT NULL DEFAULT 1
);

-- 24. Admin Roles
CREATE TABLE IF NOT EXISTS admin_roles (
    id TEXT PRIMARY KEY,
    role_name TEXT NOT NULL UNIQUE,
    permissions_json TEXT NOT NULL
);

-- 25. Admin Users (Salted PBKDF2-SHA256 password hash, never plaintext)
CREATE TABLE IF NOT EXISTS admin_users (
    id TEXT PRIMARY KEY,
    username TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    password_salt TEXT NOT NULL,
    role_id TEXT NOT NULL REFERENCES admin_roles(id),
    is_active INTEGER NOT NULL DEFAULT 1,
    created_at TEXT NOT NULL DEFAULT (datetime('now'))
);

-- 26. Admin Sessions
CREATE TABLE IF NOT EXISTS admin_sessions (
    token_hash TEXT PRIMARY KEY,
    admin_user_id TEXT NOT NULL REFERENCES admin_users(id) ON DELETE CASCADE,
    expires_at TEXT NOT NULL,
    created_at TEXT NOT NULL DEFAULT (datetime('now'))
);

-- 27. App Settings (Centralized contact & feature settings)
CREATE TABLE IF NOT EXISTS app_settings (
    setting_key TEXT PRIMARY KEY,
    setting_value TEXT NOT NULL,
    updated_at TEXT NOT NULL DEFAULT (datetime('now'))
);

-- 28. Notifications
CREATE TABLE IF NOT EXISTS notifications (
    id TEXT PRIMARY KEY,
    recipient_type TEXT NOT NULL, -- ADMIN, CUSTOMER_TICKET
    target_ref TEXT NOT NULL,
    message TEXT NOT NULL,
    is_read INTEGER NOT NULL DEFAULT 0,
    created_at TEXT NOT NULL DEFAULT (datetime('now'))
);

-- 29. Audit Logs
CREATE TABLE IF NOT EXISTS audit_logs (
    id TEXT PRIMARY KEY,
    actor TEXT NOT NULL,
    action TEXT NOT NULL,
    target_id TEXT NOT NULL,
    metadata_json TEXT NOT NULL DEFAULT '{}',
    created_at TEXT NOT NULL DEFAULT (datetime('now'))
);
CREATE INDEX IF NOT EXISTS idx_audit_created ON audit_logs(created_at DESC);

-- Rate limiting counter table (for free-tier login & enquiry spam protection)
CREATE TABLE IF NOT EXISTS rate_limits (
    bucket_key TEXT PRIMARY KEY,
    request_count INTEGER NOT NULL DEFAULT 1,
    window_start_epoch INTEGER NOT NULL
);
