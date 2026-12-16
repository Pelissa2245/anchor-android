package com.anchor.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "exercise_catalog", indices = [Index("muscleGroup")])
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val nameEn: String,
    val namePt: String,
    val muscleGroup: String,
    val equipment: String = "barbell",
    val isCustom: Boolean = false,
)

@Entity(tableName = "workout_plans", indices = [Index("archived")])
data class WorkoutPlanEntity(
    @PrimaryKey val id: String,
    val name: String,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val archived: Boolean = false,
)

@Entity(
    tableName = "plan_exercises",
    foreignKeys = [
        ForeignKey(entity = WorkoutPlanEntity::class, parentColumns = ["id"], childColumns = ["planId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = ExerciseEntity::class, parentColumns = ["id"], childColumns = ["exerciseId"], onDelete = ForeignKey.RESTRICT),
    ],
    indices = [Index("planId"), Index("exerciseId"), Index(value = ["planId", "exerciseId"], unique = true)],
)
data class PlanExerciseEntity(
    @PrimaryKey val id: String,
    val planId: String,
    val exerciseId: String,
    val sortOrder: Int = 0,
    val targetSets: Int = 3,
    val targetReps: Int = 10,
    val restSeconds: Int = 90,
    val defaultLoadKg: Double = 0.0,
)

@Entity(
    tableName = "workout_sessions",
    foreignKeys = [ForeignKey(entity = WorkoutPlanEntity::class, parentColumns = ["id"], childColumns = ["planId"], onDelete = ForeignKey.SET_NULL)],
    indices = [Index("planId"), Index("localDate"), Index("completedAt")],
)
data class WorkoutSessionEntity(
    @PrimaryKey val id: String,
    val planId: String? = null,
    val nameSnapshot: String,
    val localDate: String,
    val startedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val notes: String = "",
)

@Entity(
    tableName = "workout_sets",
    foreignKeys = [ForeignKey(entity = WorkoutSessionEntity::class, parentColumns = ["id"], childColumns = ["sessionId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("sessionId"), Index("exerciseId"), Index("localDate"), Index(value = ["sessionId", "exerciseId", "setNumber"], unique = true)],
)
data class WorkoutSetEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val exerciseId: String,
    val exerciseNameSnapshot: String,
    val localDate: String,
    val setNumber: Int,
    val reps: Int,
    val loadKg: Double,
    val rpe: Double? = null,
    val recordedAt: Long = System.currentTimeMillis(),
)
