package edu.lemoyne.campusapp.ui.filter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.lemoyne.campusapp.di.AppContainer
import edu.lemoyne.campusapp.domain.model.BPM_MAX
import edu.lemoyne.campusapp.domain.model.BPM_MIN
import edu.lemoyne.campusapp.domain.model.Song
import edu.lemoyne.campusapp.domain.model.SongFilter
import edu.lemoyne.campusapp.domain.repository.AuthRepository
import edu.lemoyne.campusapp.domain.repository.LikedRepository
import edu.lemoyne.campusapp.domain.repository.SongRepository
import edu.lemoyne.campusapp.ui.common.LikeController
import edu.lemoyne.campusapp.ui.common.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FilterUiState(
    val availableGenres: List<String> = emptyList(),
    val filter: SongFilter = SongFilter(),
    val showAdvanced: Boolean = false,
    val results: UiState<List<Song>> = UiState.Loading,
)

class FilterViewModel(
    private val songs: SongRepository = AppContainer.songRepository,
    liked: LikedRepository = AppContainer.likedRepository,
    auth: AuthRepository = AppContainer.authRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(FilterUiState())
    val state: StateFlow<FilterUiState> = _state.asStateFlow()

    private val likes = LikeController(liked, auth, viewModelScope)
    val isLoggedIn: StateFlow<Boolean> = likes.isLoggedIn
    val likedIds: StateFlow<Set<String>> = likes.likedIds

    private var searchJob: Job? = null

    init {
        loadGenres()
        search()
    }

    // --- Simple filters ---
    fun onQueryChange(query: String) = changeFilter(debounceMs = 350) { it.copy(query = query) }
    fun toggleGenre(genre: String) = changeFilter { it.copy(genres = it.genres.toggled(genre)) }
    fun toggleMood(mood: String) = changeFilter { it.copy(moods = it.moods.toggled(mood)) }

    // --- Advanced filters ---
    fun setAdvanced(show: Boolean) = _state.update { it.copy(showAdvanced = show) }

    fun onBpmChange(min: Int, max: Int) {
        val range = if (min <= BPM_MIN && max >= BPM_MAX) null else min..max
        _state.update { it.copy(filter = it.filter.copy(bpmRange = range)) }
    }

    fun onBpmChangeFinished() = Unit

    fun clearFilters() = changeFilter { SongFilter() }
    fun retry() = search()
    fun toggleLike(song: Song) = likes.toggle(song)
    fun applyFilters() = search()

    private fun changeFilter(debounceMs: Long = 0, transform: (SongFilter) -> SongFilter) {
        _state.update { it.copy(filter = transform(it.filter)) }
    }

    private fun search(debounceMs: Long = 0) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (debounceMs > 0) delay(debounceMs)
            _state.update { it.copy(results = UiState.Loading) }
            val result: UiState<List<Song>> = try {
                val filtered = songs.getTopSongs(_state.value.filter).filter { it.bpm != null }
                UiState.Success(filtered)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                UiState.Error(e.message ?: "Couldn't load songs")
            }
            _state.update { it.copy(results = result) }
        }
    }

    private fun loadGenres() {
        viewModelScope.launch {
            runCatching { songs.getGenres() }
                .onSuccess { genres -> _state.update { it.copy(availableGenres = genres) } }
        }
    }
}

private fun <T> Set<T>.toggled(item: T): Set<T> = if (item in this) this - item else this + item
