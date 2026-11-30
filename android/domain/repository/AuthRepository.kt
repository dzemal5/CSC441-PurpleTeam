package edu.lemoyne.campusapp.domain.repository

import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val isLoggedIn: StateFlow<Boolean>
    suspend fun signIn(email: String, password: String)
    fun signOut()
}
