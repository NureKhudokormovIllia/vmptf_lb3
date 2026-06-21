const express = require('express');
const fs      = require('fs');
const path    = require('path');
const router  = express.Router();

const DATA = path.join(__dirname, '../data/analytics.json');
const read  = () => JSON.parse(fs.readFileSync(DATA, 'utf8'));
const write = d => fs.writeFileSync(DATA, JSON.stringify(d, null, 2));

// GET /api/analytics — all events (admin)
router.get('/', (req, res) => {
  res.json(read());
});

// GET /api/analytics/summary — plays & downloads per track
router.get('/summary', (req, res) => {
  const events = read();
  const map = {};
  events.forEach(e => {
    if (!map[e.trackId]) {
      map[e.trackId] = { trackId: e.trackId, trackTitle: e.trackTitle, plays: 0, downloads: 0 };
    }
    if (e.type === 'play')     map[e.trackId].plays++;
    if (e.type === 'download') map[e.trackId].downloads++;
  });
  const summary = Object.values(map).sort((a, b) => (b.plays + b.downloads) - (a.plays + a.downloads));
  res.json(summary);
});

// POST /api/analytics/event — log an event
router.post('/event', (req, res) => {
  const events = read();
  const { type, trackId, trackTitle, userId, username } = req.body;
  const event = {
    id: Date.now(),
    type,
    trackId: +trackId,
    trackTitle,
    userId: +userId,
    username,
    timestamp: new Date().toISOString()
  };
  events.push(event);
  write(events);
  res.status(201).json(event);
});

module.exports = router;
