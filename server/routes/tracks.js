const express = require('express');
const fs      = require('fs');
const path    = require('path');
const router  = express.Router();

const DATA = path.join(__dirname, '../data/tracks.json');
const read  = () => JSON.parse(fs.readFileSync(DATA, 'utf8'));
const write = d => fs.writeFileSync(DATA, JSON.stringify(d, null, 2));

// GET /api/tracks — всі треки (фільтр за жанром ?genre=pop)
router.get('/', (req, res) => {
  let tracks = read();
  if (req.query.genre)
    tracks = tracks.filter(t => t.genre === req.query.genre);
  res.json(tracks);
});

// GET /api/tracks/:id — один трек
router.get('/:id', (req, res) => {
  const track = read().find(t => t.id === +req.query.id || t.id === +req.params.id);
  track ? res.json(track) : res.status(404).json({ error: 'Not found' });
});

module.exports = router;
