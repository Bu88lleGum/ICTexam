const { test } = require('node:test');
const assert = require('node:assert/strict');
const { validId, validateCard } = require('../validation');
const card = { id: 90, holder_name: 'Demo Test', last_four: '0042', credit_limit: 1000, status: 'ACTIVE' };
test('valid record', () => assert.equal(validateCard(card), null));
for (const [key, value] of [['id', 0], ['id', '1'], ['holder_name', ' '], ['last_four', 42], ['last_four', '12345'], ['credit_limit', -1], ['credit_limit', 1.5], ['credit_limit', 2147483648], ['status', 'UNKNOWN']]) {
    test('reject ' + key + '=' + value, () => assert.ok(validateCard({ ...card, [key]: value })));
}
test('missing body', () => assert.ok(validateCard(null)));
test('ID bounds', () => { assert.ok(validId(2147483647)); assert.equal(validId(2147483648), false); });
