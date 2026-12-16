package com.anchor.app.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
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
import com.anchor.app.data.settings.AnchorPreferences
import com.anchor.app.domain.WaterPolicy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID
import java.util.concurrent.TimeUnit

object WaterReminderScheduler {
    const val WORK = "anchor-water-next"
    const val NOTIFICATION_ID = 742

    suspend fun reconcile(context: Context, prefs: AnchorPreferences, replaceExisting: Boolean) {
        val manager = WorkManager.getInstance(context)
        if (!prefs.remindersEnabled || !prefs.waterRemindersEnabled || prefs.reminderProfile == "SLEEP") {
            manager.cancelUniqueWork(WORK)
            return
        }
        val delay = ReminderScheduler.quietHoursRemainingMillis(prefs, LocalDateTime.now())
            ?: WaterPolicy.intervalMillis(prefs.waterIntervalMinutes)
        enqueue(context, delay, if (replaceExisting) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP)
    }

    fun scheduleNext(context: Context, prefs: AnchorPreferences, waitForTomorrow: Boolean = false) {
        if (!prefs.remindersEnabled || !prefs.waterRemindersEnabled || prefs.reminderProfile == "SLEEP") return
        val now = LocalDateTime.now()
        val delay = when {
            waitForTomorrow -> Duration.between(now, now.toLocalDate().plusDays(1).atStartOfDay().plusMinutes(10)).toMillis()
            else -> ReminderScheduler.quietHoursRemainingMillis(prefs, now)
                ?: WaterPolicy.intervalMillis(prefs.waterIntervalMinutes)
        }
        enqueue(context, delay, ExistingWorkPolicy.APPEND_OR_REPLACE)
    }

    private fun enqueue(context: Context, delay: Long, policy: ExistingWorkPolicy) {
        val work = OneTimeWorkRequestBuilder<WaterReminderWorker>()
            .setInitialDelay(delay.coerceAtLeast(60_000L), TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(WORK, policy, work)
    }
}

class WaterReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    @SuppressLint("MissingPermission")
    override suspend fun doWork(): Result {
        val app = applicationContext as? AnchorApplication ?: return Result.failure()
        val prefs = app.preferences.preferences.first()
        if (!prefs.remindersEnabled || !prefs.waterRemindersEnabled || prefs.reminderProfile == "SLEEP") return Result.success()
        if (ReminderScheduler.quietHoursRemainingMillis(prefs, LocalDateTime.now()) != null) {
            WaterReminderScheduler.scheduleNext(applicationContext, prefs)
            return Result.success()
        }
        val consumed = app.repository.waterTotal(LocalDate.now())
        if (!WaterPolicy.shouldRemind(true, prefs.reminderProfile, consumed, prefs.waterTargetMl)) {
            WaterReminderScheduler.scheduleNext(applicationContext, prefs, waitForTomorrow = true)
            return Result.success()
        }
        val allowed = NotificationManagerCompat.from(applicationContext).areNotificationsEnabled() &&
            (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
        if (!allowed) {
            WaterReminderScheduler.scheduleNext(applicationContext, prefs)
            return Result.success()
        }
        if (!app.preferences.tryReserveNotification()) {
            WaterReminderScheduler.scheduleNext(applicationContext, prefs, waitForTomorrow = true)
            return Result.success()
        }
        val pt = prefs.language == "pt-BR"
        val generic = if (pt) "Um momento para você no Anchor." else "A moment for you in Anchor."
        val genericAll = prefs.privacyMode == "GENERIC_ALL"
        val content = if (genericAll) generic else if (pt) "Que tal beber um copo de água?" else "How about a glass of water?"
        val actionLabel = if (genericAll) (if (pt) "Registrar" else "Log") else if (pt) "Bebi um copo" else "I drank a glass"
        val token = UUID.randomUUID().toString()
        val intent = Intent(applicationContext, WaterActionReceiver::class.java)
            .setAction(WaterActionReceiver.ACTION)
            .setData(Uri.parse("anchor-water://record/$token"))
            .putExtra(WaterActionReceiver.EXTRA_ML, prefs.waterGlassMl.coerceIn(100, 500))
        val action = PendingIntent.getBroadcast(
            applicationContext, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_ONE_SHOT,
        )
        val channel = createReminderChannel(applicationContext, prefs)
        val publicVersion = NotificationCompat.Builder(applicationContext, channel)
            .setSmallIcon(R.drawable.ic_anchor_notification)
            .setContentTitle("Anchor").setContentText(generic).build()
        val notification = NotificationCompat.Builder(applicationContext, channel)
            .setSmallIcon(R.drawable.ic_anchor_notification)
            .setContentTitle("Anchor").setContentText(content)
            .setVisibility(if (prefs.privacyMode == "FULL") NotificationCompat.VISIBILITY_PUBLIC else NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(publicVersion)
            .addAction(0, actionLabel, action)
            .setAutoCancel(true)
            .apply { if (prefs.reminderProfile == "WORK_STUDY") setSilent(true) }
            .build()
        try {
            NotificationManagerCompat.from(applicationContext).notify(WaterReminderScheduler.NOTIFICATION_ID, notification)
            app.preferences.recordNotificationDelivery(System.currentTimeMillis())
        } catch (_: SecurityException) {
            // Notification permission can be revoked after the check.
        }
        WaterReminderScheduler.scheduleNext(applicationContext, prefs)
        return Result.success()
    }
}

class WaterActionReceiver : BroadcastReceiver() {
    companion object {
        const val ACTION = "com.anchor.app.action.RECORD_WATER"
        const val EXTRA_ML = "water_ml"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION || intent.data?.scheme != "anchor-water" || intent.data?.host != "record") return
        val token = intent.data?.lastPathSegment ?: return
        if (runCatching { UUID.fromString(token) }.isFailure) return
        val amount = intent.getIntExtra(EXTRA_ML, 0)
        if (amount !in 100..500) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as? AnchorApplication ?: return@launch
                val saved = runCatching {
                    app.repository.addWater("notification:$token", LocalDate.now(), amount)
                }.isSuccess
                if (saved) NotificationManagerCompat.from(context).cancel(WaterReminderScheduler.NOTIFICATION_ID)
            } finally {
                pending.finish()
            }
        }
    }
}
