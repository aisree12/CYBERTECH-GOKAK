const API_BASE = localStorage.getItem('cybertech_api_base') || '';

const state = {
  lang: localStorage.getItem('cybertech_lang') || 'en',
  mode: localStorage.getItem('cybertech_mode') || 'simple',
  tab: 'home',
  adminToken: sessionStorage.getItem('cybertech_admin_token') || '',
  settings: {
    businessName: 'CYBERTECH – GOKAK',
    phoneNumber: '+919342149369',
    whatsappNumber: '+919342149369',
    addressEn: 'Gokak, Belagavi District, Karnataka - 591307',
    workingHours: 'Mon–Sat: 9:30 AM – 8:30 PM',
  },
  products: [
    { id: 'prod_pc_office', name: 'CYBERTECH Study & Office Desktop', brand: 'Intel / AMD Custom', model: 'CT-GOKAK-ECO', categoryId: 'desktop', simpleSummaryEn: 'Online classes, Tally, MS Office & home use.', priceInr: null },
    { id: 'prod_pc_pro', name: 'CYBERTECH Creator & Coding Workstation', brand: 'Custom Built', model: 'CT-GOKAK-PRO', categoryId: 'desktop', simpleSummaryEn: 'Programming, graphic design, video editing & multitasking.', priceInr: null },
    { id: 'prod_ssd_nvme', name: 'NVMe M.2 Gen4 SSD Upgrade Kit', brand: 'Crucial / WD / Kingston', model: '256GB / 512GB / 1TB', categoryId: 'storage', simpleSummaryEn: 'Makes older laptops and desktops much faster.', priceInr: null }
  ],
  techUpdates: [
    { id: 'u1', topic: 'SSD & Storage', headlineEn: 'Why Upgrading to NVMe/SATA SSD Makes Old PCs Feel New', summaryEn: 'Switching from HDD to SSD reduces startup time dramatically.', sourceName: 'CYBERTECH Service Advisory', publishedDate: '2026-11-15' },
    { id: 'u2', topic: 'CCTV Technology', headlineEn: 'Color Night Vision vs IR Cameras for Gokak Shops & Homes', summaryEn: 'Dual-light smart cameras capture color detail on motion detection.', sourceName: 'Surveillance Standards Guide', publishedDate: '2026-11-10' }
  ]
};

const AREAS = ['Gokak Town', 'Gokak Falls', 'Konnur', 'Ghataprabha', 'Mudalagi', 'Arabhavi', 'Kallolli', 'Kulgod', 'Munavalli', 'Yadwad', 'Koujalgi'];

function esc(str) {
  return String(str ?? '').replace(/[&<>"']/g, (m) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[m]));
}

function updateFloatingContacts() {
  const callEl = document.getElementById('fabCall');
  const waEl = document.getElementById('fabWa');
  const phone = state.settings.phoneNumber.trim();
  const wa = (state.settings.whatsappNumber || phone).replace(/\D/g, '');
  callEl.href = phone ? `tel:${phone}` : '#admin';
  callEl.onclick = phone ? null : (e) => { e.preventDefault(); alert('Store phone number can be set in Admin -> Settings.'); };
  waEl.href = wa.length >= 10 ? `https://wa.me/${wa.length === 10 ? '91' + wa : wa}?text=${encodeURIComponent('Hello CYBERTECH – GOKAK, I need assistance.')}` : '#admin';
  if (wa.length < 10) waEl.onclick = (e) => { e.preventDefault(); alert('WhatsApp number can be set in Admin -> Settings.'); };
}

async function bootstrap() {
  if (!API_BASE) return;
  try {
    const res = await fetch(`${API_BASE}/api/bootstrap`);
    if (!res.ok) return;
    const data = await res.json();
    if (data.settings) state.settings = { ...state.settings, ...data.settings };
    if (Array.isArray(data.products) && data.products.length) state.products = data.products;
    if (Array.isArray(data.techUpdates) && data.techUpdates.length) state.techUpdates = data.techUpdates;
    updateFloatingContacts();
    render();
  } catch {
    // Offline fallback uses cached shell/data
  }
}

async function submitEnquiry(payload) {
  if (!API_BASE) {
    return {
      ok: false,
      offline: true,
      referenceId: `CTG-LOCAL-${Math.floor(10000 + Math.random() * 89999)}`,
      message: 'Backend API URL is not configured yet. Enquiry has NOT been received by the server; please configure API URL in Admin Settings or contact CYBERTECH directly via WhatsApp.'
    };
  }
  try {
    const res = await fetch(`${API_BASE}/api/enquiries`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ ...payload, sourcePlatform: 'PWA' })
    });
    return await res.json();
  } catch {
    return { ok: false, offline: true, message: 'Server unreachable right now. Please contact via Call or WhatsApp.' };
  }
}

