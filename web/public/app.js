const form = document.getElementById('card-form');
const rows = document.getElementById('rows');
const message = document.getElementById('message');
let editingId = null;

async function request(method, url, data) {
    const options = { method, headers: { 'Content-Type': 'application/json' } };
    if (data !== undefined) options.body = JSON.stringify(data);
    const response = await fetch(url, options);
    const body = response.status === 204 ? null : await response.json();
    document.getElementById('output').textContent = JSON.stringify({ method, url, status: response.status, body }, null, 2);
    if (!response.ok) throw new Error(body.error || 'Request failed');
    return body;
}
function notify(text, error = false) {
    message.textContent = text;
    message.classList.toggle('error', error);
}
function render(cards) {
    rows.replaceChildren();
    document.getElementById('empty').hidden = cards.length !== 0;
    for (const card of cards) {
        const tr = document.createElement('tr');
        for (const value of [card.id, card.holder_name, '**** ' + card.last_four, card.credit_limit.toLocaleString('en-US')]) {
            const td = document.createElement('td');
            td.textContent = value;
            tr.append(td);
        }
        const status = document.createElement('td');
        const label = document.createElement('span');
        label.className = 'status' + (card.status === 'BLOCKED' ? ' blocked' : '');
        label.textContent = card.status;
        status.append(label); tr.append(status);
        const actions = document.createElement('td');
        const edit = document.createElement('button'); edit.textContent = 'Edit'; edit.className = 'secondary';
        edit.addEventListener('click', () => editCard(card.id));
        const remove = document.createElement('button'); remove.textContent = 'Delete'; remove.className = 'danger';
        remove.addEventListener('click', () => deleteCard(card.id));
        actions.append(edit, remove); tr.append(actions); rows.append(tr);
    }
}
async function loadCards() {
    const cards = await request('GET', '/items');
    render(cards);
    document.getElementById('total').textContent = cards.length;
    document.getElementById('active').textContent = cards.filter(c => c.status === 'ACTIVE').length;
    document.getElementById('blocked').textContent = cards.filter(c => c.status === 'BLOCKED').length;
}
function resetForm() {
    editingId = null; form.reset(); form.elements.id.disabled = false;
    document.getElementById('form-title').textContent = 'Create card';
    document.getElementById('save').textContent = 'Create card';
    document.getElementById('cancel').hidden = true;
}
async function editCard(id) {
    try {
        const card = await request('GET', '/items/' + id);
        editingId = id;
        for (const key of ['id', 'holder_name', 'last_four', 'credit_limit', 'status']) form.elements[key].value = card[key];
        form.elements.id.disabled = true;
        document.getElementById('form-title').textContent = 'Edit card #' + id;
        document.getElementById('save').textContent = 'Save changes';
        document.getElementById('cancel').hidden = false;
        notify('Editing card #' + id);
    } catch (e) { notify(e.message, true); }
}
async function refreshAfterChange() {
    // Keep the last write response visible while refreshing the table.
    const output = document.getElementById('output');
    const previous = output.textContent;
    await loadCards();
    output.textContent = previous;
}
async function deleteCard(id) {
    if (!confirm('Delete card #' + id + '?')) return;
    try {
        await request('DELETE', '/items/' + id);
        if (editingId === id) resetForm();
        await refreshAfterChange(); notify('Deleted card #' + id);
    } catch (e) { notify(e.message, true); }
}
form.addEventListener('submit', async event => {
    event.preventDefault();
    const data = { id: Number(form.elements.id.value), holder_name: form.elements.holder_name.value,
        last_four: form.elements.last_four.value, credit_limit: Number(form.elements.credit_limit.value), status: form.elements.status.value };
    const isEdit = editingId !== null;
    const save = document.getElementById('save'); save.disabled = true;
    try {
        await request(isEdit ? 'PUT' : 'POST', isEdit ? '/items/' + editingId : '/items', data);
        resetForm(); await refreshAfterChange(); notify(isEdit ? 'Card updated' : 'Card created');
    } catch (e) { notify(e.message, true); }
    finally { save.disabled = false; }
});
document.getElementById('cancel').addEventListener('click', resetForm);
document.getElementById('refresh').addEventListener('click', () => loadCards().then(() => notify('Records refreshed')).catch(e => notify(e.message, true)));
document.getElementById('find-form').addEventListener('submit', async event => {
    event.preventDefault();
    try { render([await request('GET', '/items/' + document.getElementById('find-id').value)]); notify('Showing selected record. Refresh to see all.'); }
    catch (e) { notify(e.message, true); }
});
loadCards().catch(e => notify(e.message, true));
