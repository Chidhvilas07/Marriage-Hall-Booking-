(() => {
  'use strict';
  const API = '/api/v1/hallbookings';
  const $ = (id) => document.getElementById(id);
  const money = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 });

  let rows = [];          // rows currently shown (all bookings or a report result)
  let reportLabel = null; // title of active report, null = all bookings
  let pendingDeleteId = null;

  const bookingModal = new bootstrap.Modal($('bookingModal'));
  const deleteModal = new bootstrap.Modal($('deleteModal'));

  // ---------- helpers ----------
  const esc = (v) => String(v ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  const fmtDate = (iso) => new Date(iso + 'T00:00:00').toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
  const tomorrow = () => { const d = new Date(); d.setDate(d.getDate() + 1); return d.toISOString().slice(0, 10); };

  function toast(message, type = 'success') {
    const el = document.createElement('div');
    el.className = `toast align-items-center text-bg-${type} border-0`;
    el.setAttribute('role', 'alert');
    el.innerHTML = `<div class="d-flex"><div class="toast-body">${esc(message)}</div>
      <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button></div>`;
    $('toasts').appendChild(el);
    const t = new bootstrap.Toast(el, { delay: 4000 });
    el.addEventListener('hidden.bs.toast', () => el.remove());
    t.show();
  }

  // Calls the API; handles 204 and JSON error bodies safely.
  async function api(path = '', options = {}) {
    const res = await fetch(API + path, { headers: { 'Content-Type': 'application/json' }, ...options });
    if (res.status === 204) return null;
    let data = null;
    try { data = await res.json(); } catch (_) { /* empty body */ }
    if (!res.ok) {
      const err = new Error((data && data.message) || `Request failed (${res.status})`);
      err.fieldErrors = data && data.fieldErrors;
      throw err;
    }
    return data;
  }

  // ---------- rendering ----------
  function render() {
    const q = $('search').value.trim().toLowerCase();
    const shown = rows
      .filter((r) => !q || r.customerName.toLowerCase().includes(q) || r.hallName.toLowerCase().includes(q))
      .sort((a, b) => a.eventDate.localeCompare(b.eventDate));

    $('tableTitle').textContent = reportLabel || 'All bookings';
    $('tableCount').textContent = `${shown.length} booking${shown.length === 1 ? '' : 's'}`;
    $('btnClear').hidden = !reportLabel;
    $('empty').hidden = shown.length > 0;
    $('table').hidden = shown.length === 0;

    $('tbody').innerHTML = shown.map((r) => `
      <tr>
        <td class="cell-id">#${r.bookingId}</td>
        <td>${esc(r.customerName)}</td>
        <td class="cell-hall">${esc(r.hallName)}</td>
        <td>${fmtDate(r.eventDate)}</td>
        <td class="cell-num">${r.hallCapacity}</td>
        <td class="cell-num">${money.format(r.rentAmount)}</td>
        <td><span class="badge-status badge-${esc(r.bookingStatus.toLowerCase())}">${esc(r.bookingStatus.charAt(0) + r.bookingStatus.slice(1).toLowerCase())}</span></td>
        <td class="text-end text-nowrap">
          <button class="btn btn-outline-ink btn-sm action-btn" data-act="edit" data-id="${r.bookingId}" title="Edit booking" aria-label="Edit booking ${r.bookingId}"><i class="bi bi-pencil"></i></button>
          <button class="btn btn-outline-danger btn-sm action-btn" data-act="delete" data-id="${r.bookingId}" title="Delete booking" aria-label="Delete booking ${r.bookingId}"><i class="bi bi-trash"></i></button>
        </td>
      </tr>`).join('');
  }

  async function loadSummary() {
    try {
      const s = await api('/reports/summary');
      $('sTotal').textContent = s.total;
      $('sConfirmed').textContent = s.confirmed;
      $('sPending').textContent = s.pending;
      $('sRevenue').textContent = money.format(s.confirmedRevenue);
    } catch (e) { /* summary is non-critical */ }
  }

  async function loadAll() {
    try {
      rows = await api();
      reportLabel = null;
      render();
      loadSummary();
    } catch (e) { toast(`Could not load bookings: ${e.message}`, 'danger'); }
  }

  // ---------- reports ----------
  async function runReport(path, params, label, form) {
    form.classList.add('was-validated');
    if (!form.checkValidity()) return;
    try {
      rows = await api(`/reports/${path}?${new URLSearchParams(params)}`);
      reportLabel = label;
      render();
    } catch (e) { toast(e.message, 'danger'); }
  }

  $('formDates').addEventListener('submit', (e) => {
    e.preventDefault();
    const start = $('rStart').value, end = $('rEnd').value;
    if (start && end && start > end) return toast('The “From” date must be on or before the “To” date.', 'warning');
    runReport('dates', { start, end }, `Bookings from ${start ? fmtDate(start) : ''} to ${end ? fmtDate(end) : ''}`, e.target);
  });
  $('formCapacity').addEventListener('submit', (e) => {
    e.preventDefault();
    const minCapacity = $('rCap').value;
    runReport('capacity', { minCapacity }, `Halls seating at least ${minCapacity} guests`, e.target);
  });
  $('formStatus').addEventListener('submit', (e) => {
    e.preventDefault();
    const status = $('rStatus').value;
    runReport('status', { status }, `${status.charAt(0) + status.slice(1).toLowerCase()} bookings`, e.target);
  });
  $('btnClear').addEventListener('click', () => {
    ['formDates', 'formCapacity', 'formStatus'].forEach((id) => { $(id).reset(); $(id).classList.remove('was-validated'); });
    loadAll();
  });
  $('search').addEventListener('input', render);

  // ---------- create / edit ----------
  function openForm(booking) {
    const form = $('bookingForm');
    form.reset();
    form.classList.remove('was-validated');
    $('formAlert').classList.add('d-none');
    $('eventDate').min = tomorrow();
    $('modalTitle').textContent = booking ? `Edit booking #${booking.bookingId}` : 'New booking';
    $('bookingId').value = booking ? booking.bookingId : '';
    if (booking) {
      ['customerName', 'hallName', 'eventDate', 'hallCapacity', 'rentAmount', 'bookingStatus']
        .forEach((f) => { $(f).value = booking[f]; });
    }
    bookingModal.show();
  }

  $('btnNew').addEventListener('click', () => openForm(null));
  $('btnEmptyNew').addEventListener('click', () => openForm(null));

  $('bookingForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const form = e.target;
    const alertBox = $('formAlert');
    alertBox.classList.add('d-none');
    form.classList.add('was-validated');

    const payload = {
      customerName: $('customerName').value.trim(),
      hallName: $('hallName').value.trim(),
      eventDate: $('eventDate').value,
      hallCapacity: Number($('hallCapacity').value),
      rentAmount: Number($('rentAmount').value),
      bookingStatus: $('bookingStatus').value
    };
    if (!payload.customerName) $('customerName').setCustomValidity('required'); else $('customerName').setCustomValidity('');
    if (!payload.hallName) $('hallName').setCustomValidity('required'); else $('hallName').setCustomValidity('');
    if (payload.eventDate && payload.eventDate < tomorrow()) $('eventDate').setCustomValidity('past'); else $('eventDate').setCustomValidity('');
    if (!form.checkValidity() || payload.hallCapacity <= 50 || payload.rentAmount <= 0) return;

    const id = $('bookingId').value;
    $('btnSave').disabled = true;
    try {
      await api(id ? `/${id}` : '', { method: id ? 'PUT' : 'POST', body: JSON.stringify(payload) });
      bookingModal.hide();
      toast(id ? 'Booking updated.' : 'Booking created.');
      await loadAll();
    } catch (err) {
      alertBox.textContent = err.message;
      alertBox.classList.remove('d-none');
    } finally {
      $('btnSave').disabled = false;
    }
  });

  // ---------- table actions ----------
  $('tbody').addEventListener('click', (e) => {
    const btn = e.target.closest('button[data-act]');
    if (!btn) return;
    const id = Number(btn.dataset.id);
    const booking = rows.find((r) => r.bookingId === id);
    if (!booking) return;
    if (btn.dataset.act === 'edit') {
      openForm(booking);
    } else {
      pendingDeleteId = id;
      $('deleteText').textContent = `${booking.customerName}’s booking of ${booking.hallName} on ${fmtDate(booking.eventDate)} will be removed permanently.`;
      deleteModal.show();
    }
  });

  $('btnConfirmDelete').addEventListener('click', async () => {
    if (pendingDeleteId == null) return;
    try {
      await api(`/${pendingDeleteId}`, { method: 'DELETE' });
      deleteModal.hide();
      toast('Booking deleted.');
      await loadAll();
    } catch (err) {
      toast(err.message, 'danger');
    } finally {
      pendingDeleteId = null;
    }
  });

  loadAll();
})();
