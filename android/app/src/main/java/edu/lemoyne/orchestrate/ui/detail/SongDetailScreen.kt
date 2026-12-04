package edu.lemoyne.orchestrate.ui.detail

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import edu.lemoyne.orchestrate.domain.model.Song
import edu.lemoyne.orchestrate.ui.common.ErrorView
import edu.lemoyne.orchestrate.ui.common.LoadingView
import edu.lemoyne.orchestrate.ui.common.UiState
import edu.lemoyne.orchestrate.ui.theme.OrchestrateTheme

@Composable
fun SongDetailScreen(
    onNavigateToDiscover: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SongDetailViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize()) {
        when (val s = state) {
            is UiState.Loading -> LoadingView()
            is UiState.Error -> ErrorView(
                message = s.message,
                onRetry = onNavigateToDiscover,
                discover = "Discover",
            )
            is UiState.Success -> SongDetailContent(song = s.data)
        }
    }
}

@Composable
private fun SongDetailContent(song: Song) {
    val uriHandler = LocalUriHandler.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (isLandscape) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            AsyncImage(
                model = song.imageUrl?.trim()?.takeIf { it.isNotBlank() },
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(text = song.title.orEmpty(), style = MaterialTheme.typography.headlineSmall)
                Text(text = song.artist.orEmpty(), style = MaterialTheme.typography.titleMedium)
                song.category?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                song.description?.let { Text(text = it, style = MaterialTheme.typography.bodyMedium) }
                song.album?.let { DetailLine(label = "Album", value = it) }
                song.releaseYear?.let { DetailLine(label = "Released", value = it.toString()) }
                song.spotifyUrl?.trim()?.takeIf { it.isNotBlank() }?.let { url ->
                    Button(onClick = { uriHandler.openUri(url) }) { Text("Open in Spotify") }
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AsyncImage(
                model = song.imageUrl?.trim()?.takeIf { it.isNotBlank() },
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Text(text = song.title.orEmpty(), style = MaterialTheme.typography.headlineMedium)
            Text(text = song.artist.orEmpty(), style = MaterialTheme.typography.titleMedium)
            song.category?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            song.description?.let { Text(text = it, style = MaterialTheme.typography.bodyLarge) }
            song.album?.let { DetailLine(label = "Album", value = it) }
            song.releaseYear?.let { DetailLine(label = "Released", value = it.toString()) }
            song.spotifyUrl?.trim()?.takeIf { it.isNotBlank() }?.let { url ->
                Button(onClick = { uriHandler.openUri(url) }) { Text("Open in Spotify") }
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Text(
        text = "$label: $value",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Preview(showBackground = true)
@Composable
fun SongDetailContentPreview() {
    OrchestrateTheme(dynamicColor = false) {
        SongDetailContent(
            Song(
                id = 1,
                title = "Midnight City",
                artist = "M83",
                album = "Hurry Up, We're Dreaming",
                category = "Synth-Pop",
                description = "Driving 80s-inspired synthesizers with a soaring saxophone outro.",
                releaseYear = 2011,
                spotifyUrl = "https://open.spotify.com/track/6GyFP1nfCDB8lbD2bG0Hq9",
            )
        )
    }
}
