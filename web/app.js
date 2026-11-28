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


async function adminApi(path, options = {}) {
  const base = (localStorage.getItem('cybertech_api_base') || '').replace(/\/$/, '');
  if (!base) throw new Error('Set the Cloudflare Worker API URL first.');
  const response = await fetch(base + path, {
    ...options,
    headers: { 'Content-Type': 'application/json', Authorization: 'Bearer ' + state.adminToken, ...(options.headers || {}) }
  });
  const data = await response.json().catch(() => ({}));
  if (response.status === 401) {
    state.adminToken = ''; sessionStorage.removeItem('cybertech_admin_token');
    throw new Error('Your admin session expired. Please sign in again.');
  }
  if (!response.ok) throw new Error(data.error || data.message || 'Request failed (' + response.status + ')');
  return data;
}

async function adminLogin(event) {
  event.preventDefault();
  const base = (localStorage.getItem('cybertech_api_base') || '').replace(/\/$/, '');
  const error = document.getElementById('admLoginError');
  if (!base) { error.textContent = 'Save your Cloudflare Worker API URL first.'; return; }
  const button = event.submitter; if (button) button.disabled = true;
  try {
    const response = await fetch(base + '/api/admin/login', {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: document.getElementById('admUser').value.trim(), password: document.getElementById('admPass').value })
    });
    const data = await response.json();
    if (!response.ok || !data.token) throw new Error(data.message || data.error || 'Login failed.');
    state.adminToken = data.token; sessionStorage.setItem('cybertech_admin_token', data.token);
    renderAdminDashboard();
  } catch (err) { error.textContent = err.message; }
  finally { if (button) button.disabled = false; }
}

async function renderAdminDashboard(section = 'overview') {
  const mount = document.getElementById('adminMount'); if (!mount) return;
  mount.innerHTML = '<div class="card">Loading secure dashboard…</div>';
  try {
    const [stats, products, enquiries, tickets, settings, techUpdates] = await Promise.all([
      adminApi('/api/admin/analytics'), adminApi('/api/admin/products'),
      adminApi('/api/admin/enquiries'), adminApi('/api/admin/tickets'),
      adminApi('/api/admin/settings'), adminApi('/api/admin/tech-updates')
    ]);
    state.adminData = { stats, products, enquiries, tickets, settings, techUpdates };
    const nav = [['overview','Overview'],['products','Products'],['enquiries','Enquiries'],['tickets','Service Tickets'],['tech-updates','Tech Updates'],['settings','Business Settings']];
    mount.innerHTML = `
      <div class="admin-topline"><div><strong>Signed in securely</strong><span class="admin-live">● Connected</span></div><button class="btn-outline" onclick="adminLogout()">Sign out</button></div>
      <nav class="admin-nav">${nav.map(([id,label]) => `<button class="admin-nav-btn ${section===id?'active':''}" onclick="renderAdminSection('${id}')">${label}</button>`).join('')}</nav>
      <div id="adminSection"></div>`;
    renderAdminSection(section);
  } catch (err) {
    mount.innerHTML = '<div class="card"><h2>Dashboard unavailable</h2><p class="admin-error">' + esc(err.message) + '</p><button class="btn-primary" onclick="renderAdminDashboard()">Retry</button><button class="btn-outline" onclick="adminLogout()">Sign out</button></div>';
  }
}

