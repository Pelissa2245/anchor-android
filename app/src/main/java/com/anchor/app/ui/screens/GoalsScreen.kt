package com.anchor.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PauseCircleOutline
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.anchor.app.data.local.GoalEntity
import com.anchor.app.data.local.PillarEntity
import com.anchor.app.domain.GoalFrequency
import com.anchor.app.domain.GoalStatus
import com.anchor.app.domain.GoalType
import com.anchor.app.ui.AnchorViewModel
import com.anchor.app.ui.theme.argbColor
import com.anchor.app.ui.GoalDraft
import java.time.LocalDate

@Composable
fun GoalsScreen(
    vm: AnchorViewModel,
    contentPadding: PaddingValues,
    onCreate: () -> Unit,
    onEdit: (GoalEntity) -> Unit,
    onLog: (GoalEntity) -> Unit,
) {
    var area by rememberSaveable { mutableStateOf("GOALS") }
    val pt = vm.preferences.collectAsState().value.language == "pt-BR"
    Column(Modifier.fillMaxSize().padding(contentPadding)) {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, top = 6.dp, end = 20.dp, bottom = 2.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = area == "GOALS", onClick = { area = "GOALS" }, label = { Text(t(pt, "Goals", "Metas")) })
            FilterChip(selected = area == "TRAINING", onClick = { area = "TRAINING" }, label = { Text(t(pt, "Training", "Treino")) })
        }
        if (area == "GOALS") GoalListContent(vm, PaddingValues(0.dp), onCreate, onEdit, onLog)
        else WorkoutScreen(vm, PaddingValues(0.dp))
    }
}

