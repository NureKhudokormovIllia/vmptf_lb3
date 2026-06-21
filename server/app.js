const express = require('express');
const cors    = require('cors');
const path    = require('path');

const tracksRouter    = require('./routes/tracks');
const playlistsRouter = require('./routes/playlists');
const genresRouter    = require('./routes/genres');
const usersRouter     = require('./routes/users');
const reviewsRouter    = require('./routes/reviews');
const analyticsRouter  = require('./routes/analytics');

const app = express();
app.use(cors());
app.use(express.json());

app.use(express.static(path.join(__dirname, 'public')));

app.use('/api/tracks',    tracksRouter);
app.use('/api/playlists', playlistsRouter);
app.use('/api/genres',    genresRouter);
app.use('/api/users',     usersRouter);
app.use('/api/reviews',    reviewsRouter);
app.use('/api/analytics',  analyticsRouter);

const PORT = process.env.PORT || 5000;
app.listen(PORT, () => console.log(`Server running on port ${PORT}`));
