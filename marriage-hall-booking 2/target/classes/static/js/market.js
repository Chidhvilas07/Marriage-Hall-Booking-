(() => {
  'use strict';
  const API = '/api/v1/halls';
  const $ = (id) => document.getElementById(id);
  const money = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 });
  const esc = (v) => String(v ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  const fmtDate = (iso) => new Date(iso + 'T00:00:00').toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
  const tomorrow = () => { const d = new Date(); d.setDate(d.getDate() + 1); return d.toISOString().slice(0, 10); };
  const palettes = [['#12343b', '#2c6a75'], ['#5a2a3c', '#a4506b'], ['#3b3a12', '#8a8a2c'], ['#1f3b2c', '#3f8a63'], ['#2c2a52', '#5b58a8'], ['#4a2c12', '#a8692c']];

  const hallModal = new bootstrap.Modal($('hallModal'));
  const hostModal = new bootstrap.Modal($('hostModal'));
  let halls = [];
  let searchDate = '';
  let searchGuests = '';

  function toast(message, type = 'success') {
    const el = document.createElement('div');
    el.className = `toast align-items-center text-bg-${type} border-0`;
    el.setAttribute('role', 'alert');
    el.innerHTML = `<div class="d-flex"><div class="toast-body">${esc(message)}</div><button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button></div>`;
    $('toasts').appendChild(el);
    el.addEventListener('hidden.bs.toast', () => el.remove());
    new bootstrap.Toast(el, { delay: 4000 }).show();
  }

  async function api(path = '', options = {}) {
    const res = await fetch(API + path, { headers: { 'Content-Type': 'application/json' }, ...options });
    if (res.status === 204) return null;
    let data = null;
    try { data = await res.json(); } catch (_) { /* empty */ }
    if (!res.ok) throw new Error((data && data.message) || `Request failed (${res.status})`);
    return data;
  }

  function imageStyle(h) {
    const [a, b] = palettes[h.hallId % palettes.length];
    const grad = `linear-gradient(135deg, ${a}, ${b})`;
    if (h.imageUrl && /^https?:\/\//i.test(h.imageUrl)) {
      const u = encodeURI(h.imageUrl).replace(/'/g, '%27').replace(/"/g, '%22');
      return `background-image: url('${u}'), ${grad}`;
    }
    return `background-image: ${grad}`;
  }
  const chips = (h, max = 99) => (h.amenities || '').split(',').map((s) => s.trim()).filter(Boolean)
    .slice(0, max).map((a) => `<span class="chip">${esc(a)}</span>`).join('');

  // ---------- browse ----------
  function renderGrid() {
    $('grid').innerHTML = halls.map((h) => `
      <div class="col-12 col-md-6 col-xl-4">
        <article class="hall-card" data-id="${h.hallId}" tabindex="0" role="button" aria-label="View ${esc(h.name)}">
          <div class="hall-img" style="${imageStyle(h)}"><i class="bi bi-buildings"></i></div>
          <div class="hall-body">
            <h3 class="hall-name">${esc(h.name)}</h3>
            <div class="hall-meta"><i class="bi bi-geo-alt me-1"></i>${esc(h.city)} · <i class="bi bi-people me-1"></i>up to ${h.capacity} guests</div>
            <div>${chips(h, 4)}</div>
            <div class="hall-foot"><span class="price">${money.format(h.pricePerDay)} <small>/ day</small></span>
              <span class="text-muted small">View &amp; book <i class="bi bi-arrow-right"></i></span></div>
          </div>
        </article>
      </div>`).join('');
    $('empty').hidden = halls.length > 0;
    $('resultsTitle').textContent = halls.length ? `${halls.length} hall${halls.length === 1 ? '' : 's'} available` : 'Available halls';
  }

  async function search() {
    const p = new URLSearchParams();
    const add = (k, v) => { if (v !== '' && v != null) p.set(k, v); };
    add('keyword', $('fKeyword').value.trim());
    add('city', $('fCity').value);
    add('date', $('fDate').value);
    add('minCapacity', $('fGuests').value);
    add('maxPrice', $('fPrice').value);
    searchDate = $('fDate').value;
    searchGuests = $('fGuests').value;
    $('btnReset').hidden = ![...p.keys()].length;
    try {
      halls = await api(p.toString() ? `?${p}` : '');
      renderGrid();
    } catch (e) { toast(e.message, 'danger'); }
  }

  async function loadCities() {
    try {
      const cities = await api('/cities');
      const cur = $('fCity').value;
      $('fCity').innerHTML = '<option value="">Any city</option>' + cities.map((c) => `<option>${esc(c)}</option>`).join('');
      $('fCity').value = cur;
    } catch (_) { /* optional */ }
  }

  $('searchForm').addEventListener('submit', (e) => { e.preventDefault(); search(); });
  $('btnReset').addEventListener('click', () => { $('searchForm').reset(); search(); });
  $('fDate').min = tomorrow();

  // ---------- hall details + booking ----------
  async function openHall(id) {
    const h = halls.find((x) => x.hallId === id);
    if (!h) return;
    $('hallTitle').textContent = h.name;
    $('hallBody').innerHTML = `
      <div class="row g-4">
        <div class="col-lg-7">
          <div class="detail-img" style="${imageStyle(h)}"><i class="bi bi-buildings"></i></div>
          <h3 class="h5 mt-3 mb-1">${esc(h.name)}</h3>
          <p class="text-muted mb-2"><i class="bi bi-geo-alt me-1"></i>${esc(h.address)}, ${esc(h.city)} · <i class="bi bi-people me-1"></i>up to ${h.capacity} guests</p>
          <div class="mb-3">${chips(h)}</div>
          <p>${esc(h.description || 'No description provided.')}</p>
          <p class="mb-1"><strong>Hosted by ${esc(h.ownerName)}</strong></p>
          <p class="text-muted mb-3"><i class="bi bi-telephone me-1"></i>${esc(h.ownerPhone)}</p>
          <div class="busy-list" id="busyList"></div>
        </div>
        <div class="col-lg-5">
          <form class="book-box" id="bookForm" novalidate>
            <div class="price mb-3">${money.format(h.pricePerDay)} <small>/ day</small></div>
            <div class="alert alert-danger d-none" id="bookAlert" role="alert"></div>
            <div class="mb-2"><label class="form-label" for="bName">Your name</label><input class="form-control" id="bName" maxlength="100" required><div class="invalid-feedback">Enter your name.</div></div>
            <div class="mb-2"><label class="form-label" for="bPhone">Phone</label><input class="form-control" id="bPhone" maxlength="20" required pattern="[0-9+\\- ]{7,20}"><div class="invalid-feedback">Enter a valid phone number.</div></div>
            <div class="mb-2"><label class="form-label" for="bDate">Event date</label><input type="date" class="form-control" id="bDate" min="${tomorrow()}" required><div class="invalid-feedback" id="bDateMsg">Pick a free date after today.</div></div>
            <div class="mb-3"><label class="form-label" for="bGuests">Guests (max ${h.capacity})</label><input type="number" class="form-control" id="bGuests" min="1" max="${h.capacity}" required><div class="invalid-feedback">Enter 1 to ${h.capacity} guests.</div></div>
            <div class="d-flex justify-content-between mb-3"><span>Total</span><strong id="bTotal">${money.format(h.pricePerDay)}</strong></div>
            <button class="btn btn-gold w-100 btn-lg" type="submit" id="bSubmit">Book now</button>
            <p class="small text-muted mt-2 mb-0">Instant booking. Pay the host directly at the venue.</p>
          </form>
        </div>
      </div>`;
    if (searchDate) $('bDate').value = searchDate;
    if (searchGuests) $('bGuests').value = Math.min(Number(searchGuests), h.capacity);
    hallModal.show();

    let booked = [];
    try {
      booked = await api(`/${id}/booked-dates`);
      $('busyList').innerHTML = booked.length
        ? `<i class="bi bi-calendar-x me-1"></i>Already booked: ${booked.slice(0, 8).map(fmtDate).join(', ')}${booked.length > 8 ? '…' : ''}` : '';
    } catch (_) { /* non-critical */ }

    const dateInput = $('bDate');
    const checkDate = () => {
      const v = dateInput.value;
      if (v && booked.includes(v)) { dateInput.setCustomValidity('booked'); $('bDateMsg').textContent = 'This date is already booked.'; }
      else { dateInput.setCustomValidity(''); $('bDateMsg').textContent = 'Pick a free date after today.'; }
    };
    dateInput.addEventListener('change', checkDate);
    checkDate();

    $('bookForm').addEventListener('submit', async (e) => {
      e.preventDefault();
      const form = e.target;
      checkDate();
      form.classList.add('was-validated');
      if (!form.checkValidity()) return;
      $('bookAlert').classList.add('d-none');
      $('bSubmit').disabled = true;
      try {
        const b = await api(`/${id}/book`, { method: 'POST', body: JSON.stringify({
          customerName: $('bName').value.trim(), customerPhone: $('bPhone').value.trim(),
          eventDate: $('bDate').value, guests: Number($('bGuests').value) }) });
        $('hallBody').innerHTML = `<div class="confirm"><i class="bi bi-check-circle-fill"></i>
          <h3 class="h4 mt-3">Booking confirmed</h3>
          <p class="mb-1"><strong>${esc(b.hallName)}</strong> on ${fmtDate(b.eventDate)}</p>
          <p class="text-muted">Booking ID #${b.bookingId} · ${money.format(b.rentAmount)}. The host, ${esc(h.ownerName)}, can be reached at ${esc(h.ownerPhone)}.</p>
          <button class="btn btn-ink" data-bs-dismiss="modal">Done</button></div>`;
        search();
      } catch (err) {
        $('bookAlert').textContent = err.message;
        $('bookAlert').classList.remove('d-none');
        $('bSubmit').disabled = false;
      }
    });
  }

  const cardOf = (e) => e.target.closest('.hall-card');
  $('grid').addEventListener('click', (e) => { const c = cardOf(e); if (c) openHall(Number(c.dataset.id)); });
  $('grid').addEventListener('keydown', (e) => { if (e.key === 'Enter' || e.key === ' ') { const c = cardOf(e); if (c) { e.preventDefault(); openHall(Number(c.dataset.id)); } } });

  // ---------- list your hall ----------
  $('btnHost').addEventListener('click', () => {
    $('hostForm').reset();
    $('hostForm').classList.remove('was-validated');
    $('hostAlert').classList.add('d-none');
    hostModal.show();
  });

  $('hostForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const form = e.target;
    form.classList.add('was-validated');
    ['hName', 'hCity', 'hAddress', 'hOwner'].forEach((id) => $(id).setCustomValidity($(id).value.trim() ? '' : 'required'));
    if (!form.checkValidity()) return;
    $('hostAlert').classList.add('d-none');
    $('hSave').disabled = true;
    try {
      await api('', { method: 'POST', body: JSON.stringify({
        name: $('hName').value.trim(), city: $('hCity').value.trim(), address: $('hAddress').value.trim(),
        capacity: Number($('hCapacity').value), pricePerDay: Number($('hPrice').value),
        amenities: $('hAmenities').value.trim(), description: $('hDesc').value.trim(), imageUrl: $('hImage').value.trim(),
        ownerName: $('hOwner').value.trim(), ownerPhone: $('hPhone').value.trim() }) });
      hostModal.hide();
      toast('Your hall is now listed.');
      await loadCities();
      search();
    } catch (err) {
      $('hostAlert').textContent = err.message;
      $('hostAlert').classList.remove('d-none');
    } finally { $('hSave').disabled = false; }
  });

  loadCities();
  search();
})();
