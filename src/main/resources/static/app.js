const $ = (selector) => document.querySelector(selector);
const rupees = (n) => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(n);
const today = () => new Date().toLocaleDateString('en-CA'); // yyyy-mm-dd in local time
const title = (s) => s.charAt(0) + s.slice(1).toLowerCase();
let crops = [];

async function api(url, method = 'GET', body) {
  let response;
  try {
    response = await fetch(url, {
      method,
      headers: body ? { 'Content-Type': 'application/json' } : {},
      body: body ? JSON.stringify(body) : undefined
    });
  } catch {
    throw new Error('Cannot reach the server. Is the application running?');
  }
  if (response.status === 204) return null;
  const data = await response.json().catch(() => ({}));
  if (!response.ok) {
    const details = Object.values(data.fieldErrors || {}).join('. ');
    throw new Error(details || data.message || 'Something went wrong');
  }
  return data;
}

function showMessage(text, isError = false) {
  const box = $('#message');
  box.textContent = text;
  box.className = isError ? 'error' : '';
  box.hidden = false;
}

// Creates an element. Text is set with textContent, so saved data is never run as HTML.
function el(tag, text, className) {
  const node = document.createElement(tag);
  if (text !== undefined) node.textContent = text;
  if (className) node.className = className;
  return node;
}

const cropName = (id) => {
  const crop = crops.find((c) => c.id === id);
  return crop ? `${crop.cropName} (${crop.season})` : `Crop ${id}`;
};

function fillSelect(select, firstLabel) {
  const selected = select.value;
  select.replaceChildren(new Option(firstLabel, ''), ...crops.map((c) => new Option(cropName(c.id), c.id)));
  select.value = crops.some((c) => String(c.id) === selected) ? selected : '';
}

function renderTable(type, headings, rows, records) {
  const table = $(`#${type}Table`);
  const head = el('tr');
  [...headings, 'Actions'].forEach((h) => head.append(el('th', h)));
  table.replaceChildren(head);
  records.forEach((record, i) => {
    const tr = el('tr');
    rows[i].forEach((value) => tr.append(el('td', value)));
    const edit = el('button', 'Edit', 'secondary');
    edit.onclick = () => startEdit(type, record);
    const remove = el('button', 'Delete', 'danger');
    remove.onclick = () => removeRecord(type, record.id);
    const actions = el('td');
    actions.append(edit, remove);
    tr.append(actions);
    table.append(tr);
  });
  if (!records.length) {
    const cell = el('td', 'No records yet. Use the form above to add one.');
    cell.colSpan = headings.length + 1;
    const tr = el('tr');
    tr.append(cell);
    table.append(tr);
  }
}

function startEdit(type, record) {
  const form = $(`form[data-type="${type}"]`);
  Object.entries(record).forEach(([key, value]) => {
    if (form.elements[key]) form.elements[key].value = value ?? '';
  });
  form.scrollIntoView();
}

async function removeRecord(type, id) {
  if (!confirm('Delete this record? This cannot be undone.')) return;
  try {
    await api(`/api/${type}/${id}`, 'DELETE');
    resetForm($(`form[data-type="${type}"]`));
    await refresh();
    showMessage('Record deleted');
  } catch (error) {
    showMessage(error.message, true);
  }
}

// Values that a native form reset does not restore.
function setDefaults(form) {
  form.elements.id.value = '';
  form.querySelectorAll('input[type=date]').forEach((input) => { input.value = today(); });
}

function resetForm(form) {
  form.reset();
  setDefaults(form);
}

async function loadRecords() {
  const expenseCrop = $('#expenseFilter').value;
  const saleCrop = $('#saleFilter').value;
  const [expenses, sales] = await Promise.all([
    api('/api/expenses' + (expenseCrop ? `?cropId=${expenseCrop}` : '')),
    api('/api/sales' + (saleCrop ? `?cropId=${saleCrop}` : ''))
  ]);
  renderTable('expenses', ['Crop', 'Category', 'Amount', 'Date', 'Description'], expenses.map((e) =>
    [cropName(e.cropId), title(e.category), rupees(e.amount), e.expenseDate, e.description || '']), expenses);
  renderTable('sales', ['Crop', 'Amount', 'Date'], sales.map((s) =>
    [cropName(s.cropId), rupees(s.amount), s.saleDate]), sales);
}

