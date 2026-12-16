package com.anchor.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressionDao {
    @Query("SELECT * FROM sleep_records ORDER BY wakeDate DESC") fun observeSleepRecords(): Flow<List<SleepRecordEntity>>
    @Query("SELECT * FROM sleep_records WHERE wakeDate = :date LIMIT 1") suspend fun getSleepRecord(date: String): SleepRecordEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertSleepRecord(record: SleepRecordEntity)

    @Query("SELECT COALESCE(SUM(amount), 0) FROM token_ledger") fun observeTokenBalance(): Flow<Int>
    @Query("SELECT * FROM token_ledger ORDER BY createdAt DESC") fun observeLedger(): Flow<List<TokenLedgerEntity>>
    @Query("SELECT COALESCE(SUM(amount), 0) FROM token_ledger") suspend fun tokenBalance(): Int
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun addLedgerEntry(entry: TokenLedgerEntity)

    @Query("SELECT * FROM cosmetic_skins ORDER BY sortOrder, cost") fun observeSkins(): Flow<List<CosmeticSkinEntity>>
    @Query("SELECT * FROM cosmetic_skins WHERE id = :id LIMIT 1") suspend fun getSkin(id: String): CosmeticSkinEntity?
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertSkins(skins: List<CosmeticSkinEntity>)
    @Query("SELECT * FROM owned_skins ORDER BY acquiredAt") fun observeOwnedSkins(): Flow<List<OwnedSkinEntity>>
    @Query("SELECT * FROM owned_skins WHERE skinId = :id LIMIT 1") suspend fun getOwnedSkin(id: String): OwnedSkinEntity?
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertOwnedSkin(skin: OwnedSkinEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertOwnedSkin(skin: OwnedSkinEntity)
    @Query("UPDATE owned_skins SET equipped = 0") suspend fun unequipAll()
}
