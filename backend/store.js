'use strict';
const fs = require('node:fs');
const path = require('node:path');
const { createSeed } = require('./seed');

/**
 * Tiny JSON-file database. Fine for a demo / single instance; replace with Postgres or similar
 * for production. Writes are atomic (write temp file, then rename).
 */
class Store {
  constructor(file) {
    this.file = file;
    this.data = null;
  }

  load() {
    if (fs.existsSync(this.file)) {
      this.data = JSON.parse(fs.readFileSync(this.file, 'utf8'));
    } else {
      this.data = createSeed();
      this.save();
    }
    return this;
  }

  save() {
    fs.mkdirSync(path.dirname(this.file), { recursive: true });
    const tmp = `${this.file}.${process.pid}.tmp`;
    fs.writeFileSync(tmp, JSON.stringify(this.data, null, 2));
    fs.renameSync(tmp, this.file);
  }

  reset() {
    this.data = createSeed();
    this.save();
  }
}

module.exports = { Store };
