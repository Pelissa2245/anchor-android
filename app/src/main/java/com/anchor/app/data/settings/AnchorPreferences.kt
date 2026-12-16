package com.anchor.app.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import com.anchor.app.notifications.ReminderScheduler
import com.anchor.app.notifications.WaterReminderScheduler
import java.time.LocalDate

private val Context.anchorDataStore by preferencesDataStore(name = "anchor_settings")

data class AnchorPreferences(
    val theme: String = "dark",
    val language: String = "en",
    val gamificationEnabled: Boolean = true,
    val reduceTransparency: Boolean = false,
    val reminderProfile: String = "HOME",
    val remindersEnabled: Boolean = false,
    val privacyMode: String = "GENERIC_LOCK",
    val quietStartHour: Int = 23,
    val quietEndHour: Int = 7,
    val psalmStartDate: LocalDate = LocalDate.of(2026, 12, 14),
    val bibleEdition: String = "Bíblia Ave Maria",
    val autolockEnabled: Boolean = false,
    val dailyNotificationLimit: Int = 8,
    val notificationSound: String = "glass",
    val enabledCategories: Set<String> = setOf("spiritual", "goals", "psalm", "general"),
    val lastNotificationAt: Long? = null,
    val nextNotificationAt: Long? = null,
    val dailyNotificationDate: String = LocalDate.now().toString(),
    val dailyNotificationCount: Int = 0,
    val intensiveFocusUntil: Long? = null,
    val homeGeofenceCipher: String = "",
    val homeGeofenceRadius: Float = 150f,
    val sleepTargetBedtimeMinute: Int = 21 * 60,
    val sleepTargetMinutes: Int = 8 * 60,
    val familyStyleEnabled: Boolean = false,
    val familyStyle: String = "MATERNAL",
    val equippedSkinId: String = "anchor_blue",
    val waterRemindersEnabled: Boolean = false,
    val waterGlassMl: Int = 250,
    val waterTargetMl: Int = 2000,
    val waterIntervalMinutes: Int = 90,
)

class AnchorPreferencesStore(private val context: Context) {
    private object Keys {
        val theme = stringPreferencesKey("theme")
        val language = stringPreferencesKey("language")
        val gamification = booleanPreferencesKey("gamification_enabled")
        val reduceTransparency = booleanPreferencesKey("reduce_transparency")
        val profile = stringPreferencesKey("reminder_profile")
        val reminders = booleanPreferencesKey("reminders_enabled")
        val privacyMode = stringPreferencesKey("privacy_mode")
        val quietStart = intPreferencesKey("quiet_start_hour")
        val quietEnd = intPreferencesKey("quiet_end_hour")
        val psalmStart = stringPreferencesKey("psalm_start_date")
        val bible = stringPreferencesKey("bible_edition")
        val lock = booleanPreferencesKey("autolock_enabled")
        val dailyLimit = intPreferencesKey("daily_notification_limit")
        val sound = stringPreferencesKey("notification_sound")
        val categories = stringPreferencesKey("enabled_categories")
        val lastDelivery = androidx.datastore.preferences.core.longPreferencesKey("last_notification_at")
        val nextDelivery = androidx.datastore.preferences.core.longPreferencesKey("next_notification_at")
        val dailyDate = stringPreferencesKey("daily_notification_date")
        val dailyCount = intPreferencesKey("daily_notification_count")
        val focusUntil = androidx.datastore.preferences.core.longPreferencesKey("intensive_focus_until")
        val homeCipher = stringPreferencesKey("home_geofence_cipher")
        val homeRadius = androidx.datastore.preferences.core.floatPreferencesKey("home_geofence_radius")
        val sleepBedtime = intPreferencesKey("sleep_target_bedtime_minute")
        val sleepDuration = intPreferencesKey("sleep_target_duration_minute")
        val familyEnabled = booleanPreferencesKey("family_style_enabled")
        val familyStyle = stringPreferencesKey("family_style")
        val equippedSkin = stringPreferencesKey("equipped_skin_id")
        val waterEnabled = booleanPreferencesKey("water_reminders_enabled")
        val waterGlass = intPreferencesKey("water_glass_ml")
        val waterTarget = intPreferencesKey("water_target_ml")
        val waterInterval = intPreferencesKey("water_interval_minutes")
    }

