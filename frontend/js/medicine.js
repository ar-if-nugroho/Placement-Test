const api = '/api/medicines';

async function fetchList() {
  const res = await fetch(api);
  const data = await res.json();
  renderTable(data);
}

function renderTable(list) {
  const tbody = document.querySelector('#tbl tbody');
  tbody.innerHTML = '';
  list.forEach(m => {
    const tr = document.createElement('tr');
    if (m.stock < m.min_stock) tr.style.background = '#f8d7da'; // merah-ish
    else {
      // near expiry -> yellow
      const days = (new Date(m.expiry_date) - new Date()) / (1000*60*60*24);
      if (days <= 30) tr.style.background = '#fff3cd';
    }
    tr.innerHTML = `
      <td>${m.name}</td>
      <td>${m.stock}</td>
      <td>${m.min_stock}</td>
      <td>${m.expiry_date}</td>
      <td>${m.status}</td>
      <td>
        <button data-id="${m.id}" class="btn-edit">Ubah</button>
        <button data-id="${m.id}" class="btn-del">Hapus</button>
      </td>
    `;
    tbody.appendChild(tr);
  });
  attachActions();
}

function attachActions() {
  document.querySelectorAll('.btn-del').forEach(b=>{
    b.addEventListener('click', async e=>{
      const id = e.target.dataset.id;
      if (!confirm('Hapus obat ini?')) return;
      await fetch(api+'/'+id, { method: 'DELETE' });
      fetchList();
    });
  });
  document.querySelectorAll('.btn-edit').forEach(b=>{
    b.addEventListener('click', async e=>{
      const id = e.target.dataset.id;
      const res = await fetch(api+'/'+id);
      const m = await res.json();
      populateForm(m);
    });
  });
}

function populateForm(m) {
  const form = document.querySelector('#form-add');
  form.elements['name'].value = m.name;
  form.elements['unit'].value = m.unit;
  form.elements['price'].value = m.price;
  form.elements['stock'].value = m.stock;
  form.elements['min_stock'].value = m.min_stock;
  form.elements['expiry_date'].value = m.expiry_date;
  form.elements['status'].value = m.status;
  form.dataset.editId = m.id;
}

document.querySelector('#form-add').addEventListener('submit', async e=>{
  e.preventDefault();
  const f = e.target;
  const body = {
    name: f.name.value,
    unit: f.unit.value,
    price: parseFloat(f.price.value),
    stock: parseInt(f.stock.value,10),
    min_stock: parseInt(f.min_stock.value,10),
    expiry_date: f.expiry_date.value,
    status: f.status.value
  };
  if (f.dataset.editId) {
    await fetch(api + '/' + f.dataset.editId, {
      method: 'PUT',
      headers: {'Content-Type':'application/json'},
      body: JSON.stringify(body)
    });
    delete f.dataset.editId;
  } else {
    await fetch(api, {
      method: 'POST',
      headers: {'Content-Type':'application/json'},
      body: JSON.stringify(body)
    });
  }
  f.reset();
  fetchList();
});

fetchList();