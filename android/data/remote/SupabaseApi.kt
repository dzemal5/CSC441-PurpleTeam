package edu.lemoyne.campusapp.data.remote

import edu.lemoyne.campusapp.data.remote.dto.GenreDto
import edu.lemoyne.campusapp.data.remote.dto.LikeRequest
import edu.lemoyne.campusapp.data.remote.dto.LikedSongDto
import edu.lemoyne.campusapp.data.remote.dto.LoginRequest
import edu.lemoyne.campusapp.data.remote.dto.LoginResponse
import edu.lemoyne.campusapp.data.remote.dto.SongDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * The apikey and Authorization headers are added by SupabaseAuthInterceptor,
 */
interface SupabaseApi {

    // Send in password for user

    @POST("auth/v1/token?grant_type=password")
    suspend fun signIn(@Body request: LoginRequest): LoginResponse

    // --- Songs (public read) ---

    @GET("rest/v1/songs")
    suspend fun getSongs(
        @Query("select") select: String,
        @Query("order") order: String,
        @Query("limit") limit: Int,
        @Query("genre") genreFilter: String?,
        @Query("mood_tags") moodFilter: String?,
        @Query("or") textSearch: String?,
        @Query("bpm") bpmFilters: List<String>?,
    ): List<SongDto>

    //    Separated from getSongs as genre is often unlisted.
    @GET("rest/v1/songs")
    suspend fun getGenreColumn(
        @Query("select") select: String,
        @Query("limit") limit: Int,
    ): List<GenreDto>

    // --- Liked songs (needs a signed-in user) ---

    @GET("rest/v1/liked_songs")
    suspend fun getLikedSongs(
        @Query("select") select: String,
        @Query("order") order: String,
    ): List<LikedSongDto>

    @Headers("Prefer: return=minimal")
    @POST("rest/v1/liked_songs")
    suspend fun like(@Body request: LikeRequest)

    @DELETE("rest/v1/liked_songs")
    suspend fun unlike(@Query("song_id") songIdFilter: String)
}
