package edu.lemoyne.campusapp.ui.filter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.lemoyne.campusapp.domain.model.BPM_MAX
import edu.lemoyne.campusapp.domain.model.BPM_MIN
import edu.lemoyne.campusapp.domain.model.MOODS
import edu.lemoyne.campusapp.ui.common.SongRow
import edu.lemoyne.campusapp.ui.common.UiState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterScreen(
    onRequireLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FilterViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val likedIds by viewModel.likedIds.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val filter = state.filter

    LazyColumn(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text(
                text = "Filter",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(vertical = 12.dp),
            )
        }

        // --- Simple ---
        item {
            OutlinedTextField(
                value = filter.query,
                onValueChange = viewModel::onQueryChange,
                label = { Text("Search artist, album or title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            ChipSection(
                title = "Genre",
                options = state.availableGenres,
                selected = filter.genres,
                onToggle = viewModel::toggleGenre,
                emptyText = "Genres appear once songs have been synced.",
            )
        }
        item {
            ChipSection(
                title = "Mood",
                options = MOODS,
                selected = filter.moods,
                onToggle = viewModel::toggleMood,
            )
        }

        // Add Apply Filters button
        item {
            Button(onClick = { viewModel.applyFilters() }) {
                Text("Apply Filters")
            }
        }

        // --- Advanced ---
        item {
            Column {
                TextButton(onClick = { viewModel.setAdvanced(!state.showAdvanced) }) {
                    Text(if (state.showAdvanced) "Hide advanced" else "Advanced")
                }
                if (state.showAdvanced) {
                    val range = filter.bpmRange
                    Text(
                        text = if (range == null) "BPM: any" else "BPM: ${range.first}–${range.last}",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    RangeSlider(
                        value = (range?.first ?: BPM_MIN).toFloat()..(range?.last ?: BPM_MAX).toFloat(),
                        onValueChange = {
                            viewModel.onBpmChange(it.start.roundToInt(), it.endInclusive.roundToInt())
                        },
                        onValueChangeFinished = viewModel::onBpmChangeFinished,
                        valueRange = BPM_MIN.toFloat()..BPM_MAX.toFloat(),
                    )
                    Text(
                        text = "Songs without BPM data are hidden while this is on. " +
                                "Energy and danceability will appear here once a data source is added.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // --- Results ---
        when (val results = state.results) {
            is UiState.Loading -> item {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            is UiState.Error -> item {
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
                    Text(results.message, color = MaterialTheme.colorScheme.error)
                    Button(onClick = viewModel::retry, modifier = Modifier.padding(top = 8.dp)) {
                        Text("Try again")
                    }
                }
            }

            is UiState.Success -> {
                item {
                    ResultsHeader(
                        count = results.data.size,
                        showClear = !filter.isEmpty,
                        onClear = viewModel::clearFilters
                    )
                }
                if (results.data.isEmpty()) {
                    item { Text("No songs match these filters.") }
                } else {
                    items(items = results.data, key = { it.id }) { song ->
                        SongRow(
                            song = song,
                            isLiked = song.id in likedIds,
                            onToggleLike = {
                                if (isLoggedIn) viewModel.toggleLike(song) else onRequireLogin()
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultsHeader(count: Int, showClear: Boolean, onClear: () -> Unit) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (count == 1) "1 song" else "$count songs",
            style = MaterialTheme.typography.labelLarge,
        )
        if (showClear) TextButton(onClick = onClear) { Text("Clear filters") }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipSection(
    title: String,
    options: List<String>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    emptyText: String? = null,
) {
    Column {
        Text(text = title, style = MaterialTheme.typography.titleSmall)
        if (options.isEmpty() && emptyText != null) {
            Text(
                text = emptyText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 4.dp),
        ) {
            options.forEach { option ->
                FilterChip(
                    selected = option in selected,
                    onClick = { onToggle(option) },
                    label = { Text(option.replaceFirstChar { it.uppercase() }) },
                )
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun ChipSectionPreview() {
    edu.lemoyne.android.ui.theme.AndroidTheme(dynamicColor = false) {
        Column(modifier = Modifier.padding(16.dp)) {
            ChipSection(
                title = "Genre",
                options = listOf("pop", "rock", "jazz", "electronic"),
                selected = setOf("pop", "jazz"),
                onToggle = {}
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun ResultsHeaderPreview() {
    edu.lemoyne.android.ui.theme.AndroidTheme(dynamicColor = false) {
        Column(modifier = Modifier.padding(16.dp)) {
            ResultsHeader(count = 5, showClear = true, onClear = {})
        }
    }
}
