package com.anchor.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anchor.app.data.local.GoalEntity
import com.anchor.app.data.local.JournalEntryEntity
import com.anchor.app.data.local.PillarEntity
import com.anchor.app.data.local.PrayerIntentionEntity
import com.anchor.app.data.local.ExerciseEntity
import com.anchor.app.data.local.WorkoutSessionEntity
import com.anchor.app.data.local.SleepRecordEntity
import com.anchor.app.data.local.CosmeticSkinEntity
import com.anchor.app.domain.SleepGoalCalculator
import com.anchor.app.data.repository.AnchorRepository
import com.anchor.app.data.settings.AnchorPreferencesStore
import com.anchor.app.domain.GoalFrequency
import com.anchor.app.domain.GoalStatus
import com.anchor.app.domain.GoalType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

data class GoalDraft(
    val id: String? = null,
    val name: String,
    val description: String = "",
    val pillarId: String = "spiritual",
    val type: GoalType = GoalType.BINARY,
    val target: Double = 1.0,
    val unit: String = "times",
    val icon: String = "check_circle",
    val colorHex: Long? = null,
    val frequency: GoalFrequency = GoalFrequency.DAILY,
    val weeklyTarget: Int = 1,
    val startDate: LocalDate = LocalDate.now(),
    val endDate: LocalDate? = null,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val milestonesJson: String = "[]",
    val privateNotes: String = "",
)

