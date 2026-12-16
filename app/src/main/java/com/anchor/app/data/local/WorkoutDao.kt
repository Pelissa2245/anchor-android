package com.anchor.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM exercise_catalog ORDER BY muscleGroup, nameEn") fun observeExercises(): Flow<List<ExerciseEntity>>
    @Query("SELECT * FROM exercise_catalog WHERE id = :id LIMIT 1") suspend fun getExercise(id: String): ExerciseEntity?
    @Query("SELECT COUNT(*) FROM exercise_catalog") suspend fun exerciseCount(): Int
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertExercises(exercises: List<ExerciseEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertExercise(exercise: ExerciseEntity)

    @Query("SELECT * FROM workout_plans WHERE archived = 0 ORDER BY createdAt DESC") fun observePlans(): Flow<List<WorkoutPlanEntity>>
    @Query("SELECT * FROM workout_plans WHERE id = :id LIMIT 1") suspend fun getPlan(id: String): WorkoutPlanEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertPlan(plan: WorkoutPlanEntity)
    @Query("UPDATE workout_plans SET archived = :archived WHERE id = :id") suspend fun setPlanArchived(id: String, archived: Boolean)

    @Query("SELECT * FROM plan_exercises ORDER BY sortOrder") fun observePlanExercises(): Flow<List<PlanExerciseEntity>>
    @Query("SELECT * FROM plan_exercises WHERE planId = :planId ORDER BY sortOrder") suspend fun getPlanExercises(planId: String): List<PlanExerciseEntity>
    @Query("SELECT * FROM plan_exercises WHERE planId = :planId ORDER BY sortOrder") fun observePlanExercises(planId: String): Flow<List<PlanExerciseEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertPlanExercise(item: PlanExerciseEntity)
    @Query("DELETE FROM plan_exercises WHERE id = :id") suspend fun deletePlanExercise(id: String)

    @Query("SELECT * FROM workout_sessions ORDER BY startedAt DESC") fun observeSessions(): Flow<List<WorkoutSessionEntity>>
    @Query("SELECT * FROM workout_sessions WHERE completedAt IS NULL ORDER BY startedAt DESC LIMIT 1") fun observeActiveSession(): Flow<WorkoutSessionEntity?>
    @Query("SELECT * FROM workout_sessions WHERE id = :id LIMIT 1") suspend fun getSession(id: String): WorkoutSessionEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertSession(session: WorkoutSessionEntity)
    @Query("UPDATE workout_sessions SET completedAt = :completedAt, notes = :notes WHERE id = :id") suspend fun finishSession(id: String, completedAt: Long, notes: String)

    @Query("SELECT * FROM workout_sets ORDER BY recordedAt DESC") fun observeSets(): Flow<List<WorkoutSetEntity>>
    @Query("SELECT * FROM workout_sets WHERE sessionId = :sessionId ORDER BY recordedAt") fun observeSetsForSession(sessionId: String): Flow<List<WorkoutSetEntity>>
    @Query("SELECT * FROM workout_sets WHERE sessionId = :sessionId ORDER BY recordedAt") suspend fun getSetsForSession(sessionId: String): List<WorkoutSetEntity>
    @Query("SELECT * FROM workout_sets WHERE exerciseId = :exerciseId ORDER BY recordedAt DESC") fun observeExerciseHistory(exerciseId: String): Flow<List<WorkoutSetEntity>>
    @Query("SELECT COUNT(*) FROM workout_sets WHERE sessionId = :sessionId AND exerciseId = :exerciseId") suspend fun countSets(sessionId: String, exerciseId: String): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertSet(set: WorkoutSetEntity)
}
