package edu.lemoyne.android.ui.discover

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import edu.lemoyne.android.R
import edu.lemoyne.android.domain.model.Song
import edu.lemoyne.android.ui.common.ErrorView
import edu.lemoyne.android.ui.common.LoadingView
import edu.lemoyne.android.ui.common.SongRow
import edu.lemoyne.android.ui.common.UiState
import edu.lemoyne.android.ui.theme.AndroidTheme

@Composable
fun DiscoverScreen(
    onSongSelected: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DiscoverViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    DiscoverContent(
        state = state,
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
                // A single vertical list of songs.
                LazyColumn(
                    modifier = modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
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
                                contentDescription = "Logo",
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                            )
                            Text(text = "Discover", style = MaterialTheme.typography.headlineSmall)
                        }
                    }
                    items(items = state.data, key = { it.id }) { song ->
                        SongRow(song = song, onClick = { onSongSelected(song) })
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DiscoverScreenPreview() {
    AndroidTheme(dynamicColor = false) {
        DiscoverContent(
            state = UiState.Success(
                listOf(
                    Song(id = 1, title = "Midnight City", artist = "M83", category = "Synth-Pop"),
                    Song(id = 2, title = "Redbone", artist = "Childish Gambino", category = "R&B / Funk"),
                )
            ),
            onSongSelected = {},
            onRetry = {},
        )
    }
}
