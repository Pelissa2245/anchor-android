package com.anchor.app.location

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.anchor.app.AnchorApplication
import com.anchor.app.data.settings.AnchorPreferences
import com.anchor.app.security.LocationCipher
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

object GeofenceManager {
    private const val HOME_ID = "anchor_home"

    suspend fun saveHome(context: Context, latitude: Double, longitude: Double, radiusMeters: Float) {
        check(hasRequiredPermissions(context)) { "Grant precise and background location access to register a home geofence." }
        val app = context.applicationContext as AnchorApplication
        val encryptedCoordinates = LocationCipher.encrypt("$latitude,$longitude")
        app.preferences.setHomeGeofence(encryptedCoordinates, radiusMeters)
        register(context, latitude, longitude, radiusMeters)
    }

    suspend fun restoreSavedHome(context: Context, preferences: AnchorPreferences? = null) {
        if (!hasRequiredPermissions(context)) return
        val app = context.applicationContext as? AnchorApplication ?: return
        val prefs = preferences ?: app.preferences.preferences.first()
        if (prefs.homeGeofenceCipher.isBlank()) return
        val values = LocationCipher.decrypt(prefs.homeGeofenceCipher).split(',')
        if (values.size != 2) return
        val latitude = values[0].toDoubleOrNull() ?: return
        val longitude = values[1].toDoubleOrNull() ?: return
        register(context, latitude, longitude, prefs.homeGeofenceRadius)
    }

    suspend fun clearHome(context: Context) {
        LocationServices.getGeofencingClient(context).removeGeofences(pendingIntent(context)).await()
        (context.applicationContext as AnchorApplication).preferences.clearHomeGeofence()
        (context.applicationContext as AnchorApplication).preferences.setReminderProfile("AWAY")
    }

    fun hasRequiredPermissions(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val background = Build.VERSION.SDK_INT < 29 || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine && background
    }

    private suspend fun register(context: Context, latitude: Double, longitude: Double, radiusMeters: Float) {
        val geofence = Geofence.Builder()
            .setRequestId(HOME_ID)
            .setCircularRegion(latitude, longitude, radiusMeters.coerceIn(50f, 1000f))
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_EXIT)
            .setNotificationResponsiveness(300_000)
            .build()
        val request = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofence(geofence)
            .build()
        LocationServices.getGeofencingClient(context).addGeofences(request, pendingIntent(context)).await()
    }

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, GeofenceBroadcastReceiver::class.java).setAction("com.anchor.app.GEOFENCE_TRANSITION")
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0
        return PendingIntent.getBroadcast(context, 681, intent, flags)
    }
}

class GeofenceBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val event = GeofencingEvent.fromIntent(intent) ?: return
        if (event.hasError()) return
        val hasHome = event.triggeringGeofences?.any { it.requestId == "anchor_home" } == true
        if (!hasHome) return
        val app = context.applicationContext as? AnchorApplication ?: return
        val profile = when (event.geofenceTransition) {
            Geofence.GEOFENCE_TRANSITION_ENTER -> "HOME"
            Geofence.GEOFENCE_TRANSITION_EXIT -> "AWAY"
            else -> return
        }
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            app.preferences.setReminderProfile(profile)
        }
    }
}
