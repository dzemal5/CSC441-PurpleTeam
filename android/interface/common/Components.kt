package edu.lemoyne.campusapp.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import edu.lemoyne.android.R
import edu.lemoyne.android.ui.theme.AndroidTheme
import edu.lemoyne.campusapp.domain.model.Song

@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = message, color = MaterialTheme.colorScheme.error)
        Button(onClick = onRetry, modifier = Modifier.padding(top = 12.dp)) {
            Text("Try again")
        }
    }
}

@Composable
fun SongRow(
    song: Song,
    isLiked: Boolean,
    onToggleLike: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = song.title, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${song.artist} • ${song.genre}" + (song.bpm?.let { " - $it BPM" }
                        ?: ""),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "%.1f".format(song.rating),
                style = MaterialTheme.typography.labelLarge,
            )
            IconButton(onClick = onToggleLike) {
                Icon(
                    painter = painterResource(if (isLiked) R.drawable.liked else R.drawable.nonliked),
                    contentDescription = if (isLiked) "Dislike" else "Like",
                    tint = Color.Unspecified
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SongRowPreview() {
    AndroidTheme(dynamicColor = false) {
        SongRow(
            song = Song(
                id = "1",
                title = "Blinding Lights",
                artist = "The Weeknd",
                genre = "Synthwave",
                rating = 4.8,
                bpm = 171
            ),
            isLiked = true,
            onToggleLike = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LoadingViewPreview() {
    AndroidTheme(dynamicColor = false) {
        LoadingView()
    }
}

@Preview(showBackground = true)
@Composable
fun ErrorViewPreview() {
    AndroidTheme(dynamicColor = false) {
        ErrorView(
            message = "Failed to load songs.",
            onRetry = {}
        )
    }
}
