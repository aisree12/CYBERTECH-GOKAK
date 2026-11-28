# CYBERTECH – GOKAK
**YOUR COMPLETE TECHNOLOGY PARTNER**  
*Whatever Your Technology Need, Start With CYBERTECH.*

Complete local Technology Sales, Service Centre, Custom PC Builder, CCTV Solutions, Mobile App & Website Development ecosystem built for **Gokak, Karnataka** and surrounding villages.

---

## 1. Repository Structure

```text
/
├── app/                         # Native Android App (Kotlin + Jetpack Compose + M3 + Room + DataStore + Retrofit)
├── backend/                     # Shared Cloudflare Workers REST API + D1 Relational Schema + R2 Media
│   ├── migrations/
│   │   ├── 0001_initial_schema.sql   # 29-table D1 schema + indexes + rate limiting
│   │   └── 0002_seed_data.sql        # Non-fabricated roles, settings, categories, compatibility rules
│   ├── src/index.ts             # Workers API (PBKDF2 auth, parameterized D1 queries, repair approval policy)
│   └── wrangler.toml
├── web/                         # Responsive SEO Website + Installable PWA + Web Admin Dashboard (Cloudflare Pages)
│   ├── index.html               # LocalBusiness JSON-LD & Gokak SEO metadata
│   ├── manifest.webmanifest     # PWA installable manifest
│   ├── sw.js                    # Service Worker (excludes /api/admin & /api/tickets from public cache)
│   ├── styles.css
│   └── app.js
└── docs/
    └── DEPLOYMENT_AND_SECURITY.md
```

---

## 2. Three Connected Platforms, One Shared Backend (₹0/month Free-Tier Target)

- **Native Android App (`app/`)**:
  - Bilingual **Kannada (`ಕನ್ನಡ`) & English** UI with bundled `Noto Sans Kannada`, `Space Grotesk`, `Plus Jakarta Sans`, and `JetBrains Mono`.
  - **Simple Mode** (large readable typography & guided choices) & **Technical Mode** (full processor, RAM, chipset, PSU, clearance & compatibility specs).
  - **Priority Service Centre**: 23+ repair categories, 7-step service booking with zero-permission Android Photo Picker, unique Ticket Reference ID (`CTG-SRV-2026-XXXXX` + 6-digit verification PIN), secure ticket lookup, and mandatory customer quotation approval before chargeable work.
  - **8-Step PC Configuration Builder** with live hardware compatibility validation (`PcCompatibilityEngine`).
  - **Laptop Sales & Guided Finder + Comparison**, **CCTV 9-Step Enquiry Wizard**, **Mobile App & Website Development Wizards**, **Technology Update Centre**, **Unified Search**, and **Admin Operations Dashboard**.
  - **Offline-first Room cache** & pending enquiry outbox with honest server-sync status.
- **Website & PWA (`web/`)**: Installable via browser, local Gokak SEO pages, shared API calls.
- **Cloudflare Backend (`backend/`)**: Workers + D1 SQLite + R2 Object Storage.

---

## 3. Free-Tier Quotas & Graceful Behaviour

> Free-tier quotas and provider policies may change; verify current Cloudflare limits before production launch.

- **Cloudflare Workers**: Free tier (daily request quota). If exceeded, Android & PWA gracefully fall back to local Room/cached catalogue and display a clear message directing urgent requests to Call Now / WhatsApp.
- **Cloudflare D1**: Indexed relational queries keep row reads minimal.
- **Cloudflare R2**: Used for product imagery & optional service photo attachments.
- **Customer Login / OTP**: ₹0 — No compulsory Google Sign-In, no paid SMS OTP gateway.

---

## 4. Quick Setup & Deployment

See [`docs/DEPLOYMENT_AND_SECURITY.md`](docs/DEPLOYMENT_AND_SECURITY.md) for:
1. Cloudflare D1 creation and SQL migrations (`wrangler d1 migrations apply`)
2. Setting `ADMIN_BOOTSTRAP_SECRET` via `wrangler secret put`
3. Initializing the Owner admin account (PBKDF2-SHA256)
4. Configuring the single central phone/WhatsApp number & Worker API URL in Admin Settings
5. Deploying Cloudflare Pages (`web/`) and generating the Android APK (`gradle assembleRelease`).
