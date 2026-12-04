package edu.lemoyne.orchestrate.ui.discover

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.lemoyne.orchestrate.R
import edu.lemoyne.orchestrate.domain.model.Song
import edu.lemoyne.orchestrate.ui.common.ErrorView
import edu.lemoyne.orchestrate.ui.common.LoadingView
import edu.lemoyne.orchestrate.ui.common.SongRow
import edu.lemoyne.orchestrate.ui.common.UiState
import edu.lemoyne.orchestrate.ui.theme.OrchestrateTheme

@Composable
fun DiscoverScreen(
    onSongSelected: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DiscoverViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()

    DiscoverContent(
        state = state,
        query = query,
        onQueryChange = viewModel::onQueryChange,
        onSongSelected = { song ->
            viewModel.selectSong(song)
            onSongSelected()
        },
        onRetry = viewModel::load,
        modifier = modifier,
    )
}

@Composable
private fun DiscoverContent(
    state: UiState<List<Song>>,
    query: String,
    onQueryChange: (String) -> Unit,
    onSongSelected: (Song) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        is UiState.Loading -> LoadingView(modifier = modifier)
        is UiState.Error -> ErrorView(message = state.message, onRetry = onRetry, modifier = modifier)
        is UiState.Success -> {
            if (state.data.isEmpty()) {
                Column(modifier = modifier.padding(16.dp)) { Text("No songs yet.") }
            } else {
                val visibleSongs = remember(state.data, query) {
                    val search = query.trim()
                    if (search.isEmpty()) {
                        state.data
                    } else {
                        state.data.filter { song ->
                            song.title.orEmpty().contains(search, ignoreCase = true) ||
                                song.artist.orEmpty().contains(search, ignoreCase = true)
                        }
                    }
                }

                Box(modifier = modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = 104.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(bottom = 8.dp),
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.icon),
                                    contentDescription = "Orchestrate logo",
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                )
                                Text(
                                    text = "Music Discovery",
                                    style = MaterialTheme.typography.headlineSmall,
                                )
                            }
                        }
                        if (visibleSongs.isEmpty()) {
                            item {
                                Text(
                                    text = "No songs match \"${query.trim()}\".",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 24.dp),
                                )
                            }
                        } else {
                            items(items = visibleSongs, key = { it.id }) { song ->
                                SongRow(song = song, onClick = { onSongSelected(song) })
                            }
                        }
                    }

                    SongSearchBar(
                        query = query,
                        onQueryChange = onQueryChange,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .imePadding(),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DiscoverScreenPreview() {
    OrchestrateTheme(dynamicColor = false) {
        DiscoverContent(
            state = UiState.Success(
                listOf(
                    Song(id = 1, title = "Midnight City", artist = "M83", category = "Synth-Pop"),
                    Song(id = 2, title = "Redbone", artist = "Childish Gambino", category = "R&B / Funk"),
                )
            ),
            query = "",
            onQueryChange = {},
            onSongSelected = {},
            onRetry = {},
        )
    }
}
