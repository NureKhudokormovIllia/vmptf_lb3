const express = require('express');
const fs      = require('fs');
const path    = require('path');
const router  = express.Router();

const DATA = path.join(__dirname, '../data/reviews.json');
const read  = () => JSON.parse(fs.readFileSync(DATA, 'utf8'));
const write = d => fs.writeFileSync(DATA, JSON.stringify(d, null, 2));

// GET /api/reviews?trackId=1
router.get('/', (req, res) => {
  let reviews = read();
  if (req.query.trackId)
    reviews = reviews.filter(r => r.trackId === +req.query.trackId);
  res.json(reviews);
});

// POST /api/reviews — додати відгук
router.post('/', (req, res) => {
  const reviews = read();
  const { trackId, userId, username, rating, comment } = req.body;
  if (!trackId || !userId || !rating)
    return res.status(400).json({ error: 'Заповніть всі поля' });
  const review = {
    id: Date.now(), trackId: +trackId, userId: +userId,
    username, rating: +rating, comment,
    createdAt: new Date().toISOString()
  };
  reviews.push(review);
  write(reviews);
  res.status(201).json(review);
});

// DELETE /api/reviews/:id
router.delete('/:id', (req, res) => {
  const reviews = read().filter(r => r.id !== +req.params.id);
  write(reviews);
  res.json({ ok: true });
});

module.exports = router;