    val preferences: Flow<AnchorPreferences> = context.anchorDataStore.data.map { p ->
        AnchorPreferences(
            theme = p[Keys.theme] ?: "dark",
            language = p[Keys.language] ?: "en",
            gamificationEnabled = p[Keys.gamification] ?: true,
            reduceTransparency = p[Keys.reduceTransparency] ?: false,
            reminderProfile = p[Keys.profile] ?: "HOME",
            remindersEnabled = p[Keys.reminders] ?: false,
            privacyMode = p[Keys.privacyMode] ?: "GENERIC_LOCK",
            quietStartHour = p[Keys.quietStart] ?: 23,
            quietEndHour = p[Keys.quietEnd] ?: 7,
            psalmStartDate = runCatching { LocalDate.parse(p[Keys.psalmStart] ?: "2026-12-14") }.getOrDefault(LocalDate.of(2026, 12, 14)),
            bibleEdition = p[Keys.bible] ?: "Bíblia Ave Maria",
            autolockEnabled = p[Keys.lock] ?: false,
            dailyNotificationLimit = p[Keys.dailyLimit] ?: 8,
            notificationSound = p[Keys.sound] ?: "glass",
            enabledCategories = (p[Keys.categories] ?: "spiritual,goals,psalm,general").split(',').filter(String::isNotBlank).toSet(),
            lastNotificationAt = p[Keys.lastDelivery],
            nextNotificationAt = p[Keys.nextDelivery],
            dailyNotificationDate = p[Keys.dailyDate] ?: LocalDate.now().toString(),
            dailyNotificationCount = p[Keys.dailyCount] ?: 0,
            intensiveFocusUntil = p[Keys.focusUntil],
            homeGeofenceCipher = p[Keys.homeCipher] ?: "",
            homeGeofenceRadius = p[Keys.homeRadius] ?: 150f,
            sleepTargetBedtimeMinute = p[Keys.sleepBedtime] ?: 21 * 60,
            sleepTargetMinutes = p[Keys.sleepDuration] ?: 8 * 60,
            familyStyleEnabled = p[Keys.familyEnabled] ?: false,
            familyStyle = p[Keys.familyStyle] ?: "MATERNAL",
            equippedSkinId = p[Keys.equippedSkin] ?: "anchor_blue",
            waterRemindersEnabled = p[Keys.waterEnabled] ?: false,
            waterGlassMl = p[Keys.waterGlass] ?: 250,
            waterTargetMl = p[Keys.waterTarget] ?: 2000,
            waterIntervalMinutes = p[Keys.waterInterval] ?: 90,
        )
    }

    suspend fun setWaterSettings(enabled: Boolean, glassMl: Int, targetMl: Int, intervalMinutes: Int) {
        context.anchorDataStore.edit { prefs ->
            prefs[Keys.waterEnabled] = enabled
            prefs[Keys.waterGlass] = glassMl.coerceIn(100, 500)
            prefs[Keys.waterTarget] = targetMl.coerceIn(250, 5000)
            prefs[Keys.waterInterval] = intervalMinutes.coerceIn(30, 240)
        }
        WaterReminderScheduler.reconcile(context, preferences.first(), replaceExisting = true)
    }

