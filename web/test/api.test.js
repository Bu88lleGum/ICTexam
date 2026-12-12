const { test } = require('node:test');
const assert = require('node:assert/strict');
const base = process.env.BASE_URL || 'http://localhost:13080';
async function call(method, path, status, body) {
    const res = await fetch(base + path, { method, headers: { 'Content-Type': 'application/json' }, body: body === undefined ? undefined : JSON.stringify(body) });
    assert.equal(res.status, status, method + ' ' + path);
    return res.status === 204 ? null : res.json();
}
test('real PostgreSQL REST CRUD and error cases', async () => {
    const id = 1000000 + Math.floor(Math.random() * 1000000000);
    const path = '/items/' + id;
    const card = { id, holder_name: 'Demo API', last_four: '0042', credit_limit: 1000, status: 'ACTIVE' };
    assert.ok(Array.isArray(await call('GET', '/items', 200)));
    await call('GET', path, 404);
    assert.deepEqual(await call('POST', '/items', 201, card), card);
    try {
        assert.deepEqual(await call('GET', path, 200), card);
        await call('POST', '/items', 409, card);
        await call('POST', '/items', 400, { ...card, credit_limit: -1 });
        const updated = { ...card, status: 'BLOCKED', credit_limit: 2000 };
        assert.deepEqual(await call('PUT', path, 200, updated), updated);
        assert.deepEqual(await call('GET', path, 200), updated);
        await call('PUT', path, 400, { ...updated, id: id + 1 });
        await call('GET', '/items/nope', 400);
        await call('DELETE', path, 204);
        await call('GET', path, 404);
        await call('DELETE', path, 404);
        await call('PUT', path, 404, updated);
    } finally { await fetch(base + path, { method: 'DELETE' }); }
});
