package edu.lemoyne.campusapp.domain.model

// A list of moods from Last.fm https://www.last.fm/music/Moods, or Spotify,
val MOODS = listOf(
    "chill", "happy", "sad", "energetic", "party", "relaxing", "dark",
    "romantic", "upbeat", "mellow", "angry", "dreamy", "melancholy", "uplifting",
)
//Extensive bpm range to account for practically all songs
const val BPM_MIN = 40
const val BPM_MAX = 400

data class SongFilter(
    val query: String = "",
    val genres: Set<String> = emptySet(),
    val moods: Set<String> = emptySet(),
    // if not set any bpm
    val bpmRange: IntRange? = null,
) {
    val isEmpty: Boolean
        get() = query.isBlank() && genres.isEmpty() && moods.isEmpty() && bpmRange == null
}
