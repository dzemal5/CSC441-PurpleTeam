package edu.lemoyne.campusapp.data.remote.dto

import com.google.gson.annotations.SerializedName

// Songs sent to Supabase
data class LikedSongDto(
    @SerializedName("songs") val song: SongDto,
)

//Response containing liked songs
data class LikeRequest(
    @SerializedName("song_id") val songId: String,
)
