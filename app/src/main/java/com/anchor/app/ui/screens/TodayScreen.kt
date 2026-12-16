package com.anchor.app.ui.screens

import com.anchor.app.ui.theme.anchorGlass

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.anchor.app.content.ReflectionLibrary
import com.anchor.app.data.local.GoalEntity
import com.anchor.app.data.settings.AnchorPreferences
import com.anchor.app.domain.GoalEngine
import com.anchor.app.domain.GoalFrequency
import com.anchor.app.domain.GoalType
import com.anchor.app.domain.PsalmEngine
import com.anchor.app.ui.AnchorViewModel
import com.anchor.app.ui.theme.argbColor
import java.time.LocalDate

@Composable
fun TodayScreen(
    vm: AnchorViewModel,
    preferences: AnchorPreferences,
    contentPadding: PaddingValues,
    onOpenFaith: () -> Unit,
    onLogGoal: (GoalEntity) -> Unit,
    onRefocus: () -> Unit,
    onSleepLog: () -> Unit,
) {
    val pt = preferences.language == "pt-BR"
    val goals by vm.activeGoals.collectAsState()
    val logs by vm.logs.collectAsState()
    val pillars by vm.pillars.collectAsState()
    val victories by vm.victories.collectAsState()
    val sleepRecords by vm.sleepRecords.collectAsState()
    val waterTotals by vm.waterTotals.collectAsState()
    val readings by vm.psalms.collectAsState()
    val today = LocalDate.now()
    val reflection = ReflectionLibrary.forDate(today)
    val completedPsalmNumbers = readings.filter { it.completedAt != null }.map { it.psalmNumber }.toSet()
    val progress = PsalmEngine.progress(completedPsalmNumbers, today, preferences.psalmStartDate)
    val todayCount = victories.count { it.localDate == today.toString() }
    val dueGoals = goals.filter { goal ->
        goal.status == "ACTIVE" && runCatching { !today.isBefore(LocalDate.parse(goal.startDate)) && (goal.endDate == null || !today.isAfter(LocalDate.parse(goal.endDate))) }.getOrDefault(true)
    }
    val completedDue = dueGoals.count { goal -> goalCompleted(goal, logs, today) }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(contentPadding),
        contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text(today.localized(pt), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(t(pt, "Stay anchored.", "Permaneça firme."), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.SemiBold)
                    Text(t(pt, "Faith. Discipline. Purpose.", "Fé. Disciplina. Propósito."), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                androidx.compose.material3.Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary.copy(alpha = .13f)) {
                    Icon(Icons.Outlined.AutoAwesome, null, modifier = Modifier.padding(13.dp), tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
        item {
            AnchorCard(tint = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .84f)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text(t(pt, "A moment to reflect", "Um momento para refletir"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.height(8.dp))
                        Text(if (pt) reflection.portuguese else reflection.english, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(10.dp))
                        Text(t(pt, "Original reflection · Scripture reference, not a quotation", "Reflexão original · referência bíblica, não uma citação"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(com.anchor.app.content.BibleReferenceLabels.localized(reflection.bibleReference, pt), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    }
                    Icon(Icons.Outlined.AutoAwesome, null, tint = MaterialTheme.colorScheme.secondary)
                }
            }
        }
        item {
            AnchorCard {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(t(pt, "Your day", "Seu dia"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(5.dp))
                        Text(t(pt, "$completedDue of ${dueGoals.size} routines complete", "$completedDue de ${dueGoals.size} hábitos concluídos"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    ProgressRing(if (dueGoals.isEmpty()) 0f else completedDue.toFloat() / dueGoals.size, label = if (dueGoals.isEmpty()) "–" else "${(completedDue * 100) / dueGoals.size}%")
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SectionLabel(t(pt, "Today's goals", "Metas de hoje"), "${dueGoals.size}")
            }
        }
        if (dueGoals.isEmpty()) {
            item {
                AnchorCard {
                    Text(t(pt, "Start with one meaningful practice.", "Comece com uma prática significativa."), style = MaterialTheme.typography.bodyLarge)
                    Text(t(pt, "Add a goal when you are ready; there is no need to do everything at once.", "Adicione uma meta quando estiver pronto; não é preciso fazer tudo de uma vez."), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                }
            }
        } else {
            items(dueGoals.take(5), key = { it.id }) { goal ->
                HomeGoalCard(goal, pillars.firstOrNull { it.id == goal.pillarId }, goalCompleted(goal, logs, today), pt, onLog = { onLogGoal(goal) })
            }
        }
        item {
            val waterMl = waterTotals.firstOrNull { it.localDate == today.toString() }?.milliliters ?: 0
            AnchorCard {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(t(pt, "Water", "Água"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(t(pt, "$waterMl ml · personal target ${preferences.waterTargetMl} ml", "$waterMl ml · meta pessoal de ${preferences.waterTargetMl} ml"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Outlined.LocalDrink, null, tint = MaterialTheme.colorScheme.tertiary)
                }
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { (waterMl.toFloat() / preferences.waterTargetMl.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    color = MaterialTheme.colorScheme.tertiary,
                )
                OutlinedButton(onClick = { vm.addWater(preferences.waterGlassMl) }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                    Text(t(pt, "Log a glass · ${preferences.waterGlassMl} ml", "Bebi um copo · ${preferences.waterGlassMl} ml"))
                }
            }
        }
        item {
            val latestSleep = sleepRecords.firstOrNull { it.wakeDate == today.toString() }
            AnchorCard {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(t(pt, "Rest and recovery", "Sono e recuperação"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(t(pt, "Your target: ${preferences.sleepTargetBedtimeMinute / 60}:00 · ${preferences.sleepTargetMinutes / 60} hours", "Sua meta: ${preferences.sleepTargetBedtimeMinute / 60}:00 · ${preferences.sleepTargetMinutes / 60} horas"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                        if (latestSleep != null) Text(if (latestSleep.successful) t(pt, "Personal target met", "Meta pessoal alcançada") else t(pt, "Sleep record saved", "Registro de sono salvo"), style = MaterialTheme.typography.labelMedium, color = if (latestSleep.successful) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 7.dp))
                        else Text(t(pt, "No record for this morning yet.", "Ainda não há registro desta manhã."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 7.dp))
                    }
                    Icon(Icons.Outlined.AutoAwesome, null, tint = MaterialTheme.colorScheme.tertiary)
                }
                OutlinedButton(onClick = onSleepLog, modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) { Text(t(pt, "Log last night's sleep", "Registrar o sono da noite passada")) }
            }
        }
        item {
            AnchorCard(tint = MaterialTheme.colorScheme.surface.copy(alpha = .97f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(t(pt, "The 150 Psalms Journey", "A Jornada dos 150 Salmos"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(if (progress.nextUnreadPsalm == null) t(pt, "Journey complete", "Jornada concluída") else t(pt, "Psalm ${progress.nextUnreadPsalm} is next", "O próximo é o Salmo ${progress.nextUnreadPsalm}"), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                        Text(t(pt, "${progress.completed} read · ${progress.remaining} remaining", "${progress.completed} lidos · ${progress.remaining} restantes"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(top = 8.dp))
                    }
                    Icon(Icons.Outlined.MenuBook, null, tint = MaterialTheme.colorScheme.secondary)
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.LinearProgressIndicator(progress = { progress.percent / 100f }, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.secondary)
                    Text("${progress.percent}%", style = MaterialTheme.typography.labelMedium)
                }
                TextButton(onClick = onOpenFaith, modifier = Modifier.align(Alignment.End)) { Text(t(pt, "Open journey", "Abrir jornada")); Icon(Icons.Outlined.ChevronRight, null) }
            }
        }
        item {
            AnchorCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(t(pt, "Reminder profile", "Perfil de lembretes"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(if (preferences.remindersEnabled) preferences.reminderProfile.lowercase().replaceFirstChar { it.uppercase() } else t(pt, "Reminders are paused", "Lembretes estão pausados"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Outlined.NotificationsNone, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(t(pt, "Quiet hours ${preferences.quietStartHour}:00–${preferences.quietEndHour}:00 · delivery times are estimates", "Silêncio ${preferences.quietStartHour}:00–${preferences.quietEndHour}:00 · horários de entrega são estimativas"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 9.dp))
            }
        }
        item {
            Box(
                Modifier.fillMaxWidth().anchorGlass(
                    androidx.compose.foundation.shape.RoundedCornerShape(25.dp),
                    MaterialTheme.colorScheme.primaryContainer,
                ).clickable(onClick = onRefocus),
            ) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(t(pt, "Need a moment?", "Precisa de um momento?"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(t(pt, "Pause, breathe, and choose your next step.", "Pause, respire e escolha seu próximo passo."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Outlined.Explore, null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
        if (preferences.gamificationEnabled) item {
            Text(t(pt, "${todayCount} personal victories today. Every honest step counts.", "$todayCount conquistas pessoais hoje. Cada passo sincero conta."), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 4.dp))
        }
    }
}

@Composable
private fun HomeGoalCard(goal: GoalEntity, pillar: com.anchor.app.data.local.PillarEntity?, completed: Boolean, pt: Boolean, onLog: () -> Unit) {
    AnchorCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            androidx.compose.material3.Surface(shape = CircleShape, color = (pillar?.let { argbColor(it.colorHex) } ?: MaterialTheme.colorScheme.primary).copy(alpha = .14f)) {
                Icon(if (completed) Icons.Outlined.CheckCircle else Icons.Outlined.AutoAwesome, null, modifier = Modifier.padding(10.dp), tint = pillar?.let { argbColor(it.colorHex) } ?: MaterialTheme.colorScheme.primary)
            }
            Column(Modifier.weight(1f)) {
                Text(goal.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(goal.description.ifBlank { goalTargetLabel(goal, pt) }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            }
            if (completed) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = t(pt, "Completed", "Concluída"), tint = MaterialTheme.colorScheme.tertiary)
            } else {
                TextButton(onClick = onLog) { Text(t(pt, "Log", "Registrar")) }
            }
        }
    }
}

fun goalCompleted(goal: GoalEntity, logs: List<com.anchor.app.data.local.GoalLogEntity>, today: LocalDate): Boolean {
    val type = GoalType.from(goal.type)
    val frequency = runCatching { GoalFrequency.valueOf(goal.frequency) }.getOrDefault(GoalFrequency.DAILY)
    val relevant = when (frequency) {
        GoalFrequency.DAILY -> logs.filter { it.goalId == goal.id && it.localDate == today.toString() }
        GoalFrequency.WEEKLY -> logs.filter { it.goalId == goal.id && runCatching { LocalDate.parse(it.localDate).weekOfYear() == today.weekOfYear() }.getOrDefault(false) }
        GoalFrequency.ONE_TIME -> logs.filter { it.goalId == goal.id }
    }
    return GoalEngine.isScheduleComplete(frequency, relevant.filter { it.isSuccessful }.map { it.value }, type, goal.target, goal.weeklyTarget)
}

private fun LocalDate.weekOfYear(): Int = get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear())

fun goalTargetLabel(goal: GoalEntity, pt: Boolean): String {
    val type = GoalType.from(goal.type)
    val frequency = if (goal.frequency == "WEEKLY") t(pt, "this week", "nesta semana") else t(pt, "today", "hoje")
    val metric = when (type) {
        GoalType.BINARY, GoalType.ROUTINE, GoalType.ONE_TIME -> t(pt, "A small action counts", "Um pequeno gesto já conta")
        GoalType.MAX_LIMIT -> t(pt, "Up to ${goal.target} ${goal.unit}", "Até ${goal.target} ${goal.unit}")
        else -> t(pt, "${goal.target} ${goal.unit}", "${goal.target} ${goal.unit}")
    }
    return "$metric · $frequency"
}
