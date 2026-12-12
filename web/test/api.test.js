const { test } = require('node:test');
const assert = require('node:assert/strict');
const base = process.env.BASE_URL || 'http://127.0.0.1:13080';
async function call(method, path, status, body) {
    const res = await fetch(base + path, { method, headers: { 'Content-Type': 'application/json' }, body: body === undefined ? undefined : JSON.stringify(body) });
    assert.equal(res.status, status, method + ' ' + path);
    return res.status === 204 ? null : res.json();
}
test('real PostgreSQL REST CRUD and automatic ID', async () => {
    const card = { holder_name: 'Demo API', last_four: '0042', credit_limit: 1000, status: 'ACTIVE' };
    assert.ok(Array.isArray(await call('GET', '/items', 200)));
    await call('POST', '/items', 400, { ...card, credit_limit: -1 });
    await call('POST', '/items', 400, { ...card, id: 1 });
    const saved = await call('POST', '/items', 201, card);
    const id = saved.id;
    const path = '/items/' + id;
    try {
        assert.ok(Number.isInteger(id) && id > 0);
        assert.deepEqual(saved, { id, ...card });
        const second = await call('POST', '/items', 201, card);
        try { assert.ok(second.id > id); }
        finally { await call('DELETE', '/items/' + second.id, 204); }
        assert.deepEqual(await call('GET', path, 200), saved);
        const updated = { ...card, status: 'BLOCKED', credit_limit: 2000 };
        assert.deepEqual(await call('PUT', path, 200, updated), { id, ...updated });
        assert.deepEqual(await call('GET', path, 200), { id, ...updated });
        await call('PUT', path, 400, { ...updated, id: id + 1 });
        await call('GET', '/items/nope', 400);
        await call('DELETE', path, 204);
        await call('GET', path, 404);
        await call('DELETE', path, 404);
        await call('PUT', path, 404, updated);
    } finally { await fetch(base + path, { method: 'DELETE' }); }
});
