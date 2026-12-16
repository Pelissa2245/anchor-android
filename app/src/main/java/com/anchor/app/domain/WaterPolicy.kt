package com.anchor.app.domain

/** Personal, editable reminder settings. A target is never a medical recommendation. */
object WaterPolicy {
    fun shouldRemind(enabled: Boolean, profile: String, consumedMl: Int, targetMl: Int): Boolean =
        enabled && profile != "SLEEP" && consumedMl < targetMl.coerceIn(250, 5000)

    fun intervalMillis(minutes: Int): Long = minutes.coerceIn(30, 240) * 60_000L
}
