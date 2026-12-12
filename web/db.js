const { Pool } = require('pg');

if (!process.env.DATABASE_URL) {
    throw new Error('Set DATABASE_URL in web/.env');
}
module.exports = new Pool({
    connectionString: process.env.DATABASE_URL,
    connectionTimeoutMillis: 5000
});
