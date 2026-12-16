package com.anchor.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*

import android.Manifest
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BatterySaver
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import com.anchor.app.ui.theme.argbColor
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import com.anchor.app.AnchorApplication
import com.anchor.app.data.local.CosmeticSkinEntity
import com.anchor.app.data.settings.AnchorPreferences
import com.anchor.app.location.GeofenceManager
import com.anchor.app.security.LocationCipher
import com.anchor.app.ui.AnchorViewModel
import com.anchor.app.update.GitHubUpdater
import com.anchor.app.update.ReleaseUpdate
import com.anchor.app.update.UpdateCheckResult
import com.anchor.app.update.UpdateInstallResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.File
import java.time.Instant
import java.time.ZoneId

@Composable
fun SettingsScreen(vm: AnchorViewModel, preferences: AnchorPreferences, contentPadding: PaddingValues) {
    val context = LocalContext.current
    val app = context.applicationContext as AnchorApplication
    val scope = rememberCoroutineScope()
    val pt = preferences.language == "pt-BR"
    val pillars by vm.pillars.collectAsState()
    val batteryManager = remember { context.getSystemService(PowerManager::class.java) }
    val batteryUnrestricted = remember { batteryManager.isIgnoringBatteryOptimizations(context.packageName) }
    val notificationsEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
    val fineLocationGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
    val backgroundLocationGranted = Build.VERSION.SDK_INT < 29 || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_BACKGROUND_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
    val updater = remember { GitHubUpdater(context) }
    var updateStatus by remember { mutableStateOf("") }
    var latestUpdate by remember { mutableStateOf<ReleaseUpdate?>(null) }
    var downloadedApk by remember { mutableStateOf<File?>(null) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var categoryName by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedCategory = categoryName?.let { name -> SettingsCategory.entries.firstOrNull { it.name == name } }
    var showInfo by rememberSaveable { mutableStateOf(false) }
    var showUpdateInfo by remember { mutableStateOf(false) }
    var deletePillar by remember { mutableStateOf<com.anchor.app.data.local.PillarEntity?>(null) }
    BackHandler(enabled = selectedCategory != null) {
        categoryName = null
        showInfo = false
    }
    var showSupport by remember { mutableStateOf(false) }
    var showAddPillar by remember { mutableStateOf(false) }
    var showEditPillar by remember { mutableStateOf<com.anchor.app.data.local.PillarEntity?>(null) }
    var newPillarName by remember { mutableStateOf("") }
    var pillarName by remember { mutableStateOf("") }
    var pillarDescription by remember { mutableStateOf("") }
    var radius by remember(preferences.homeGeofenceRadius) { mutableStateOf(preferences.homeGeofenceRadius) }
    var locationMessage by remember { mutableStateOf("") }
    var startHour by remember(preferences.quietStartHour) { mutableStateOf(preferences.quietStartHour.toFloat()) }
    var endHour by remember(preferences.quietEndHour) { mutableStateOf(preferences.quietEndHour.toFloat()) }
    var dailyLimit by remember(preferences.dailyNotificationLimit) { mutableStateOf(preferences.dailyNotificationLimit.toFloat()) }
    var sleepHour by remember(preferences.sleepTargetBedtimeMinute) { mutableStateOf((preferences.sleepTargetBedtimeMinute / 60).toFloat()) }
    var sleepGoalHours by remember(preferences.sleepTargetMinutes) { mutableStateOf((preferences.sleepTargetMinutes / 60f)) }
    val currentVersion = context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0.1.0"

    suspend fun captureHomeLocation() {
        locationMessage = t(pt, "Getting the current location…", "Obtendo a localização atual…")
        try {
            val result = LocationServices.getFusedLocationProviderClient(context)
                .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, CancellationTokenSource().token)
                .await() ?: throw IllegalStateException(t(pt, "Location was unavailable. Try again when location services are on.", "Localização indisponível. Tente novamente com os serviços de localização ativos."))
            GeofenceManager.saveHome(context, result.latitude, result.longitude, radius)
            locationMessage = t(pt, "Home reminder area saved on this device.", "Área de lembrete de casa salva neste aparelho.")
        } catch (error: Exception) {
            locationMessage = error.message ?: t(pt, "Could not register the home area.", "Não foi possível registrar a área de casa.")
        }
    }

    val backgroundLocationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) scope.launch { captureHomeLocation() }
        else locationMessage = t(pt, "Background location was not granted. You can still choose reminder profiles manually.", "A localização em segundo plano não foi liberada. Você ainda pode escolher perfis manualmente.")
    }
    val foregroundLocationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        val fine = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (!fine) locationMessage = t(pt, "Precise location was not granted. Home geofencing needs it.", "A localização precisa não foi liberada. A geocerca de casa precisa dela.")
        else if (Build.VERSION.SDK_INT >= 29 && !backgroundLocationGranted) {
            locationMessage = t(pt, "Allow all the time for geofence transitions while Anchor is closed.", "Permita o acesso o tempo todo para receber transições da geocerca com o Anchor fechado.")
            backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        } else scope.launch { captureHomeLocation() }
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) scope.launch { app.preferences.setRemindersEnabled(true) }
    }

    fun downloadUpdate() {
        val release = latestUpdate ?: return
        scope.launch {
            isDownloadingUpdate = true
            try {
                downloadedApk = updater.downloadAndVerify(release)
                updateStatus = t(pt, "Download and verification complete.", "Download e verificação concluídos.")
            } catch (error: Exception) {
                downloadedApk = null
                updateStatus = error.message ?: t(pt, "Download or verification failed.", "Falha no download ou na verificação.")
            } finally { isDownloadingUpdate = false }
        }
    }

    key(selectedCategory) {
    LazyColumn(
        Modifier.fillMaxSize().padding(contentPadding),
        contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        item {
            if (selectedCategory == null) {
                PageHeader(t(pt, "Settings", "Ajustes"))
            } else {
                SettingsDetailHeader(selectedCategory, pt, onBack = { categoryName = null; showInfo = false }, onInfo = { showInfo = true })
            }
        }
        if (selectedCategory == null) {
            SettingsCategory.entries.forEach { category ->
                item(key = category.name) {
                    SettingsCategoryRow(category, pt) { categoryName = category.name }
                }
            }
        }
        if (selectedCategory == SettingsCategory.APPEARANCE) item {
            AnchorCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Outlined.Palette, null, tint = MaterialTheme.colorScheme.primary)
                    Column(Modifier.weight(1f)) {
                        Text(t(pt, "Appearance", "Aparência"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 10.dp)) {
                    listOf("dark" to t(pt, "Dark", "Escuro"), "light" to t(pt, "Light", "Claro"), "system" to t(pt, "System", "Sistema")).forEach { (key, label) ->
                        FilterChip(selected = preferences.theme == key, onClick = { scope.launch { app.preferences.setTheme(key) } }, label = { Text(label) })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                    Text(t(pt, "Reduce transparency", "Reduzir transparência"), modifier = Modifier.weight(1f))
                    Switch(checked = preferences.reduceTransparency, onCheckedChange = { scope.launch { app.preferences.setReduceTransparency(it) } })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = preferences.language == "en", onClick = { scope.launch { app.preferences.setLanguage("en") } }, label = { Text("English") }, leadingIcon = { Icon(Icons.Outlined.Language, null) })
                    FilterChip(selected = preferences.language == "pt-BR", onClick = { scope.launch { app.preferences.setLanguage("pt-BR") } }, label = { Text("Português") }, leadingIcon = { Icon(Icons.Outlined.Language, null) })
                }
            }
        }
        if (selectedCategory == SettingsCategory.REMINDERS) item {
            AnchorCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.NotificationsNone, null, tint = MaterialTheme.colorScheme.secondary)
                    Text(t(pt, "Reminder settings", "Lembretes"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 10.dp).weight(1f))
                    Switch(checked = preferences.remindersEnabled, onCheckedChange = { enabled ->
                        if (enabled && Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else scope.launch { app.preferences.setRemindersEnabled(enabled) }
                    })
                }
                Text(t(pt, "Profile", "Perfil"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 14.dp))
                val profileRows = listOf(
                    listOf("HOME", "AWAY"),
                    listOf("WORK_STUDY", "FOCUS"),
                    listOf("SLEEP"),
                )
                profileRows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.padding(top = 5.dp)) {
                        row.forEach { profile ->
                            FilterChip(
                                selected = preferences.reminderProfile == profile,
                                onClick = { scope.launch { app.preferences.setReminderProfile(profile) } },
                                label = { Text(profileLabel(profile, pt)) },
                            )
                        }
                    }
                }
                val intervalLabel = when (preferences.reminderProfile) {
                    "HOME" -> "15–30 min"
                    "WORK_STUDY" -> "90–180 min"
                    "FOCUS" -> "5–10 min"
                    "SLEEP" -> t(pt, "No reminders", "Sem lembretes")
                    else -> "60–120 min"
                }
                Text(intervalLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 7.dp))
                Text(t(pt, "Quiet hours", "Silêncio"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 14.dp))
                Text(t(pt, "From ${startHour.toInt()}:00 to ${endHour.toInt()}:00", "Das ${startHour.toInt()}:00 às ${endHour.toInt()}:00"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Slider(startHour, { startHour = it }, valueRange = 0f..23f, steps = 22, onValueChangeFinished = { scope.launch { app.preferences.setQuietHours(startHour.toInt(), endHour.toInt()) } })
                Slider(endHour, { endHour = it }, valueRange = 0f..23f, steps = 22, onValueChangeFinished = { scope.launch { app.preferences.setQuietHours(startHour.toInt(), endHour.toInt()) } })
                Text(t(pt, "Daily notification limit: ${dailyLimit.toInt()}", "Limite diário: ${dailyLimit.toInt()}"), style = MaterialTheme.typography.labelLarge)
                Slider(dailyLimit, { dailyLimit = it }, valueRange = 1f..20f, steps = 18, onValueChangeFinished = { scope.launch { app.preferences.setDailyNotificationLimit(dailyLimit.toInt()) } })
                Text(t(pt, "Reminder categories", "Categorias de lembretes"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 7.dp))
                listOf("spiritual", "goals", "psalm", "general").forEach { category ->
                    Row(Modifier.fillMaxWidth().clickable { scope.launch { app.preferences.setEnabledCategory(category, category !in preferences.enabledCategories) } }, verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(category in preferences.enabledCategories, { enabled -> scope.launch { app.preferences.setEnabledCategory(category, enabled) } })
                        Text(categoryLabel(category, pt))
                    }
                }
                Text(t(pt, "Notification sound", "Som de notificação"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 7.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("glass", "bell", "ambient").forEach { sound ->
                        FilterChip(
                            selected = preferences.notificationSound == sound,
                            onClick = { scope.launch { app.preferences.setNotificationSound(sound) } },
                            label = { Text(soundLabel(sound, pt)) },
                        )
                    }
                }
                OutlinedButton(onClick = {
                    val soundId = when (preferences.notificationSound) {
                        "bell" -> com.anchor.app.R.raw.notification_bell
                        "ambient" -> com.anchor.app.R.raw.notification_ambient
                        else -> com.anchor.app.R.raw.notification_glass
                    }
                    MediaPlayer.create(context, soundId)?.apply {
                        setVolume(.22f, .22f)
                        setOnCompletionListener { it.release() }
                        start()
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text(t(pt, "Preview sound", "Ouvir prévia")) }
                Row(Modifier.fillMaxWidth().padding(top = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(t(pt, "Family-style encouragement", "Mensagens em tom familiar"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    }
                    Switch(checked = preferences.familyStyleEnabled, onCheckedChange = { enabled -> scope.launch { app.preferences.setFamilyStyle(enabled, preferences.familyStyle) } })
                }
                if (preferences.familyStyleEnabled) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.horizontalScroll(androidx.compose.foundation.rememberScrollState())) {
                        listOf("MATERNAL", "FATHERLY", "GRANDMOTHERLY", "GRANDFATHERLY").forEach { style ->
                            FilterChip(selected = preferences.familyStyle == style, onClick = { scope.launch { app.preferences.setFamilyStyle(true, style) } }, label = { Text(familyStyleLabel(style, pt)) })
                        }
                    }
                }
            }
        }
        if (selectedCategory == SettingsCategory.PRIVACY) item {
            AnchorCard {
                Text(t(pt, "Notification privacy", "Privacidade das notificações"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                listOf("FULL", "GENERIC_LOCK", "GENERIC_ALL").forEach { mode ->
                    Row(Modifier.fillMaxWidth().clickable { scope.launch { app.preferences.setPrivacyMode(mode) } }, verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(preferences.privacyMode == mode, { scope.launch { app.preferences.setPrivacyMode(mode) } })
                        Text(privacyLabel(mode, pt), style = MaterialTheme.typography.bodySmall)
                    }
                }
                Button(onClick = { context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)) }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) { Text(t(pt, "Open Android notification settings", "Abrir ajustes de notificações do Android")) }
            }
        }
        if (selectedCategory == SettingsCategory.LOCATION) item {
            AnchorCard {
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.LocationOn, null, tint = MaterialTheme.colorScheme.tertiary); Text(t(pt, "Home reminder area", "Área de lembrete de casa"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 9.dp)) }
                Text(t(pt, "Radius: ${radius.toInt()} m", "Raio: ${radius.toInt()} m"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 10.dp))
                Slider(radius, { radius = it }, valueRange = 50f..500f, steps = 8, onValueChangeFinished = {
                    if (preferences.homeGeofenceCipher.isNotBlank()) scope.launch {
                        app.preferences.setHomeGeofence(preferences.homeGeofenceCipher, radius)
                        runCatching { GeofenceManager.restoreSavedHome(context) }
                    }
                })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        if (!fineLocationGranted) foregroundLocationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                        else if (Build.VERSION.SDK_INT >= 29 && !backgroundLocationGranted) backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                        else scope.launch { captureHomeLocation() }
                    }, modifier = Modifier.weight(1f)) { Text(t(pt, "Register home", "Registrar casa")) }
                    if (preferences.homeGeofenceCipher.isNotBlank()) OutlinedButton(onClick = { scope.launch { runCatching { GeofenceManager.clearHome(context) }; locationMessage = t(pt, "Home geofence removed.", "Geocerca de casa removida.") } }) { Text(t(pt, "Remove", "Remover")) }
                }
                if (locationMessage.isNotBlank()) Text(locationMessage, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.padding(top = 6.dp))
            }
        }
        if (selectedCategory == SettingsCategory.WATER) item {
            var glass by remember(preferences.waterGlassMl) { mutableStateOf(preferences.waterGlassMl.toFloat()) }
            var target by remember(preferences.waterTargetMl) { mutableStateOf(preferences.waterTargetMl.toFloat()) }
            var interval by remember(preferences.waterIntervalMinutes) { mutableStateOf(preferences.waterIntervalMinutes.toFloat()) }
            fun saveWater(enabled: Boolean = preferences.waterRemindersEnabled) {
                scope.launch {
                    app.preferences.setWaterSettings(enabled, glass.toInt(), target.toInt(), interval.toInt())
                }
            }
            AnchorCard {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocalDrink, null, tint = MaterialTheme.colorScheme.tertiary)
                    Text(t(pt, "Water reminders", "Lembretes de água"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 10.dp).weight(1f))
                    Switch(checked = preferences.waterRemindersEnabled, onCheckedChange = { saveWater(it) })
                }
                Text(t(pt, "Glass size: ${glass.toInt()} ml", "Tamanho do copo: ${glass.toInt()} ml"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 10.dp))
                Slider(glass, { glass = it }, valueRange = 100f..500f, steps = 7, onValueChangeFinished = { saveWater() })
                Text(t(pt, "Personal daily target: ${target.toInt()} ml", "Meta diária pessoal: ${target.toInt()} ml"), style = MaterialTheme.typography.labelLarge)
                Slider(target, { target = it }, valueRange = 250f..5000f, steps = 18, onValueChangeFinished = { saveWater() })
                Text(t(pt, "Reminder interval: ${interval.toInt()} min", "Intervalo dos lembretes: ${interval.toInt()} min"), style = MaterialTheme.typography.labelLarge)
                Slider(interval, { interval = it }, valueRange = 30f..240f, steps = 6, onValueChangeFinished = { saveWater() })
            }
        }
        if (selectedCategory == SettingsCategory.SLEEP) item {
            AnchorCard {
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.Security, null, tint = MaterialTheme.colorScheme.primary); Text(t(pt, "Sleep and rest", "Sono e descanso"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 9.dp)) }
                Text(t(pt, "Bedtime target: ${sleepHour.toInt()}:00", "Horário-alvo: ${sleepHour.toInt()}:00"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 10.dp))
                Slider(sleepHour, { sleepHour = it }, valueRange = 18f..23f, steps = 4, onValueChangeFinished = { scope.launch { app.preferences.setSleepTargets(sleepHour.toInt() * 60, (sleepGoalHours * 60).toInt()) } })
                Text(t(pt, "Sleep duration target: ${sleepGoalHours.toInt()} hours", "Duração-alvo: ${sleepGoalHours.toInt()} horas"), style = MaterialTheme.typography.labelLarge)
                Slider(sleepGoalHours, { sleepGoalHours = it }, valueRange = 6f..10f, steps = 7, onValueChangeFinished = { scope.launch { app.preferences.setSleepTargets(sleepHour.toInt() * 60, (sleepGoalHours * 60).toInt()) } })
            }
        }
        if (selectedCategory == SettingsCategory.DIAGNOSTICS) item {
            AnchorCard {
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.BatterySaver, null, tint = MaterialTheme.colorScheme.secondary); Text(t(pt, "HyperOS reliability guide", "Guia de confiabilidade no HyperOS"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 9.dp)) }
                Text(t(pt, "Device: ${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE}", "Aparelho: ${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE}"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                val diagnostics = listOf(
                    t(pt, "Notifications enabled", "Notificações ativadas") to notificationsEnabled,
                    t(pt, "Precise location granted", "Localização precisa liberada") to fineLocationGranted,
                    t(pt, "Background location granted", "Localização em segundo plano liberada") to backgroundLocationGranted,
                    t(pt, "Battery unrestricted", "Bateria sem restrições") to batteryUnrestricted,
                )
                diagnostics.forEach { (label, enabled) ->
                    Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        Text(if (enabled) t(pt, "Ready", "Ativo") else t(pt, "Needs attention", "Requer atenção"), style = MaterialTheme.typography.labelSmall, color = if (enabled) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary)
                    }
                }
                OutlinedButton(onClick = { context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text(t(pt, "Open Anchor app settings", "Abrir ajustes do Anchor")) }
            }
        }
        if (selectedCategory == SettingsCategory.UPDATES) item {
            AnchorCard {
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.Update, null, tint = MaterialTheme.colorScheme.primary); Text(t(pt, "Update Anchor", "Atualizar Anchor"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 9.dp)) }
                Text(t(pt, "Installed version $currentVersion", "Versão instalada $currentVersion"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 12.dp)) {
                    Button(onClick = {
                        scope.launch {
                            isCheckingUpdate = true
                            updateStatus = ""
                            try {
                                when (val result = updater.checkForUpdate()) {
                                    is UpdateCheckResult.Current -> { latestUpdate = null; updateStatus = t(pt, "You have the latest release (${result.versionName}).", "Você já tem a versão mais recente (${result.versionName}).") }
                                    is UpdateCheckResult.Available -> { latestUpdate = result.release; downloadedApk = null; showUpdateInfo = true; updateStatus = t(pt, "Version ${result.release.versionName} is ready to download.", "A versão ${result.release.versionName} está pronta para baixar.") }
                                }
                            } catch (error: Exception) {
                                updateStatus = error.message ?: t(pt, "Could not check GitHub releases.", "Não foi possível consultar as versões no GitHub.")
                            } finally { isCheckingUpdate = false }
                        }
                    }, modifier = Modifier.weight(1f), enabled = !isCheckingUpdate) { Text(if (isCheckingUpdate) t(pt, "Checking…", "Verificando…") else t(pt, "Check update", "Verificar atualização")) }
                    if (latestUpdate != null) OutlinedButton(onClick = { downloadUpdate() }, enabled = !isDownloadingUpdate) {
                        Text(if (isDownloadingUpdate) t(pt, "Downloading…", "Baixando…") else t(pt, "Download", "Baixar"))
                    }
                }
                downloadedApk?.let { file ->
                    Button(onClick = {
                        runCatching {
                            when (updater.requestInstall(file)) {
                                UpdateInstallResult.PermissionRequired -> updateStatus = t(pt, "Allow Anchor to install apps, return here, and tap Install update again.", "Permita que o Anchor instale apps, volte aqui e toque em Instalar atualização novamente.")
                                UpdateInstallResult.ReadyForSystemConfirmation -> updateStatus = t(pt, "Confirm the Android package installer prompt to finish.", "Confirme a solicitação do instalador do Android para concluir.")
                            }
                        }.onFailure { updateStatus = it.message ?: t(pt, "Could not open the package installer.", "Não foi possível abrir o instalador de pacotes.") }
                    }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text(t(pt, "Install update", "Instalar atualização")) }
                }
                if (updateStatus.isNotBlank()) Text(updateStatus, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.padding(top = 8.dp))
                if (latestUpdate?.releaseNotes?.isNotBlank() == true) TextButton(onClick = { showUpdateInfo = true }) { Text(t(pt, "Release details", "Detalhes da versão")) }
            }
        }
        if (selectedCategory == SettingsCategory.SUPPORT) item {
            AnchorCard {
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.SupportAgent, null, tint = MaterialTheme.colorScheme.tertiary); Text(t(pt, "Support someone", "Apoiar alguém"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 9.dp)) }
                Button(onClick = { showSupport = true }, modifier = Modifier.fillMaxWidth().padding(top = 9.dp)) { Text(t(pt, "Open support options", "Abrir opções de apoio")) }
            }
        }
        if (selectedCategory == SettingsCategory.PILLARS) item {
            AnchorCard {
                Row(verticalAlignment = Alignment.CenterVertically) { Text(t(pt, "Personal development pillars", "Pilares de desenvolvimento"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f)); IconButton(onClick = { showAddPillar = true }) { Icon(Icons.Outlined.Add, contentDescription = t(pt, "Add pillar", "Adicionar pilar")) } }
                pillars.forEach { pillar ->
                    Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        val label = pillarLabel(pillar, pt)
                        val icon = when (pillar.icon) {
                            "auto_awesome" -> Icons.Outlined.AutoAwesome
                            "psychology" -> Icons.Outlined.Psychology
                            "favorite" -> Icons.Outlined.FavoriteBorder
                            "groups" -> Icons.Outlined.Groups
                            "shield" -> Icons.Outlined.Shield
                            else -> Icons.Outlined.Tune
                        }
                        Icon(icon, null, tint = argbColor(pillar.colorHex), modifier = Modifier.padding(start = 4.dp, end = 10.dp))
                        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        IconButton(onClick = { showEditPillar = pillar; pillarName = pillar.name; pillarDescription = pillar.description }) {
                            Icon(Icons.Outlined.Edit, contentDescription = t(pt, "Edit $label", "Editar $label"))
                        }
                        Switch(pillar.enabled, { enabled -> vm.setPillarEnabled(pillar, enabled) },
                            modifier = Modifier.semantics { contentDescription = label })
                        if (pillar.isCustom) IconButton(onClick = { deletePillar = pillar }) { Icon(Icons.Outlined.DeleteOutline, contentDescription = t(pt, "Delete pillar", "Excluir pilar")) }
                    }
                }
            }
        }
        if (selectedCategory == SettingsCategory.PROGRESSION) item {
            AnchorCard {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(t(pt, "Gentle progression", "Progressão gentil"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Switch(checked = preferences.gamificationEnabled, onCheckedChange = { scope.launch { app.preferences.setGamification(it) } })
                }
            }
        }
    }

    }
    if (showInfo && selectedCategory != null) SettingsInfoDialog(selectedCategory, pt) { showInfo = false }
    if (showUpdateInfo && latestUpdate != null) AlertDialog(
        onDismissRequest = { showUpdateInfo = false },
        title = { Text(t(pt, "Update available", "Atualização disponível")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(t(pt, "Anchor ${latestUpdate!!.versionName}", "Anchor ${latestUpdate!!.versionName}"), style = MaterialTheme.typography.titleMedium)
                Text(t(pt, "Android asks you to confirm APK installation. If needed, allow Anchor to install unknown apps in the system settings.", "O Android pede confirmação para instalar o APK. Se necessário, permita que o Anchor instale apps desconhecidos nos ajustes do sistema."))
                latestUpdate?.releaseNotes?.takeIf(String::isNotBlank)?.let { Text(it.take(500), style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = { Button(onClick = { showUpdateInfo = false; downloadUpdate() }) { Text(t(pt, "Download", "Baixar")) } },
        dismissButton = { TextButton(onClick = { showUpdateInfo = false }) { Text(t(pt, "Later", "Depois")) } },
    )
    deletePillar?.let { pillar -> AlertDialog(
        onDismissRequest = { deletePillar = null },
        title = { Text(t(pt, "Delete pillar?", "Excluir pilar?")) },
        text = { Text(pillarLabel(pillar, pt)) },
        confirmButton = { TextButton(onClick = { vm.deletePillar(pillar.id); deletePillar = null }) { Text(t(pt, "Delete", "Excluir")) } },
        dismissButton = { TextButton(onClick = { deletePillar = null }) { Text(t(pt, "Cancel", "Cancelar")) } },
    ) }
    if (showSupport) SupportCenterDialog(pt, onDismiss = { showSupport = false })
    if (showAddPillar) AlertDialog(
        onDismissRequest = { showAddPillar = false },
        title = { Text(t(pt, "Add a development pillar", "Adicionar pilar de desenvolvimento")) },
        text = { OutlinedTextField(newPillarName, { newPillarName = it }, label = { Text(t(pt, "Name", "Nome")) }, modifier = Modifier.fillMaxWidth()) },
        confirmButton = { Button(onClick = { vm.addPillar(newPillarName); newPillarName = ""; showAddPillar = false }) { Text(t(pt, "Add", "Adicionar")) } },
        dismissButton = { TextButton(onClick = { showAddPillar = false }) { Text(t(pt, "Cancel", "Cancelar")) } },
    )
    showEditPillar?.let { pillar -> AlertDialog(
        onDismissRequest = { showEditPillar = null },
        title = { Text(t(pt, "Edit pillar", "Editar pilar")) },
        text = { Column {
            OutlinedTextField(pillarName, { pillarName = it }, label = { Text(t(pt, "Name", "Nome")) }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(pillarDescription, { pillarDescription = it }, label = { Text(t(pt, "Description", "Descrição")) }, modifier = Modifier.fillMaxWidth().padding(top = 7.dp))
        } },
        confirmButton = { Button(onClick = { vm.updatePillar(pillar, pillarName, pillarDescription); showEditPillar = null }) { Text(t(pt, "Save", "Salvar")) } },
        dismissButton = { TextButton(onClick = { showEditPillar = null }) { Text(t(pt, "Cancel", "Cancelar")) } },
    ) }
}

@Composable
private fun SupportCenterDialog(pt: Boolean, onDismiss: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.SupportAgent, null, tint = MaterialTheme.colorScheme.tertiary) },
        title = { Text(t(pt, "Support for you or a friend", "Apoio para você ou um amigo")) },
        text = {
            Column {
                Text(t(pt, "Send a private check-in using the app you choose. Anchor never reads contacts or sends it for you.", "Envie uma mensagem pessoal pelo app que você escolher. O Anchor não lê contatos nem envia por você."), style = MaterialTheme.typography.bodySmall)
                Button(onClick = {
                    val body = t(pt, "Oi, pensei em você hoje. Quer conversar um pouco? Não precisa resolver tudo agora. Estou aqui para ouvir.", "Hey, I thought of you today. Would you like to talk for a bit? We don't have to solve everything now. I'm here to listen.")
                    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, body), t(pt, "Send a supportive message", "Enviar uma mensagem de apoio")))
                }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) { Text(t(pt, "Share a kind check-in", "Compartilhar uma mensagem")) }
                Text(t(pt, "If someone may be in immediate danger, contact them directly and involve a trusted person or local emergency support.", "Se alguém puder estar em perigo imediato, entre em contato diretamente e envolva uma pessoa de confiança ou o serviço de emergência local."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(top = 12.dp))
                if (pt) {
                    Text("CVV · apoio emocional gratuito, 24 horas por dia", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                        OutlinedButton(onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+55188"))) }, modifier = Modifier.weight(1f)) { Text("Ligar 188") }
                        OutlinedButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.cvv.org.br/chat/"))) }, modifier = Modifier.weight(1f)) { Text("Chat CVV") }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(t(pt, "Close", "Fechar")) } },
    )
}

private fun profileLabel(profile: String, pt: Boolean) = when (profile) {
    "HOME" -> t(pt, "Home", "Casa")
    "AWAY" -> t(pt, "Away", "Fora")
    "WORK_STUDY" -> t(pt, "Work / study", "Trabalho / estudo")
    "FOCUS" -> t(pt, "Intensive focus", "Foco intensivo")
    else -> t(pt, "Sleep", "Sono")
}

private fun categoryLabel(category: String, pt: Boolean) = when (category) {
    "spiritual" -> t(pt, "Spiritual encouragement", "Incentivo espiritual")
    "goals" -> t(pt, "Goal reminders", "Lembretes de metas")
    "psalm" -> t(pt, "Psalm reading reminders", "Lembretes dos Salmos")
    else -> t(pt, "General encouragement", "Incentivo geral")
}

private fun familyStyleLabel(style: String, pt: Boolean) = when (style) {
    "MATERNAL" -> t(pt, "Maternal", "Materno")
    "FATHERLY" -> t(pt, "Fatherly", "Paterno")
    "GRANDMOTHERLY" -> t(pt, "Grandmotherly", "De avó")
    else -> t(pt, "Grandfatherly", "De avô")
}

private fun soundLabel(sound: String, pt: Boolean) = when (sound) {
    "bell" -> t(pt, "Gentle bell", "Sino suave")
    "ambient" -> t(pt, "Two notes", "Duas notas")
    else -> t(pt, "Glass chime", "Som de vidro")
}

private fun privacyLabel(mode: String, pt: Boolean) = when (mode) {
    "FULL" -> t(pt, "Full content on notifications", "Conteúdo completo nas notificações")
    "GENERIC_LOCK" -> t(pt, "Generic on the lock screen", "Genérico na tela bloqueada")
    else -> t(pt, "Generic everywhere until opened", "Genérico até abrir o app")
}
