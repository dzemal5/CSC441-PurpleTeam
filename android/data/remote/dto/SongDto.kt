package edu.lemoyne.campusapp.data.remote.dto

import com.google.gson.annotations.SerializedName
import edu.lemoyne.campusapp.domain.model.Song
import kotlin.math.roundToInt
// data sent to frontend
data class SongDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("artist") val artist: String,
    @SerializedName("genre") val genre: String,
    @SerializedName("rating") val rating: Double,
    @SerializedName("album") val album: String? = null,
    @SerializedName("bpm") val bpm: Double? = null,
    @SerializedName("mood_tags") val moodTags: List<String>? = null,
    @SerializedName("image_url") val imageUrl: String? = null,
)

// Response from api through Supabase of genres, tag based.
data class GenreDto(
    @SerializedName("genre") val genre: String,
)
// Create the songs to send to
fun SongDto.toDomain() = Song(
    id = id,
    title = title,
    artist = artist,
    genre = genre,
    rating = rating,
    album = album,
    bpm = bpm?.roundToInt(),
    moodTags = moodTags.orEmpty(),
    imageUrl = imageUrl,
)