@Composable
private fun GoalListContent(
    vm: AnchorViewModel,
    contentPadding: PaddingValues,
    onCreate: () -> Unit,
    onEdit: (GoalEntity) -> Unit,
    onLog: (GoalEntity) -> Unit,
) {
    val pt = vm.preferences.collectAsState().value.language == "pt-BR"
    val goals by vm.goals.collectAsState()
    val pillars by vm.pillars.collectAsState()
    var filter by remember { mutableStateOf(GoalStatus.ACTIVE) }
    val visible = goals.filter { it.status == filter.name }
    androidx.compose.foundation.lazy.LazyColumn(
        Modifier.fillMaxSize().padding(contentPadding),
        contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    PageHeader(t(pt, "Goals", "Metas"), t(pt, "Build a rhythm that fits your life.", "Construa um ritmo que caiba na sua vida."))
                }
                IconButton(onClick = onCreate, modifier = Modifier.size(52.dp)) {
                    Icon(Icons.Outlined.Add, contentDescription = t(pt, "Create a goal", "Criar uma meta"), tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GoalStatus.entries.forEach { status ->
                    FilterChip(
                        selected = filter == status,
                        onClick = { filter = status },
                        label = { Text(statusLabel(status, pt)) },
                    )
                }
            }
        }
        if (visible.isEmpty()) item {
            AnchorCard {
                Text(t(pt, "No ${filter.name.lowercase()} goals yet.", "Ainda não há metas ${statusLabel(filter, pt).lowercase()}."), style = MaterialTheme.typography.titleSmall)
                Text(t(pt, "Choose a template or create a goal in your own words.", "Escolha um modelo ou crie uma meta com suas próprias palavras."), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 5.dp))
                Button(onClick = onCreate, modifier = Modifier.padding(top = 12.dp)) { Text(t(pt, "Create a goal", "Criar meta")) }
            }
        }
        items(visible.size, key = { visible[it].id }) { index ->
            val goal = visible[index]
            GoalManagementCard(
                goal = goal,
                pillar = pillars.firstOrNull { it.id == goal.pillarId },
                pt = pt,
                onEdit = { onEdit(goal) },
                onLog = { onLog(goal) },
                onStatus = { vm.setGoalStatus(goal.id, it) },
            )
        }
        item {
            SectionLabel(t(pt, "Start with a template", "Comece com um modelo"))
            Text(t(pt, "Every template can be changed to fit your needs.", "Todos os modelos podem ser ajustados às suas necessidades."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
            Spacer(Modifier.height(10.dp))
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(goalTemplates.size) { index ->
                    val template = goalTemplates[index]
                    ElevatedCard(
                        onClick = {
                            vm.saveGoal(template.toDraft(pt))
                            filter = GoalStatus.ACTIVE
                        },
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.width(210.dp),
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(if (pt) template.namePt else template.nameEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(if (pt) template.detailPt else template.detailEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 5.dp))
                            Text(t(pt, "Add template +", "Adicionar modelo +"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalManagementCard(
    goal: GoalEntity,
    pillar: PillarEntity?,
    pt: Boolean,
    onEdit: () -> Unit,
    onLog: () -> Unit,
    onStatus: (GoalStatus) -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    val color = pillar?.let { argbColor(it.colorHex) } ?: MaterialTheme.colorScheme.primary
    Card(shape = RoundedCornerShape(25.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(17.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Surface(shape = CircleShape, color = color.copy(alpha = .15f)) {
                    Icon(Icons.Outlined.CheckCircle, null, modifier = Modifier.padding(10.dp), tint = color)
                }
                Column(Modifier.weight(1f).clickable(onClick = onEdit).padding(horizontal = 12.dp)) {
                    Text(goal.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(goal.description.ifBlank { goalTargetLabel(goal, pt) }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                    Row(Modifier.padding(top = 9.dp), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                        PillarTag(pillar, t(pt, "Pillar", "Pilar"))
                        Text(statusLabel(GoalStatus.valueOf(goal.status), pt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Outlined.MoreVert, contentDescription = t(pt, "Goal options", "Opções da meta")) }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(text = { Text(t(pt, "Edit", "Editar")) }, leadingIcon = { Icon(Icons.Outlined.Edit, null) }, onClick = { menu = false; onEdit() })
                        if (goal.status == GoalStatus.ACTIVE.name) DropdownMenuItem(text = { Text(t(pt, "Pause", "Pausar")) }, leadingIcon = { Icon(Icons.Outlined.PauseCircleOutline, null) }, onClick = { menu = false; onStatus(GoalStatus.PAUSED) })
                        else DropdownMenuItem(text = { Text(t(pt, "Restore", "Restaurar")) }, leadingIcon = { Icon(Icons.Outlined.PlayCircleOutline, null) }, onClick = { menu = false; onStatus(GoalStatus.ACTIVE) })
                        if (goal.status != GoalStatus.ARCHIVED.name) DropdownMenuItem(text = { Text(t(pt, "Archive", "Arquivar")) }, leadingIcon = { Icon(Icons.Outlined.Archive, null) }, onClick = { menu = false; onStatus(GoalStatus.ARCHIVED) })
                    }
                }
            }
            if (goal.status == GoalStatus.ACTIVE.name) {
                OutlinedButton(onClick = onLog, modifier = Modifier.fillMaxWidth().padding(top = 12.dp), border = BorderStroke(1.dp, color.copy(alpha = .5f))) {
                    Icon(Icons.Outlined.CheckCircle, null, modifier = Modifier.padding(end = 8.dp)); Text(t(pt, "Record progress", "Registrar progresso"))
                }
            }
        }
    }
}

private fun statusLabel(status: GoalStatus, pt: Boolean): String = when (status) {
    GoalStatus.ACTIVE -> t(pt, "Active", "Ativas")
    GoalStatus.PAUSED -> t(pt, "Paused", "Pausadas")
    GoalStatus.ARCHIVED -> t(pt, "Archived", "Arquivadas")
}

private data class GoalTemplate(
    val nameEn: String, val namePt: String, val detailEn: String, val detailPt: String,
    val pillar: String, val type: GoalType, val target: Double, val unit: String,
    val frequency: GoalFrequency = GoalFrequency.DAILY, val weeklyTarget: Int = 1,
) {
    fun toDraft(pt: Boolean) = GoalDraft(name = if (pt) namePt else nameEn, description = if (pt) detailPt else detailEn, pillarId = pillar, type = type, target = target, unit = unit, frequency = frequency, weeklyTarget = weeklyTarget)
}

private val goalTemplates = listOf(
    GoalTemplate("Read one Psalm", "Ler um Salmo", "A quiet moment with Scripture", "Um momento tranquilo com a Bíblia", "spiritual", GoalType.ROUTINE, 1.0, "psalm"),
    GoalTemplate("Pray in the morning", "Rezar pela manhã", "Begin the day with prayer", "Começar o dia em oração", "spiritual", GoalType.BINARY, 1.0, "prayer"),
    GoalTemplate("Choose water more often", "Escolher água com mais frequência", "A gentle hydration practice", "Um hábito gentil de hidratação", "physical", GoalType.MINIMUM, 6.0, "glasses"),
    GoalTemplate("Keep coffee moderate", "Manter o café moderado", "Set a personal, flexible limit", "Definir um limite pessoal e flexível", "physical", GoalType.MAX_LIMIT, 2.0, "cups"),
    GoalTemplate("Move my body", "Movimentar o corpo", "Choose movement that feels accessible", "Escolher um movimento possível", "physical", GoalType.DURATION, 20.0, "minutes"),
    GoalTemplate("Protect my bedtime", "Cuidar do horário de dormir", "Support consistent, restorative sleep", "Apoiar um sono regular e restaurador", "physical", GoalType.BINARY, 1.0, "night"),
    GoalTemplate("Practice guitar", "Praticar violão", "A short practice is still practice", "Uma prática breve também conta", "character", GoalType.DURATION, 15.0, "minutes"),
    GoalTemplate("Start a conversation", "Iniciar uma conversa", "Practice a respectful social step", "Praticar um passo social respeitoso", "social", GoalType.BINARY, 1.0, "conversation", GoalFrequency.WEEKLY, 3),
    GoalTemplate("Complete an important task", "Concluir uma tarefa importante", "Choose one responsibility at a time", "Escolher uma responsabilidade de cada vez", "character", GoalType.PROJECT, 1.0, "task", GoalFrequency.WEEKLY),
    GoalTemplate("Respond with care", "Responder com cuidado", "Pause and choose a constructive response", "Pausar e escolher uma resposta construtiva", "mental", GoalType.ROUTINE, 1.0, "moment"),
)

@Composable
fun GoalEditorDialog(
    initial: GoalEntity?,
    pillars: List<PillarEntity>,
    pt: Boolean,
    onDismiss: () -> Unit,
    onSave: (GoalDraft) -> Unit,
) {
    key(initial?.id) {
        val initialPillar = initial?.pillarId ?: pillars.firstOrNull()?.id ?: "spiritual"
        var name by remember { mutableStateOf(initial?.name ?: "") }
        var description by remember { mutableStateOf(initial?.description ?: "") }
        var pillarId by remember { mutableStateOf(initialPillar) }
        var type by remember { mutableStateOf(initial?.let { GoalType.from(it.type) } ?: GoalType.BINARY) }
        var frequency by remember { mutableStateOf(runCatching { GoalFrequency.valueOf(initial?.frequency ?: "DAILY") }.getOrDefault(GoalFrequency.DAILY)) }
        var target by remember { mutableStateOf(initial?.target?.let { if (it % 1 == 0.0) it.toInt().toString() else it.toString() } ?: "1") }
        var unit by remember { mutableStateOf(initial?.unit ?: "times") }
        var startDate by remember { mutableStateOf(initial?.startDate ?: LocalDate.now().toString()) }
        var endDate by remember { mutableStateOf(initial?.endDate ?: "") }
        var notes by remember { mutableStateOf(initial?.privateNotes ?: "") }
        var reminders by remember { mutableStateOf(initial?.reminderEnabled ?: false) }
        var reminderTime by remember { mutableStateOf("%02d:%02d".format(initial?.reminderHour ?: 8, initial?.reminderMinute ?: 0)) }
        var weeklyTarget by remember { mutableStateOf((initial?.weeklyTarget ?: 1).toString()) }
        var milestones by remember { mutableStateOf("1, 7, 14, 30, 60, 90, 150, 365") }
        var icon by remember { mutableStateOf(initial?.icon ?: "check_circle") }
        var colorHex by remember { mutableStateOf(initial?.colorHex ?: pillars.firstOrNull { it.id == pillarId }?.colorHex ?: 0xFFADC9EEL) }
        var typeMenu by remember { mutableStateOf(false) }
        var frequencyMenu by remember { mutableStateOf(false) }
        var pillarMenu by remember { mutableStateOf(false) }
        var iconMenu by remember { mutableStateOf(false) }

        Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Surface(Modifier.fillMaxWidth(.94f), shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface) {
                Column(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(22.dp)) {
                    Text(if (initial == null) t(pt, "Create a goal", "Criar uma meta") else t(pt, "Edit goal", "Editar meta"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                    Text(t(pt, "Make it personal, measurable, and kind to your real life.", "Personalize, meça e mantenha a meta possível para sua vida."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
                    OutlinedTextField(name, { name = it }, label = { Text(t(pt, "Name", "Nome")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(description, { description = it }, label = { Text(t(pt, "Description (optional)", "Descrição (opcional)")) }, modifier = Modifier.fillMaxWidth().padding(top = 9.dp), minLines = 2)
                    SelectorRow(t(pt, "Pillar", "Pilar"), pillars.firstOrNull { it.id == pillarId }?.name ?: t(pt, "Choose a pillar", "Escolher pilar"), pillarMenu, { pillarMenu = it }) { pillarMenu = true }
                    DropdownMenu(expanded = pillarMenu, onDismissRequest = { pillarMenu = false }) {
                        pillars.forEach { item -> DropdownMenuItem(text = { Text(item.name) }, onClick = { pillarId = item.id; colorHex = item.colorHex; pillarMenu = false }) }
                    }
                    SelectorRow(t(pt, "Measurement", "Medição"), goalTypeLabel(type, pt), typeMenu, { typeMenu = it }) { typeMenu = true }
                    DropdownMenu(expanded = typeMenu, onDismissRequest = { typeMenu = false }) {
                        GoalType.entries.forEach { item -> DropdownMenuItem(text = { Text(goalTypeLabel(item, pt)) }, onClick = { type = item; typeMenu = false; if (item == GoalType.ONE_TIME) frequency = GoalFrequency.ONE_TIME }) }
                    }
                    if (type !in setOf(GoalType.BINARY, GoalType.ROUTINE, GoalType.ONE_TIME)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 9.dp)) {
                            OutlinedTextField(target, { target = it.filter { c -> c.isDigit() || c == '.' || c == ',' } }, label = { Text(if (type == GoalType.MAX_LIMIT) t(pt, "Maximum", "Máximo") else t(pt, "Target", "Alvo")) }, singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(unit, { unit = it }, label = { Text(t(pt, "Unit", "Unidade")) }, singleLine = true, modifier = Modifier.weight(1f))
                        }
                    } else {
                        OutlinedTextField(unit, { unit = it }, label = { Text(t(pt, "What counts as one?", "O que conta como uma vez?")) }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 9.dp))
                    }
                    SelectorRow(t(pt, "Frequency", "Frequência"), goalFrequencyLabel(frequency, pt), frequencyMenu, { frequencyMenu = it }) { frequencyMenu = true }
                    DropdownMenu(expanded = frequencyMenu, onDismissRequest = { frequencyMenu = false }) {
                        GoalFrequency.entries.forEach { item -> DropdownMenuItem(text = { Text(goalFrequencyLabel(item, pt)) }, onClick = { frequency = item; frequencyMenu = false }) }
                    }
                    if (frequency == GoalFrequency.WEEKLY) OutlinedTextField(weeklyTarget, { weeklyTarget = it.filter(Char::isDigit) }, label = { Text(t(pt, "Times per week", "Vezes por semana")) }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 9.dp)) {
                        OutlinedTextField(startDate, { startDate = it }, label = { Text(t(pt, "Start date (YYYY-MM-DD)", "Início (AAAA-MM-DD)")) }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(endDate, { endDate = it }, label = { Text(t(pt, "End date (optional)", "Fim (opcional)")) }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    SelectorRow(t(pt, "Icon", "Ícone"), icon, iconMenu, { iconMenu = it }) { iconMenu = true }
                    DropdownMenu(expanded = iconMenu, onDismissRequest = { iconMenu = false }) {
                        listOf("check_circle", "favorite", "menu_book", "self_improvement", "fitness_center", "groups", "school").forEach { item ->
                            DropdownMenuItem(text = { Text(item.replace('_', ' ').replaceFirstChar(Char::uppercase)) }, onClick = { icon = item; iconMenu = false })
                        }
                    }
                    Text(t(pt, "Accent", "Cor de destaque"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 8.dp)) {
                        val palette = (pillars.map { it.colorHex } + listOf(0xFFADC9EEL, 0xFFDCC99BL, 0xFF9CBDB5L, 0xFFB8ACD9L)).distinct().take(8)
                        palette.forEach { hex ->
                            Surface(
                                modifier = Modifier.size(32.dp).clickable { colorHex = hex },
                                shape = CircleShape,
                                color = argbColor(hex),
                                border = if (colorHex == hex) BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface) else null,
                            ) {}
                        }
                    }
                    OutlinedTextField(milestones, { milestones = it }, label = { Text(t(pt, "Milestones (optional days/counts)", "Marcos (dias/contagens opcionais)")) }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 9.dp))
                    OutlinedTextField(notes, { notes = it }, label = { Text(t(pt, "Private notes", "Notas privadas")) }, modifier = Modifier.fillMaxWidth().padding(top = 9.dp), minLines = 2)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 7.dp)) {
                        Checkbox(checked = reminders, onCheckedChange = { reminders = it })
                        Text(t(pt, "Remind me", "Lembrar-me"), modifier = Modifier.weight(1f))
                        OutlinedTextField(reminderTime, { reminderTime = it.take(5) }, label = { Text("HH:MM") }, singleLine = true, modifier = Modifier.width(112.dp))
                    }
                    Text(t(pt, "Reminder timing follows system scheduling and quiet hours.", "O horário segue o agendamento do sistema e o período de silêncio."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onDismiss) { Text(t(pt, "Cancel", "Cancelar")) }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = {
                            val parsedTime = runCatching { java.time.LocalTime.parse(reminderTime) }.getOrDefault(java.time.LocalTime.of(8, 0))
                            val parsedStart = runCatching { LocalDate.parse(startDate) }.getOrDefault(LocalDate.now())
                            val parsedEnd = endDate.takeIf { it.isNotBlank() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                            val parsedTarget = target.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 1.0
                            val parsedMilestones = milestones.split(',').mapNotNull { it.trim().toIntOrNull()?.takeIf { value -> value > 0 } }.distinct()
                            if (name.isNotBlank()) onSave(
                                GoalDraft(
                                    id = initial?.id, name = name, description = description, pillarId = pillarId,
                                    type = type, target = parsedTarget, unit = unit.ifBlank { "times" }, icon = icon,
                                    colorHex = colorHex, frequency = frequency,
                                    weeklyTarget = weeklyTarget.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                                    startDate = parsedStart, endDate = parsedEnd, reminderEnabled = reminders,
                                    reminderHour = parsedTime.hour, reminderMinute = parsedTime.minute,
                                    milestonesJson = parsedMilestones.joinToString(prefix = "[", postfix = "]"), privateNotes = notes,
                                ),
                            )
                        }) { Text(t(pt, "Save", "Salvar")) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectorRow(label: String, value: String, expanded: Boolean, onExpanded: (Boolean) -> Unit, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 10.dp).clickable(onClick = onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            Text(if (expanded) "  ▴" else "  ▾", color = MaterialTheme.colorScheme.primary)
        }
    }
}

private fun goalTypeLabel(type: GoalType, pt: Boolean): String = when (type) {
    GoalType.BINARY -> t(pt, "Completed / not completed", "Concluída / não concluída")
    GoalType.NUMBER -> t(pt, "Numeric quantity", "Quantidade numérica")
    GoalType.DURATION -> t(pt, "Duration", "Duração")
    GoalType.MAX_LIMIT -> t(pt, "Maximum limit", "Limite máximo")
    GoalType.MINIMUM -> t(pt, "Minimum target", "Meta mínima")
    GoalType.ROUTINE -> t(pt, "Daily routine", "Rotina diária")
    GoalType.PROJECT -> t(pt, "Long-term project", "Projeto de longo prazo")
    GoalType.CHALLENGE -> t(pt, "Sequential challenge", "Desafio sequencial")
    GoalType.ONE_TIME -> t(pt, "One-time achievement", "Conquista única")
}

private fun goalFrequencyLabel(frequency: GoalFrequency, pt: Boolean) = when (frequency) {
    GoalFrequency.DAILY -> t(pt, "Daily", "Diária")
    GoalFrequency.WEEKLY -> t(pt, "Weekly", "Semanal")
    GoalFrequency.ONE_TIME -> t(pt, "One time", "Uma vez")
}

@Composable
fun GoalLogDialog(goal: GoalEntity, pt: Boolean, onDismiss: () -> Unit, onSave: (LocalDate, Double, String) -> Unit) {
    var date by remember(goal.id) { mutableStateOf(LocalDate.now().toString()) }
    var value by remember(goal.id) { mutableStateOf(if (goal.type == GoalType.BINARY.name || goal.type == GoalType.ONE_TIME.name || goal.type == GoalType.ROUTINE.name) "1" else goal.target.toString()) }
    var note by remember(goal.id) { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(t(pt, "Record progress", "Registrar progresso")) },
        text = {
            Column {
                Text(goal.name, style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(date, { date = it }, label = { Text(t(pt, "Date (YYYY-MM-DD)", "Data (AAAA-MM-DD)")) }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                OutlinedTextField(value, { value = it.filter { c -> c.isDigit() || c == '.' || c == ',' || c == '-' } }, label = { Text(if (goal.type == GoalType.MAX_LIMIT.name) t(pt, "Amount used", "Quantidade consumida") else "${t(pt, "Amount", "Quantidade")} · ${goal.unit}") }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                OutlinedTextField(note, { note = it }, label = { Text(t(pt, "Private note (optional)", "Nota privada (opcional)")) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), minLines = 2)
                Text(t(pt, "Only actions that meet this goal's target create a linked victory. Earlier victories are kept.", "Só ações que atingem o alvo da meta criam uma conquista vinculada. Conquistas anteriores são mantidas."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 9.dp))
            }
        },
        confirmButton = {
            Button(onClick = {
                val parsedDate = runCatching { LocalDate.parse(date) }.getOrNull() ?: return@Button
                val parsedValue = value.replace(',', '.').toDoubleOrNull() ?: return@Button
                onSave(parsedDate, parsedValue, note)
            }) { Text(t(pt, "Save record", "Salvar registro")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(t(pt, "Cancel", "Cancelar")) } },
    )
}

@Composable
fun QuickVictoryDialog(
    pillars: List<PillarEntity>,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit,
) {
    val pt = androidx.compose.ui.platform.LocalConfiguration.current.locales[0].language == "pt"
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var pillarId by remember { mutableStateOf(pillars.firstOrNull()?.id ?: "character") }
    var menu by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(t(pt, "A personal victory", "Uma conquista pessoal")) },
        text = {
            Column {
                Text(t(pt, "A meaningful action counts, even without a predefined goal.", "Uma ação significativa conta, mesmo sem uma meta predefinida."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(title, { title = it }, label = { Text(t(pt, "What did you do?", "O que você fez?")) }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp))
                Box {
                    TextButton(onClick = { menu = true }) { Text(pillars.firstOrNull { it.id == pillarId }?.name ?: t(pt, "Choose a pillar", "Escolher pilar")) }
                    DropdownMenu(menu, onDismissRequest = { menu = false }) { pillars.forEach { item -> DropdownMenuItem(text = { Text(item.name) }, onClick = { pillarId = item.id; menu = false }) } }
                }
                OutlinedTextField(note, { note = it }, label = { Text(t(pt, "Private note (optional)", "Nota privada (opcional)")) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            }
        },
        confirmButton = { Button(onClick = { if (title.isNotBlank()) onSave(title, pillarId, note) }) { Text(t(pt, "Save victory", "Salvar conquista")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(t(pt, "Cancel", "Cancelar")) } },
    )
}
