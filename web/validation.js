const maxInt = 2147483647;
function validId(id) {
    return Number.isInteger(id) && id > 0 && id <= maxInt;
}
function validateCard(card) {
    if (!card || typeof card !== 'object' || Array.isArray(card)) return 'Invalid card data';
    if (typeof card.holder_name !== 'string' || !card.holder_name.trim() || card.holder_name.trim().length > 100)
        return 'Holder name must contain 1-100 characters';
    if (typeof card.last_four !== 'string' || !/^[0-9]{4}$/.test(card.last_four))
        return 'Last four must contain exactly four digits';
    if (!Number.isInteger(card.credit_limit) || card.credit_limit < 0 || card.credit_limit > maxInt)
        return 'Credit limit must be a non-negative integer';
    if (!['ACTIVE', 'BLOCKED'].includes(card.status)) return 'Invalid status';
    return null;
}
module.exports = { validId, validateCard };
