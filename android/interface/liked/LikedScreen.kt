package edu.lemoyne.campusapp.ui.liked

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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
fun LikedScreen(
    onRequireLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LikedViewModel = viewModel(),
) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val loadState by viewModel.loadState.collectAsStateWithLifecycle()
    val songs by viewModel.likedSongs.collectAsStateWithLifecycle()

    Column(modifier = modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Liked Songs",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(vertical = 12.dp),
            )
            if (isLoggedIn) {
                TextButton(onClick = viewModel::signOut) { Text("Sign out") }
            }
        }

        when {
            !isLoggedIn -> SignInPrompt(onRequireLogin)
            loadState is UiState.Loading && songs.isEmpty() -> LoadingView()
            loadState is UiState.Error && songs.isEmpty() ->
                ErrorView(
                    message = (loadState as UiState.Error).message,
                    onRetry = viewModel::load,
                )
            else -> LikedList(songs = songs, onUnlike = viewModel::unlike)
        }
    }
}

@Composable
private fun SignInPrompt(onRequireLogin: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Sign in to see the songs you've liked.")
        Button(onClick = onRequireLogin) { Text("Sign in") }
    }
}

@Composable
private fun LikedList(
    songs: List<Song>,
    onUnlike: (Song) -> Unit,
) {
    if (songs.isEmpty()) {
        Text("Nothing here yet. Tap the heart on a song in Discover.")
        return
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items = songs, key = { it.id }) { song ->
            SongRow(song = song, isLiked = true, onToggleLike = { onUnlike(song) })
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun LikedListPreview() {
    edu.lemoyne.android.ui.theme.AndroidTheme(dynamicColor = false) {
        LikedList(
            songs = listOf(
                Song(id = "1", title = "Liked Song 1", artist = "Artist 1", genre = "Pop", rating = 4.9, bpm = 128),
                Song(id = "2", title = "Liked Song 2", artist = "Artist 2", genre = "Indie", rating = 4.7, bpm = 110)
            ),
            onUnlike = {}
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun SignInPromptPreview() {
    edu.lemoyne.android.ui.theme.AndroidTheme(dynamicColor = false) {
        SignInPrompt(onRequireLogin = {})
    }
}
