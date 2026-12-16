package com.anchor.app

import android.app.Application
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.anchor.app.data.local.AnchorDatabase
import com.anchor.app.data.repository.AnchorRepository
import com.anchor.app.data.settings.AnchorPreferencesStore
import com.anchor.app.notifications.ReminderScheduler
import com.anchor.app.notifications.WaterReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

class AnchorApplication : Application() {
    lateinit var database: AnchorDatabase
        private set
    lateinit var repository: AnchorRepository
        private set
    lateinit var preferences: AnchorPreferencesStore
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `exercise_catalog` (`id` TEXT NOT NULL, `nameEn` TEXT NOT NULL, `namePt` TEXT NOT NULL, `muscleGroup` TEXT NOT NULL, `equipment` TEXT NOT NULL, `isCustom` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_exercise_catalog_muscleGroup` ON `exercise_catalog` (`muscleGroup`)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `workout_plans` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `notes` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `archived` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_plans_archived` ON `workout_plans` (`archived`)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `plan_exercises` (`id` TEXT NOT NULL, `planId` TEXT NOT NULL, `exerciseId` TEXT NOT NULL, `sortOrder` INTEGER NOT NULL, `targetSets` INTEGER NOT NULL, `targetReps` INTEGER NOT NULL, `restSeconds` INTEGER NOT NULL, `defaultLoadKg` REAL NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`planId`) REFERENCES `workout_plans`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(`exerciseId`) REFERENCES `exercise_catalog`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_plan_exercises_planId` ON `plan_exercises` (`planId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_plan_exercises_exerciseId` ON `plan_exercises` (`exerciseId`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_plan_exercises_planId_exerciseId` ON `plan_exercises` (`planId`, `exerciseId`)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `workout_sessions` (`id` TEXT NOT NULL, `planId` TEXT, `nameSnapshot` TEXT NOT NULL, `localDate` TEXT NOT NULL, `startedAt` INTEGER NOT NULL, `completedAt` INTEGER, `notes` TEXT NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`planId`) REFERENCES `workout_plans`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_sessions_planId` ON `workout_sessions` (`planId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_sessions_localDate` ON `workout_sessions` (`localDate`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_sessions_completedAt` ON `workout_sessions` (`completedAt`)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `workout_sets` (`id` TEXT NOT NULL, `sessionId` TEXT NOT NULL, `exerciseId` TEXT NOT NULL, `exerciseNameSnapshot` TEXT NOT NULL, `localDate` TEXT NOT NULL, `setNumber` INTEGER NOT NULL, `reps` INTEGER NOT NULL, `loadKg` REAL NOT NULL, `rpe` REAL, `recordedAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`sessionId`) REFERENCES `workout_sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_sets_sessionId` ON `workout_sets` (`sessionId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_sets_exerciseId` ON `workout_sets` (`exerciseId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_sets_localDate` ON `workout_sets` (`localDate`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_workout_sets_sessionId_exerciseId_setNumber` ON `workout_sets` (`sessionId`, `exerciseId`, `setNumber`)")
            }
        }
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `sleep_records` (`wakeDate` TEXT NOT NULL, `actualBedtimeMinute` INTEGER NOT NULL, `sleepDurationMinutes` INTEGER NOT NULL, `bedtimeTargetMinute` INTEGER NOT NULL, `durationTargetMinutes` INTEGER NOT NULL, `metBedtime` INTEGER NOT NULL, `metDuration` INTEGER NOT NULL, `note` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`wakeDate`))")
                db.execSQL("CREATE TABLE IF NOT EXISTS `token_ledger` (`id` TEXT NOT NULL, `sourceKey` TEXT NOT NULL, `amount` INTEGER NOT NULL, `reason` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_token_ledger_sourceKey` ON `token_ledger` (`sourceKey`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_token_ledger_createdAt` ON `token_ledger` (`createdAt`)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `cosmetic_skins` (`id` TEXT NOT NULL, `nameEn` TEXT NOT NULL, `namePt` TEXT NOT NULL, `descriptionEn` TEXT NOT NULL, `descriptionPt` TEXT NOT NULL, `tier` TEXT NOT NULL, `cost` INTEGER NOT NULL, `primaryHex` INTEGER NOT NULL, `secondaryHex` INTEGER NOT NULL, `tertiaryHex` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL, `isDefault` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_cosmetic_skins_sortOrder` ON `cosmetic_skins` (`sortOrder`)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `owned_skins` (`skinId` TEXT NOT NULL, `acquiredAt` INTEGER NOT NULL, `equipped` INTEGER NOT NULL, PRIMARY KEY(`skinId`), FOREIGN KEY(`skinId`) REFERENCES `cosmetic_skins`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_owned_skins_equipped` ON `owned_skins` (`equipped`)")
            }
        }
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `water_entries` (`id` TEXT NOT NULL, `localDate` TEXT NOT NULL, `milliliters` INTEGER NOT NULL, `recordedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_water_entries_localDate` ON `water_entries` (`localDate`)")
            }
        }
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `victories` ADD COLUMN `sourceKey` TEXT")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_victories_sourceKey` ON `victories` (`sourceKey`)")
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(this, AnchorDatabase::class.java, "anchor.db")
            .addMigrations(MIGRATION_1_2)
            .addMigrations(MIGRATION_2_3)
            .addMigrations(MIGRATION_3_4)
            .addMigrations(MIGRATION_4_5)
            .build()
        repository = AnchorRepository(database)
        preferences = AnchorPreferencesStore(this)
        appScope.launch {
            repository.seedDefaults()
            val prefs = preferences.preferences.first()
            ReminderScheduler.reconcile(this@AnchorApplication, prefs, replaceExisting = false)
            WaterReminderScheduler.reconcile(this@AnchorApplication, prefs, replaceExisting = false)
        }
    }
}
