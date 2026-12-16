package com.anchor.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class GoalEngineTest {
    @Test fun measurementTypesRespectTargets() {
        assertTrue(GoalEngine.isSuccessful(GoalType.BINARY, 1.0, 1.0))
        assertTrue(GoalEngine.isSuccessful(GoalType.NUMBER, 3.0, 3.0))
        assertTrue(GoalEngine.isSuccessful(GoalType.DURATION, 45.0, 30.0))
        assertTrue(GoalEngine.isSuccessful(GoalType.MAX_LIMIT, 2.0, 2.0))
        assertFalse(GoalEngine.isSuccessful(GoalType.MAX_LIMIT, 3.0, 2.0))
        assertFalse(GoalEngine.isSuccessful(GoalType.MINIMUM, 2.0, 3.0))
    }

    @Test fun weeklyRoutineCountsSuccessfulEntries() {
        assertTrue(GoalEngine.isScheduleComplete(GoalFrequency.WEEKLY, listOf(1.0, 0.0, 1.0), GoalType.BINARY, 1.0, 2))
        assertFalse(GoalEngine.isScheduleComplete(GoalFrequency.WEEKLY, listOf(1.0, 0.0), GoalType.BINARY, 1.0, 2))
    }

    @Test fun streakAllowsTodayOrMostRecentYesterdayAndResetsAcrossMissedDays() {
        val today = LocalDate.of(2026, 12, 15)
        assertEquals(2, GoalEngine.currentStreak(setOf(today, today.minusDays(1)), today))
        assertEquals(1, GoalEngine.currentStreak(setOf(today.minusDays(1), today.minusDays(3)), today))
        assertEquals(0, GoalEngine.currentStreak(emptySet(), today))
    }

    @Test fun milestonesAreCumulativeAndNextMilestoneIsOptional() {
        assertEquals(listOf(1, 7, 14), GoalEngine.earnedMilestones(20))
        assertEquals(30, GoalEngine.nextMilestone(20))
        assertNull(GoalEngine.nextMilestone(365))
    }

    @Test fun psalmProgressDoesNotResetAfterMissedDaysAndCompletesAt150() {
        val start = PsalmEngine.DEFAULT_START
        val progress = PsalmEngine.progress(setOf(1, 2, 3, 5), start.plusDays(20), start)
        assertEquals(4, progress.completed)
        assertEquals(146, progress.remaining)
        assertEquals(4, progress.nextUnreadPsalm)
        assertEquals(2, progress.percent)
        val completed = PsalmEngine.progress((1..PsalmEngine.COUNT).toSet(), start.plusDays(200), start)
        assertEquals(100, completed.percent)
        assertNull(completed.nextUnreadPsalm)
        assertNull(completed.estimatedCompletion)
    }

    @Test fun sleepTargetsArePersonalAndCanSpanMidnight() {
        assertTrue(SleepGoalCalculator.bedtimeMet(20 * 60 + 55, 21 * 60))
        assertFalse(SleepGoalCalculator.bedtimeMet(21 * 60 + 5, 21 * 60))
        assertTrue(SleepGoalCalculator.bedtimeMet(23 * 60, 2 * 60))
        assertTrue(SleepGoalCalculator.durationMet(480, 480))
        assertFalse(SleepGoalCalculator.durationMet(450, 480))
    }
}
