package edu.lemoyne.campusapp.data.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Holds the signed-in user's token. In memory only no persistence.
class SessionManager {
    private val _token = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> = _token.asStateFlow()

    val accessToken: String? get() = _token.value

    fun setToken(token: String?) {
        _token.value = token
    }
}
