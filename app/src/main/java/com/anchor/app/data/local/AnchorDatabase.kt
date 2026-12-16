package com.anchor.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        PillarEntity::class, GoalEntity::class, GoalLogEntity::class, VictoryEntity::class,
        JournalEntryEntity::class, PsalmReadingEntity::class, PrayerIntentionEntity::class,
        ExerciseEntity::class, WorkoutPlanEntity::class, PlanExerciseEntity::class, WorkoutSessionEntity::class, WorkoutSetEntity::class,
        SleepRecordEntity::class, TokenLedgerEntity::class, CosmeticSkinEntity::class, OwnedSkinEntity::class,
        WaterEntryEntity::class,
    ],
    version = 5,
    exportSchema = true,
)
abstract class AnchorDatabase : RoomDatabase() {
    abstract fun pillarDao(): PillarDao
    abstract fun goalDao(): GoalDao
    abstract fun goalLogDao(): GoalLogDao
    abstract fun victoryDao(): VictoryDao
    abstract fun journalDao(): JournalDao
    abstract fun psalmDao(): PsalmDao
    abstract fun prayerIntentionDao(): PrayerIntentionDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun progressionDao(): ProgressionDao
    abstract fun waterDao(): WaterDao
}
