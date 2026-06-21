const express = require('express');
const fs      = require('fs');
const path    = require('path');
const router  = express.Router();

const DATA = path.join(__dirname, '../data/users.json');
const read  = () => JSON.parse(fs.readFileSync(DATA, 'utf8'));
const write = d => fs.writeFileSync(DATA, JSON.stringify(d, null, 2));

// POST /api/users/register
router.post('/register', (req, res) => {
  const users = read();
  const { username, email, password } = req.body;
  if (users.find(u => u.email === email))
    return res.status(400).json({ error: 'Email вже зайнятий' });
  const user = { id: Date.now(), username, email, password,
                 avatar: '/avatars/default.png', bio: '', isAdmin: false, createdAt: new Date() };
  users.push(user);
  write(users);
  res.status(201).json({ id: user.id, username: user.username, email: user.email });
});

// POST /api/users/login
router.post('/login', (req, res) => {
  const { email, password } = req.body;
  const user = read().find(u => u.email === email && u.password === password);
  if (!user) return res.status(401).json({ error: 'Невірні дані' });
  res.json({ id: user.id, username: user.username,
             email: user.email, avatar: user.avatar, bio: user.bio, isAdmin: user.isAdmin || false });
});

// GET /api/users/:id
router.get('/:id', (req, res) => {
  const user = read().find(u => u.id === +req.params.id);
  if (!user) return res.status(404).json({ error: 'Not found' });
  const { password: _, ...safe } = user;
  res.json(safe);
});

// PUT /api/users/:id — оновити профіль
router.put('/:id', (req, res) => {
  const users = read();
  const idx = users.findIndex(u => u.id === +req.params.id);
  if (idx === -1) return res.status(404).json({ error: 'Not found' });
  const { username, bio, avatar } = req.body;
  if (username) users[idx].username = username;
  if (bio      !== undefined) users[idx].bio    = bio;
  if (avatar)  users[idx].avatar  = avatar;
  write(users);
  const { password: _, ...safe } = users[idx];
  res.json(safe);
});

module.exports = router;
