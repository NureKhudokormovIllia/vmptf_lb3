const express = require('express');
const fs      = require('fs');
const path    = require('path');
const router  = express.Router();

const DATA = path.join(__dirname, '../data/genres.json');

// GET /api/genres
router.get('/', (req, res) => {
  const genres = JSON.parse(fs.readFileSync(DATA, 'utf8'));
  res.json(genres);
});

module.exports = router;