window.renderAdminSection = (section) => {
  const d = state.adminData || {}, host = document.getElementById('adminSection'); if (!host) return;
  document.querySelectorAll('.admin-nav-btn').forEach((b) => b.classList.toggle('active', b.textContent.toLowerCase().replace(' ','') === section.replace(' ','') || b.getAttribute('onclick').includes("'" + section + "'")));
  if (section === 'overview') {
    const cards = [['New Enquiries',d.stats?.newEnquiries],['Open Service Tickets',d.stats?.openServiceTickets],['Pending Quotations',d.stats?.pendingQuotations],['Jobs In Progress',d.stats?.jobsInProgress],['Completed Jobs',d.stats?.completedJobs],['Product Enquiries',d.stats?.productEnquiries],['Digital Leads',d.stats?.digitalDevLeads]];
    host.innerHTML = '<div class="admin-kpis">' + cards.map(([label,value]) => '<article class="admin-kpi"><span>' + esc(label) + '</span><strong>' + esc(value ?? 0) + '</strong></article>').join('') + '</div><div class="admin-two-col"><article class="card"><h3>Recent enquiries</h3>' + (d.enquiries||[]).slice(0,5).map(e=>'<p class="admin-list-row"><strong>'+esc(e.customerName)+'</strong><span>'+esc(e.title)+'</span><small>'+esc(e.referenceId)+'</small></p>').join('') + '</article><article class="card"><h3>Latest service tickets</h3>' + (d.tickets||[]).slice(0,5).map(t=>'<p class="admin-list-row"><strong>'+esc(t.referenceId)+'</strong><span>'+esc(t.problemTitle)+'</span><small>'+esc(t.customerName)+' · Stage '+esc(t.statusCode)+'/9</small></p>').join('') + '</article></div>';
  } else if (section === 'products') {
    host.innerHTML = '<div class="card"><div class="admin-section-head"><div><h2>Product catalogue</h2><p class="muted">Only publish prices and stock that CYBERTECH has verified.</p></div><button class="btn-primary" onclick="adminProductForm()">＋ Add product</button></div><div id="adminProductEditor"></div><div class="admin-table-wrap"><table class="admin-table"><thead><tr><th>Product</th><th>Category</th><th>Price</th><th>Availability</th><th>Action</th></tr></thead><tbody>' + (d.products||[]).map(p=>'<tr><td><strong>'+esc(p.name)+'</strong><small>'+esc(p.brand||'')+' · '+esc(p.model||'')+'</small></td><td>'+esc(p.categoryId)+'</td><td>'+(p.priceInr?'₹'+esc(p.priceInr):'On enquiry')+'</td><td>'+esc(p.availabilityStatus)+'</td><td><button class="btn-small" onclick="adminProductForm(&quot;'+encodeURIComponent(p.id)+'&quot;)">Edit</button> <button class="btn-small danger" onclick="adminArchiveProduct(&quot;'+encodeURIComponent(p.id)+'&quot;)">Archive</button></td></tr>').join('') + '</tbody></table></div></div>';
  } else if (section === 'enquiries') {
    host.innerHTML = '<div class="card"><h2>Customer enquiries & follow-up</h2><div class="admin-table-wrap"><table class="admin-table"><thead><tr><th>Reference / Date</th><th>Customer</th><th>Request</th><th>Type</th><th>Follow-up status</th><th>Contact</th></tr></thead><tbody>' + (d.enquiries||[]).map(e=>'<tr><td><strong>'+esc(e.referenceId)+'</strong><small>'+esc(e.createdAt)+'</small></td><td>'+esc(e.customerName)+'<small>'+esc(e.village)+'</small></td><td>'+esc(e.title)+'</td><td>'+esc(e.enquiryType)+'</td><td><select id="enqStatus-'+esc(e.referenceId)+'">'+['NEW','CONTACTED','IN_PROGRESS','QUOTED','CLOSED'].map(x=>'<option value="'+x+'" '+(String(e.status).toUpperCase()===x?'selected':'')+'>'+x.replace('_',' ')+'</option>').join('')+'</select><button class="btn-small" onclick="adminUpdateEnquiry(&quot;'+esc(e.referenceId)+'&quot;)">Save</button></td><td><a href="tel:'+esc(e.mobileNumber)+'">Call '+esc(e.mobileNumber)+'</a></td></tr>').join('') + '</tbody></table></div></div>';
  } else if (section === 'tickets') {
    host.innerHTML = '<div class="card"><h2>Service centre operations</h2><p class="muted">A chargeable repair cannot enter stage 6 until customer approval is recorded.</p><div class="admin-table-wrap"><table class="admin-table"><thead><tr><th>Ticket / Customer</th><th>Device / Problem</th><th>Stage</th><th>Quotation</th><th>Manage</th></tr></thead><tbody>' + (d.tickets||[]).map(t=>'<tr><td><strong>'+esc(t.referenceId)+'</strong><small>'+esc(t.customerName)+' · '+esc(t.mobileNumber)+'</small></td><td>'+esc(t.deviceType)+'<small>'+esc(t.problemTitle)+'</small></td><td>'+esc(t.statusCode)+'/9 '+(t.customerApproved?'· Approved':'· Approval pending')+'</td><td>'+(t.quotationAmountInr?'₹'+esc(t.quotationAmountInr):'—')+'</td><td><button class="btn-small" onclick="adminTicketForm(\''+esc(t.referenceId)+'\')">Update</button></td></tr>').join('') + '</tbody></table></div><div id="adminTicketEditor"></div></div>';
  } else if (section === 'tech-updates') {
    host.innerHTML = '<div class="card"><div class="admin-section-head"><div><h2>Technology updates</h2><p class="muted">Publish only verified updates with a named source and India availability.</p></div><button class="btn-primary" onclick="adminTechUpdateForm()">＋ Create update</button></div><div id="adminTechEditor"></div><div class="admin-table-wrap"><table class="admin-table"><thead><tr><th>Date</th><th>Topic / Headline</th><th>Source</th><th>Publication</th><th>Action</th></tr></thead><tbody>'+(d.techUpdates||[]).map(u=>'<tr><td>'+esc(u.publishedDate)+'</td><td><strong>'+esc(u.topic)+'</strong><small>'+esc(u.headlineEn)+'</small></td><td>'+esc(u.sourceName)+'</td><td>'+(u.isPublished?'Published':'Draft')+'</td><td><button class="btn-small" onclick="adminTechUpdateForm(&quot;'+encodeURIComponent(u.id)+'&quot;)">Edit</button> <button class="btn-small danger" onclick="adminUnpublishTechUpdate(&quot;'+encodeURIComponent(u.id)+'&quot;)">Unpublish</button></td></tr>').join('')+'</tbody></table></div></div>';
  } else if (section === 'settings') {
    const x=d.settings||{};
    host.innerHTML = '<form class="card admin-settings" id="adminSettingsForm"><h2>Business contact settings</h2><p class="muted">These values feed the website contact actions when public settings are synchronized.</p>'+adminField('Business name','businessName',x.businessName)+adminField('Phone number','phoneNumber',x.phoneNumber,'tel')+adminField('WhatsApp number','whatsappNumber',x.whatsappNumber,'tel')+adminField('Email','email',x.email,'email')+adminField('Address (English)','addressEn',x.addressEn)+adminField('Address (Kannada)','addressKn',x.addressKn)+adminField('Working hours','workingHours',x.workingHours)+'<button class="btn-primary" type="submit">Save business settings</button><p id="adminSettingsMessage" role="status"></p></form>';
    document.getElementById('adminSettingsForm').onsubmit = async (e) => { e.preventDefault(); const body={}; new FormData(e.currentTarget).forEach((v,k)=>body[k]=v); try { await adminApi('/api/admin/settings',{method:'POST',body:JSON.stringify(body)}); d.settings=body; state.settings={...state.settings,...body}; updateFloatingContacts(); document.getElementById('adminSettingsMessage').textContent='Settings saved successfully. Public contact links are updated in this session.'; } catch(err){document.getElementById('adminSettingsMessage').textContent=err.message;} };
  }
};

