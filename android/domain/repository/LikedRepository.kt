package edu.lemoyne.campusapp.domain.repository

import edu.lemoyne.campusapp.domain.model.Song
import kotlinx.coroutines.flow.StateFlow

interface LikedRepository {
    // Where hearts on discover and liked tab are
    val likedSongs: StateFlow<List<Song>>

    suspend fun refresh()
    suspend fun like(song: Song)
    suspend fun unlike(song: Song)
    fun clear()
}
