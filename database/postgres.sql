CREATE TABLE IF NOT EXISTS credit_cards (
    id INTEGER PRIMARY KEY CHECK (id > 0),
    holder_name VARCHAR(100) NOT NULL CHECK (length(trim(holder_name)) > 0),
    last_four VARCHAR(4) NOT NULL CHECK (last_four ~ '^[0-9]{4}$'),
    credit_limit INTEGER NOT NULL CHECK (credit_limit >= 0),
    status VARCHAR(10) NOT NULL CHECK (status IN ('ACTIVE', 'BLOCKED'))
);

INSERT INTO credit_cards (id, holder_name, last_four, credit_limit, status) VALUES
    (1, 'Demo Alice', '0042', 150000, 'ACTIVE'),
    (2, 'Demo Bob', '7812', 300000, 'BLOCKED'),
    (3, 'Demo Chris', '9021', 200000, 'ACTIVE')
ON CONFLICT (id) DO NOTHING;
