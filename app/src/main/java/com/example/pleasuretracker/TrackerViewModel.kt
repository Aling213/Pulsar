package com.example.pleasuretracker

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import kotlin.math.max

class TrackerViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(TrackerUiState())
    val uiState: StateFlow<TrackerUiState> = _uiState.asStateFlow()

    init {
        val seededSessions = generateSeedSessions()
        _uiState.value = computeState(seededSessions, TrackerFilters())
    }

    fun addSession(
        mood: Mood,
        intensity: Int,
        tags: Set<SessionTag>,
        durationMinutes: Int,
        notes: String,
        includedAftercare: Boolean
    ) {
        val session = SessionEntry(
            id = System.currentTimeMillis(),
            timestamp = LocalDateTime.now(),
            mood = mood,
            intensity = intensity,
            tags = tags,
            durationMinutes = durationMinutes,
            notes = notes,
            includedAftercare = includedAftercare
        )
        val updatedEntries = listOf(session) + _uiState.value.allEntries
        _uiState.value = computeState(updatedEntries, _uiState.value.filters)
    }

    fun toggleTagFilter(tag: SessionTag) {
        val current = _uiState.value.filters
        val updated = current.copy(
            tags = current.tags.toMutableSet().apply {
                if (!add(tag)) remove(tag)
            }
        )
        _uiState.value = computeState(_uiState.value.allEntries, updated)
    }

    fun toggleMoodFilter(mood: Mood) {
        val current = _uiState.value.filters
        val updated = current.copy(
            moods = current.moods.toMutableSet().apply {
                if (!add(mood)) remove(mood)
            }
        )
        _uiState.value = computeState(_uiState.value.allEntries, updated)
    }

    fun clearFilters() {
        _uiState.value = computeState(_uiState.value.allEntries, TrackerFilters())
    }

    private fun computeState(allEntries: List<SessionEntry>, filters: TrackerFilters): TrackerUiState {
        val filtered = allEntries.filter { entry ->
            (filters.moods.isEmpty() || entry.mood in filters.moods) &&
                (filters.tags.isEmpty() || filters.tags.any { it in entry.tags })
        }
        return TrackerUiState(
            entries = filtered,
            allEntries = allEntries,
            filters = filters,
            stats = computeStats(allEntries),
            recommendations = buildRecommendations(allEntries)
        )
    }

    private fun computeStats(entries: List<SessionEntry>): TrackerStats {
        if (entries.isEmpty()) return TrackerStats()

        val total = entries.size
        val dates = entries.uniqueActivityDates()
        val today = LocalDate.now()
        val entryDates = entries.map { it.timestamp.toLocalDate() }.toSet()

        var streak = 0
        var streakCursor = today
        while (entryDates.contains(streakCursor)) {
            streak++
            streakCursor = streakCursor.minusDays(1)
        }

        var longest = 0
        var current = 0
        var lastDate: LocalDate? = null
        for (date in dates) {
            if (lastDate == null || ChronoUnit.DAYS.between(lastDate, date) == 1L) {
                current++
            } else {
                longest = max(longest, current)
                current = 1
            }
            lastDate = date
        }
        longest = max(longest, current)

        val spanDays = ChronoUnit.DAYS.between(dates.first(), dates.last()).toInt() + 1
        val weeks = max(1.0, spanDays / 7.0)
        val averagePerWeek = total / weeks
        val mindfulShare = if (total == 0) 0.0 else {
            val mindfulCount = entries.count { SessionTag.MINDFULNESS in it.tags || it.mood == Mood.RELAXED }
            mindfulCount.toDouble() / total
        }

        return TrackerStats(
            totalSessions = total,
            currentStreakDays = streak,
            longestStreakDays = longest,
            averageFrequencyPerWeek = averagePerWeek,
            mindfulShare = mindfulShare
        )
    }

    private fun buildRecommendations(entries: List<SessionEntry>): List<String> {
        if (entries.isEmpty()) {
            return listOf(
                "Попробуйте вести заметки о настроении до и после практики.",
                "Добавьте минуту дыхательных техник и растяжки как мягкое начало.",
                "Запланируйте приятный ритуал заботы о себе после сессии."
            )
        }

        val highIntensity = entries.count { it.intensity >= 8 }
        val stressedSessions = entries.count { it.mood == Mood.STRESSED }
        val mindfulSessions = entries.count { SessionTag.MINDFULNESS in it.tags }

        val tips = mutableListOf<String>()
        if (highIntensity > entries.size / 2) {
            tips += "Интенсивность часто высокая — экспериментируйте с медленным темпом и вниманием к дыханию."
        }
        if (stressedSessions > 0) {
            tips += "Есть записи в состоянии стресса — перед практикой сделайте 5 минут растяжки или медитации."
        }
        if (mindfulSessions < entries.size / 3) {
            tips += "Добавьте больше осознанности: настройте свет, музыку и ощущения, чтобы расширить спектр эмоций."
        }
        if (tips.isEmpty()) {
            tips += "Продолжайте разнообразие: чередуйте соло, фантазии и новые ритуалы для вдохновения."
        }
        tips += "Не забывайте отмечать заботу о себе после практики: вода, душ, любимый плед."
        return tips
    }

    private fun generateSeedSessions(): List<SessionEntry> {
        val now = LocalDateTime.now()
        return listOf(
            SessionEntry(
                id = 1L,
                timestamp = now.minusDays(1).withHour(23).withMinute(10),
                mood = Mood.RELAXED,
                intensity = 6,
                tags = setOf(SessionTag.SOLO, SessionTag.MINDFULNESS, SessionTag.RITUAL),
                durationMinutes = 25,
                notes = "Тёплая ванна, свечи, запись ощущений в дневник.",
                includedAftercare = true
            ),
            SessionEntry(
                id = 2L,
                timestamp = now.minusDays(3).withHour(7).withMinute(45),
                mood = Mood.STRESSED,
                intensity = 7,
                tags = setOf(SessionTag.QUICK_RELEASE),
                durationMinutes = 8,
                notes = "Помогло переключиться перед рабочей встречей.",
                includedAftercare = false
            ),
            SessionEntry(
                id = 3L,
                timestamp = now.minusDays(5).withHour(20).withMinute(30),
                mood = Mood.ENERGETIC,
                intensity = 9,
                tags = setOf(SessionTag.WITH_PARTNER, SessionTag.TOYS, SessionTag.AFTERCARE),
                durationMinutes = 40,
                notes = "Совместный эксперимент с новой игрушкой, обнялись после.",
                includedAftercare = true
            )
        )
    }
}