async function loadSummary() {
  const id = $('#adviceCrop').value;
  $('#suggestions').replaceChildren();
  $('#summary').replaceChildren();
  $('#adviceButton').disabled = !id;
  if (!id) return;
  const s = await api(`/api/crops/${id}/summary`);
  if (id !== $('#adviceCrop').value) return;
  const bars = s.categoryTotals.map((c) => {
    const row = el('div', undefined, 'bar');
    const track = el('span');
    const fill = el('i');
    fill.style.width = `${(c.total / s.totalExpenses) * 100}%`;
    track.append(fill);
    row.append(el('span', title(c.category)), track, el('span', rupees(c.total)));
    return row;
  });
  const result = s.profitOrLoss < 0 ? `Loss ${rupees(-s.profitOrLoss)}` : `Profit ${rupees(s.profitOrLoss)}`;
  $('#summary').replaceChildren(...bars,
    el('p', `Expenses ${rupees(s.totalExpenses)}. Sales ${rupees(s.totalSales)}.`),
    el('strong', result, s.profitOrLoss < 0 ? 'loss' : ''));
}

async function refresh() {
  const [dashboard, list] = await Promise.all([api('/api/dashboard'), api('/api/crops')]);
  crops = list;
  $('#totalCrops').textContent = dashboard.totalCrops;
  $('#totalExpenses').textContent = rupees(dashboard.totalExpenses);
  $('#totalSales').textContent = rupees(dashboard.totalSales);
  const loss = dashboard.profitOrLoss < 0;
  $('#profitLabel').textContent = loss ? 'Loss' : 'Profit';
  $('#profit').textContent = rupees(Math.abs(dashboard.profitOrLoss));
  $('#profit').className = loss ? 'loss' : '';
  document.querySelectorAll('.crop-select').forEach((s) => fillSelect(s, 'Select a crop'));
  fillSelect($('#expenseFilter'), 'All crops');
  fillSelect($('#saleFilter'), 'All crops');
  fillSelect($('#adviceCrop'), 'Select a crop');
  renderTable('crops', ['Crop', 'Season', 'Area (acres)'],
    crops.map((c) => [c.cropName, c.season, c.areaInAcres]), crops);
  await Promise.all([loadRecords(), loadSummary()]);
}

document.querySelectorAll('form').forEach((form) => {
  setDefaults(form);
  form.addEventListener('reset', () => setTimeout(() => setDefaults(form)));
  form.onsubmit = async (event) => {
    event.preventDefault();
    const { id, ...data } = Object.fromEntries(new FormData(form));
    const button = form.querySelector('button');
    button.disabled = true;
    try {
      await api(`/api/${form.dataset.type}` + (id ? `/${id}` : ''), id ? 'PUT' : 'POST', data);
      resetForm(form);
      await refresh();
      showMessage('Saved successfully');
    } catch (error) {
      showMessage(error.message, true);
    } finally {
      button.disabled = false;
    }
  };
});

const report = (error) => showMessage(error.message, true);
$('#expenseFilter').onchange = () => loadRecords().catch(report);
$('#saleFilter').onchange = () => loadRecords().catch(report);
$('#adviceCrop').onchange = () => loadSummary().catch(report);

// Gemini is called only when this button is clicked.
$('#adviceButton').onclick = async () => {
  const id = $('#adviceCrop').value;
  $('#adviceButton').disabled = true;
  $('#loading').hidden = false;
  $('#message').hidden = true;
  $('#suggestions').replaceChildren();
  try {
    const advice = await api(`/api/ai/advice/${id}`, 'POST');
    if (id === $('#adviceCrop').value) {
      $('#suggestions').replaceChildren(...advice.suggestions.map((s) => el('li', s)));
    }
  } catch (error) {
    report(error);
  } finally {
    $('#loading').hidden = true;
    $('#adviceButton').disabled = !$('#adviceCrop').value;
  }
};

function showSection() {
  const id = location.hash.slice(1) || 'dashboard';
  document.querySelectorAll('section').forEach((s) => s.classList.toggle('active', s.id === id));
  document.querySelectorAll('nav a').forEach((a) => a.classList.toggle('active', a.hash === `#${id}`));
  $('#message').hidden = true;
}
window.addEventListener('hashchange', showSection);
showSection();
refresh().catch(report);
