package edu.lemoyne.campusapp.ui.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.lemoyne.campusapp.di.AppContainer
import edu.lemoyne.campusapp.domain.model.Song
import edu.lemoyne.campusapp.domain.repository.AuthRepository
import edu.lemoyne.campusapp.domain.repository.LikedRepository
import edu.lemoyne.campusapp.domain.repository.SongRepository
import edu.lemoyne.campusapp.ui.common.LikeController
import edu.lemoyne.campusapp.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DiscoverViewModel(
    private val songs: SongRepository = AppContainer.songRepository,
    liked: LikedRepository = AppContainer.likedRepository,
    auth: AuthRepository = AppContainer.authRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Song>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Song>>> = _uiState.asStateFlow()

    private val likes = LikeController(liked, auth, viewModelScope)
    val isLoggedIn: StateFlow<Boolean> = likes.isLoggedIn
    val likedIds: StateFlow<Set<String>> = likes.likedIds

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = try {
                UiState.Success(songs.getTopSongs())
            } catch (e: Exception) {
                UiState.Error(e.message ?: "Couldn't load songs")
            }
        }
    }

    fun toggleLike(song: Song) = likes.toggle(song)
}