function adminField(label,name,value,type='text') { return '<div class="form-group"><label>'+esc(label)+'</label><input name="'+name+'" type="'+type+'" value="'+esc(value||'')+'"></div>'; }
window.adminProductForm = (id='') => {
  const p=(state.adminData.products||[]).find(x=>x.id===id)||{};
  const host=document.getElementById('adminProductEditor'); if(!host)return;
  const categories=[['desktop','Desktop PCs'],['laptop','Laptops'],['components','Components'],['monitors','Monitors'],['peripherals','Keyboards & Mice'],['printers','Printers'],['storage','Storage & SSD'],['ram','RAM Upgrades'],['gpu','Graphics Cards'],['networking','Networking & Wi-Fi'],['cctv','CCTV Equipment'],['accessories','Accessories']];
  host.innerHTML='<form class="admin-editor" id="adminProductForm"><h3>'+(id?'Edit product':'Add product')+'</h3><input type="hidden" name="id" value="'+esc(p.id||'')+'"><div class="admin-form-grid">'+adminField('Product name (English)','name',p.name)+adminField('Product name (Kannada)','nameKn',p.nameKn)+adminField('Brand','brand',p.brand)+adminField('Model','model',p.model)+adminField('Price (INR)','priceInr',p.priceInr,'number')+adminField('Discount price (INR)','discountPriceInr',p.discountPriceInr,'number')+adminField('Availability','availabilityStatus',p.availabilityStatus||'Confirm with CYBERTECH')+adminField('Warranty','warrantyInfo',p.warrantyInfo||'Confirmed on quotation')+'</div><div class="form-group"><label>Product category</label><select name="categoryId">'+categories.map(([value,label])=>'<option value="'+value+'" '+((p.categoryId||'accessories')===value?'selected':'')+'>'+label+'</option>').join('')+'</select></div><div class="form-group"><label>Short description (English)</label><textarea name="simpleSummaryEn" rows="2">'+esc(p.simpleSummaryEn||'')+'</textarea></div><div class="form-group"><label>Short description (Kannada)</label><textarea name="simpleSummaryKn" rows="2">'+esc(p.simpleSummaryKn||'')+'</textarea></div><div class="form-group"><label>Specifications (JSON object)</label><textarea name="specsJson" rows="5" spellcheck="false">'+esc(JSON.stringify(p.specs||{},null,2))+'</textarea></div><label class="admin-check"><input type="checkbox" name="isEstimate" '+(p.isEstimate?'checked':'')+'> Price is an estimate</label> <label class="admin-check"><input type="checkbox" name="isFeatured" '+(p.isFeatured?'checked':'')+'> Featured product</label><p><button class="btn-primary" type="submit">Save product</button> <button class="btn-outline" type="button" onclick="document.getElementById(&quot;adminProductEditor&quot;).innerHTML=&quot;&quot;">Cancel</button></p><p id="adminProductMessage"></p></form>';
  document.getElementById('adminProductForm').onsubmit=async(e)=>{
    e.preventDefault();const form=e.currentTarget,body={};new FormData(form).forEach((v,k)=>body[k]=v);
    try{
      body.specs=JSON.parse(body.specsJson||'{}');
      if(!body.specs||typeof body.specs!=='object'||Array.isArray(body.specs))throw new Error('Specifications must be a JSON object.');
      delete body.specsJson;
      body.isEstimate=form.elements.isEstimate.checked;body.isFeatured=form.elements.isFeatured.checked;
      body.priceInr=body.priceInr===''?null:Number(body.priceInr);
      body.discountPriceInr=body.discountPriceInr===''?null:Number(body.discountPriceInr);
      await adminApi('/api/admin/products',{method:'POST',body:JSON.stringify(body)});
      await renderAdminDashboard('products');
    }catch(err){document.getElementById('adminProductMessage').textContent=err.message;}
  };
};
window.adminUpdateEnquiry=async(ref)=>{const field=document.getElementById('enqStatus-'+ref);if(!field)return;try{await adminApi('/api/admin/enquiries/'+encodeURIComponent(ref),{method:'PATCH',body:JSON.stringify({status:field.value})});const item=(state.adminData.enquiries||[]).find(x=>x.referenceId===ref);if(item)item.status=field.value;field.insertAdjacentHTML('afterend','<small class="admin-live">Saved</small>');}catch(err){alert(err.message);}};
window.adminTechUpdateForm = (id='') => {
  const u=(state.adminData.techUpdates||[]).find(x=>x.id===id)||{};
  const host=document.getElementById('adminTechEditor'); if(!host)return;
  host.innerHTML='<form class="admin-editor" id="adminTechForm"><h3>'+(id?'Edit technology update':'Create technology update')+'</h3><input type="hidden" name="id" value="'+esc(u.id||'')+'"><div class="admin-form-grid">'+adminField('Topic','topic',u.topic)+adminField('Headline (English)','headlineEn',u.headlineEn)+adminField('Headline (Kannada)','headlineKn',u.headlineKn)+adminField('Source name','sourceName',u.sourceName)+adminField('India availability','indiaAvailability',u.indiaAvailability)+adminField('Publish date','publishedDate',u.publishedDate||new Date().toISOString().slice(0,10),'date')+'</div><div class="form-group"><label>Summary (English)</label><textarea name="summaryEn" rows="3" required>'+esc(u.summaryEn||'')+'</textarea></div><div class="form-group"><label>Summary (Kannada)</label><textarea name="summaryKn" rows="3">'+esc(u.summaryKn||'')+'</textarea></div><div class="form-group"><label>Technical detail (English)</label><textarea name="technicalDetailEn" rows="5" required>'+esc(u.technicalDetailEn||'')+'</textarea></div><div class="form-group"><label>Website action</label><select name="linkedActionRoute">'+['products','services','cctv','digital','pcbuilder','home','updates'].map(x=>'<option value="'+x+'" '+((u.linkedActionRoute||'products')===x?'selected':'')+'>'+x+'</option>').join('')+'</select></div><label class="admin-check"><input type="checkbox" name="isPublished" '+(u.isPublished?'checked':'')+'> Publish this update publicly</label><p><button class="btn-primary" type="submit">Save update</button> <button class="btn-outline" type="button" onclick="document.getElementById(&quot;adminTechEditor&quot;).innerHTML=&quot;&quot;">Cancel</button></p><p id="adminTechMessage"></p></form>';
  document.getElementById('adminTechForm').onsubmit=async(e)=>{e.preventDefault();const form=e.currentTarget,body={};new FormData(form).forEach((v,k)=>body[k]=v);body.isPublished=form.elements.isPublished.checked;try{await adminApi('/api/admin/tech-updates',{method:'POST',body:JSON.stringify(body)});await renderAdminDashboard('tech-updates');}catch(err){document.getElementById('adminTechMessage').textContent=err.message;}};
};
window.adminUnpublishTechUpdate=async(id)=>{if(!confirm('Unpublish this update from the public website?'))return;try{await adminApi('/api/admin/tech-updates/'+encodeURIComponent(id),{method:'DELETE'});await renderAdminDashboard('tech-updates');}catch(err){alert(err.message);}};
window.adminArchiveProduct=async(id)=>{if(!confirm('Archive this product from the public catalogue?'))return;try{await adminApi('/api/admin/products/'+encodeURIComponent(id),{method:'DELETE'});await renderAdminDashboard('products');}catch(err){alert(err.message);}};
window.adminTicketForm=(ref)=>{const t=(state.adminData.tickets||[]).find(x=>x.referenceId===ref);const host=document.getElementById('adminTicketEditor');if(!t||!host)return;host.innerHTML='<form class="admin-editor" id="adminTicketForm"><h3>Update '+esc(ref)+'</h3><div class="admin-form-grid"><div class="form-group"><label>Status stage (1–9)</label><select name="statusCode">'+Array.from({length:9},(_,i)=>'<option value="'+(i+1)+'" '+(t.statusCode===i+1?'selected':'')+'>'+(i+1)+'</option>').join('')+'</select></div>'+adminField('Quotation amount (INR)','quotationAmountInr',t.quotationAmountInr,'number')+adminField('Diagnosis notes','diagnosisNotes',t.diagnosisNotes)+adminField('Completed work','completedWorkNotes',t.completedWorkNotes)+adminField('Warranty notes','warrantyNotes',t.warrantyNotes)+'</div><p>Customer approval: <strong>'+(t.customerApproved?'Recorded':'Not recorded')+'</strong></p><button class="btn-primary" type="submit">Save ticket update</button><p id="adminTicketMessage"></p></form>';document.getElementById('adminTicketForm').onsubmit=async(e)=>{e.preventDefault();const body={};new FormData(e.currentTarget).forEach((v,k)=>body[k]=v);body.statusCode=Number(body.statusCode);body.quotationAmountInr=body.quotationAmountInr===''?null:Number(body.quotationAmountInr);try{await adminApi('/api/admin/tickets/'+encodeURIComponent(ref),{method:'PATCH',body:JSON.stringify(body)});await renderAdminDashboard('tickets');}catch(err){document.getElementById('adminTicketMessage').textContent=err.message;}};};
window.adminLogout=async()=>{try{await adminApi('/api/admin/logout',{method:'POST'});}catch{}state.adminToken='';sessionStorage.removeItem('cybertech_admin_token');state.adminData=null;render();};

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
          <p class="muted">Enter the Ticket Reference ID and six-digit verification PIN provided when the service was booked.</p>
          <form id="trackForm">
            <div class="form-group"><label>Ticket Reference ID</label><input id="trkRef" placeholder="CTG-SRV-2026-00001" required /></div>
            <div class="form-group"><label>Six-digit verification PIN</label><input id="trkCode" inputmode="numeric" maxlength="6" pattern="[0-9]{6}" autocomplete="one-time-code" required /></div>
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
      <section class="admin-shell">
        <div class="admin-heading">
          <div><span class="tag">SECURE CONTROL CENTRE</span><h1>CYBERTECH Admin</h1><p class="muted">Manage your store, customers and service operations.</p></div>
          <div class="admin-api"><label for="admApiBase">Cloudflare Worker API URL</label><div class="admin-api-row"><input id="admApiBase" value="${esc(localStorage.getItem('cybertech_api_base') || '')}" placeholder="https://your-worker.workers.dev"><button class="btn-outline" onclick="saveApiBase()">Save URL</button></div></div>
        </div>
        <div id="adminMount"><div class="card"><h2>Admin sign in</h2><form id="admLoginForm"><div class="form-group"><label>Username</label><input id="admUser" autocomplete="username" required></div><div class="form-group"><label>Password</label><input id="admPass" type="password" autocomplete="current-password" required></div><button class="btn-primary" type="submit">Sign in securely</button></form><p id="admLoginError" class="admin-error" role="alert"></p></div></div>
      </section>`;
    document.getElementById('admLoginForm').onsubmit = adminLogin;
    if (state.adminToken) renderAdminDashboard();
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
