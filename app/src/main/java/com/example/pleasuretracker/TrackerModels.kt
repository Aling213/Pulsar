package com.example.pleasuretracker

import java.time.LocalDate
import java.time.LocalDateTime

data class SessionEntry(
    val id: Long,
    val timestamp: LocalDateTime,
    val mood: Mood,
    val intensity: Int,
    val tags: Set<SessionTag>,
    val durationMinutes: Int,
    val notes: String,
    val includedAftercare: Boolean
)

enum class Mood(val displayName: String) {
    RELAXED("Расслаблено"),
    ENERGETIC("Энергично"),
    STRESSED("Стресс"),
    CURIOUS("Любопытно"),
    CELEBRATORY("Празднично")
}

enum class SessionTag(val label: String) {
    SOLO("Соло"),
    WITH_PARTNER("С партнёром"),
    FANTASY("Фантазия"),
    TOYS("Игрушки"),
    MINDFULNESS("Осознанность"),
    QUICK_RELEASE("Быстрый релиз"),
    RITUAL("Ритуал"),
    AFTERCARE("Забота о себе")
}

data class TrackerFilters(
    val moods: Set<Mood> = emptySet(),
    val tags: Set<SessionTag> = emptySet()
)

data class TrackerStats(
    val totalSessions: Int = 0,
    val currentStreakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val averageFrequencyPerWeek: Double = 0.0,
    val mindfulShare: Double = 0.0
)

data class TrackerUiState(
    val entries: List<SessionEntry> = emptyList(),
    val allEntries: List<SessionEntry> = emptyList(),
    val filters: TrackerFilters = TrackerFilters(),
    val stats: TrackerStats = TrackerStats(),
    val recommendations: List<String> = emptyList()
)

fun List<SessionEntry>.uniqueActivityDates(): List<LocalDate> =
    map { it.timestamp.toLocalDate() }
        .distinct()
        .sorted()
