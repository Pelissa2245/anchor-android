package com.anchor.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "pillars")
data class PillarEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String = "",
    val icon: String = "circle",
    val colorHex: Long,
    val enabled: Boolean = true,
    val sortOrder: Int = 0,
    val isCustom: Boolean = false,
)

@Entity(tableName = "goals", indices = [Index("pillarId"), Index("status")])
data class GoalEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String = "",
    val icon: String = "check_circle",
    val colorHex: Long,
    val pillarId: String,
    val type: String,
    val startDate: String,
    val endDate: String? = null,
    val unit: String = "times",
    val target: Double = 1.0,
    val frequency: String = "DAILY",
    val weeklyTarget: Int = 1,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val milestonesJson: String = "[]",
    val privateNotes: String = "",
    val status: String = "ACTIVE",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "goal_logs",
    indices = [Index(value = ["goalId", "localDate"], unique = true), Index("localDate")],
)
data class GoalLogEntity(
    @PrimaryKey val id: String,
    val goalId: String,
    val localDate: String,
    val value: Double,
    val note: String = "",
    val recordedAt: Long = System.currentTimeMillis(),
    val isSuccessful: Boolean,
)

@Entity(
    tableName = "victories",
    indices = [Index("localDate"), Index("pillarId"), Index(value = ["goalLogId"], unique = true), Index(value = ["sourceKey"], unique = true)],
)
data class VictoryEntity(
    @PrimaryKey val id: String,
    val title: String,
    val pillarId: String,
    val localDate: String,
    val note: String = "",
    val goalLogId: String? = null,
    val sourceKey: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "journal_entries", indices = [Index(value = ["localDate"], unique = true)])
data class JournalEntryEntity(
    @PrimaryKey val id: String,
    val localDate: String,
    val wentWell: String = "",
    val difficult: String = "",
    val gratitude: String = "",
    val learned: String = "",
    val values: String = "",
    val tomorrow: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "psalm_readings")
data class PsalmReadingEntity(
    @PrimaryKey val psalmNumber: Int,
    val completedAt: String? = null,
    val reflection: String = "",
    val favorite: Boolean = false,
    val favoritePassage: String = "",
)

@Entity(tableName = "prayer_intentions")
data class PrayerIntentionEntity(
    @PrimaryKey val id: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isAnswered: Boolean = false,
)
