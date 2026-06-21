package com.j0nathan550.lab3

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.j0nathan550.lab3.model.AnalyticsEvent
import com.j0nathan550.lab3.model.AnalyticsSummary
import com.j0nathan550.lab3.model.Playlist
import com.j0nathan550.lab3.model.Review
import com.j0nathan550.lab3.model.Track
import com.j0nathan550.lab3.model.User

object DataManager {

    private lateinit var prefs: SharedPreferences
    private val gson = Gson()

    var allTracks: List<Track> = emptyList()
    val genres: List<String> get() = allTracks.map { it.genre }.distinct().sorted()

    fun init(context: Context) {
        prefs = context.applicationContext
            .getSharedPreferences("music_stream_prefs", Context.MODE_PRIVATE)
    }

    // --- Session (local only) ---

    fun saveCurrentUser(user: User?) {
        if (user == null) prefs.edit().remove("current_user").apply()
        else prefs.edit().putString("current_user", gson.toJson(user)).apply()
    }

    fun getCurrentUser(): User? {
        val json = prefs.getString("current_user", null) ?: return null
        return try { gson.fromJson(json, User::class.java) } catch (e: Exception) { null }
    }

    // --- Tracks (API) ---

    suspend fun fetchTracks(): List<Track> {
        val tracks = ApiClient.api.getTracks()
        allTracks = tracks
        return tracks
    }

    fun filterTracks(query: String, genre: String): List<Track> {
        var result = allTracks
        if (genre.isNotBlank()) result = result.filter { it.genre == genre }
        if (query.isNotBlank()) result = result.filter { it.matchesQuery(query) }
        return result
    }

    // --- Users (API) ---

    suspend fun registerUser(username: String, email: String, password: String): Result<User> {
        return try {
            val user = ApiClient.api.register(RegisterRequest(username, email, password))
            Result.success(user)
        } catch (e: retrofit2.HttpException) {
            Result.failure(Exception("exists"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginUser(email: String, password: String): Result<User> {
        return try {
            val user = ApiClient.api.login(LoginRequest(email, password))
            Result.success(user)
        } catch (e: retrofit2.HttpException) {
            Result.failure(Exception("wrong"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUser(userId: Long, username: String, bio: String): Result<User> {
        return try {
            val user = ApiClient.api.updateUser(userId, UpdateUserRequest(username, bio))
            saveCurrentUser(user)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Playlists (API) ---

    suspend fun fetchPlaylists(): List<Playlist> = ApiClient.api.getPlaylists()

    suspend fun createPlaylist(name: String): Playlist =
        ApiClient.api.createPlaylist(CreatePlaylistRequest(name))

    suspend fun deletePlaylist(playlistId: Long) = ApiClient.api.deletePlaylist(playlistId)

    suspend fun addTrackToPlaylist(playlistId: Long, trackId: Int): Boolean {
        return try {
            ApiClient.api.addTrackToPlaylist(playlistId, AddTrackRequest(trackId))
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: Int) {
        ApiClient.api.removeTrackFromPlaylist(playlistId, trackId)
    }

    fun getTracksForPlaylist(playlist: Playlist): List<Track> =
        allTracks.filter { playlist.trackIds.contains(it.id) }

    // --- Reviews (API) ---

    suspend fun fetchReviews(trackId: Int): List<Review> = ApiClient.api.getReviews(trackId)

    suspend fun addReview(trackId: Int, userId: Long, username: String, rating: Int, comment: String): Review =
        ApiClient.api.addReview(AddReviewRequest(trackId, userId, username, rating, comment))

    suspend fun deleteReview(reviewId: Long) = ApiClient.api.deleteReview(reviewId)

    // --- Analytics ---

    suspend fun logEvent(type: String, trackId: Int, trackTitle: String) {
        val user = getCurrentUser() ?: return
        try {
            ApiClient.api.logEvent(LogEventRequest(type, trackId, trackTitle, user.id, user.username))
        } catch (_: Exception) { }
    }

    suspend fun fetchAnalyticsSummary(): List<AnalyticsSummary> = ApiClient.api.getAnalyticsSummary()

    suspend fun fetchAnalyticsEvents(): List<AnalyticsEvent> = ApiClient.api.getAnalyticsEvents()
}
