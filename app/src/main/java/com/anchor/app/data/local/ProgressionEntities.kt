package com.anchor.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "sleep_records")
data class SleepRecordEntity(
    @PrimaryKey val wakeDate: String,
    val actualBedtimeMinute: Int,
    val sleepDurationMinutes: Int,
    val bedtimeTargetMinute: Int,
    val durationTargetMinutes: Int,
    val metBedtime: Boolean,
    val metDuration: Boolean,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
) {
    val successful: Boolean get() = metBedtime && metDuration
}

@Entity(tableName = "token_ledger", indices = [Index(value = ["sourceKey"], unique = true), Index("createdAt")])
data class TokenLedgerEntity(
    @PrimaryKey val id: String,
    val sourceKey: String,
    val amount: Int,
    val reason: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "cosmetic_skins", indices = [Index("sortOrder")])
data class CosmeticSkinEntity(
    @PrimaryKey val id: String,
    val nameEn: String,
    val namePt: String,
    val descriptionEn: String,
    val descriptionPt: String,
    val tier: String,
    val cost: Int,
    val primaryHex: Long,
    val secondaryHex: Long,
    val tertiaryHex: Long,
    val sortOrder: Int,
    val isDefault: Boolean = false,
)

@Entity(
    tableName = "owned_skins",
    indices = [Index("equipped")],
    foreignKeys = [androidx.room.ForeignKey(entity = CosmeticSkinEntity::class, parentColumns = ["id"], childColumns = ["skinId"], onDelete = androidx.room.ForeignKey.CASCADE)],
)
data class OwnedSkinEntity(
    @PrimaryKey val skinId: String,
    val acquiredAt: Long = System.currentTimeMillis(),
    val equipped: Boolean = false,
)
