package com.peplog.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.ForeignKey

/** Exact applied stock change. Vial IDs remain recorded even if the vial is later removed. */
@Entity(tableName = "dose_inventory_change", foreignKeys = [ForeignKey(
    entity = DoseLogEntity::class, parentColumns = ["id"], childColumns = ["dose_id"], onDelete = ForeignKey.CASCADE,
)])
data class DoseInventoryChangeEntity(
    @PrimaryKey @ColumnInfo(name = "dose_id") val doseId: String,
    @ColumnInfo(name = "vial_id") val vialId: String,
    @ColumnInfo(name = "volume_ml") val volumeMl: Double,
    @ColumnInfo(name = "concentration_mg_ml") val concentrationMgMl: Double,
)

/** Deleted schedule entries must not be silently recreated by schedule renewal. */
@Entity(tableName = "dose_schedule_exclusion", primaryKeys = ["compound_id", "scheduled_time"], foreignKeys = [ForeignKey(
    entity = ProtocolCompoundEntity::class, parentColumns = ["id"], childColumns = ["compound_id"], onDelete = ForeignKey.CASCADE,
)])
data class DoseScheduleExclusionEntity(
    @ColumnInfo(name = "compound_id") val compoundId: String,
    @ColumnInfo(name = "scheduled_time") val scheduledTime: Long,
)