function render() {
  const root = document.getElementById('appRoot');
  const isKn = state.lang === 'kn';
  document.getElementById('hdrTagline').textContent = isKn ? 'ನಿಮ್ಮ ಸಂಪೂರ್ಣ ತಂತ್ರಜ್ಞಾನ ಪಾಲುದಾರ' : 'YOUR COMPLETE TECHNOLOGY PARTNER';
  document.getElementById('btnToggleLang').textContent = isKn ? 'EN' : 'ಕನ್ನಡ';
  document.getElementById('btnToggleMode').textContent = state.mode === 'simple' ? (isKn ? 'ಸರಳ ಮೋಡ್' : 'Simple Mode') : (isKn ? 'ತಾಂತ್ರಿಕ ಮೋಡ್' : 'Technical Mode');

  document.querySelectorAll('.nav-tab').forEach((btn) => {
    btn.classList.toggle('active', btn.dataset.tab === state.tab);
  });

  if (state.tab === 'home') {
    root.innerHTML = `
      <section class="hero">
        <span class="badge-cyan">CYBERTECH – GOKAK</span>
        <h1>${isKn ? 'ನಿಮ್ಮ ಸಂಪೂರ್ಣ ತಂತ್ರಜ್ಞಾನ ಪಾಲುದಾರ' : 'YOUR COMPLETE TECHNOLOGY PARTNER'}</h1>
        <p>${isKn ? 'ನಿಮ್ಮ ಯಾವುದೇ ತಂತ್ರಜ್ಞಾನ ಅಗತ್ಯಕ್ಕೆ ಸೈಬರ್‌ಟೆಕ್‌ನಿಂದ ಪ್ರಾರಂಭಿಸಿ.' : 'Whatever Your Technology Need, Start With CYBERTECH.'}</p>
        <div class="hero-actions">
          <button class="btn-cyan" onclick="document.getElementById('fabCall').click()">${isKn ? 'ಈಗಲೇ ಕರೆ ಮಾಡಿ' : 'CALL NOW'}</button>
          <button class="btn-emerald" onclick="document.getElementById('fabWa').click()">${isKn ? 'ವಾಟ್ಸಾಪ್ ಮಾಡಿ' : 'WHATSAPP NOW'}</button>
          <button class="btn-outline" onclick="switchTab('services')">${isKn ? 'ಸೇವೆಗಳನ್ನು ನೋಡಿ' : 'EXPLORE SERVICES'}</button>
        </div>
      </section>

      <div class="card priority" style="margin-bottom:20px;cursor:pointer" onclick="switchTab('services')">
        <span class="tag">${isKn ? 'ಪ್ರಮುಖ ಕೇಂದ್ರ' : 'PRIORITY SERVICE CENTRE'}</span>
        <h2 style="margin:6px 0">${isKn ? 'ಕಂಪ್ಯೂಟರ್ ಮತ್ತು ಲ್ಯಾಪ್‌ಟಾಪ್ ಸರ್ವೀಸ್ ಸೆಂಟರ್' : 'CYBERTECH Service & Repair Centre'}</h2>
        <p class="muted" style="margin:0">${isKn ? 'ನಿಮ್ಮ ಒಪ್ಪಿಗೆಯ ನಂತರವೇ ಯಾವುದೇ ಶುಲ್ಕದ ರಿಪೇರಿ ಪ್ರಾರಂಭ. ಟಿಕೆಟ್ ಬುಕ್ ಮಾಡಿ ಮತ್ತು ಸ್ಥಿತಿ ಪರಿಶೀಲಿಸಿ.' : 'Diagnosis first, transparent quotation & customer approval before chargeable repairs. Book & track tickets online.'}</p>
      </div>

      <div class="grid-3">
        <div class="card"><h3>${isKn ? 'ಕಂಪ್ಯೂಟರ್ ಖರೀದಿ' : 'BUY COMPUTER'}</h3><p class="muted">Custom PCs, Office & Study Desktops</p><button class="btn-primary" onclick="switchTab('pcbuilder')">PC Builder</button></div>
        <div class="card"><h3>${isKn ? 'ಲ್ಯಾಪ್‌ಟಾಪ್ ಖರೀದಿ' : 'BUY LAPTOP'}</h3><p class="muted">Student, Office, Coding & Gaming Laptops</p><button class="btn-primary" onclick="switchTab('products')">Explore</button></div>
        <div class="card"><h3>${isKn ? 'ಸಿಸಿಟಿವಿ ಸೇವೆ' : 'CCTV SOLUTIONS'}</h3><p class="muted">2 / 4 / 8 Camera & Custom Packages</p><button class="btn-primary" onclick="switchTab('cctv')">CCTV Wizard</button></div>
        <div class="card"><h3>${isKn ? 'ಕಂಪ್ಯೂಟರ್ ಸರ್ವೀಸ್' : 'COMPUTER & LAPTOP SERVICE'}</h3><p class="muted">Slow PC, SSD/RAM, Windows, Printer & Wi-Fi</p><button class="btn-emerald" onclick="switchTab('services')">Book Repair</button></div>
        <div class="card"><h3>${isKn ? 'ಮೊಬೈಲ್ ಆ್ಯಪ್ ಅಭಿವೃದ್ಧಿ' : 'MOBILE APP DEVELOPMENT'}</h3><p class="muted">Android, iOS & Business Apps</p><button class="btn-primary" onclick="switchTab('digital')">Enquire</button></div>
        <div class="card"><h3>${isKn ? 'ವೆಬ್‌ಸೈಟ್ ಅಭಿವೃದ್ಧಿ' : 'WEBSITE DEVELOPMENT'}</h3><p class="muted">Business, School & E-Commerce Websites</p><button class="btn-primary" onclick="switchTab('digital')">Enquire</button></div>
      </div>
    `;
  } else if (state.tab === 'products') {
    root.innerHTML = `
      <h2>${isKn ? 'ಉತ್ಪನ್ನಗಳ ಪಟ್ಟಿ' : 'Product Catalogue'}</h2>
      <div class="grid-3">
        ${state.products.map((p) => `
          <div class="card">
            <span class="tag">${esc(p.categoryId)}</span>
            <h3>${esc(p.name)}</h3>
            <p class="muted">${esc(p.brand)} • ${esc(p.model)}</p>
            <p>${esc(p.simpleSummaryEn)}</p>
            <p><span class="tag quote">${p.priceInr ? '₹' + esc(p.priceInr) : 'Contact for Latest Quotation'}</span></p>
            <button class="btn-primary" onclick="quickProductEnquiry('${esc(p.name)}')">Enquire Now</button>
          </div>
        `).join('')}
      </div>
    `;
  } else if (state.tab === 'pcbuilder') {
    root.innerHTML = `
      <div class="card">
        <h2>${isKn ? 'ಪಿಸಿ ಕಾನ್ಫಿಗರೇಶನ್ ಬಿಲ್ಡರ್' : 'Compatible PC Configuration Builder'}</h2>
        <p class="muted">Checks CPU socket, motherboard chipset, DDR4/DDR5 RAM, PSU wattage & cabinet clearance.</p>
        <form id="pcBuilderForm">
          <div class="form-group"><label>1. Performance Tier</label><select id="pcTier"><option value="BASIC">BASIC / ECONOMY (Study, Office, Billing)</option><option value="POWERFUL">POWERFUL (Coding, Design, Multitasking)</option><option value="SUPER_POWERFUL">SUPER POWERFUL (4K Editing, 3D, AI, Gaming)</option></select></div>
          <div class="form-group"><label>2. Processor</label><select id="pcCpu"><option value="Auto">Recommend Automatically</option><option value="Intel">Intel</option><option value="AMD">AMD</option></select></div>
          <div class="form-group"><label>3. RAM</label><select id="pcRam"><option value="8 GB">8 GB</option><option value="16 GB" selected>16 GB</option><option value="32 GB">32 GB</option></select></div>
          <div class="form-group"><label>4. Storage</label><select id="pcStorage"><option value="512 GB NVMe SSD">512 GB NVMe SSD</option><option value="1 TB NVMe SSD">1 TB NVMe SSD</option><option value="512 GB SSD + 1 TB HDD">512 GB SSD + 1 TB HDD</option></select></div>
          <div class="form-group"><label>Your Name *</label><input id="pcName" required /></div>
          <div class="form-group"><label>Mobile Number *</label><input id="pcPhone" required pattern="[0-9]{10}" /></div>
          <div class="form-group"><label>Village / Town *</label><select id="pcVillage">${AREAS.map((a) => `<option>${esc(a)}</option>`).join('')}</select></div>
          <button type="submit" class="btn-primary">SEND CONFIGURATION TO CYBERTECH</button>
        </form>
        <div id="pcResult" style="margin-top:14px"></div>
      </div>
    `;
    document.getElementById('pcBuilderForm').onsubmit = async (e) => {
      e.preventDefault();
      const res = await submitEnquiry({
        enquiryType: 'PC_BUILD',
        customerName: document.getElementById('pcName').value,
        mobileNumber: document.getElementById('pcPhone').value,
        village: document.getElementById('pcVillage').value,
        title: `Custom PC Build (${document.getElementById('pcTier').value})`,
        detailsJson: JSON.stringify({
          tier: document.getElementById('pcTier').value,
          cpu: document.getElementById('pcCpu').value,
          ram: document.getElementById('pcRam').value,
          storage: document.getElementById('pcStorage').value
        })
      });
      document.getElementById('pcResult').innerHTML = `<div class="card"><strong>Ref: ${esc(res.referenceId || 'Pending')}</strong><p>${esc(res.message)}</p></div>`;
    };
  } else if (state.tab === 'services') {
    root.innerHTML = `
      <div class="grid-3">
        <div class="card">
          <h2>Book Repair / Service</h2>
          <p class="muted">Diagnosis first — quotation approved by you before any chargeable work.</p>
          <form id="srvForm">
            <div class="form-group"><label>Device *</label><select id="srvDev"><option>Laptop</option><option>Desktop</option><option>Printer</option><option>CCTV</option><option>Network</option></select></div>
            <div class="form-group"><label>Problem *</label><input id="srvProb" placeholder="e.g. Laptop not starting / Slow PC / SSD upgrade" required /></div>
            <div class="form-group"><label>Urgency</label><select id="srvUrg"><option>Normal</option><option>Urgent</option><option>Critical</option></select></div>
            <div class="form-group"><label>Your Name *</label><input id="srvName" required /></div>
            <div class="form-group"><label>Mobile Number *</label><input id="srvPhone" required /></div>
            <div class="form-group"><label>Village / Town *</label><select id="srvVillage">${AREAS.map((a) => `<option>${esc(a)}</option>`).join('')}</select></div>
            <button class="btn-emerald" type="submit">Generate Service Ticket</button>
          </form>
          <div id="srvResult" style="margin-top:12px"></div>
        </div>

        <div class="card">
          <h2>Track Service Ticket</h2>
          <p class="muted">Requires Ticket Reference ID + 6-digit PIN (or last 4 digits of mobile).</p>
          <form id="trackForm">
            <div class="form-group"><label>Ticket Reference ID</label><input id="trkRef" placeholder="CTG-SRV-2026-00001" required /></div>
            <div class="form-group"><label>Verification PIN / Last 4 Mobile Digits</label><input id="trkCode" required /></div>
            <button class="btn-primary" type="submit">Check Ticket Status</button>
          </form>
          <div id="trkResult" style="margin-top:12px"></div>
        </div>
      </div>
    `;
    document.getElementById('srvForm').onsubmit = async (e) => {
      e.preventDefault();
      const res = await submitEnquiry({
        enquiryType: 'SERVICE_TICKET',
        deviceType: document.getElementById('srvDev').value,
        problemTitle: document.getElementById('srvProb').value,
        urgency: document.getElementById('srvUrg').value,
        customerName: document.getElementById('srvName').value,
        mobileNumber: document.getElementById('srvPhone').value,
        village: document.getElementById('srvVillage').value,
        title: document.getElementById('srvProb').value,
        detailsJson: '{}'
      });
      document.getElementById('srvResult').innerHTML = `<div class="card"><strong>Ticket: ${esc(res.referenceId)}</strong>${res.verificationCode ? `<p>PIN: ${esc(res.verificationCode)}</p>` : ''}<p>${esc(res.message)}</p></div>`;
    };
    document.getElementById('trackForm').onsubmit = async (e) => {
      e.preventDefault();
      if (!API_BASE) {
        document.getElementById('trkResult').innerHTML = '<p class="muted">Configure Cloudflare Worker API URL in Admin Settings to lookup live tickets.</p>';
        return;
      }
      const ref = document.getElementById('trkRef').value;
      const code = document.getElementById('trkCode').value;
      const r = await fetch(`${API_BASE}/api/tickets/lookup?ref=${encodeURIComponent(ref)}&code=${encodeURIComponent(code)}`);
      const d = await r.json();
      document.getElementById('trkResult').innerHTML = r.ok
        ? `<div class="card"><strong>${esc(d.referenceId)}</strong><p>Stage ${esc(d.statusCode)}/9 • ${esc(d.problemTitle)}</p><p>${esc(d.diagnosisNotes || 'Awaiting diagnosis')}</p></div>`
        : `<p style="color:#dc2626">${esc(d.error || 'Ticket not found')}</p>`;
    };
  } else if (state.tab === 'cctv') {
    root.innerHTML = `
      <div class="card">
        <h2>CCTV Solutions & Site Survey Wizard</h2>
        <form id="cctvForm">
          <div class="form-group"><label>Premises</label><select id="cPrem"><option>Home</option><option>Shop</option><option>Office</option><option>School</option><option>Warehouse</option></select></div>
          <div class="form-group"><label>Package</label><select id="cPkg"><option>2-Camera Basic Package</option><option>4-Camera Home Package</option><option>8-Camera Business Package</option><option>Custom Surveillance Package</option></select></div>
          <div class="form-group"><label>Your Name *</label><input id="cName" required /></div>
          <div class="form-group"><label>Mobile Number *</label><input id="cPhone" required /></div>
          <div class="form-group"><label>Village / Town *</label><select id="cVillage">${AREAS.map((a) => `<option>${esc(a)}</option>`).join('')}</select></div>
          <button class="btn-primary" type="submit">Request CCTV Quotation</button>
        </form>
        <div id="cctvRes" style="margin-top:12px"></div>
      </div>
    `;
    document.getElementById('cctvForm').onsubmit = async (e) => {
      e.preventDefault();
      const res = await submitEnquiry({
        enquiryType: 'CCTV',
        customerName: document.getElementById('cName').value,
        mobileNumber: document.getElementById('cPhone').value,
        village: document.getElementById('cVillage').value,
        title: document.getElementById('cPkg').value,
        detailsJson: JSON.stringify({ premises: document.getElementById('cPrem').value })
      });
      document.getElementById('cctvRes').innerHTML = `<div class="card"><strong>Ref: ${esc(res.referenceId)}</strong><p>${esc(res.message)}</p></div>`;
    };
  } else if (state.tab === 'digital') {
    root.innerHTML = `
      <div class="card">
        <h2>Mobile App & Website Development Enquiry</h2>
        <form id="digForm">
          <div class="form-group"><label>Service Type</label><select id="dType"><option value="MOBILE_APP">Mobile App Development (Android / iOS)</option><option value="WEBSITE">Website Development (Business / School / E-Commerce)</option></select></div>
          <div class="form-group"><label>Business / Organization & Purpose *</label><input id="dBiz" required /></div>
          <div class="form-group"><label>Your Name *</label><input id="dName" required /></div>
          <div class="form-group"><label>Mobile Number *</label><input id="dPhone" required /></div>
          <button class="btn-primary" type="submit">Submit Project Enquiry</button>
        </form>
        <div id="digRes" style="margin-top:12px"></div>
      </div>
    `;
    document.getElementById('digForm').onsubmit = async (e) => {
      e.preventDefault();
      const res = await submitEnquiry({
        enquiryType: document.getElementById('dType').value,
        customerName: document.getElementById('dName').value,
        mobileNumber: document.getElementById('dPhone').value,
        village: 'Gokak Town',
        title: document.getElementById('dBiz').value,
        detailsJson: '{}'
      });
      document.getElementById('digRes').innerHTML = `<div class="card"><strong>Ref: ${esc(res.referenceId)}</strong><p>${esc(res.message)}</p></div>`;
    };
  } else if (state.tab === 'updates') {
    root.innerHTML = `
      <h2>Technology Update Centre</h2>
      <div class="grid-3">
        ${state.techUpdates.map((u) => `
          <div class="card">
            <span class="tag">${esc(u.topic)}</span>
            <h3>${esc(u.headlineEn)}</h3>
            <p>${esc(u.summaryEn)}</p>
            <p class="muted">Source: ${esc(u.sourceName)} • ${esc(u.publishedDate)}</p>
          </div>
        `).join('')}
      </div>
    `;
  } else if (state.tab === 'admin') {
    root.innerHTML = `
      <div class="card">
        <h2>CYBERTECH Admin Dashboard</h2>
        <div class="form-group">
          <label>Cloudflare Workers API Base URL</label>
          <input id="admApiBase" value="${esc(API_BASE)}" placeholder="https://cybertech-gokak-api.your-subdomain.workers.dev" />
        </div>
        <button class="btn-outline" style="margin-bottom:16px" onclick="saveApiBase()">Save API Endpoint</button>
        <form id="admLoginForm">
          <div class="form-group"><label>Admin Username</label><input id="admUser" required /></div>
          <div class="form-group"><label>Admin Password</label><input id="admPass" type="password" required /></div>
          <button class="btn-primary" type="submit">Sign In to Admin API</button>
        </form>
        <div id="admStatus" style="margin-top:12px"></div>
      </div>
    `;
    document.getElementById('admLoginForm').onsubmit = async (e) => {
      e.preventDefault();
      const base = localStorage.getItem('cybertech_api_base') || '';
      if (!base) { alert('Save your Cloudflare Workers API Base URL first.'); return; }
      const r = await fetch(`${base}/api/admin/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username: document.getElementById('admUser').value, password: document.getElementById('admPass').value })
      });
      const d = await r.json();
      if (r.ok && d.token) {
        state.adminToken = d.token;
        sessionStorage.setItem('cybertech_admin_token', d.token);
        const ar = await fetch(`${base}/api/admin/analytics`, { headers: { Authorization: `Bearer ${d.token}` } });
        const stats = await ar.json();
        document.getElementById('admStatus').innerHTML = `<div class="card"><strong>Signed in as ${esc(d.username)} (${esc(d.role)})</strong><p>Total Enquiries: ${esc(stats.newEnquiries)} • Open Tickets: ${esc(stats.openServiceTickets)} • Pending Quotes: ${esc(stats.pendingQuotations)}</p></div>`;
      } else {
        document.getElementById('admStatus').innerHTML = `<p style="color:#dc2626">${esc(d.message || 'Login failed')}</p>`;
      }
    };
  }
}

window.switchTab = (tab) => { state.tab = tab; render(); };
window.saveApiBase = () => {
  const val = document.getElementById('admApiBase').value.trim().replace(/\/$/, '');
  localStorage.setItem('cybertech_api_base', val);
  location.reload();
};
window.quickProductEnquiry = async (productName) => {
  const name = prompt(`Enquire about ${productName} — Enter your name:`);
  if (!name) return;
  const phone = prompt('Enter your 10-digit mobile number:');
  if (!phone) return;
  const res = await submitEnquiry({ enquiryType: 'PRODUCT', customerName: name, mobileNumber: phone, village: 'Gokak Town', title: productName, detailsJson: '{}' });
  alert(`Ref: ${res.referenceId || 'Local'}\n${res.message}`);
};

document.querySelectorAll('.nav-tab').forEach((btn) => {
  btn.addEventListener('click', () => { state.tab = btn.dataset.tab; render(); });
});
document.getElementById('btnToggleLang').addEventListener('click', () => {
  state.lang = state.lang === 'en' ? 'kn' : 'en';
  localStorage.setItem('cybertech_lang', state.lang);
  render();
});
document.getElementById('btnToggleMode').addEventListener('click', () => {
  state.mode = state.mode === 'simple' ? 'technical' : 'simple';
  localStorage.setItem('cybertech_mode', state.mode);
  render();
});

// PWA Service Worker & Install Prompt
if ('serviceWorker' in navigator) {
  navigator.serviceWorker.register('/sw.js').catch(() => {});
}
let deferredPrompt = null;
window.addEventListener('beforeinstallprompt', (e) => {
  e.preventDefault();
  deferredPrompt = e;
  const btn = document.getElementById('btnInstallPwa');
  btn.classList.remove('hidden');
  btn.onclick = async () => {
    if (deferredPrompt) {
      deferredPrompt.prompt();
      deferredPrompt = null;
      btn.classList.add('hidden');
    }
  };
});

updateFloatingContacts();
render();
bootstrap();
