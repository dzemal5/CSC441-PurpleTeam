package edu.lemoyne.campusapp.data.repository

import edu.lemoyne.campusapp.data.remote.SupabaseApi
import edu.lemoyne.campusapp.data.remote.dto.LikeRequest
import edu.lemoyne.campusapp.data.remote.dto.LikedSongDto
import edu.lemoyne.campusapp.data.remote.dto.toDomain
import edu.lemoyne.campusapp.domain.model.Song
import edu.lemoyne.campusapp.domain.repository.AuthRepository
import edu.lemoyne.campusapp.domain.repository.LikedRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LikedRepositoryImpl(
    private val api: SupabaseApi,
    auth: AuthRepository,
    scope: CoroutineScope,
) : LikedRepository {

    private val _likedSongs = MutableStateFlow<List<Song>>(emptyList())
    override val likedSongs: StateFlow<List<Song>> = _likedSongs.asStateFlow()

    init {
        // Load likes after sign-in and wipe them on sign-out.
        scope.launch {
            auth.isLoggedIn.collect { loggedIn ->
                if (loggedIn) runCatching { refresh() } else clear()
            }
        }
    }

    override suspend fun refresh() {
        _likedSongs.value = withContext(Dispatchers.IO) {
            try {
                api.getLikedSongs(select = "songs(*)", order = "created_at.desc")
            } catch (e: Exception) {
                emptyList<LikedSongDto>() // Return empty list if request fails
            }
        }.map { it.song.toDomain() }
    }

    override suspend fun like(song: Song) {
        withContext(Dispatchers.IO) { api.like(LikeRequest(song.id)) }
        _likedSongs.update { current ->
            if (current.any { it.id == song.id }) current else listOf(song) + current
        }
    }

    override suspend fun unlike(song: Song) {
        withContext(Dispatchers.IO) { api.unlike("eq.${song.id}") }
        _likedSongs.update { current -> current.filterNot { it.id == song.id } }
    }

    override fun clear() {
        _likedSongs.value = emptyList()
    }
}
