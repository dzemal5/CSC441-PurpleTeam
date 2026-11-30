package edu.lemoyne.campusapp.data.remote.dto

import com.google.gson.annotations.SerializedName

// Email and password to pass to Supabase.
data class LoginRequest(
    val email: String,
    val password: String,
)
// Response containing auth token for users
data class LoginResponse(
    @SerializedName("access_token") val accessToken: String,
)
