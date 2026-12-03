package edu.lemoyne.android.data.remote

import edu.lemoyne.android.domain.model.Song
import retrofit2.http.GET
import retrofit2.http.Query

/** The apikey header is added by NetworkModule's interceptor. */
interface SupabaseApi {

    @GET("rest/v1/songs")
    suspend fun getSongs(
        @Query("select") select: String = SONG_COLUMNS,
        @Query("order") order: String = "id.asc",
    ): List<Song>

    companion object {
        // Explicit columns so the app doesn't depend on the (oddly named) create_at column.
        const val SONG_COLUMNS =
            "id,title,artist,album,category,description,image_url,release_year,spotify_url"
    }
}
