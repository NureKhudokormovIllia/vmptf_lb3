package com.j0nathan550.lab3

import com.j0nathan550.lab3.model.AnalyticsEvent
import com.j0nathan550.lab3.model.AnalyticsSummary
import com.j0nathan550.lab3.model.Playlist
import com.j0nathan550.lab3.model.Review
import com.j0nathan550.lab3.model.Track
import com.j0nathan550.lab3.model.User
import retrofit2.http.*

interface ApiService {

    @GET("api/tracks")
    suspend fun getTracks(): List<Track>

    @GET("api/playlists")
    suspend fun getPlaylists(): List<Playlist>

    @POST("api/playlists")
    suspend fun createPlaylist(@Body body: CreatePlaylistRequest): Playlist

    @POST("api/playlists/{id}/tracks")
    suspend fun addTrackToPlaylist(@Path("id") playlistId: Long, @Body body: AddTrackRequest): Playlist

    @DELETE("api/playlists/{id}/tracks/{trackId}")
    suspend fun removeTrackFromPlaylist(@Path("id") playlistId: Long, @Path("trackId") trackId: Int): Playlist

    @DELETE("api/playlists/{id}")
    suspend fun deletePlaylist(@Path("id") id: Long): OkResponse

    @GET("api/reviews")
    suspend fun getReviews(@Query("trackId") trackId: Int): List<Review>

    @POST("api/reviews")
    suspend fun addReview(@Body body: AddReviewRequest): Review

    @DELETE("api/reviews/{id}")
    suspend fun deleteReview(@Path("id") id: Long): OkResponse

    @POST("api/users/register")
    suspend fun register(@Body body: RegisterRequest): User

    @POST("api/users/login")
    suspend fun login(@Body body: LoginRequest): User

    @PUT("api/users/{id}")
    suspend fun updateUser(@Path("id") id: Long, @Body body: UpdateUserRequest): User

    @POST("api/analytics/event")
    suspend fun logEvent(@Body body: LogEventRequest): AnalyticsEvent

    @GET("api/analytics/summary")
    suspend fun getAnalyticsSummary(): List<AnalyticsSummary>

    @GET("api/analytics")
    suspend fun getAnalyticsEvents(): List<AnalyticsEvent>
}

data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val username: String, val email: String, val password: String)
data class UpdateUserRequest(val username: String, val bio: String)
data class CreatePlaylistRequest(val name: String)
data class AddTrackRequest(val trackId: Int)
data class AddReviewRequest(val trackId: Int, val userId: Long, val username: String, val rating: Int, val comment: String)
data class OkResponse(val ok: Boolean = false)
data class LogEventRequest(val type: String, val trackId: Int, val trackTitle: String, val userId: Long, val username: String)
