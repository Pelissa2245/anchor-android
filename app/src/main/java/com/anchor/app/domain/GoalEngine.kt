package com.anchor.app.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.WeekFields

enum class GoalType(val wireName: String) {
    BINARY("BINARY"), NUMBER("NUMBER"), DURATION("DURATION"), MAX_LIMIT("MAX_LIMIT"),
    MINIMUM("MINIMUM"), ROUTINE("ROUTINE"), PROJECT("PROJECT"), CHALLENGE("CHALLENGE"), ONE_TIME("ONE_TIME");

    companion object { fun from(value: String) = entries.firstOrNull { it.wireName == value } ?: BINARY }
}

enum class GoalFrequency { DAILY, WEEKLY, ONE_TIME }
enum class GoalStatus { ACTIVE, PAUSED, ARCHIVED }

object GoalEngine {
    fun isSuccessful(type: GoalType, value: Double, target: Double): Boolean = when (type) {
        GoalType.MAX_LIMIT -> value <= target
        GoalType.BINARY, GoalType.ONE_TIME -> value >= 1.0
        else -> value >= target
    }

    fun isScheduleComplete(
        frequency: GoalFrequency,
        successfulValues: List<Double>,
        type: GoalType,
        target: Double,
        weeklyTarget: Int = 1,
    ): Boolean = when (frequency) {
        GoalFrequency.DAILY -> successfulValues.any { isSuccessful(type, it, target) }
        GoalFrequency.WEEKLY -> successfulValues.count { isSuccessful(type, it, target) } >= weeklyTarget.coerceAtLeast(1)
        GoalFrequency.ONE_TIME -> successfulValues.any { isSuccessful(type, it, target) }
    }

    fun currentStreak(successfulDates: Set<LocalDate>, today: LocalDate): Int {
        var cursor = if (today in successfulDates) today else today.minusDays(1)
        var count = 0
        while (cursor in successfulDates) {
            count++
            cursor = cursor.minusDays(1)
        }
        return count
    }

    fun daysInCurrentWeek(today: LocalDate): List<LocalDate> {
        val first = today.with(WeekFields.ISO.dayOfWeek(), 1)
        return (0..6).map { first.plusDays(it.toLong()) }
    }

    fun earnedMilestones(totalVictories: Int): List<Int> = listOf(1, 7, 14, 30, 60, 90, 150, 365)
        .filter { totalVictories >= it }

    fun nextMilestone(totalVictories: Int): Int? = listOf(1, 7, 14, 30, 60, 90, 150, 365)
        .firstOrNull { totalVictories < it }

    fun weekdayCode(day: DayOfWeek): Int = day.value
}

data class PsalmProgress(
    val completed: Int,
    val remaining: Int,
    val percent: Int,
    val nextUnreadPsalm: Int?,
    val estimatedCompletion: LocalDate?,
)

object PsalmEngine {
    const val COUNT = 150
    val DEFAULT_START = LocalDate.of(2026, 12, 14)

    fun nextUnread(completedPsalms: Set<Int>): Int? = (1..COUNT).firstOrNull { it !in completedPsalms }

    fun progress(completedPsalms: Set<Int>, today: LocalDate, startDate: LocalDate): PsalmProgress {
        val completed = completedPsalms.count { it in 1..COUNT }
        val remaining = COUNT - completed
        val next = nextUnread(completedPsalms)
        val estimate = when {
            remaining == 0 -> null
            today.isBefore(startDate) -> startDate.plusDays((remaining - 1).toLong())
            else -> today.plusDays((remaining - 1).toLong())
        }
        return PsalmProgress(completed, remaining, (completed * 100) / COUNT, next, estimate)
    }
}

object SleepGoalCalculator {
    fun bedtimeMet(actualBedtimeMinute: Int, targetBedtimeMinute: Int): Boolean {
        val actual = actualBedtimeMinute.coerceIn(0, 1439)
        val target = targetBedtimeMinute.coerceIn(0, 1439)
        return if (target <= 6 * 60 && actual >= 18 * 60) true else actual <= target
    }

    fun durationMet(actualMinutes: Int, targetMinutes: Int): Boolean = actualMinutes >= targetMinutes.coerceAtLeast(0)
}
