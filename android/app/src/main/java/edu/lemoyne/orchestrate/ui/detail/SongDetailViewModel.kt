package edu.lemoyne.orchestrate.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import edu.lemoyne.orchestrate.data.repository.SongRepository
import edu.lemoyne.orchestrate.domain.model.Song
import edu.lemoyne.orchestrate.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SongDetailViewModel(
    application: Application,
) : AndroidViewModel(application) {

    private val songs = SongRepository(application)

    private val _uiState = MutableStateFlow<UiState<Song>>(UiState.Loading)
    val uiState: StateFlow<UiState<Song>> = _uiState.asStateFlow()

    init {
        // Observe cachedSongFlow so details and album art update dynamically whenever a new song is selected.
        viewModelScope.launch {
            songs.cachedSongFlow.collect { song ->
                _uiState.value = song?.let { UiState.Success(it) } ?: UiState.Error(NO_CACHED_SONG)
            }
        }
    }

    companion object {
        const val NO_CACHED_SONG = "No song cached yet."
    }
}
