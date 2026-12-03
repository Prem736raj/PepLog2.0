package com.peplog.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.peplog.app.core.database.entity.HealthMetricEntity

/** Legacy health records retained for lossless backup and restore. */
@Dao
interface HealthMetricDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealthMetrics(records: List<HealthMetricEntity>)

    @Query("DELETE FROM health_metric")
    suspend fun deleteAllHealthMetrics()

    @Query("SELECT * FROM health_metric ORDER BY timestamp DESC")
    suspend fun getAllMetricsSync(): List<HealthMetricEntity>
}
