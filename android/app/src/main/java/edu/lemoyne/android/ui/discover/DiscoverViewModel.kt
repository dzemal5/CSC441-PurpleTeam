package edu.lemoyne.android.ui.discover

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import edu.lemoyne.android.data.repository.SongRepository
import edu.lemoyne.android.domain.model.Song
import edu.lemoyne.android.ui.common.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.withTimeout

class DiscoverViewModel(
    application: Application,
) : AndroidViewModel(application) {

    private val songs = SongRepository(application)

    private val _uiState = MutableStateFlow<UiState<List<Song>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Song>>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = try {
                // stops long wait times for loading before feedback
                withTimeout(15.seconds) {
                    UiState.Success(songs.getSongs())
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                UiState.Error("Couldn't load songs.")
            }
        }
    }

    // Cache before switching tabs,  Detail reads this instead of fetching again.
    fun selectSong(song: Song) = songs.cacheSong(song)
}
