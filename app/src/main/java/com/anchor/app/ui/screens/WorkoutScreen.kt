package com.anchor.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import com.anchor.app.data.local.ExerciseEntity
import com.anchor.app.data.local.PlanExerciseEntity
import com.anchor.app.data.local.WorkoutPlanEntity
import com.anchor.app.data.local.WorkoutSessionEntity
import com.anchor.app.data.local.WorkoutSetEntity
import com.anchor.app.ui.AnchorViewModel
import java.time.LocalDate
import java.time.Duration

@Composable
fun WorkoutScreen(vm: AnchorViewModel, contentPadding: PaddingValues) {
    val preferences by vm.preferences.collectAsState()
    val pt = preferences.language == "pt-BR"
    val plans by vm.workoutPlans.collectAsState()
    val planExercises by vm.planExercises.collectAsState()
    val exercises by vm.exercises.collectAsState()
    val active by vm.activeWorkout.collectAsState()
    val sessions by vm.workoutSessions.collectAsState()
    val sets by vm.workoutSets.collectAsState()
    var showPlanDialog by remember { mutableStateOf(false) }
    var planToEdit by remember { mutableStateOf<WorkoutPlanEntity?>(null) }
    var addToPlan by remember { mutableStateOf<String?>(null) }
    var showCustomExercise by remember { mutableStateOf(false) }
    var showLogSet by remember { mutableStateOf(false) }

    LazyColumn(
        Modifier.fillMaxSize().padding(contentPadding),
        contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) { PageHeader(t(pt, "Training", "Treino"), t(pt, "Plan strength work and keep a real load history.", "Planeje seus treinos e acompanhe o histórico de cargas.")) }
                IconButton(onClick = { showPlanDialog = true }, modifier = Modifier.padding(top = 8.dp)) { Icon(Icons.Outlined.Add, contentDescription = t(pt, "Create workout plan", "Criar treino"), tint = MaterialTheme.colorScheme.primary) }
            }
        }
        item {
            AnchorCard(tint = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .7f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.tertiary.copy(alpha = .18f)) { Icon(Icons.Outlined.FitnessCenter, null, modifier = Modifier.padding(11.dp), tint = MaterialTheme.colorScheme.tertiary) }
                    Column(Modifier.weight(1f)) {
                        Text(t(pt, "Train for health and strength", "Treine por saúde e força"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(t(pt, "Track sets, repetitions, and kilograms. Progress is personal; no body or leaderboard scores.", "Registre séries, repetições e quilos. O progresso é pessoal, sem notas corporais ou rankings."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
        active?.let { session ->
            item {
                ActiveWorkoutCard(
                    session = session,
                    sets = sets.filter { it.sessionId == session.id },
                    exercises = exercises,
                    planExercises = planExercises.filter { it.planId == session.planId },
                    allPlanExercises = planExercises,
                    onAddSet = { showLogSet = true },
                    onFinish = { vm.finishWorkout(session) },
                )
            }
        }
        item { SectionLabel(t(pt, "Your training plans", "Seus treinos"), plans.size.toString()) }
        if (plans.isEmpty()) item {
            AnchorCard {
                Text(t(pt, "Create a routine that fits your week.", "Crie uma rotina que se encaixe na sua semana."), style = MaterialTheme.typography.titleSmall)
                Text(t(pt, "Add exercises, choose target sets and reps, and record the load you actually used.", "Adicione exercícios, defina séries e repetições e registre a carga que realmente usou."), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 5.dp))
                Button(onClick = { showPlanDialog = true }, modifier = Modifier.padding(top = 12.dp)) { Text(t(pt, "Create first plan", "Criar primeiro treino")) }
            }
        }
        items(plans, key = { it.id }) { plan ->
            WorkoutPlanCard(
                plan = plan,
                items = planExercises.filter { it.planId == plan.id },
                exercises = exercises,
                pt = pt,
                onAddExercise = { addToPlan = plan.id },
                onStart = { vm.startWorkout(plan.id) },
                onEdit = { planToEdit = plan; showPlanDialog = true },
                onArchive = { vm.archiveWorkoutPlan(plan.id, true) },
                onRemoveExercise = vm::removeExerciseFromPlan,
            )
        }
        item {
            AnchorCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(t(pt, "Exercise library", "Biblioteca de exercícios"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(t(pt, "${exercises.size} movements · add your own", "${exercises.size} movimentos · adicione o seu"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { showCustomExercise = true }) { Icon(Icons.Outlined.Add, contentDescription = t(pt, "Add exercise", "Adicionar exercício")) }
                }
                exercises.groupBy { it.muscleGroup }.toSortedMap().forEach { (group, groupExercises) ->
                    Text("${groupLabel(group, pt)} · ${groupExercises.size}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.padding(top = 12.dp))
                    Text(groupExercises.joinToString { if (pt) it.namePt else it.nameEn }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 3.dp))
                }
            }
        }
        item { SectionLabel(t(pt, "Session history", "Histórico de treinos"), "${sessions.count { it.completedAt != null }}") }
        if (sessions.none { it.completedAt != null }) item {
            Text(t(pt, "Completed workouts will appear here with their logged sets and loads.", "Os treinos concluídos aparecerão aqui com séries e cargas registradas."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 4.dp))
        }
        items(sessions.filter { it.completedAt != null }.take(15), key = { it.id }) { session ->
            WorkoutHistoryCard(session, sets.filter { it.sessionId == session.id }, pt)
        }
    }

    if (showPlanDialog) WorkoutPlanDialog(
        initial = planToEdit,
        pt = pt,
        onDismiss = { showPlanDialog = false; planToEdit = null },
        onSave = { name, notes -> vm.saveWorkoutPlan(name, notes, planToEdit?.id); showPlanDialog = false; planToEdit = null },
    )
    addToPlan?.let { planId -> AddPlanExerciseDialog(
        planExercises.filter { it.planId == planId }, exercises, pt,
        onDismiss = { addToPlan = null },
        onSave = { exerciseId, targetSets, reps, rest, load -> vm.addExerciseToPlan(planId, exerciseId, targetSets, reps, rest, load); addToPlan = null },
    ) }
    if (showCustomExercise) CustomExerciseDialog(pt, onDismiss = { showCustomExercise = false }, onSave = { name, group, equipment -> vm.addCustomExercise(name, group, equipment); showCustomExercise = false })
    if (showLogSet && active != null) LogWorkoutSetDialog(
        session = active!!,
        sessionSets = sets.filter { it.sessionId == active!!.id },
        exercises = exercises,
        planExercises = planExercises.filter { it.planId == active!!.planId },
        allPlanExercises = planExercises,
        history = sets,
        pt = pt,
        onDismiss = { showLogSet = false },
        onSave = { exercise, reps, load, rpe -> vm.recordWorkoutSet(active!!.id, exercise, reps, load, rpe); showLogSet = false },
    )
}

@Composable
private fun WorkoutPlanCard(
    plan: WorkoutPlanEntity,
    items: List<PlanExerciseEntity>,
    exercises: List<ExerciseEntity>,
    pt: Boolean,
    onAddExercise: () -> Unit,
    onStart: () -> Unit,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
    onRemoveExercise: (String) -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    Card(shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(plan.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    if (plan.notes.isNotBlank()) Text(plan.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Outlined.MoreVert, contentDescription = t(pt, "Plan options", "Opções do treino")) }
                    DropdownMenu(menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(text = { Text(t(pt, "Edit name", "Editar nome")) }, onClick = { menu = false; onEdit() })
                        DropdownMenuItem(text = { Text(t(pt, "Archive", "Arquivar")) }, onClick = { menu = false; onArchive() })
                    }
                }
            }
            if (items.isEmpty()) Text(t(pt, "No exercises added yet.", "Nenhum exercício adicionado."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 10.dp))
            items.forEach { row ->
                val exercise = exercises.firstOrNull { it.id == row.exerciseId }
                Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.FitnessCenter, null, tint = MaterialTheme.colorScheme.tertiary)
                    Column(Modifier.weight(1f).padding(start = 9.dp)) {
                        Text(exercise?.let { if (pt) it.namePt else it.nameEn } ?: t(pt, "Exercise", "Exercício"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(t(pt, "${row.targetSets} sets × ${row.targetReps} reps · default ${row.defaultLoadKg} kg", "${row.targetSets} séries × ${row.targetReps} repetições · base ${row.defaultLoadKg} kg"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onRemoveExercise(row.id) }) { Icon(Icons.Outlined.Stop, contentDescription = t(pt, "Remove from plan", "Remover do treino"), tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onAddExercise, modifier = Modifier.weight(1f)) { Icon(Icons.Outlined.Add, null); Text(t(pt, "Add exercise", "Adicionar exercício")) }
                Button(onClick = onStart, modifier = Modifier.weight(1f)) { Icon(Icons.Outlined.PlayArrow, null); Text(t(pt, "Start", "Iniciar")) }
            }
        }
    }
}

@Composable
private fun ActiveWorkoutCard(
    session: WorkoutSessionEntity,
    sets: List<WorkoutSetEntity>,
    exercises: List<ExerciseEntity>,
    planExercises: List<PlanExerciseEntity>,
    allPlanExercises: List<PlanExerciseEntity>,
    onAddSet: () -> Unit,
    onFinish: () -> Unit,
) {
    val pt = androidx.compose.ui.platform.LocalConfiguration.current.locales[0].language == "pt"
    val volume = sets.sumOf { it.reps * it.loadKg }
    AnchorCard(tint = MaterialTheme.colorScheme.primaryContainer.copy(alpha = .66f)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(t(pt, "Workout in progress", "Treino em andamento"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(session.nameSnapshot, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text(t(pt, "${sets.size} sets · ${"%.0f".format(volume)} kg total volume", "${sets.size} séries · ${"%.0f".format(volume)} kg de volume total"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Outlined.FitnessCenter, null, tint = MaterialTheme.colorScheme.tertiary)
        }
        if (sets.isEmpty()) {
            Text(t(pt, "Start by logging your first exercise and the load you used.", "Comece registrando o primeiro exercício e a carga utilizada."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 9.dp))
        } else {
            sets.takeLast(8).forEach { set ->
                Text("${set.exerciseNameSnapshot} · ${set.reps} × ${set.loadKg} kg · set ${set.setNumber}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 7.dp))
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onAddSet, modifier = Modifier.weight(1f)) { Icon(Icons.Outlined.Add, null); Text(t(pt, "Log a set", "Registrar série")) }
            TextButton(onClick = onFinish) { Icon(Icons.Outlined.Stop, null); Text(t(pt, "Finish", "Finalizar")) }
        }
    }
}

@Composable
private fun WorkoutHistoryCard(session: WorkoutSessionEntity, sets: List<WorkoutSetEntity>, pt: Boolean) {
    val volume = sets.sumOf { it.reps * it.loadKg }
    val elapsed = session.completedAt?.let { Duration.ofMillis((it - session.startedAt).coerceAtLeast(0)) }
    AnchorCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.tertiary.copy(alpha = .16f)) { Icon(Icons.Outlined.History, null, modifier = Modifier.padding(10.dp), tint = MaterialTheme.colorScheme.tertiary) }
            Column(Modifier.weight(1f).padding(start = 11.dp)) {
                Text(session.nameSnapshot, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(session.localDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(t(pt, "${sets.size} sets", "${sets.size} séries"), style = MaterialTheme.typography.labelMedium)
        }
        Text(t(pt, "${"%.0f".format(volume)} kg volume${elapsed?.let { " · ${it.toMinutes()} min" } ?: ""}", "${"%.0f".format(volume)} kg de volume${elapsed?.let { " · ${it.toMinutes()} min" } ?: ""}"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.padding(top = 8.dp))
        sets.groupBy { it.exerciseNameSnapshot }.forEach { (exercise, rows) ->
            val top = rows.maxOfOrNull { it.loadKg } ?: 0.0
            Text("$exercise · ${rows.size} ${t(pt, "sets", "séries")} · ${top} kg ${t(pt, "best logged", "maior carga registrada")}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))
        }
    }
}

@Composable
private fun WorkoutPlanDialog(initial: WorkoutPlanEntity?, pt: Boolean, onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var name by remember(initial?.id) { mutableStateOf(initial?.name ?: "") }
    var notes by remember(initial?.id) { mutableStateOf(initial?.notes ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) t(pt, "Create training plan", "Criar treino") else t(pt, "Edit training plan", "Editar treino")) },
        text = {
            Column {
                OutlinedTextField(name, { name = it }, label = { Text(t(pt, "Plan name", "Nome do treino")) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(notes, { notes = it }, label = { Text(t(pt, "Notes (optional)", "Notas (opcional)")) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), minLines = 2)
            }
        },
        confirmButton = { Button(onClick = { if (name.isNotBlank()) onSave(name, notes) }) { Text(t(pt, "Save plan", "Salvar treino")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(t(pt, "Cancel", "Cancelar")) } },
    )
}

@Composable
private fun AddPlanExerciseDialog(items: List<PlanExerciseEntity>, exercises: List<ExerciseEntity>, pt: Boolean, onDismiss: () -> Unit, onSave: (String, Int, Int, Int, Double) -> Unit) {
    val available = exercises.filter { exercise -> items.none { it.exerciseId == exercise.id } }
    var selected by remember { mutableStateOf(available.firstOrNull()?.id ?: "") }
    var menu by remember { mutableStateOf(false) }
    var sets by remember { mutableStateOf("3") }
    var reps by remember { mutableStateOf("10") }
    var rest by remember { mutableStateOf("90") }
    var load by remember { mutableStateOf("0") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(t(pt, "Add an exercise", "Adicionar exercício")) },
        text = {
            Column {
                Box {
                    TextButton(onClick = { menu = true }, enabled = available.isNotEmpty()) { Text(available.firstOrNull { it.id == selected }?.let { if (pt) it.namePt else it.nameEn } ?: t(pt, "No more exercises", "Não há mais exercícios")) }
                    DropdownMenu(menu, onDismissRequest = { menu = false }) { available.forEach { exercise -> DropdownMenuItem(text = { Text(if (pt) exercise.namePt else exercise.nameEn) }, onClick = { selected = exercise.id; menu = false }) } }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(sets, { sets = it.filter(Char::isDigit) }, label = { Text(t(pt, "Sets", "Séries")) }, modifier = Modifier.weight(1f))
                    OutlinedTextField(reps, { reps = it.filter(Char::isDigit) }, label = { Text(t(pt, "Reps", "Repetições")) }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(rest, { rest = it.filter(Char::isDigit) }, label = { Text(t(pt, "Rest seconds", "Descanso em segundos")) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                OutlinedTextField(load, { load = it.filter { c -> c.isDigit() || c == '.' || c == ',' } }, label = { Text(t(pt, "Starting load (kg)", "Carga inicial (kg)")) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            }
        },
        confirmButton = { Button(onClick = { if (selected.isNotBlank()) onSave(selected, sets.toIntOrNull() ?: 3, reps.toIntOrNull() ?: 10, rest.toIntOrNull() ?: 90, load.replace(',', '.').toDoubleOrNull() ?: 0.0) }, enabled = available.isNotEmpty()) { Text(t(pt, "Add", "Adicionar")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(t(pt, "Cancel", "Cancelar")) } },
    )
}

@Composable
private fun LogWorkoutSetDialog(
    session: WorkoutSessionEntity,
    sessionSets: List<WorkoutSetEntity>,
    exercises: List<ExerciseEntity>,
    planExercises: List<PlanExerciseEntity>,
    allPlanExercises: List<PlanExerciseEntity>,
    history: List<WorkoutSetEntity>,
    pt: Boolean,
    onDismiss: () -> Unit,
    onSave: (ExerciseEntity, Int, Double, Double?) -> Unit,
) {
    val preferred = exercises.firstOrNull { candidate -> planExercises.any { it.exerciseId == candidate.id } } ?: exercises.firstOrNull()
    var selected by remember(session.id) { mutableStateOf(preferred?.id ?: "") }
    var menu by remember { mutableStateOf(false) }
    val exerciseHistory = history.filter { it.exerciseId == selected }
    val lastLoad = exerciseHistory.firstOrNull()?.loadKg
    val priorBest = exerciseHistory.maxOfOrNull { it.loadKg }
    val exercise = exercises.firstOrNull { it.id == selected }
    var reps by remember(session.id, selected) { mutableStateOf(planExercises.firstOrNull { it.exerciseId == selected }?.targetReps?.toString() ?: "10") }
    var load by remember(session.id, selected) { mutableStateOf(planExercises.firstOrNull { it.exerciseId == selected }?.defaultLoadKg?.takeIf { it > 0 }?.toString() ?: lastLoad?.toString() ?: "0") }
    var rpe by remember(session.id) { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(t(pt, "Log a set", "Registrar uma série")) },
        text = {
            Column {
                Box {
                    TextButton(onClick = { menu = true }) { Text(exercise?.let { if (pt) it.namePt else it.nameEn } ?: t(pt, "Choose an exercise", "Escolher exercício")) }
                    DropdownMenu(menu, onDismissRequest = { menu = false }) { exercises.forEach { item -> DropdownMenuItem(text = { Text(if (pt) item.namePt else item.nameEn) }, onClick = { selected = item.id; menu = false }) } }
                }
                Text(t(pt, "${sessionSets.count { it.exerciseId == selected } + 1}ª série", "Set ${sessionSets.count { it.exerciseId == selected } + 1}"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                    OutlinedTextField(reps, { reps = it.filter(Char::isDigit) }, label = { Text(t(pt, "Reps", "Repetições")) }, modifier = Modifier.weight(1f))
                    OutlinedTextField(load, { load = it.filter { c -> c.isDigit() || c == '.' || c == ',' } }, label = { Text(t(pt, "Load kg", "Carga kg")) }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(rpe, { rpe = it.filter { c -> c.isDigit() || c == '.' || c == ',' } }, label = { Text(t(pt, "Effort (optional, 1–10)", "Esforço (opcional, 1–10)")) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                if (lastLoad != null || priorBest != null) Text(t(pt, "History: last $lastLoad kg · best $priorBest kg", "Histórico: última $lastLoad kg · melhor $priorBest kg"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                Text(t(pt, "Load is stored by date and exercise. Compare only with your own previous sessions.", "A carga é salva por data e exercício. Compare apenas com seus próprios treinos anteriores."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
            }
        },
        confirmButton = { Button(onClick = { exercise?.let { onSave(it, reps.toIntOrNull() ?: 10, load.replace(',', '.').toDoubleOrNull() ?: 0.0, rpe.replace(',', '.').toDoubleOrNull()?.coerceIn(1.0, 10.0)) } }, enabled = exercise != null) { Text(t(pt, "Save set", "Salvar série")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(t(pt, "Cancel", "Cancelar")) } },
    )
}

@Composable
private fun CustomExerciseDialog(pt: Boolean, onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var muscle by remember { mutableStateOf("") }
    var equipment by remember { mutableStateOf("barbell") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(t(pt, "Add an exercise", "Adicionar exercício")) },
        text = {
            Column {
                OutlinedTextField(name, { name = it }, label = { Text(t(pt, "Exercise name", "Nome do exercício")) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(muscle, { muscle = it }, label = { Text(t(pt, "Muscle group", "Grupo muscular")) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                OutlinedTextField(equipment, { equipment = it }, label = { Text(t(pt, "Equipment", "Equipamento")) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            }
        },
        confirmButton = { Button(onClick = { if (name.isNotBlank()) onSave(name, muscle, equipment) }) { Text(t(pt, "Save exercise", "Salvar exercício")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(t(pt, "Cancel", "Cancelar")) } },
    )
}

private fun groupLabel(value: String, pt: Boolean) = when (value.lowercase()) {
    "legs" -> t(pt, "Legs", "Pernas")
    "chest" -> t(pt, "Chest", "Peito")
    "back" -> t(pt, "Back", "Costas")
    "shoulders" -> t(pt, "Shoulders", "Ombros")
    "arms" -> t(pt, "Arms", "Braços")
    "core" -> t(pt, "Core", "Core")
    else -> value
}
