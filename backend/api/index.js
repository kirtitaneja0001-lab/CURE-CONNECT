'use strict';

const path = require('node:path');
const { Store } = require('../store');
const { createApp } = require('../server');

// Vercel instances have ephemeral writable storage. This keeps the demo API functional while
// preserving the same seed data and route contract; use a real database for durable production data.
const dbFile = process.env.DB_FILE || path.join('/tmp', 'cure-connect-db.json');
const store = new Store(dbFile).load();
const app = createApp({ store });

module.exports = (req, res) => app(req, res);
