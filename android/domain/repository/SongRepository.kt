package edu.lemoyne.campusapp.domain.repository

import edu.lemoyne.campusapp.domain.model.Song
import edu.lemoyne.campusapp.domain.model.SongFilter

interface SongRepository {
//  Currently existing top songs
    suspend fun getTopSongs(filter: SongFilter = SongFilter()): List<Song>
//  Currently existing genres
    suspend fun getGenres(): List<String>
}
