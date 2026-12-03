package com.peplog.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.peplog.app.core.database.converters.DatabaseConverters
import com.peplog.app.core.database.dao.AnalyticsDao
import com.peplog.app.core.database.dao.HealthMetricDao
import com.peplog.app.core.database.dao.InventoryDao
import com.peplog.app.core.database.dao.LogDao
import com.peplog.app.core.database.dao.PeptideDao
import com.peplog.app.core.database.dao.ProtocolDao
import com.peplog.app.core.database.entity.BiomarkerLogEntity
import com.peplog.app.core.database.entity.CalculatorPresetEntity
import com.peplog.app.core.database.entity.DailyAnalyticsSummaryEntity
import com.peplog.app.core.database.entity.DoseLogEntity
import com.peplog.app.core.database.entity.HealthMetricEntity
import com.peplog.app.core.database.entity.InjectionSiteLogEntity
import com.peplog.app.core.database.entity.InventoryItemEntity
import com.peplog.app.core.database.entity.PeptideEntity
import com.peplog.app.core.database.entity.ProgressPhotoEntity
import com.peplog.app.core.database.entity.ProtocolAnalyticsSummaryEntity
import com.peplog.app.core.database.entity.ProtocolCompoundEntity
import com.peplog.app.core.database.entity.ProtocolEntity
import com.peplog.app.core.database.entity.SideEffectLogEntity

/**
 * Main Room database configuration for offline-first PepLog peptide tracker.
 */
@Database(
    entities = [
        PeptideEntity::class,
        ProtocolEntity::class,
        ProtocolCompoundEntity::class,
        DoseLogEntity::class,
        InjectionSiteLogEntity::class,
        InventoryItemEntity::class,
        SideEffectLogEntity::class,
        BiomarkerLogEntity::class,
        ProgressPhotoEntity::class,
        CalculatorPresetEntity::class,
        DailyAnalyticsSummaryEntity::class,
        ProtocolAnalyticsSummaryEntity::class,
        HealthMetricEntity::class,
        com.peplog.app.core.database.entity.DoseInventoryChangeEntity::class,
        com.peplog.app.core.database.entity.DoseScheduleExclusionEntity::class
    ],
    version = 8,
    exportSchema = true
)
@TypeConverters(DatabaseConverters::class)
abstract class PepLogDatabase : RoomDatabase() {
    abstract fun peptideDao(): PeptideDao
    abstract fun protocolDao(): ProtocolDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun logDao(): LogDao
    abstract fun analyticsDao(): AnalyticsDao
    abstract fun healthMetricDao(): HealthMetricDao
}
