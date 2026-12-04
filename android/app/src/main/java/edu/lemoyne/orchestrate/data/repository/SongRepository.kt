package edu.lemoyne.orchestrate.data.repository

import android.content.Context
import edu.lemoyne.orchestrate.data.remote.NetworkModule
import edu.lemoyne.orchestrate.data.remote.SupabaseApi
import edu.lemoyne.orchestrate.domain.model.Song
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SongRepository(
    context: Context,
    private val api: SupabaseApi = NetworkModule.api,
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _cachedSongFlow = MutableStateFlow(getCachedSong())
    val cachedSongFlow: StateFlow<Song?> = _cachedSongFlow.asStateFlow()

    suspend fun getSongs(): List<Song> = api.getSongs()

    fun cacheSong(song: Song) {
        prefs.edit {
            putLong(KEY_ID, song.id)
                .putString(KEY_TITLE, song.title)
                .putString(KEY_ARTIST, song.artist)
                .putString(KEY_ALBUM, song.album)
                .putString(KEY_CATEGORY, song.category)
                .putString(KEY_DESCRIPTION, song.description)
                .putString(KEY_IMAGE_URL, song.imageUrl)
                .putInt(KEY_RELEASE_YEAR, song.releaseYear ?: -1)
                .putString(KEY_SPOTIFY_URL, song.spotifyUrl)
        }
        _cachedSongFlow.value = song
    }

    fun getCachedSong(): Song? {
        if (!prefs.contains(KEY_ID)) return null

        return Song(
            id = prefs.getLong(KEY_ID, -1L),
            title = prefs.getString(KEY_TITLE, null),
            artist = prefs.getString(KEY_ARTIST, null),
            album = prefs.getString(KEY_ALBUM, null),
            category = prefs.getString(KEY_CATEGORY, null),
            description = prefs.getString(KEY_DESCRIPTION, null),
            imageUrl = prefs.getString(KEY_IMAGE_URL, null),
            releaseYear = prefs.getInt(KEY_RELEASE_YEAR, -1).takeIf { it >= 0 },
            spotifyUrl = prefs.getString(KEY_SPOTIFY_URL, null),
        )
    }

    private companion object {
        const val PREFS_NAME = "cached_song"
        const val KEY_ID = "id"
        const val KEY_TITLE = "title"
        const val KEY_ARTIST = "artist"
        const val KEY_ALBUM = "album"
        const val KEY_CATEGORY = "category"
        const val KEY_DESCRIPTION = "description"
        const val KEY_IMAGE_URL = "image_url"
        const val KEY_RELEASE_YEAR = "release_year"
        const val KEY_SPOTIFY_URL = "spotify_url"
    }
}
