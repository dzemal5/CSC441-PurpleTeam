package edu.lemoyne.orchestrate.domain.model

import com.google.gson.annotations.SerializedName
// Serialized name used to change snake_case to camelCase
data class Song(
    val id: Long,
    val title: String? = null,
    val artist: String? = null,
    val album: String? = null,
    val category: String? = null,
    val description: String? = null,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("release_year") val releaseYear: Int? = null,
    @SerializedName("spotify_url") val spotifyUrl: String? = null,
)
