package edu.lemoyne.campusapp.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.lemoyne.campusapp.di.AppContainer
import edu.lemoyne.campusapp.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

class LoginViewModel(
    private val auth: AuthRepository = AppContainer.authRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _state.value = LoginUiState(isLoading = true)
            try {
                auth.signIn(email.trim(), password)
                _state.value = LoginUiState()
                onSuccess()
            } catch (e: Exception) {
                _state.value = LoginUiState(errorMessage = "Sign in failed. Check your email and password.")
            }
        }
    }
}
