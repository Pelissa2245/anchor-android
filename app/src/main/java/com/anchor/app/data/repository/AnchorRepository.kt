package com.anchor.app.data.repository

import androidx.room.withTransaction
import com.anchor.app.data.local.AnchorDatabase
import com.anchor.app.data.local.WaterEntryEntity
import com.anchor.app.data.local.GoalEntity
import com.anchor.app.data.local.GoalLogEntity
import com.anchor.app.data.local.ExerciseEntity
import com.anchor.app.data.local.JournalEntryEntity
import com.anchor.app.data.local.PlanExerciseEntity
import com.anchor.app.data.local.PillarEntity
import com.anchor.app.data.local.PrayerIntentionEntity
import com.anchor.app.data.local.PsalmReadingEntity
import com.anchor.app.data.local.WorkoutPlanEntity
import com.anchor.app.data.local.WorkoutSessionEntity
import com.anchor.app.data.local.WorkoutSetEntity
import com.anchor.app.data.local.VictoryEntity
import com.anchor.app.data.local.SleepRecordEntity
import com.anchor.app.data.local.TokenLedgerEntity
import com.anchor.app.data.local.CosmeticSkinEntity
import com.anchor.app.data.local.OwnedSkinEntity
import com.anchor.app.domain.GoalEngine
import com.anchor.app.domain.GoalType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.util.UUID

class AnchorRepository(private val db: AnchorDatabase) {
    val waterTotals = db.waterDao().observeTotals()
    suspend fun waterTotal(date: LocalDate): Int = db.waterDao().total(date.toString())
    suspend fun addWater(id: String, date: LocalDate, milliliters: Int): Boolean {
        if (id.isBlank() || milliliters !in 50..1000) return false
        return db.waterDao().insert(WaterEntryEntity(id, date.toString(), milliliters)) != -1L
    }

    val pillars: Flow<List<PillarEntity>> = db.pillarDao().observeAll()
    val activeGoals: Flow<List<GoalEntity>> = db.goalDao().observeActive()
    val allGoals: Flow<List<GoalEntity>> = db.goalDao().observeAll()
    val goalLogs: Flow<List<GoalLogEntity>> = db.goalLogDao().observeAll()
    val victories: Flow<List<VictoryEntity>> = db.victoryDao().observeAll()
    val journalEntries: Flow<List<JournalEntryEntity>> = db.journalDao().observeAll()
    val psalmReadings: Flow<List<PsalmReadingEntity>> = db.psalmDao().observeAll()
    val prayerIntentions: Flow<List<PrayerIntentionEntity>> = db.prayerIntentionDao().observeAll()
    val exercises: Flow<List<ExerciseEntity>> = db.workoutDao().observeExercises()
    val workoutPlans: Flow<List<WorkoutPlanEntity>> = db.workoutDao().observePlans()
    val planExercises: Flow<List<PlanExerciseEntity>> = db.workoutDao().observePlanExercises()
    val workoutSessions: Flow<List<WorkoutSessionEntity>> = db.workoutDao().observeSessions()
    val activeWorkout: Flow<WorkoutSessionEntity?> = db.workoutDao().observeActiveSession()
    val workoutSets: Flow<List<WorkoutSetEntity>> = db.workoutDao().observeSets()
    val sleepRecords: Flow<List<SleepRecordEntity>> = db.progressionDao().observeSleepRecords()
    val tokenBalance: Flow<Int> = db.progressionDao().observeTokenBalance()
    val tokenLedger: Flow<List<TokenLedgerEntity>> = db.progressionDao().observeLedger()
    val cosmeticSkins: Flow<List<CosmeticSkinEntity>> = db.progressionDao().observeSkins()
    val ownedSkins: Flow<List<OwnedSkinEntity>> = db.progressionDao().observeOwnedSkins()

    suspend fun seedDefaults() {
        db.pillarDao().insertAll(com.anchor.app.data.local.SeedData.pillars)
        db.workoutDao().insertExercises(com.anchor.app.data.local.SeedData.exercises)
        db.progressionDao().insertSkins(com.anchor.app.data.local.SeedData.skins)
        db.progressionDao().insertOwnedSkin(OwnedSkinEntity("anchor_blue", equipped = true))
    }
    suspend fun saveGoal(goal: GoalEntity) = db.goalDao().upsert(goal)
    suspend fun setGoalStatus(id: String, status: String) = db.goalDao().updateStatus(id, status)

