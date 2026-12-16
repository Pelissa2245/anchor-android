package com.anchor.app.ui.screens

import com.anchor.app.ui.theme.anchorGlass

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.foundation.shape.RoundedCornerShape
import com.anchor.app.data.local.JournalEntryEntity
import com.anchor.app.data.settings.AnchorPreferences
import com.anchor.app.domain.GoalEngine
import com.anchor.app.domain.SleepGoalCalculator
import com.anchor.app.ui.AnchorViewModel
import com.anchor.app.ui.theme.argbColor
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale

@Composable
fun GrowthScreen(vm: AnchorViewModel, preferences: AnchorPreferences, contentPadding: PaddingValues, onJournal: () -> Unit) {
    val pt = preferences.language == "pt-BR"
    val victories by vm.victories.collectAsState()
    val pillars by vm.pillars.collectAsState()
    val psalms by vm.psalms.collectAsState()
    val plans by vm.workoutSessions.collectAsState()
    val balance by vm.tokenBalance.collectAsState()
    var showSkins by remember { mutableStateOf(false) }
    val today = LocalDate.now()
    val weekStart = today.with(WeekFields.ISO.dayOfWeek(), 1)
    val monthStart = today.withDayOfMonth(1)
    val todayCount = victories.count { it.localDate == today.toString() }
    val weekCount = victories.count { runCatching { LocalDate.parse(it.localDate) >= weekStart && LocalDate.parse(it.localDate) <= today }.getOrDefault(false) }
    val monthCount = victories.count { runCatching { !LocalDate.parse(it.localDate).isBefore(monthStart) && !LocalDate.parse(it.localDate).isAfter(today) }.getOrDefault(false) }
    val completedPsalms = psalms.count { it.completedAt != null }
    val byDay = (6 downTo 0).map { dayOffset ->
        val date = today.minusDays(dayOffset.toLong())
        date to victories.count { it.localDate == date.toString() }
    }
    val maxDayCount = (byDay.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)

    LazyColumn(
        Modifier.fillMaxSize().padding(contentPadding),
        contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        item { PageHeader(t(pt, "Growth", "Crescimento"), t(pt, "A record of the effort you chose.", "Um registro do esforço que você escolheu.")) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(t(pt, "Today", "Hoje"), todayCount.toString(), t(pt, "victories", "conquistas"), Modifier.weight(1f))
                StatCard(t(pt, "This week", "Nesta semana"), weekCount.toString(), t(pt, "victories", "conquistas"), Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(t(pt, "This month", "Neste mês"), monthCount.toString(), t(pt, "victories", "conquistas"), Modifier.weight(1f))
                StatCard(t(pt, "Lifetime", "Desde o início"), victories.size.toString(), t(pt, "victories", "conquistas"), Modifier.weight(1f))
            }
        }
        item {
            AnchorCard {
                SectionLabel(t(pt, "Daily victories", "Conquistas por dia"), t(pt, "Last 7 days", "Últimos 7 dias"))
                Row(Modifier.fillMaxWidth().padding(top = 18.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    byDay.forEach { (date, count) ->
                        val h = (28 + 86f * count / maxDayCount).dp
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                            Text(count.toString(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(5.dp))
                            androidx.compose.foundation.layout.Box(
                                Modifier.height(h).fillMaxWidth(.42f).background(MaterialTheme.colorScheme.primary.copy(alpha = if (count == 0) .15f else .82f), RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)),
                            )
                            Text(date.dayOfWeek.getDisplayName(java.time.format.TextStyle.NARROW, if (pt) Locale.forLanguageTag("pt-BR") else Locale.ENGLISH), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
            }
        }
        item {
            AnchorCard {
                SectionLabel(t(pt, "Growth across pillars", "Crescimento por pilar"))
                Text(t(pt, "Counts show recorded actions, not a score of your worth.", "As contagens mostram ações registradas, não uma nota sobre seu valor."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
                pillars.forEach { pillar ->
                    val count = victories.count { it.pillarId == pillar.id }
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.foundation.layout.Box(Modifier.size(10.dp).background(argbColor(pillar.colorHex), androidx.compose.foundation.shape.CircleShape))
                        Text(pillarLabel(pillar, pt), modifier = Modifier.weight(1f).padding(start = 10.dp), style = MaterialTheme.typography.bodyMedium)
                        Text(count.toString(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
                    androidx.compose.material3.LinearProgressIndicator(
                        progress = { if (victories.isEmpty()) 0f else count.toFloat() / victories.size },
                        modifier = Modifier.fillMaxWidth().height(4.dp),
                        color = argbColor(pillar.colorHex),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }
            }
        }
        if (preferences.gamificationEnabled) item {
            val next = GoalEngine.nextMilestone(victories.size)
            val achieved = GoalEngine.earnedMilestones(victories.size)
            AnchorCard(tint = MaterialTheme.colorScheme.primaryContainer.copy(alpha = .65f)) {
                SectionLabel(t(pt, "Personal milestones", "Marcos pessoais"))
                Text(if (next == null) t(pt, "Every listed milestone reached. Keep growing at your pace.", "Todos os marcos da lista foram alcançados. Continue no seu ritmo.") else t(pt, "${victories.size} of $next actions toward your next milestone", "${victories.size} de $next ações até o próximo marco"), modifier = Modifier.padding(top = 5.dp))
                Text(t(pt, "Reached: ${achieved.joinToString().ifBlank { "none yet" }}", "Alcançados: ${achieved.joinToString().ifBlank { "nenhum ainda" }}"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
            }
        }
        if (preferences.gamificationEnabled) item {
            AnchorCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.Surface(shape = RoundedCornerShape(15.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = .14f)) { androidx.compose.material3.Icon(Icons.Outlined.Palette, null, modifier = Modifier.padding(11.dp), tint = MaterialTheme.colorScheme.primary) }
                    Column(Modifier.weight(1f).padding(start = 11.dp)) {
                        Text(t(pt, "Personal skins", "Skins pessoais"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(t(pt, "$balance Anchor tokens · cosmetic only", "$balance moedas Anchor · apenas cosméticas"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { showSkins = true }) { Text(t(pt, "Browse", "Ver")) }
                }
                Text(t(pt, "Earn tokens through recorded actions. No real money, streak penalties, or expiring items.", "Ganhe moedas com ações registradas. Sem dinheiro real, punições por sequência ou itens que expiram."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
            }
        }
        item {
            AnchorCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    androidx.compose.material3.Surface(shape = RoundedCornerShape(15.dp), color = MaterialTheme.colorScheme.secondary.copy(alpha = .16f)) { androidx.compose.material3.Icon(Icons.Outlined.MenuBook, null, modifier = Modifier.padding(11.dp), tint = MaterialTheme.colorScheme.secondary) }
                    Column(Modifier.weight(1f)) {
                        Text(t(pt, "The 150 Psalms Journey", "A Jornada dos 150 Salmos"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(t(pt, "$completedPsalms readings completed", "$completedPsalms leituras concluídas"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text(t(pt, "${plans.count { it.completedAt != null }} completed training sessions", "${plans.count { it.completedAt != null }} treinos concluídos"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.padding(top = 15.dp))
            }
        }
        item {
            AnchorCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(t(pt, "Weekly and monthly review", "Revisão semanal e mensal"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(t(pt, "Notice what helped, what felt difficult, and what you want to carry forward.", "Perceba o que ajudou, o que foi difícil e o que deseja levar adiante."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 5.dp))
                    }
                    androidx.compose.material3.Icon(Icons.Outlined.Notes, null, tint = MaterialTheme.colorScheme.secondary)
                }
                Button(onClick = onJournal, modifier = Modifier.padding(top = 12.dp)) { Text(t(pt, "Open today's reflection", "Abrir reflexão de hoje")) }
            }
        }
        item { SectionLabel(t(pt, "Recent victories", "Conquistas recentes"), "${victories.size}") }
        if (victories.isEmpty()) item {
            AnchorCard { Text(t(pt, "Your timeline will grow as you record meaningful actions.", "Sua linha do tempo vai crescer quando registrar ações significativas."), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        items(victories.take(20), key = { it.id }) { victory ->
            val pillar = pillars.firstOrNull { it.id == victory.pillarId }
            AnchorCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.Surface(shape = androidx.compose.foundation.shape.CircleShape, color = (pillar?.let { argbColor(it.colorHex) } ?: MaterialTheme.colorScheme.primary).copy(alpha = .15f)) {
                        androidx.compose.material3.Icon(Icons.Outlined.AutoAwesome, null, modifier = Modifier.padding(9.dp), tint = pillar?.let { argbColor(it.colorHex) } ?: MaterialTheme.colorScheme.primary)
                    }
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(victory.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                        Text("${victory.localDate} · ${pillar?.let { pillarLabel(it, pt) } ?: t(pt, "Personal", "Pessoal")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (victory.note.isNotBlank()) Text(victory.note, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 9.dp))
            }
        }
        item { Text(t(pt, "A setback does not remove earlier victories.", "Um contratempo não apaga conquistas anteriores."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 4.dp)) }
    }
    if (showSkins) SkinsDialog(vm, pt, onDismiss = { showSkins = false })
}

@Composable
private fun StatCard(label: String, count: String, caption: String, modifier: Modifier = Modifier) {
    AnchorCard(modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(count, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 6.dp))
        Text(caption, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun JournalDialog(vm: AnchorViewModel, onDismiss: () -> Unit) {
    val preferences by vm.preferences.collectAsState()
    val entries by vm.journals.collectAsState()
    val pt = preferences.language == "pt-BR"
    val today = LocalDate.now()
    val saved = entries.firstOrNull { it.localDate == today.toString() }
    key(saved?.updatedAt) {
        var well by remember { mutableStateOf(saved?.wentWell ?: "") }
        var difficult by remember { mutableStateOf(saved?.difficult ?: "") }
        var gratitude by remember { mutableStateOf(saved?.gratitude ?: "") }
        var learned by remember { mutableStateOf(saved?.learned ?: "") }
        var values by remember { mutableStateOf(saved?.values ?: "") }
        var tomorrow by remember { mutableStateOf(saved?.tomorrow ?: "") }
        Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Surface(Modifier.fillMaxWidth(.94f), shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface) {
                Column(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(22.dp)) {
                    Text(t(pt, "A gentle review", "Uma revisão serena"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                    Text(t(pt, "Private, optional, and just for you.", "Privada, opcional e só sua."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
                    JournalField(t(pt, "What went well today?", "O que correu bem hoje?"), well, { well = it })
                    JournalField(t(pt, "What was difficult?", "O que foi difícil?"), difficult, { difficult = it })
                    JournalField(t(pt, "What am I grateful for?", "Pelo que sou grato?"), gratitude, { gratitude = it })
                    JournalField(t(pt, "What did I learn?", "O que aprendi?"), learned, { learned = it })
                    JournalField(t(pt, "How did I live according to my values?", "Como vivi de acordo com meus valores?"), values, { values = it })
                    JournalField(t(pt, "What small action could I take tomorrow?", "Que pequena ação posso fazer amanhã?"), tomorrow, { tomorrow = it })
                    Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onDismiss) { Text(t(pt, "Close", "Fechar")) }
                        Button(onClick = { vm.saveJournal(today, listOf(well, difficult, gratitude, learned, values, tomorrow)); onDismiss() }) { Text(t(pt, "Save reflection", "Salvar reflexão")) }
                    }
                }
            }
        }
    }
}

@Composable
private fun JournalField(label: String, value: String, onValue: (String) -> Unit) {
    OutlinedTextField(value, onValue, label = { Text(label) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), minLines = 2)
}

@Composable
fun SleepLogDialog(vm: AnchorViewModel, onDismiss: () -> Unit) {
    val prefs by vm.preferences.collectAsState()
    val records by vm.sleepRecords.collectAsState()
    val pt = prefs.language == "pt-BR"
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    val existing = records.firstOrNull { it.wakeDate == date }
    var bedtime by remember(date, existing?.updatedAt) {
        mutableStateOf(existing?.actualBedtimeMinute?.let { "%02d:%02d".format(it / 60, it % 60) } ?: "%02d:%02d".format(prefs.sleepTargetBedtimeMinute / 60, prefs.sleepTargetBedtimeMinute % 60))
    }
    var hours by remember(date, existing?.updatedAt) { mutableStateOf(existing?.sleepDurationMinutes?.div(60)?.toString() ?: (prefs.sleepTargetMinutes / 60).toString()) }
    var minutes by remember(date, existing?.updatedAt) { mutableStateOf(existing?.sleepDurationMinutes?.rem(60)?.toString() ?: "0") }
    var note by remember(date, existing?.updatedAt) { mutableStateOf(existing?.note ?: "") }
    val parsedTime = runCatching { java.time.LocalTime.parse(bedtime) }.getOrNull()
    val totalMinutes = (hours.toIntOrNull() ?: 0) * 60 + (minutes.toIntOrNull() ?: 0)
    val metBedtime = parsedTime?.let { SleepGoalCalculator.bedtimeMet(it.hour * 60 + it.minute, prefs.sleepTargetBedtimeMinute) } ?: false
    val metDuration = SleepGoalCalculator.durationMet(totalMinutes, prefs.sleepTargetMinutes)
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { androidx.compose.material3.Icon(Icons.Outlined.Bedtime, null, tint = MaterialTheme.colorScheme.tertiary) },
        title = { Text(t(pt, "Record last night's sleep", "Registrar o sono da noite passada")) },
        text = {
            Column {
                Text(t(pt, "Your personal targets: ${prefs.sleepTargetBedtimeMinute / 60}:00 and ${prefs.sleepTargetMinutes / 60} hours.", "Suas metas pessoais: ${prefs.sleepTargetBedtimeMinute / 60}:00 e ${prefs.sleepTargetMinutes / 60} horas."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(date, { date = it }, label = { Text(t(pt, "Wake date (YYYY-MM-DD)", "Data ao acordar (AAAA-MM-DD)")) }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                OutlinedTextField(bedtime, { bedtime = it.take(5) }, label = { Text(t(pt, "Bedtime (HH:MM)", "Horário em que dormiu (HH:MM)")) }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                    OutlinedTextField(hours, { hours = it.filter(Char::isDigit) }, label = { Text(t(pt, "Hours", "Horas")) }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(minutes, { minutes = it.filter(Char::isDigit).take(2) }, label = { Text(t(pt, "Minutes", "Minutos")) }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(note, { note = it }, label = { Text(t(pt, "Private note (optional)", "Nota privada (opcional)")) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), minLines = 2)
                val status = when {
                    metBedtime && metDuration -> t(pt, "Both targets met.", "As duas metas foram alcançadas.")
                    metBedtime -> t(pt, "Bedtime target met; duration target not met.", "Horário alcançado; duração abaixo da meta.")
                    metDuration -> t(pt, "Duration target met; bedtime target not met.", "Duração alcançada; horário depois da meta.")
                    else -> t(pt, "Targets are guides, not a judgment. The record is still saved.", "As metas orientam, não julgam. O registro será salvo mesmo assim.")
                }
                Text(status, style = MaterialTheme.typography.labelSmall, color = if (metBedtime && metDuration) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 9.dp))
                Text(t(pt, "A token is earned only when both personal targets are met and progression is on. Earlier tokens are never removed.", "Uma moeda é ganha quando as duas metas pessoais são alcançadas e a progressão está ativa. Moedas anteriores nunca são retiradas."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
            }
        },
        confirmButton = {
            Button(onClick = {
                val parsedDate = runCatching { LocalDate.parse(date) }.getOrNull() ?: return@Button
                val time = parsedTime ?: return@Button
                vm.saveSleepRecord(parsedDate, time.hour * 60 + time.minute, totalMinutes, note)
                onDismiss()
            }) { Text(t(pt, "Save sleep record", "Salvar registro")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(t(pt, "Cancel", "Cancelar")) } },
    )
}

@Composable
private fun SkinsDialog(vm: AnchorViewModel, pt: Boolean, onDismiss: () -> Unit) {
    val skins by vm.skins.collectAsState()
    val owned by vm.ownedSkins.collectAsState()
    val balance by vm.tokenBalance.collectAsState()
    val prefs by vm.preferences.collectAsState()
    var message by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxWidth(.94f), shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(20.dp)) {
                Text(t(pt, "A collection that grows with you", "Uma coleção que cresce com você"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Text(t(pt, "$balance Anchor tokens · no cash value", "$balance moedas Anchor · sem valor monetário"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(top = 5.dp))
                Text(t(pt, "Earn one for a recorded victory, a Psalm, a completed training session, or a night that meets your own sleep targets. Missed days never remove tokens. Future releases can add more skins.", "Ganhe uma por conquista registrada, Salmo, treino concluído ou noite que alcance suas metas pessoais de sono. Dias perdidos não retiram moedas. Versões futuras podem adicionar novas skins."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 7.dp, bottom = 12.dp))
                skins.forEach { skin ->
                    val isOwned = owned.any { it.skinId == skin.id }
                    val isEquipped = prefs.equippedSkinId == skin.id
                    Box(Modifier.fillMaxWidth().padding(vertical = 5.dp).anchorGlass(RoundedCornerShape(22.dp), MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    listOf(skin.primaryHex, skin.secondaryHex, skin.tertiaryHex).forEach { hex ->
                                        androidx.compose.material3.Surface(Modifier.size(20.dp), shape = androidx.compose.foundation.shape.CircleShape, color = argbColor(hex)) {}
                                    }
                                }
                                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                    Text(if (pt) skin.namePt else skin.nameEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(if (pt) skin.descriptionPt else skin.descriptionEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(tierLabel(skin.tier, pt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            }
                            val action = when {
                                isEquipped -> t(pt, "Equipped", "Em uso")
                                isOwned -> t(pt, "Equip", "Usar")
                                else -> t(pt, "Unlock · ${skin.cost}", "Desbloquear · ${skin.cost}")
                            }
                            Button(
                                onClick = {
                                    if (isOwned) vm.equipSkin(skin.id) { success -> if (!success) message = t(pt, "Could not equip this skin.", "Não foi possível usar esta skin.") }
                                    else vm.purchaseSkin(skin.id) { success -> message = if (success) t(pt, "Skin unlocked and equipped.", "Skin desbloqueada e ativada.") else t(pt, "You need more tokens for this skin.", "Você precisa de mais moedas para esta skin.") }
                                },
                                enabled = !isEquipped && (isOwned || balance >= skin.cost),
                                modifier = Modifier.align(Alignment.End).padding(top = 7.dp),
                            ) { Text(action) }
                        }
                    }
                }
                if (message.isNotBlank()) Text(message, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.padding(top = 7.dp))
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) { Text(t(pt, "Close", "Fechar")) }
            }
        }
    }
}

private fun tierLabel(tier: String, pt: Boolean) = when (tier) {
    "default" -> t(pt, "Starter", "Inicial")
    "everyday" -> t(pt, "Everyday", "Cotidiana")
    "steadfast" -> t(pt, "Steadfast", "Constante")
    "pilgrim" -> t(pt, "Pilgrim", "Peregrina")
    else -> t(pt, "Jubilee", "Jubileu")
}