class AnchorViewModel(
    private val repository: AnchorRepository,
    val preferenceStore: AnchorPreferencesStore,
) : ViewModel() {
    val pillars = repository.pillars.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val goals = repository.allGoals.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val activeGoals = repository.activeGoals.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val logs = repository.goalLogs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val victories = repository.victories.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val journals = repository.journalEntries.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val psalms = repository.psalmReadings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val prayerIntentions = repository.prayerIntentions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val exercises = repository.exercises.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val workoutPlans = repository.workoutPlans.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val planExercises = repository.planExercises.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val workoutSessions = repository.workoutSessions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val activeWorkout = repository.activeWorkout.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val workoutSets = repository.workoutSets.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val waterTotals = repository.waterTotals.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val sleepRecords = repository.sleepRecords.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val tokenBalance = repository.tokenBalance.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)
    val tokenLedger = repository.tokenLedger.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val skins = repository.cosmeticSkins.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val ownedSkins = repository.ownedSkins.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val preferences = preferenceStore.preferences.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), com.anchor.app.data.settings.AnchorPreferences())

    fun addWater(milliliters: Int) = viewModelScope.launch {
        repository.addWater("manual:${UUID.randomUUID()}", LocalDate.now(), milliliters)
    }

    fun saveGoal(draft: GoalDraft) = viewModelScope.launch {
        val now = System.currentTimeMillis()
        val existing = draft.id?.let { id -> goals.value.firstOrNull { it.id == id } }
        repository.saveGoal(
            GoalEntity(
                id = draft.id ?: UUID.randomUUID().toString(),
                name = draft.name.trim(),
                description = draft.description.trim(),
                colorHex = draft.colorHex ?: pillars.value.firstOrNull { it.id == draft.pillarId }?.colorHex ?: 0xFFADC9EEL,
                pillarId = draft.pillarId,
                icon = draft.icon,
                type = draft.type.wireName,
                startDate = draft.startDate.toString(),
                endDate = draft.endDate?.toString(),
                unit = draft.unit,
                target = draft.target,
                frequency = draft.frequency.name,
                weeklyTarget = draft.weeklyTarget,
                reminderEnabled = draft.reminderEnabled,
                reminderHour = draft.reminderHour,
                reminderMinute = draft.reminderMinute,
                milestonesJson = draft.milestonesJson,
                privateNotes = draft.privateNotes,
                status = existing?.status ?: GoalStatus.ACTIVE.name,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
            ),
        )
    }

    fun setGoalStatus(goalId: String, status: GoalStatus) = viewModelScope.launch {
        repository.setGoalStatus(goalId, status.name)
    }

    fun recordGoal(goal: GoalEntity, date: LocalDate, value: Double, note: String) = viewModelScope.launch {
        repository.recordGoal(goal, date, value, note, preferenceStore.preferences.first().gamificationEnabled)
    }

    fun addVictory(title: String, pillarId: String, date: LocalDate, note: String) = viewModelScope.launch {
        if (title.isNotBlank()) repository.addVictory(title.trim(), pillarId, date, note.trim(), preferenceStore.preferences.first().gamificationEnabled)
    }

    fun deleteManualVictory(id: String) = viewModelScope.launch { repository.deleteManualVictory(id) }
    fun setPsalmCompleted(number: Int, completed: Boolean) = viewModelScope.launch {
        repository.setPsalmCompleted(number, completed, preferenceStore.preferences.first().gamificationEnabled)
    }
    fun savePsalmReflection(number: Int, reflection: String) = viewModelScope.launch { repository.savePsalmReflection(number, reflection) }
    fun setPsalmFavorite(number: Int, favorite: Boolean) = viewModelScope.launch { repository.setPsalmFavorite(number, favorite) }
    fun saveFavoritePassage(number: Int, text: String) = viewModelScope.launch { repository.saveFavoritePassage(number, text) }

    fun saveJournal(date: LocalDate, answers: List<String>) = viewModelScope.launch {
        repository.saveJournal(
            JournalEntryEntity(
                id = date.toString(), localDate = date.toString(),
                wentWell = answers.getOrElse(0) { "" }, difficult = answers.getOrElse(1) { "" },
                gratitude = answers.getOrElse(2) { "" }, learned = answers.getOrElse(3) { "" },
                values = answers.getOrElse(4) { "" }, tomorrow = answers.getOrElse(5) { "" },
            ),
        )
    }

    fun addPillar(name: String, description: String = "") = viewModelScope.launch {
        if (name.isBlank()) return@launch
        val color = listOf(0xFFC6B4A2L, 0xFFB8ACD9L, 0xFFA8BBCEL, 0xFFB4C1A9L)[pillars.value.size % 4]
        repository.savePillar(PillarEntity(UUID.randomUUID().toString(), name.trim(), description.trim(), "circle", color, sortOrder = pillars.value.size, isCustom = true))
    }

    fun setPillarEnabled(pillar: PillarEntity, enabled: Boolean) = viewModelScope.launch {
        repository.savePillar(pillar.copy(enabled = enabled))
    }
    fun updatePillar(pillar: PillarEntity, name: String, description: String) = viewModelScope.launch {
        if (name.isNotBlank()) repository.savePillar(pillar.copy(name = name.trim(), description = description.trim()))
    }

    fun deletePillar(pillarId: String) = viewModelScope.launch { repository.deleteCustomPillar(pillarId) }
    fun addPrayerIntention(text: String) = viewModelScope.launch {
        if (text.isNotBlank()) repository.savePrayerIntention(PrayerIntentionEntity(UUID.randomUUID().toString(), text.trim()))
    }
    fun deletePrayerIntention(id: String) = viewModelScope.launch { repository.deletePrayerIntention(id) }

    fun saveWorkoutPlan(name: String, notes: String = "", id: String? = null) = viewModelScope.launch { repository.saveWorkoutPlan(name, notes, id) }
    fun archiveWorkoutPlan(id: String, archived: Boolean) = viewModelScope.launch { repository.archiveWorkoutPlan(id, archived) }
    fun addExerciseToPlan(planId: String, exerciseId: String, sets: Int, reps: Int, restSeconds: Int, loadKg: Double) = viewModelScope.launch {
        repository.addExerciseToPlan(planId, exerciseId, sets, reps, restSeconds, loadKg)
    }
    fun removeExerciseFromPlan(id: String) = viewModelScope.launch { repository.deletePlanExercise(id) }
    fun addCustomExercise(name: String, muscleGroup: String, equipment: String) = viewModelScope.launch { repository.addCustomExercise(name, muscleGroup, equipment) }
    fun startWorkout(planId: String?, name: String = "") = viewModelScope.launch { repository.startWorkout(planId, name) }
    fun recordWorkoutSet(sessionId: String, exercise: ExerciseEntity, reps: Int, loadKg: Double, rpe: Double? = null) = viewModelScope.launch {
        repository.recordWorkoutSet(sessionId, exercise, reps, loadKg, rpe)
    }
    fun finishWorkout(session: WorkoutSessionEntity, notes: String = "") = viewModelScope.launch {
        repository.finishWorkout(session.id, notes, preferenceStore.preferences.first().gamificationEnabled)
    }

    fun saveSleepRecord(date: LocalDate, bedtimeMinute: Int, durationMinutes: Int, note: String) = viewModelScope.launch {
        val prefs = preferenceStore.preferences.first()
        repository.saveSleepRecord(
            SleepRecordEntity(
                wakeDate = date.toString(),
                actualBedtimeMinute = bedtimeMinute.coerceIn(0, 1439),
                sleepDurationMinutes = durationMinutes.coerceIn(0, 1440),
                bedtimeTargetMinute = prefs.sleepTargetBedtimeMinute,
                durationTargetMinutes = prefs.sleepTargetMinutes,
                metBedtime = SleepGoalCalculator.bedtimeMet(bedtimeMinute, prefs.sleepTargetBedtimeMinute),
                metDuration = SleepGoalCalculator.durationMet(durationMinutes, prefs.sleepTargetMinutes),
                note = note.trim(),
            ),
            prefs.gamificationEnabled,
        )
    }

    fun purchaseSkin(id: String, onResult: (Boolean) -> Unit = {}) = viewModelScope.launch {
        val purchased = repository.purchaseSkin(id)
        val equipped = if (purchased) repository.equipSkin(id) else false
        if (equipped) preferenceStore.setEquippedSkin(id)
        onResult(equipped)
    }

    fun equipSkin(id: String, onResult: (Boolean) -> Unit = {}) = viewModelScope.launch {
        val equipped = repository.equipSkin(id)
        if (equipped) preferenceStore.setEquippedSkin(id)
        onResult(equipped)
    }

    fun activateFocusMode(minutes: Int = 30) = viewModelScope.launch { preferenceStore.setFocusMode(minutes) }
}