    suspend fun setTheme(value: String) = writeAndReconcile { it[Keys.theme] = value; false }
    suspend fun setLanguage(value: String) = writeAndReconcile { it[Keys.language] = value; false }
    suspend fun setGamification(value: Boolean) = writeAndReconcile { it[Keys.gamification] = value; false }
    suspend fun setReduceTransparency(value: Boolean) = writeAndReconcile { it[Keys.reduceTransparency] = value; false }
    suspend fun setReminderProfile(value: String) = writeAndReconcile { it[Keys.profile] = value; true }
    suspend fun setRemindersEnabled(value: Boolean) = writeAndReconcile { it[Keys.reminders] = value; true }
    suspend fun setPrivacyMode(value: String) = writeAndReconcile { it[Keys.privacyMode] = value; false }
    suspend fun setQuietHours(start: Int, end: Int) = writeAndReconcile {
        it[Keys.quietStart] = start.coerceIn(0, 23); it[Keys.quietEnd] = end.coerceIn(0, 23)
        true
    }
    suspend fun setPsalmStartDate(value: LocalDate) = writeAndReconcile { it[Keys.psalmStart] = value.toString(); false }
    suspend fun setBibleEdition(value: String) = writeAndReconcile { it[Keys.bible] = value; false }
    suspend fun setAutolock(value: Boolean) = writeAndReconcile { it[Keys.lock] = value; false }
    suspend fun setDailyNotificationLimit(value: Int) = writeAndReconcile { it[Keys.dailyLimit] = value.coerceIn(1, 40); true }
    suspend fun setNotificationSound(value: String) = writeAndReconcile { it[Keys.sound] = value; true }
    suspend fun setEnabledCategory(category: String, enabled: Boolean) = writeAndReconcile { prefs ->
        val current = (prefs[Keys.categories] ?: "spiritual,goals,psalm,general").split(',').filter(String::isNotBlank).toMutableSet()
        if (enabled) current += category else current -= category
        prefs[Keys.categories] = current.joinToString(",")
        true
    }
    suspend fun setHomeGeofence(cipher: String, radius: Float) = writeAndReconcile { prefs ->
        prefs[Keys.homeCipher] = cipher
        prefs[Keys.homeRadius] = radius.coerceIn(50f, 1000f)
        true
    }
    suspend fun clearHomeGeofence() = writeAndReconcile { prefs -> prefs.remove(Keys.homeCipher); true }
    suspend fun setSleepTargets(bedtimeMinute: Int, durationMinutes: Int) = writeAndReconcile { prefs ->
        prefs[Keys.sleepBedtime] = bedtimeMinute.coerceIn(0, 1439)
        prefs[Keys.sleepDuration] = durationMinutes.coerceIn(180, 900)
        true
    }
    suspend fun setFamilyStyle(enabled: Boolean, style: String) = writeAndReconcile { prefs ->
        prefs[Keys.familyEnabled] = enabled
        prefs[Keys.familyStyle] = style
        true
    }
    suspend fun setEquippedSkin(value: String) = writeAndReconcile { it[Keys.equippedSkin] = value; false }
    suspend fun setFocusMode(durationMinutes: Int) = writeAndReconcile { prefs ->
        prefs[Keys.profile] = "FOCUS"
        prefs[Keys.focusUntil] = System.currentTimeMillis() + durationMinutes.coerceIn(10, 240) * 60_000L
        prefs[Keys.reminders] = true
        true
    }

    suspend fun updateDeliveryTime(nextAt: Long?) = context.anchorDataStore.edit { prefs -> if (nextAt == null) prefs.remove(Keys.nextDelivery) else prefs[Keys.nextDelivery] = nextAt }

    suspend fun tryReserveNotification(): Boolean {
        var reserved = false
        context.anchorDataStore.edit { prefs ->
            val today = LocalDate.now().toString()
            val count = if (prefs[Keys.dailyDate] == today) prefs[Keys.dailyCount] ?: 0 else 0
            if (count < (prefs[Keys.dailyLimit] ?: 8)) {
                prefs[Keys.dailyDate] = today
                prefs[Keys.dailyCount] = count + 1
                reserved = true
            }
        }
        return reserved
    }

    suspend fun recordNotificationDelivery(now: Long) = context.anchorDataStore.edit { prefs ->
        prefs[Keys.lastDelivery] = now
    }

    suspend fun resetForLocalDate(today: LocalDate = LocalDate.now()) = context.anchorDataStore.edit { prefs ->
        if (prefs[Keys.dailyDate] != today.toString()) {
            prefs[Keys.dailyDate] = today.toString()
            prefs[Keys.dailyCount] = 0
        }
    }

    private suspend fun writeAndReconcile(block: suspend (androidx.datastore.preferences.core.MutablePreferences) -> Boolean) {
        var reconcile = false
        context.anchorDataStore.edit { prefs -> reconcile = block(prefs) }
        if (reconcile) {
            val updated = preferences.first()
            ReminderScheduler.reconcile(context, updated, replaceExisting = true)
            WaterReminderScheduler.reconcile(context, updated, replaceExisting = true)
        }
    }
}
