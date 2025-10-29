package com.example.pleasuretracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterAltOff
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pleasuretracker.ui.theme.PleasureTrackerTheme
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    private val trackerViewModel: TrackerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PleasureTrackerTheme {
                PleasureTrackerApp(trackerViewModel)
            }
        }
    }
}

@Composable
fun PleasureTrackerApp(viewModel: TrackerViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PleasureTrackerScreen(
        uiState = uiState,
        onAddSession = { mood, intensity, tags, duration, notes, aftercare ->
            viewModel.addSession(mood, intensity, tags, duration, notes, aftercare)
        },
        onToggleTag = viewModel::toggleTagFilter,
        onToggleMood = viewModel::toggleMoodFilter,
        onClearFilters = viewModel::clearFilters
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PleasureTrackerScreen(
    uiState: TrackerUiState,
    onAddSession: (Mood, Int, Set<SessionTag>, Int, String, Boolean) -> Unit,
    onToggleTag: (SessionTag) -> Unit,
    onToggleMood: (Mood) -> Unit,
    onClearFilters: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            val topBarState = rememberTopAppBarState()
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(id = R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = onClearFilters) {
                        Icon(
                            imageVector = Icons.Filled.FilterAltOff,
                            contentDescription = "Сбросить фильтры"
                        )
                    }
                },
                scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topBarState)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text(text = stringResource(id = R.string.add_session)) },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                onClick = { showDialog = true }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { StatsSection(uiState.stats) }
            item { FilterSection(uiState.filters, onToggleTag, onToggleMood) }
            item { RecommendationSection(uiState.recommendations) }
            item {
                Text(
                    text = stringResource(id = R.string.session_history),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (uiState.entries.isEmpty()) {
                item {
                    Text(
                        text = "Нет записей. Нажмите «Добавить запись», чтобы начать дневник.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                items(uiState.entries, key = { it.id }) { entry ->
                    SessionCard(entry)
                }
            }
        }
    }

    if (showDialog) {
        AddSessionDialog(
            onDismiss = { showDialog = false },
            onConfirm = { mood, intensity, tags, duration, notes, aftercare ->
                onAddSession(mood, intensity, tags, duration, notes, aftercare)
                showDialog = false
            }
        )
    }
}

@Composable
fun StatsSection(stats: TrackerStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(id = R.string.stats_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    icon = Icons.Outlined.AutoGraph,
                    title = "Всего",
                    value = stats.totalSessions.toString()
                )
                StatCard(
                    icon = Icons.Outlined.History,
                    title = "Серия",
                    value = "${stats.currentStreakDays} дн"
                )
                StatCard(
                    icon = Icons.Outlined.FavoriteBorder,
                    title = "Осознанность",
                    value = "${(stats.mindfulShare * 100).roundToInt()}%"
                )
            }

            Text(
                text = "В среднем ${"%.1f".format(stats.averageFrequencyPerWeek)} сесс./нед.",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Лучшая серия — ${stats.longestStreakDays} дней",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun StatCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, value: String) {
    ElevatedCard(
        modifier = Modifier.weight(1f),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = null)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun FilterSection(filters: TrackerFilters, onToggleTag: (SessionTag) -> Unit, onToggleMood: (Mood) -> Unit) {
    androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = "Фильтры", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(text = "Настроение", style = MaterialTheme.typography.labelLarge)
        FlowRow {
            Mood.values().forEach { mood ->
                val selected = mood in filters.moods
                FilterChip(
                    selected = selected,
                    onClick = { onToggleMood(mood) },
                    label = { Text(mood.displayName) },
                    colors = FilterChipDefaults.filterChipColors()
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Акценты", style = MaterialTheme.typography.labelLarge)
        FlowRow {
            SessionTag.values().forEach { tag ->
                val selected = tag in filters.tags
                AssistChip(
                    onClick = { onToggleTag(tag) },
                    label = { Text(tag.label) },
                    leadingIcon = if (selected) {
                        { Icon(Icons.Outlined.FavoriteBorder, contentDescription = null) }
                    } else null,
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
                    )
                )
            }
        }
    }
}

@Composable
fun RecommendationSection(recommendations: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(id = R.string.recommendations_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            recommendations.forEach { tip ->
                Text(text = "• $tip", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun SessionCard(entry: SessionEntry) {
    val formatter = remember { DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = formatter.format(entry.timestamp),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Настроение: ${entry.mood.displayName}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Интенсивность: ${entry.intensity}/10, длительность ${entry.durationMinutes} мин",
                style = MaterialTheme.typography.bodyMedium
            )
            if (entry.tags.isNotEmpty()) {
                FlowRow {
                    entry.tags.forEach { tag ->
                        AssistChip(onClick = {}, enabled = false, label = { Text(tag.label) })
                    }
                }
            }
            if (entry.notes.isNotBlank()) {
                Text(text = entry.notes, style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                text = if (entry.includedAftercare) "Была забота о себе после" else "После практики без особого ухода",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun AddSessionDialog(
    onDismiss: () -> Unit,
    onConfirm: (Mood, Int, Set<SessionTag>, Int, String, Boolean) -> Unit
) {
    var selectedMood by remember { mutableStateOf(Mood.RELAXED) }
    var intensity by remember { mutableStateOf(5f) }
    var selectedTags by remember { mutableStateOf(setOf<SessionTag>()) }
    var duration by remember { mutableStateOf("15") }
    var notes by remember { mutableStateOf("") }
    var aftercare by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Новая запись") },
        text = {
            androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "Настроение")
                FlowRow {
                    Mood.values().forEach { mood ->
                        FilterChip(
                            selected = selectedMood == mood,
                            onClick = { selectedMood = mood },
                            label = { Text(mood.displayName) }
                        )
                    }
                }
                Text(text = "Интенсивность: ${intensity.roundToInt()}")
                Slider(value = intensity, onValueChange = { intensity = it }, valueRange = 1f..10f, steps = 8)
                Text(text = "Акценты")
                FlowRow {
                    SessionTag.values().forEach { tag ->
                        val isSelected = tag in selectedTags
                        AssistChip(
                            onClick = {
                                selectedTags = selectedTags.toMutableSet().apply {
                                    if (!add(tag)) remove(tag)
                                }
                            },
                            label = { Text(tag.label) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it.filter { char -> char.isDigit() }.ifEmpty { "" } },
                    label = { Text("Длительность (мин)") }
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Заметки") }
                )
                AssistChip(
                    onClick = { aftercare = !aftercare },
                    label = { Text(if (aftercare) "После — забота о себе" else "После — без ухода") }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val durationValue = duration.toIntOrNull() ?: 15
                onConfirm(
                    selectedMood,
                    intensity.roundToInt(),
                    selectedTags,
                    durationValue,
                    notes,
                    aftercare
                )
            }) {
                Text(text = "Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

@Composable
fun FlowRow(content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}
