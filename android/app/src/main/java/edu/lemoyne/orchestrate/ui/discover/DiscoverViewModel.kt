package edu.lemoyne.orchestrate.ui.discover

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import edu.lemoyne.orchestrate.data.repository.SongRepository
import edu.lemoyne.orchestrate.domain.model.Song
import edu.lemoyne.orchestrate.ui.common.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.seconds

class DiscoverViewModel(
    application: Application,
) : AndroidViewModel(application) {

    private val songs = SongRepository(application)

    private val _uiState = MutableStateFlow<UiState<List<Song>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Song>>> = _uiState.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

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
            } catch (e: TimeoutCancellationException) {
                UiState.Error("Couldn't load songs.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                UiState.Error("Couldn't load songs.")
            }
        }
    }

    fun onQueryChange(value: String) {
        _query.value = value
    }

    // Cache before switching tabs, Detail reads this instead of fetching again.
    fun selectSong(song: Song) = songs.cacheSong(song)
}
