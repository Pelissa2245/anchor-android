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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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

    LazyColumn(
        Modifier.fillMaxSize().padding(contentPadding),
        contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        item { PageHeader(t(pt, "Settings", "Ajustes"), t(pt, "Make Anchor work the way you do.", "Configure o Anchor para funcionar do seu jeito.")) }
        item {
            AnchorCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Outlined.Palette, null, tint = MaterialTheme.colorScheme.primary)
                    Column(Modifier.weight(1f)) {
                        Text(t(pt, "Appearance", "Aparência"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(t(pt, "Choose the tone that feels comfortable.", "Escolha o tema que lhe agrada."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
        item {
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
                Text(t(pt, "Notifications are paused until you turn them on. Android and HyperOS may delay background delivery.", "As notificações ficam pausadas até você ativá-las. Android e HyperOS podem atrasar a entrega em segundo plano."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 5.dp))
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
                Text(t(pt, "Selected profile interval: $intervalLabel. Focus timing is best effort and can run late.", "Intervalo do perfil: $intervalLabel. O horário do foco é aproximado e pode atrasar."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 7.dp))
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
                        Text(t(pt, "Fictional caring messages in a voice you choose. They are written by Anchor, not sent by your family.", "Mensagens fictícias e acolhedoras no tom escolhido. São escritas pelo Anchor, não enviadas pela sua família."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                Text(t(pt, "Privacy", "Privacidade"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 10.dp))
                listOf("FULL", "GENERIC_LOCK", "GENERIC_ALL").forEach { mode ->
                    Row(Modifier.fillMaxWidth().clickable { scope.launch { app.preferences.setPrivacyMode(mode) } }, verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(preferences.privacyMode == mode, { scope.launch { app.preferences.setPrivacyMode(mode) } })
                        Text(privacyLabel(mode, pt), style = MaterialTheme.typography.bodySmall)
                    }
                }
                Button(onClick = { context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)) }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) { Text(t(pt, "Open Android notification settings", "Abrir ajustes de notificações do Android")) }
            }
        }
        item {
            AnchorCard {
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.LocationOn, null, tint = MaterialTheme.colorScheme.tertiary); Text(t(pt, "Home reminder area", "Área de lembrete de casa"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 9.dp)) }
                Text(t(pt, "Save one encrypted home location for enter/exit transitions. Anchor does not keep location history or send coordinates away.", "Salve uma localização de casa criptografada para transições de entrada/saída. O Anchor não guarda histórico nem envia coordenadas."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 7.dp))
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
                Text(t(pt, "Needs precise location and background access. Home transitions can take a few minutes; manual profiles remain available.", "Precisa de localização precisa e acesso em segundo plano. As transições podem levar alguns minutos; perfis manuais continuam disponíveis."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
            }
        }
        item {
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
                Text(
                    if (preferences.remindersEnabled) t(pt, "Log a glass directly from the notification. Reminders pause once your personal target is reached.", "Registre um copo diretamente na notificação. Os lembretes pausam ao alcançar sua meta pessoal.")
                    else t(pt, "Turn on the main reminder switch above to receive water notifications.", "Ative o controle geral de lembretes acima para receber notificações de água."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )
                Text(t(pt, "Glass size: ${glass.toInt()} ml", "Tamanho do copo: ${glass.toInt()} ml"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 10.dp))
                Slider(glass, { glass = it }, valueRange = 100f..500f, steps = 7, onValueChangeFinished = { saveWater() })
                Text(t(pt, "Personal daily target: ${target.toInt()} ml", "Meta diária pessoal: ${target.toInt()} ml"), style = MaterialTheme.typography.labelLarge)
                Slider(target, { target = it }, valueRange = 250f..5000f, steps = 18, onValueChangeFinished = { saveWater() })
                Text(t(pt, "Reminder interval: ${interval.toInt()} min", "Intervalo dos lembretes: ${interval.toInt()} min"), style = MaterialTheme.typography.labelLarge)
                Slider(interval, { interval = it }, valueRange = 30f..240f, steps = 6, onValueChangeFinished = { saveWater() })
                Text(t(pt, "Quiet hours and the daily notification limit apply. Android may deliver reminders later.", "O horário de silêncio e o limite diário de notificações são respeitados. O Android pode entregar os lembretes mais tarde."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            AnchorCard {
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.Security, null, tint = MaterialTheme.colorScheme.primary); Text(t(pt, "Sleep and rest", "Sono e descanso"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 9.dp)) }
                Text(t(pt, "Choose your own target. These numbers are personal settings, not a medical assessment.", "Escolha sua meta pessoal. Esses números são configurações suas, não uma avaliação médica."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                Text(t(pt, "Bedtime target: ${sleepHour.toInt()}:00", "Horário-alvo: ${sleepHour.toInt()}:00"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 10.dp))
                Slider(sleepHour, { sleepHour = it }, valueRange = 18f..23f, steps = 4, onValueChangeFinished = { scope.launch { app.preferences.setSleepTargets(sleepHour.toInt() * 60, (sleepGoalHours * 60).toInt()) } })
                Text(t(pt, "Sleep duration target: ${sleepGoalHours.toInt()} hours", "Duração-alvo: ${sleepGoalHours.toInt()} horas"), style = MaterialTheme.typography.labelLarge)
                Slider(sleepGoalHours, { sleepGoalHours = it }, valueRange = 6f..10f, steps = 7, onValueChangeFinished = { scope.launch { app.preferences.setSleepTargets(sleepHour.toInt() * 60, (sleepGoalHours * 60).toInt()) } })
            }
        }
        item {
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
                Text(t(pt, "On Xiaomi/Redmi/POCO: allow Autostart for Anchor; set Battery saver to No restrictions; allow notifications on the lock screen; then check Android notification channels.", "Em Xiaomi/Redmi/POCO: permita Inicialização automática para Anchor; defina Economia de bateria como Sem restrições; permita notificações na tela bloqueada; confira os canais de notificação do Android."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 12.dp))
                Text(t(pt, "WorkManager periodic work has a 15-minute minimum and is not exact. Anchor uses one-time requests; background delivery still depends on Android, battery saver, and HyperOS. Android force-stop pauses work until the app is opened again.", "Trabalho periódico do WorkManager tem mínimo de 15 minutos e não é exato. O Anchor usa solicitações únicas; a entrega em segundo plano depende do Android, economia de bateria e HyperOS. Forçar parada pausa o trabalho até abrir o app novamente."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                OutlinedButton(onClick = { context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text(t(pt, "Open Anchor app settings", "Abrir ajustes do Anchor")) }
            }
        }
        item {
            AnchorCard {
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.Update, null, tint = MaterialTheme.colorScheme.primary); Text(t(pt, "Update Anchor", "Atualizar Anchor"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 9.dp)) }
                Text(t(pt, "Installed version $currentVersion. Check the public Anchor release and download the signed APK here.", "Versão instalada $currentVersion. Confira a versão pública do Anchor e baixe o APK assinado por aqui."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                Text(t(pt, "Android always asks you to confirm an APK installation. Anchor cannot install updates silently. Allow this app to install unknown apps once, then confirm each system prompt.", "O Android sempre pede sua confirmação para instalar um APK. O Anchor não instala atualizações em silêncio. Permita que este app instale apps desconhecidos uma vez e confirme cada solicitação do sistema."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(top = 8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 12.dp)) {
                    Button(onClick = {
                        scope.launch {
                            isCheckingUpdate = true
                            updateStatus = ""
                            try {
                                when (val result = updater.checkForUpdate()) {
                                    is UpdateCheckResult.Current -> { latestUpdate = null; updateStatus = t(pt, "You have the latest release (${result.versionName}).", "Você já tem a versão mais recente (${result.versionName}).") }
                                    is UpdateCheckResult.Available -> { latestUpdate = result.release; updateStatus = t(pt, "Version ${result.release.versionName} is ready to download.", "A versão ${result.release.versionName} está pronta para baixar.") }
                                }
                            } catch (error: Exception) {
                                updateStatus = error.message ?: t(pt, "Could not check GitHub releases.", "Não foi possível consultar as versões no GitHub.")
                            } finally { isCheckingUpdate = false }
                        }
                    }, modifier = Modifier.weight(1f), enabled = !isCheckingUpdate) { Text(if (isCheckingUpdate) t(pt, "Checking…", "Verificando…") else t(pt, "Check update", "Verificar atualização")) }
                    if (latestUpdate != null) OutlinedButton(onClick = {
                        scope.launch {
                            isDownloadingUpdate = true
                            try {
                                downloadedApk = updater.downloadAndVerify(latestUpdate!!)
                                updateStatus = t(pt, "Download and SHA-256/signature checks passed. Ready to install.", "Download e verificações SHA-256/assinatura concluídos. Pronto para instalar.")
                            } catch (error: Exception) {
                                downloadedApk = null
                                updateStatus = error.message ?: t(pt, "Download or verification failed.", "Falha no download ou na verificação.")
                            } finally { isDownloadingUpdate = false }
                        }
                    }, enabled = !isDownloadingUpdate) { Text(if (isDownloadingUpdate) t(pt, "Downloading…", "Baixando…") else t(pt, "Download", "Baixar")) }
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
                latestUpdate?.releaseNotes?.takeIf(String::isNotBlank)?.let { Text(it.take(500), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 7.dp)) }
            }
        }
        item {
            AnchorCard {
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.SupportAgent, null, tint = MaterialTheme.colorScheme.tertiary); Text(t(pt, "Support someone", "Apoiar alguém"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 9.dp)) }
                Text(t(pt, "A small, direct check-in can help a friend feel less alone. Anchor does not send messages automatically.", "Uma mensagem simples e direta pode ajudar um amigo a se sentir menos sozinho. O Anchor não envia mensagens automaticamente."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 7.dp))
                Button(onClick = { showSupport = true }, modifier = Modifier.fillMaxWidth().padding(top = 9.dp)) { Text(t(pt, "Open support options", "Abrir opções de apoio")) }
            }
        }
        item {
            AnchorCard {
                Row(verticalAlignment = Alignment.CenterVertically) { Text(t(pt, "Personal development pillars", "Pilares de desenvolvimento"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f)); IconButton(onClick = { showAddPillar = true }) { Icon(Icons.Outlined.Add, contentDescription = t(pt, "Add pillar", "Adicionar pilar")) } }
                pillars.forEach { pillar ->
                    Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(pillar.enabled, { enabled -> vm.setPillarEnabled(pillar, enabled) })
                        Column(Modifier.weight(1f).clickable { showEditPillar = pillar; pillarName = pillar.name; pillarDescription = pillar.description }) {
                            Text(pillarLabel(pillar, pt), style = MaterialTheme.typography.bodyMedium)
                            if (pillar.description.isNotBlank()) Text(pillar.description, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (pillar.isCustom) IconButton(onClick = { vm.deletePillar(pillar.id) }) { Icon(Icons.Outlined.DeleteOutline, contentDescription = t(pt, "Delete pillar", "Excluir pilar")) }
                    }
                }
                Text(t(pt, "Tap a pillar name to edit it. Existing records keep their history.", "Toque no nome de um pilar para editá-lo. Os registros existentes mantêm o histórico."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
            }
        }
        item {
            AnchorCard {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(t(pt, "Gentle progression", "Progressão gentil"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(t(pt, "Personal milestones and cosmetic tokens are optional. No public comparisons.", "Marcos pessoais e moedas cosméticas são opcionais. Sem comparações públicas."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = preferences.gamificationEnabled, onCheckedChange = { scope.launch { app.preferences.setGamification(it) } })
                }
            }
        }
    }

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
