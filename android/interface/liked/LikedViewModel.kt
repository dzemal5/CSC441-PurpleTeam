package edu.lemoyne.campusapp.ui.liked

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.lemoyne.campusapp.di.AppContainer
import edu.lemoyne.campusapp.domain.model.Song
import edu.lemoyne.campusapp.domain.repository.AuthRepository
import edu.lemoyne.campusapp.domain.repository.LikedRepository
import edu.lemoyne.campusapp.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LikedViewModel(
    private val liked: LikedRepository = AppContainer.likedRepository,
    private val auth: AuthRepository = AppContainer.authRepository,
) : ViewModel() {

    private val _loadState = MutableStateFlow<UiState<Unit>>(UiState.Loading)
    val loadState: StateFlow<UiState<Unit>> = _loadState.asStateFlow()

    val likedSongs: StateFlow<List<Song>> = liked.likedSongs
    val isLoggedIn: StateFlow<Boolean> = auth.isLoggedIn

    init {
        viewModelScope.launch {
            auth.isLoggedIn.collect { loggedIn -> if (loggedIn) load() }
        }
    }

    fun load() {
        viewModelScope.launch {
            _loadState.value = UiState.Loading
            _loadState.value = try {
                liked.refresh()
                UiState.Success(Unit)
            } catch (e: Exception) {
                UiState.Error(e.message ?: "Couldn't load liked songs")
            }
        }
    }

    fun unlike(song: Song) {
        viewModelScope.launch { runCatching { liked.unlike(song) } }
    }

    fun signOut() = auth.signOut()
}
