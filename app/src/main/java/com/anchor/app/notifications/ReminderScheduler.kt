package com.anchor.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.anchor.app.AnchorApplication
import com.anchor.app.R
import com.anchor.app.content.ReflectionLibrary
import com.anchor.app.content.FamilyEncouragementLibrary
import com.anchor.app.domain.PsalmEngine
import com.anchor.app.data.settings.AnchorPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit
import kotlin.random.Random

object ReminderScheduler {
    const val UNIQUE_WORK = "anchor-reminder-next"

    suspend fun reconcile(context: Context, preferences: AnchorPreferences? = null, replaceExisting: Boolean) {
        val app = context.applicationContext as AnchorApplication
        var prefs = preferences ?: app.preferences.preferences.first()
        if (prefs.reminderProfile == "FOCUS" && (prefs.intensiveFocusUntil ?: 0L) <= System.currentTimeMillis()) {
            app.preferences.setReminderProfile("AWAY")
            prefs = app.preferences.preferences.first()
        }
        if (!prefs.remindersEnabled || prefs.reminderProfile == "SLEEP" || prefs.enabledCategories.isEmpty()) {
            WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK)
            app.preferences.updateDeliveryTime(null)
            return
        }
        val quietEndDelay = quietHoursRemainingMillis(prefs, LocalDateTime.now())
        val delay = quietEndDelay ?: randomIntervalMillis(prefs.reminderProfile)
        schedule(context, delay, replaceExisting)
    }

    suspend fun scheduleAfterDelivery(context: Context, prefs: AnchorPreferences) {
        if (!prefs.remindersEnabled || prefs.reminderProfile == "SLEEP" || prefs.enabledCategories.isEmpty()) return
        val today = LocalDate.now()
        val count = if (prefs.dailyNotificationDate == today.toString()) prefs.dailyNotificationCount else 0
        val delay = if (count >= prefs.dailyNotificationLimit) {
            Duration.between(LocalDateTime.now(), today.plusDays(1).atStartOfDay().plusMinutes(10)).toMillis().coerceAtLeast(60_000L)
        } else {
            quietHoursRemainingMillis(prefs, LocalDateTime.now()) ?: randomIntervalMillis(prefs.reminderProfile)
        }
        schedule(context, delay, replaceExisting = false)
    }

    private suspend fun schedule(context: Context, delayMillis: Long, replaceExisting: Boolean) {
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMillis.coerceAtLeast(1_000L), TimeUnit.MILLISECONDS)
            .addTag(UNIQUE_WORK)
            .build()
        val policy = if (replaceExisting) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.APPEND_OR_REPLACE
        WorkManager.getInstance(context).enqueueUniqueWork(UNIQUE_WORK, policy, request)
        (context.applicationContext as AnchorApplication).preferences.updateDeliveryTime(System.currentTimeMillis() + delayMillis)
    }

    private fun randomIntervalMillis(profile: String): Long {
        val (low, high) = when (profile) {
            "HOME" -> 15L to 30L
            "WORK_STUDY" -> 90L to 180L
            "FOCUS" -> 5L to 10L
            else -> 60L to 120L
        }
        return Random.nextLong(low, high + 1) * 60_000L
    }

    fun quietHoursRemainingMillis(prefs: AnchorPreferences, now: LocalDateTime): Long? {
        val start = prefs.quietStartHour.coerceIn(0, 23)
        val end = prefs.quietEndHour.coerceIn(0, 23)
        if (start == end) return null
        val hour = now.hour
        val isQuiet = if (start > end) hour >= start || hour < end else hour >= start && hour < end
        if (!isQuiet) return null
        val dayOffset = if (start > end && hour >= start) 1L else 0L
        val target = now.toLocalDate().plusDays(dayOffset).atTime(LocalTime.of(end, 0))
        return Duration.between(now, target).toMillis().coerceAtLeast(60_000L)
    }
}

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as? AnchorApplication ?: return Result.failure()
        val preferences = app.preferences
        var prefs = preferences.preferences.first()
        if (prefs.reminderProfile == "FOCUS" && (prefs.intensiveFocusUntil ?: 0L) <= System.currentTimeMillis()) {
            preferences.setReminderProfile("AWAY")
            prefs = preferences.preferences.first()
        }
        if (!prefs.remindersEnabled || prefs.reminderProfile == "SLEEP" || prefs.enabledCategories.isEmpty()) return Result.success()

        val today = LocalDate.now()
        preferences.resetForLocalDate(today)
        prefs = preferences.preferences.first()
        val count = if (prefs.dailyNotificationDate == today.toString()) prefs.dailyNotificationCount else 0
        val quietDelay = ReminderScheduler.quietHoursRemainingMillis(prefs, LocalDateTime.now())
        if (quietDelay != null || count >= prefs.dailyNotificationLimit) {
            ReminderScheduler.scheduleAfterDelivery(applicationContext, prefs)
            return Result.success()
        }
        if (!notificationsAllowed()) {
            ReminderScheduler.scheduleAfterDelivery(applicationContext, prefs)
            return Result.success()
        }

        val channelId = createReminderChannel(applicationContext, prefs)
        val reflection = ReflectionLibrary.forDate(today)
        val pt = prefs.language == "pt-BR"
        val category = prefs.enabledCategories.random()
        val fullText = when (category) {
            "goals" -> app.repository.activeGoals.first().randomOrNull()?.let {
                if (pt) "Um pequeno passo em ‘${it.name}’ já conta. Você pode retomar no seu ritmo." else "One small step on ‘${it.name}’ still counts. Pick it up at your pace."
            } ?: if (pt) reflection.portuguese else reflection.english
            "psalm" -> {
                val completed = app.repository.psalmReadings.first().filter { it.completedAt != null }.map { it.psalmNumber }.toSet()
                val next = PsalmEngine.nextUnread(completed)
                if (next == null) {
                    if (pt) "A Jornada dos 150 Salmos está concluída. Que bom ter caminhado no seu ritmo." else "Your 150 Psalms Journey is complete. Thank you for walking it at your own pace."
                } else if (pt) "Quando puder, reserve um momento para o Salmo $next." else "When you can, take a moment for Psalm $next."
            }
            "spiritual" -> if (prefs.familyStyleEnabled) FamilyEncouragementLibrary.forDay(today, prefs.familyStyle, pt)
                else if (pt) reflection.portuguese else reflection.english
            else -> if (prefs.familyStyleEnabled) FamilyEncouragementLibrary.forDay(today, prefs.familyStyle, pt)
                else if (pt) reflection.portuguese else reflection.english
        }
        val generic = if (prefs.language == "pt-BR") "Um momento para você no Anchor." else "A moment for you in Anchor."
        val content = if (prefs.privacyMode == "GENERIC_ALL") generic else fullText
        val builder = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_anchor_notification)
            .setContentTitle("Anchor")
            .setContentText(content)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(
                NotificationCompat.Builder(applicationContext, channelId)
                    .setSmallIcon(R.drawable.ic_anchor_notification)
                    .setContentTitle("Anchor")
                    .setContentText(generic)
                    .build(),
            )
            .setAutoCancel(true)
        if (prefs.privacyMode == "FULL") builder.setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        if (prefs.reminderProfile == "WORK_STUDY") builder.setSilent(true)
        if (preferences.tryReserveNotification()) {
            try {
                NotificationManagerCompat.from(applicationContext).notify(741, builder.build())
                preferences.recordNotificationDelivery(System.currentTimeMillis())
            } catch (_: SecurityException) {
                // Permission may be revoked between the check and delivery.
            }
        }
        ReminderScheduler.scheduleAfterDelivery(applicationContext, preferences.preferences.first())
        return Result.success()
    }

    private fun notificationsAllowed(): Boolean {
        if (!NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()) return false
        return Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    }


}

