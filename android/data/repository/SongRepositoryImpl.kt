package edu.lemoyne.campusapp.data.repository

import edu.lemoyne.campusapp.data.remote.SupabaseApi
import edu.lemoyne.campusapp.data.remote.dto.toDomain
import edu.lemoyne.campusapp.domain.model.Song
import edu.lemoyne.campusapp.domain.model.SongFilter
import edu.lemoyne.campusapp.domain.repository.SongRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SongRepositoryImpl(
    private val api: SupabaseApi
) : SongRepository {

    private val previewSongs = listOf(
        Song(
            id = "preview-1",
            title = "Sample 1",
            artist = "Artist A",
            genre = "Pop",
            rating = 4.5,
            album = null,
            bpm = 120,
            moodTags = listOf("Happy", "Energetic")
        ),
        Song(
            id = "preview-2",
            title = "Sample 2",
            artist = "Artist B",
            genre = "Rock",
            rating = 4.0,
            album = null,
            bpm = 140,
            moodTags = listOf("Angry", "Energetic")
        )
    )

    override suspend fun getTopSongs(filter: SongFilter): List<Song> =
        withContext(Dispatchers.IO) {
            try {
                val search = filter.query.clean()
                api.getSongs(
                    select = "*",
                    order = "rating.desc",
                    limit = 50,
                    genreFilter = filter.genres.takeIf { it.isNotEmpty() }
                        ?.joinToString(separator = ",", prefix = "in.(", postfix = ")") { "\"${it.clean()}\"" },
                    moodFilter = filter.moods.takeIf { it.isNotEmpty() }
                        ?.joinToString(separator = ",", prefix = "ov.{", postfix = "}"),
                    textSearch = search.takeIf { it.isNotBlank() }
                        ?.let { "(title.ilike.*$it*,artist.ilike.*$it*,album.ilike.*$it*)" },
                    bpmFilters = filter.bpmRange?.let { listOf("gte.${it.first}", "lte.${it.last}") }
                ).map { it.toDomain() }
            } catch (e: Exception) {
                previewSongs
            }
        }

    override suspend fun getGenres(): List<String> =
        withContext(Dispatchers.IO) {
            try {
                api.getGenreColumn(select = "genre", limit = 1000)
                    .map { it.genre }
                    .distinct()
                    .sorted()
            } catch (e: Exception) {
                emptyList()
            }
        }

    // Removes all characters that can break syntax
    private fun String.clean(): String =
        replace(Regex("""[,()*%\\{}]"""), " ")
}