    suspend fun recordGoal(goal: GoalEntity, date: LocalDate, value: Double, note: String, awardTokens: Boolean = true) {
        val day = date.toString()
        db.withTransaction {
            val previous = db.goalLogDao().byGoalAndDate(goal.id, day)
            val successful = GoalEngine.isSuccessful(GoalType.from(goal.type), value, goal.target)
            val logId = previous?.id ?: UUID.randomUUID().toString()
            db.goalLogDao().upsert(
                GoalLogEntity(
                    id = logId,
                    goalId = goal.id,
                    localDate = day,
                    value = value,
                    note = note,
                    isSuccessful = successful,
                ),
            )
            if (successful) {
                if (db.victoryDao().byGoalLogId(logId) == null) {
                    val victoryId = UUID.randomUUID().toString()
                    db.victoryDao().insert(
                        VictoryEntity(
                        id = victoryId,
                        title = goal.name,
                        pillarId = goal.pillarId,
                        localDate = day,
                        note = note,
                        goalLogId = logId,
                        sourceKey = "goal-log:$logId",
                        ),
                    )
                    if (awardTokens) awardToken("victory:$victoryId", "Goal completed: ${goal.name}")
                }
            }
        }
    }

    suspend fun addVictory(title: String, pillarId: String, date: LocalDate, note: String, awardTokens: Boolean = true) {
        db.withTransaction {
            val id = UUID.randomUUID().toString()
            db.victoryDao().insert(VictoryEntity(id = id, title = title, pillarId = pillarId, localDate = date.toString(), note = note))
            if (awardTokens) awardToken("victory:$id", "Personal victory")
        }
    }

    suspend fun deleteManualVictory(id: String) = db.victoryDao().deleteManual(id)

    suspend fun setPsalmCompleted(number: Int, completed: Boolean, awardTokens: Boolean = true) {
        db.withTransaction {
            val previous = db.psalmDao().get(number)
            db.psalmDao().upsert(
                (previous ?: PsalmReadingEntity(psalmNumber = number)).copy(
                    completedAt = if (completed) LocalDate.now().toString() else null,
                ),
            )
            val sourceKey = "psalm-reading:$number"
            if (completed && previous?.completedAt == null && db.victoryDao().bySourceKey(sourceKey) == null) {
                val id = UUID.randomUUID().toString()
                db.victoryDao().insert(VictoryEntity(id, "Psalm $number read", "spiritual", LocalDate.now().toString(), sourceKey = sourceKey))
                if (awardTokens) awardToken("victory:$sourceKey", "Psalm reading")
            }
        }
    }

    suspend fun savePsalmReflection(number: Int, reflection: String) {
        val previous = db.psalmDao().get(number)
        db.psalmDao().upsert((previous ?: PsalmReadingEntity(psalmNumber = number)).copy(reflection = reflection))
    }

    suspend fun setPsalmFavorite(number: Int, favorite: Boolean) {
        val previous = db.psalmDao().get(number)
        db.psalmDao().upsert((previous ?: PsalmReadingEntity(psalmNumber = number)).copy(favorite = favorite))
    }

    suspend fun saveFavoritePassage(number: Int, passage: String) {
        val previous = db.psalmDao().get(number)
        db.psalmDao().upsert((previous ?: PsalmReadingEntity(psalmNumber = number)).copy(favoritePassage = passage))
    }

    suspend fun saveJournal(entry: JournalEntryEntity) = db.journalDao().upsert(entry)
    suspend fun savePillar(pillar: PillarEntity) = db.pillarDao().upsert(pillar)
    suspend fun deleteCustomPillar(id: String) = db.pillarDao().deleteCustom(id)
    suspend fun savePrayerIntention(item: PrayerIntentionEntity) = db.prayerIntentionDao().upsert(item)
    suspend fun deletePrayerIntention(id: String) = db.prayerIntentionDao().delete(id)

    suspend fun saveWorkoutPlan(name: String, notes: String, id: String? = null) {
        val existing = id?.let { db.workoutDao().getPlan(it) }
        db.workoutDao().upsertPlan(WorkoutPlanEntity(id ?: UUID.randomUUID().toString(), name.trim(), notes.trim(), existing?.createdAt ?: System.currentTimeMillis(), existing?.archived ?: false))
    }

    suspend fun archiveWorkoutPlan(id: String, archived: Boolean) = db.workoutDao().setPlanArchived(id, archived)

    suspend fun addExerciseToPlan(planId: String, exerciseId: String, sets: Int, reps: Int, restSeconds: Int, defaultLoadKg: Double) {
        val rows = db.workoutDao().getPlanExercises(planId)
        db.workoutDao().upsertPlanExercise(
            PlanExerciseEntity(
                id = rows.firstOrNull { it.exerciseId == exerciseId }?.id ?: UUID.randomUUID().toString(),
                planId = planId,
                exerciseId = exerciseId,
                sortOrder = rows.size,
                targetSets = sets.coerceIn(1, 20),
                targetReps = reps.coerceIn(1, 100),
                restSeconds = restSeconds.coerceIn(0, 900),
                defaultLoadKg = defaultLoadKg.coerceAtLeast(0.0),
            ),
        )
    }