internal fun createReminderChannel(context: Context, preferences: AnchorPreferences): String {
    val silent = preferences.reminderProfile == "WORK_STUDY"
    val id = "anchor_${preferences.notificationSound}_${if (silent) "silent" else "gentle"}"
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(id) == null) {
            val importance = if (silent) NotificationManager.IMPORTANCE_LOW else NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(id, if (silent) "Anchor · quiet reminders" else "Anchor · gentle reminders", importance).apply {
                description = "Private reminders you control in Anchor and Android settings."
                if (silent) {
                    setSound(null, null)
                    enableVibration(true)
                } else {
                    val soundId = when (preferences.notificationSound) {
                        "bell" -> R.raw.notification_bell
                        "ambient" -> R.raw.notification_ambient
                        else -> R.raw.notification_glass
                    }
                    val uri = Uri.parse("android.resource://${context.packageName}/$soundId")
                    setSound(uri, AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build())
                    enableVibration(false)
                }
                lockscreenVisibility = NotificationCompat.VISIBILITY_PRIVATE
            }
            manager.createNotificationChannel(channel)
        }
    }
    return id
}

class ReminderRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val result = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = (context.applicationContext as AnchorApplication).preferences.preferences.first()
                ReminderScheduler.reconcile(context, prefs, replaceExisting = false)
                WaterReminderScheduler.reconcile(context, prefs, replaceExisting = false)
                if (intent.action == Intent.ACTION_BOOT_COMPLETED) com.anchor.app.location.GeofenceManager.restoreSavedHome(context)
            } finally {
                result.finish()
            }
        }
    }
}
