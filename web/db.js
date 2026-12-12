const { Pool } = require('pg');

module.exports = new Pool({
    connectionString: process.env.DATABASE_URL ||
        'postgresql://lectureuser:lecturepassword@localhost:5432/bankdb',
    connectionTimeoutMillis: 5000
});
