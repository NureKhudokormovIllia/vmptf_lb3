const express = require('express');
const fs      = require('fs');
const path    = require('path');
const router  = express.Router();

const DATA = path.join(__dirname, '../data/playlists.json');
const read  = () => JSON.parse(fs.readFileSync(DATA, 'utf8'));
const write = d => fs.writeFileSync(DATA, JSON.stringify(d, null, 2));

// GET /api/playlists
router.get('/', (req, res) => res.json(read()));

// POST /api/playlists — створити плейлист
router.post('/', (req, res) => {
  const lists = read();
  const pl = { id: Date.now(), name: req.body.name, tracks: [] };
  lists.push(pl);
  write(lists);
  res.status(201).json(pl);
});

// POST /api/playlists/:id/tracks — додати трек
router.post('/:id/tracks', (req, res) => {
  const lists = read();
  const pl = lists.find(p => p.id === +req.params.id);
  if (!pl) return res.status(404).json({ error: 'Playlist not found' });
  if (!pl.tracks.includes(req.body.trackId)) {
    pl.tracks.push(req.body.trackId);
    write(lists);
  }
  res.json(pl);
});

// DELETE /api/playlists/:id/tracks/:trackId — видалити трек з плейлиста
router.delete('/:id/tracks/:trackId', (req, res) => {
  const lists = read();
  const pl = lists.find(p => p.id === +req.params.id);
  if (!pl) return res.status(404).json({ error: 'Playlist not found' });
  pl.tracks = pl.tracks.filter(tid => tid !== +req.params.trackId);
  write(lists);
  res.json(pl);
});

// DELETE /api/playlists/:id — видалити плейлист
router.delete('/:id', (req, res) => {
  const lists = read().filter(p => p.id !== +req.params.id);
  write(lists);
  res.json({ ok: true });
});

module.exports = router;