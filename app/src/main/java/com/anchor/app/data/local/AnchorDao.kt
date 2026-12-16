package com.anchor.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PillarDao {
    @Query("SELECT * FROM pillars ORDER BY sortOrder, name") fun observeAll(): Flow<List<PillarEntity>>
    @Query("SELECT * FROM pillars WHERE enabled = 1 ORDER BY sortOrder, name") fun observeEnabled(): Flow<List<PillarEntity>>
    @Query("SELECT * FROM pillars WHERE id = :id LIMIT 1") suspend fun get(id: String): PillarEntity?
    @Query("SELECT COUNT(*) FROM pillars") suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(pillar: PillarEntity)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertAll(pillars: List<PillarEntity>)
    @Query("DELETE FROM pillars WHERE id = :id AND isCustom = 1") suspend fun deleteCustom(id: String)
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals ORDER BY createdAt DESC") fun observeAll(): Flow<List<GoalEntity>>
    @Query("SELECT * FROM goals WHERE status = 'ACTIVE' ORDER BY createdAt DESC") fun observeActive(): Flow<List<GoalEntity>>
    @Query("SELECT * FROM goals WHERE id = :id LIMIT 1") suspend fun get(id: String): GoalEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(goal: GoalEntity)
    @Query("UPDATE goals SET status = :status, updatedAt = :now WHERE id = :id") suspend fun updateStatus(id: String, status: String, now: Long = System.currentTimeMillis())
}

@Dao
interface GoalLogDao {
    @Query("SELECT * FROM goal_logs ORDER BY localDate DESC, recordedAt DESC") fun observeAll(): Flow<List<GoalLogEntity>>
    @Query("SELECT * FROM goal_logs WHERE goalId = :goalId AND localDate = :date LIMIT 1") suspend fun byGoalAndDate(goalId: String, date: String): GoalLogEntity?
    @Query("SELECT * FROM goal_logs WHERE localDate BETWEEN :from AND :to") suspend fun between(from: String, to: String): List<GoalLogEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(log: GoalLogEntity)
    @Query("DELETE FROM goal_logs WHERE goalId = :goalId AND localDate = :date") suspend fun deleteForDate(goalId: String, date: String)
}

@Dao
interface VictoryDao {
    @Query("SELECT * FROM victories ORDER BY localDate DESC, createdAt DESC") fun observeAll(): Flow<List<VictoryEntity>>
    @Query("SELECT * FROM victories WHERE localDate BETWEEN :from AND :to ORDER BY localDate DESC") suspend fun between(from: String, to: String): List<VictoryEntity>
    @Query("SELECT COUNT(*) FROM victories") suspend fun count(): Int
    @Query("SELECT COUNT(*) FROM victories WHERE localDate = :date") suspend fun countForDate(date: String): Int
    @Query("SELECT * FROM victories WHERE goalLogId = :logId LIMIT 1") suspend fun byGoalLogId(logId: String): VictoryEntity?
    @Query("SELECT * FROM victories WHERE sourceKey = :sourceKey LIMIT 1") suspend fun bySourceKey(sourceKey: String): VictoryEntity?
    @Query("DELETE FROM victories WHERE id = :id AND goalLogId IS NULL") suspend fun deleteManual(id: String)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insert(victory: VictoryEntity)
}

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries ORDER BY localDate DESC") fun observeAll(): Flow<List<JournalEntryEntity>>
    @Query("SELECT * FROM journal_entries WHERE localDate = :date LIMIT 1") suspend fun get(date: String): JournalEntryEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(entry: JournalEntryEntity)
}

@Dao
interface PsalmDao {
    @Query("SELECT * FROM psalm_readings ORDER BY psalmNumber") fun observeAll(): Flow<List<PsalmReadingEntity>>
    @Query("SELECT * FROM psalm_readings WHERE psalmNumber = :number LIMIT 1") suspend fun get(number: Int): PsalmReadingEntity?
    @Query("SELECT psalmNumber FROM psalm_readings WHERE completedAt IS NOT NULL") suspend fun completedNumbers(): List<Int>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(reading: PsalmReadingEntity)
}

@Dao
interface PrayerIntentionDao {
    @Query("SELECT * FROM prayer_intentions ORDER BY createdAt DESC") fun observeAll(): Flow<List<PrayerIntentionEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(item: PrayerIntentionEntity)
    @Query("DELETE FROM prayer_intentions WHERE id = :id") suspend fun delete(id: String)
}
