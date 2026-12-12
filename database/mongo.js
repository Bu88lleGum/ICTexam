const bank = db.getSiblingDB('bankdb');
if (!bank.getCollectionNames().includes('credit_cards')) {
    bank.createCollection('credit_cards', { validator: { $jsonSchema: {
        bsonType: 'object',
        required: ['id', 'holder_name', 'last_four', 'credit_limit', 'status'],
        properties: {
            id: { bsonType: 'int', minimum: 1 },
            holder_name: { bsonType: 'string', minLength: 1, maxLength: 100, pattern: '\\S' },
            last_four: { bsonType: 'string', pattern: '^[0-9]{4}$' },
            credit_limit: { bsonType: 'int', minimum: 0 },
            status: { enum: ['ACTIVE', 'BLOCKED'] }
        }
    } } });
}
bank.credit_cards.createIndex({ id: 1 }, { unique: true });
for (const card of [
    { id: NumberInt(1), holder_name: 'Demo Alice', last_four: '0042', credit_limit: NumberInt(150000), status: 'ACTIVE' },
    { id: NumberInt(2), holder_name: 'Demo Bob', last_four: '7812', credit_limit: NumberInt(300000), status: 'BLOCKED' },
    { id: NumberInt(3), holder_name: 'Demo Chris', last_four: '9021', credit_limit: NumberInt(200000), status: 'ACTIVE' }
]) bank.credit_cards.updateOne({ id: card.id }, { $setOnInsert: card }, { upsert: true });
const lastCard = bank.credit_cards.find().sort({ id: -1 }).limit(1).toArray()[0];
bank.counters.updateOne({ _id: 'credit_cards' }, { $max: { value: lastCard ? lastCard.id : NumberInt(0) } }, { upsert: true });
