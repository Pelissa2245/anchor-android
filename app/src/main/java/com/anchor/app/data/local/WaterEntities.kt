package com.anchor.app.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "water_entries", indices = [Index("localDate")])
data class WaterEntryEntity(
    @PrimaryKey val id: String,
    val localDate: String,
    val milliliters: Int,
    val recordedAt: Long = System.currentTimeMillis(),
)

data class WaterDayTotal(val localDate: String, val milliliters: Int)

@Dao
interface WaterDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insert(entry: WaterEntryEntity): Long
    @Query("SELECT COALESCE(SUM(milliliters), 0) FROM water_entries WHERE localDate = :date")
    suspend fun total(date: String): Int
    @Query("SELECT localDate, SUM(milliliters) AS milliliters FROM water_entries GROUP BY localDate ORDER BY localDate DESC")
    fun observeTotals(): Flow<List<WaterDayTotal>>
}
