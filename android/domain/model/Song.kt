package edu.lemoyne.campusapp.domain.model
// Matches the Supabase element table, might need to add columns for lyrics
data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val genre: String,
    val rating: Double,
    val album: String? = null,
    val bpm: Int? = null,
    val moodTags: List<String> = emptyList(),
    val imageUrl: String? = null,
)
