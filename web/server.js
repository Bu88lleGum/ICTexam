const express = require('express');
const path = require('path');
const db = require('./db');
const { validId, validateCard } = require('./validation');
const app = express();
app.use(express.json());
app.use(express.static(path.join(__dirname, 'public')));

// Central error handler receives errors from asynchronous route handlers.
function route(handler) {
    return (req, res, next) => Promise.resolve(handler(req, res)).catch(next);
}
function getId(req, res, next) {
    const id = Number(req.params.id);
    if (!/^[0-9]+$/.test(req.params.id) || !validId(id))
        return res.status(400).json({ error: 'Invalid ID' });
    req.cardId = id;
    next();
}
function values(card) {
    return [card.holder_name.trim(), card.last_four, card.credit_limit, card.status];
}
app.get('/items', route(async (req, res) => {
    const result = await db.query('SELECT * FROM credit_cards ORDER BY id');
    res.json(result.rows);
}));
app.get('/items/:id', getId, route(async (req, res) => {
    const result = await db.query('SELECT * FROM credit_cards WHERE id=$1', [req.cardId]);
    if (!result.rowCount) return res.status(404).json({ error: 'Card not found' });
    res.json(result.rows[0]);
}));
app.post('/items', route(async (req, res) => {
    if (req.body && req.body.id !== undefined)
        return res.status(400).json({ error: 'ID is generated automatically' });
    const error = validateCard(req.body);
    if (error) return res.status(400).json({ error });
    const result = await db.query(
        'INSERT INTO credit_cards (holder_name, last_four, credit_limit, status) VALUES ($1,$2,$3,$4) RETURNING *',
        values(req.body));
    res.location('/items/' + result.rows[0].id).status(201).json(result.rows[0]);
}));
app.put('/items/:id', getId, route(async (req, res) => {
    if (req.body && req.body.id !== undefined && req.body.id !== req.cardId)
        return res.status(400).json({ error: 'ID cannot be changed' });
    const card = req.body;
    const error = validateCard(card);
    if (error) return res.status(400).json({ error });
    const result = await db.query(
        'UPDATE credit_cards SET holder_name=$1, last_four=$2, credit_limit=$3, status=$4 WHERE id=$5 RETURNING *',
        [...values(card), req.cardId]);
    if (!result.rowCount) return res.status(404).json({ error: 'Card not found' });
    res.json(result.rows[0]);
}));
app.delete('/items/:id', getId, route(async (req, res) => {
    const result = await db.query('DELETE FROM credit_cards WHERE id=$1', [req.cardId]);
    if (!result.rowCount) return res.status(404).json({ error: 'Card not found' });
    res.status(204).end();
}));
app.use((req, res) => res.status(404).json({ error: 'Route not found' }));
app.use((error, req, res, next) => {
    if (error.code === '23505') return res.status(409).json({ error: 'ID already exists' });
    if (error.type === 'entity.parse.failed') return res.status(400).json({ error: 'Invalid JSON' });
    if (error.code === '23514' || error.code === '22001') return res.status(400).json({ error: 'Invalid card data' });
    console.error(error.message);
    res.status(500).json({ error: 'Server or database error' });
});
const port = Number(process.env.PORT || 13080);
const host = process.env.HOST || '127.0.0.1';
app.listen(port, host, () => console.log(`Credit Card Registry: http://${host}:${port}`));
