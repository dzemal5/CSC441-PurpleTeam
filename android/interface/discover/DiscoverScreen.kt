package edu.lemoyne.campusapp.ui.discover

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.lemoyne.campusapp.domain.model.Song
import edu.lemoyne.campusapp.ui.common.ErrorView
import edu.lemoyne.campusapp.ui.common.LoadingView
import edu.lemoyne.campusapp.ui.common.SongRow
import edu.lemoyne.campusapp.ui.common.UiState

@Composable
fun DiscoverScreen(
    onRequireLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DiscoverViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val likedIds by viewModel.likedIds.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()

    DiscoverContent(
        state = state,
        likedIds = likedIds,
        onToggleLike = { song ->
            if (isLoggedIn) viewModel.toggleLike(song) else onRequireLogin()
        },
        onRetry = viewModel::load,
        modifier = modifier,
    )
}

@Composable
private fun DiscoverContent(
    state: UiState<List<Song>>,
    likedIds: Set<String>,
    onToggleLike: (Song) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(horizontal = 16.dp)) {
        Text(
            text = "Top Rated",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(vertical = 12.dp),
        )

        when (state) {
            is UiState.Loading -> {
                LoadingView()
            }
            is UiState.Error -> {
                ErrorView(message = state.message, onRetry = onRetry)
            }
            is UiState.Success -> {
                if (state.data.isEmpty()) {
                    Text("No songs yet.")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(items = state.data, key = { it.id }) { song ->
                            SongRow(
                                song = song,
                                isLiked = song.id in likedIds,
                                onToggleLike = { onToggleLike(song) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun DiscoverScreenPreview() {
    edu.lemoyne.android.ui.theme.AndroidTheme(dynamicColor = false) {
        DiscoverContent(
            state = UiState.Success(
                listOf(
                    Song(id = "1", title = "Midnight City", artist = "M83", genre = "Electronic", rating = 4.9, bpm = 105),
                    Song(id = "2", title = "Starboy", artist = "The Weeknd", genre = "Pop", rating = 4.7, bpm = 186)
                )
            ),
            likedIds = setOf("1"),
            onToggleLike = {},
            onRetry = {}
        )
    }
}