    suspend fun deletePlanExercise(id: String) = db.workoutDao().deletePlanExercise(id)

    suspend fun addCustomExercise(name: String, muscleGroup: String, equipment: String) {
        if (name.isBlank()) return
        db.workoutDao().upsertExercise(ExerciseEntity(UUID.randomUUID().toString(), name.trim(), name.trim(), muscleGroup.ifBlank { "General" }, equipment.ifBlank { "other" }, true))
    }

    suspend fun startWorkout(planId: String?, name: String) {
        val plan = planId?.let { db.workoutDao().getPlan(it) }
        db.workoutDao().upsertSession(
            WorkoutSessionEntity(
                id = UUID.randomUUID().toString(),
                planId = plan?.id,
                nameSnapshot = plan?.name ?: name.trim().ifBlank { "Training" },
                localDate = LocalDate.now().toString(),
            ),
        )
    }

    suspend fun recordWorkoutSet(sessionId: String, exercise: ExerciseEntity, reps: Int, loadKg: Double, rpe: Double?) {
        val session = db.workoutDao().getSession(sessionId) ?: return
        if (session.completedAt != null) return
        val number = db.workoutDao().countSets(sessionId, exercise.id) + 1
        db.workoutDao().upsertSet(
            WorkoutSetEntity(
                id = UUID.randomUUID().toString(), sessionId = sessionId, exerciseId = exercise.id,
                exerciseNameSnapshot = exercise.nameEn, localDate = session.localDate, setNumber = number,
                reps = reps.coerceIn(1, 100), loadKg = loadKg.coerceAtLeast(0.0), rpe = rpe,
            ),
        )
    }

    suspend fun finishWorkout(sessionId: String, notes: String = "", awardTokens: Boolean = true) {
        db.withTransaction {
            val session = db.workoutDao().getSession(sessionId) ?: return@withTransaction
            if (session.completedAt != null) return@withTransaction
            val sets = db.workoutDao().getSetsForSession(sessionId)
            db.workoutDao().finishSession(sessionId, System.currentTimeMillis(), notes.trim())
            // A completed session counts as a victory only when at least one real set was recorded.
            if (sets.isNotEmpty()) {
                val sourceKey = "workout:$sessionId"
                val id = UUID.randomUUID().toString()
                db.victoryDao().insert(VictoryEntity(id, "Training session · ${session.nameSnapshot}", "physical", session.localDate, sourceKey = sourceKey))
                if (awardTokens) awardToken("victory:$sourceKey", "Training session")
            }
        }
    }

    suspend fun saveSleepRecord(record: SleepRecordEntity, awardTokens: Boolean = true) {
        db.withTransaction {
            val previous = db.progressionDao().getSleepRecord(record.wakeDate)
            db.progressionDao().upsertSleepRecord(record)
            val sourceKey = "sleep:${record.wakeDate}"
            if (record.successful && previous?.successful != true && db.victoryDao().bySourceKey(sourceKey) == null) {
                val id = UUID.randomUUID().toString()
                db.victoryDao().insert(VictoryEntity(id, "Rested well", "physical", record.wakeDate, sourceKey = sourceKey))
                if (awardTokens) awardToken("victory:$sourceKey", "Sleep goal")
            }
        }
    }

    suspend fun purchaseSkin(skinId: String): Boolean = db.withTransaction {
        val skin = db.progressionDao().getSkin(skinId) ?: return@withTransaction false
        if (db.progressionDao().getOwnedSkin(skinId) != null) return@withTransaction false
        val balance = db.progressionDao().tokenBalance()
        if (balance < skin.cost) return@withTransaction false
        val sourceKey = "skin-purchase:$skinId"
        db.progressionDao().addLedgerEntry(TokenLedgerEntity(UUID.randomUUID().toString(), sourceKey, -skin.cost, "Skin purchased: ${skin.nameEn}"))
        db.progressionDao().insertOwnedSkin(OwnedSkinEntity(skinId))
        true
    }

    suspend fun equipSkin(skinId: String): Boolean = db.withTransaction {
        if (db.progressionDao().getOwnedSkin(skinId) == null) return@withTransaction false
        db.progressionDao().unequipAll()
        val item = db.progressionDao().getOwnedSkin(skinId) ?: return@withTransaction false
        db.progressionDao().upsertOwnedSkin(item.copy(equipped = true))
        true
    }

    private suspend fun awardToken(sourceKey: String, reason: String) {
        db.progressionDao().addLedgerEntry(TokenLedgerEntity(UUID.randomUUID().toString(), sourceKey, 1, reason))
    }
}
