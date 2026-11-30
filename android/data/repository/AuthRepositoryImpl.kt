package edu.lemoyne.campusapp.data.repository

import edu.lemoyne.campusapp.data.remote.SupabaseApi
import edu.lemoyne.campusapp.data.remote.dto.LoginRequest
import edu.lemoyne.campusapp.data.session.SessionManager
import edu.lemoyne.campusapp.domain.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

// Makes sure to log in the user if not already
class AuthRepositoryImpl(
    private val api: SupabaseApi,
    private val session: SessionManager,
) : AuthRepository {

    private val _isLoggedIn = MutableStateFlow(session.accessToken != null)
    override val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    override suspend fun signIn(email: String, password: String) {
        val response = try {
            withContext(Dispatchers.IO) {
                api.signIn(LoginRequest(email, password))
            }
        } catch (e: Exception) {
            // If sign‑in fails, keep user signed out
            return
        }
        session.setToken(response.accessToken)
        _isLoggedIn.value = true
    }

    override fun signOut() {
        session.setToken(null)
        _isLoggedIn.value = false
    }
}
