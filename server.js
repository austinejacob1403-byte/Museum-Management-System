const express = require('express');
const sqlite3 = require('sqlite3').verbose();
const cors = require('cors');
const path = require('path');

const app = express();
const PORT = 3000;

// Middleware
app.use(cors());
app.use(express.json());
app.use(express.static(path.join(__dirname, 'public')));

// Connect to Database
const db = new sqlite3.Database('./museum.db', (err) => {
    if (err) {
        console.error('Error opening database ' + err.message);
    } else {
        console.log('Connected to the SQLite museum database.');
    }
});

// --- DYNAMIC API ENDPOINTS ---

// 1. Get List of all Tables
app.get('/api/tables', (req, res) => {
    const sql = `SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%' ORDER BY name`;
    db.all(sql, [], (err, rows) => {
        if (err) return res.status(500).json({ error: err.message });
        res.json({ data: rows.map(r => r.name) });
    });
});

// 2. Get Schema for a specific table (to build forms and identify primary keys)
app.get('/api/tables/:name/schema', (req, res) => {
    const tableName = req.params.name;
    // We must validate tableName to avoid SQL injection since we can't parameterize PRAGMA table_info
    if(!/^[a-zA-Z0-9_]+$/.test(tableName)) return res.status(400).json({ error: 'Invalid table name' });

    db.all(`PRAGMA table_info(${tableName})`, [], (err, rows) => {
        if (err) return res.status(500).json({ error: err.message });
        res.json({ data: rows });
    });
});

// 3. Get all rows for a Specific Table
app.get('/api/tables/:name', (req, res) => {
    const tableName = req.params.name;
    if(!/^[a-zA-Z0-9_]+$/.test(tableName)) return res.status(400).json({ error: 'Invalid table name' });

    db.all(`SELECT * FROM ${tableName} LIMIT 500`, [], (err, rows) => {
        if (err) return res.status(500).json({ error: err.message });
        res.json({ data: rows });
    });
});

// 4. Insert Record
app.post('/api/tables/:name', (req, res) => {
    const tableName = req.params.name;
    if(!/^[a-zA-Z0-9_]+$/.test(tableName)) return res.status(400).json({ error: 'Invalid table name' });

    const keys = Object.keys(req.body);
    const values = Object.values(req.body);
    
    if(keys.length === 0) return res.status(400).json({ error: 'No data provided' });

    const placeholders = keys.map(() => '?').join(',');
    const sql = `INSERT INTO ${tableName} (${keys.join(',')}) VALUES (${placeholders})`;

    db.run(sql, values, function(err) {
        if (err) return res.status(500).json({ error: err.message });
        res.json({ success: true, message: 'Record added successfully' });
    });
});

// 5. Delete Record
app.delete('/api/tables/:name/:idField/:idValue', (req, res) => {
    const { name, idField, idValue } = req.params;
    if(!/^[a-zA-Z0-9_]+$/.test(name)) return res.status(400).json({ error: 'Invalid table name' });
    if(!/^[a-zA-Z0-9_]+$/.test(idField)) return res.status(400).json({ error: 'Invalid ID field' });

    const sql = `DELETE FROM ${name} WHERE ${idField} = ?`;
    
    db.run(sql, [idValue], function(err) {
        if (err) return res.status(500).json({ error: err.message });
        res.json({ success: true, changes: this.changes });
    });
});

// Start Server
app.listen(PORT, () => {
    console.log(`Dynamic REST API running on http://localhost:${PORT}`);
});
