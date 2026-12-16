package com.anchor.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WaterPolicyTest {
    @Test fun remindersRespectOptInSleepAndPersonalTarget() {
        assertTrue(WaterPolicy.shouldRemind(true, "HOME", 1750, 2000))
        assertFalse(WaterPolicy.shouldRemind(false, "HOME", 0, 2000))
        assertFalse(WaterPolicy.shouldRemind(true, "SLEEP", 0, 2000))
        assertFalse(WaterPolicy.shouldRemind(true, "AWAY", 2000, 2000))
        assertFalse(WaterPolicy.shouldRemind(true, "AWAY", 2250, 2000))
    }

    @Test fun intervalAndTargetAreBounded() {
        assertEquals(30 * 60_000L, WaterPolicy.intervalMillis(1))
        assertEquals(90 * 60_000L, WaterPolicy.intervalMillis(90))
        assertEquals(240 * 60_000L, WaterPolicy.intervalMillis(999))
        assertFalse(WaterPolicy.shouldRemind(true, "HOME", 250, 0))
    }
}
