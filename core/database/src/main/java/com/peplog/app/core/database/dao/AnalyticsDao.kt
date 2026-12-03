package com.peplog.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.peplog.app.core.database.entity.DailyAnalyticsSummaryEntity
import com.peplog.app.core.database.entity.ProtocolAnalyticsSummaryEntity
import kotlinx.coroutines.flow.Flow

/**
 * Database access object for aggregated analytics cache.
 */
@Dao
interface AnalyticsDao {
    @Query("SELECT * FROM analytics_daily_summary WHERE protocol_id = :protocolId ORDER BY date ASC")
    fun getDailySummaries(protocolId: String): Flow<List<DailyAnalyticsSummaryEntity>>

    @Query("SELECT * FROM analytics_daily_summary ORDER BY date ASC")
    fun getAllDailySummaries(): Flow<List<DailyAnalyticsSummaryEntity>>

    @Query("SELECT * FROM analytics_protocol_summary WHERE protocol_id = :protocolId LIMIT 1")
    fun getProtocolSummary(protocolId: String): Flow<ProtocolAnalyticsSummaryEntity?>

    @Query("SELECT * FROM analytics_protocol_summary ORDER BY updated_at DESC")
    fun getAllProtocolSummaries(): Flow<List<ProtocolAnalyticsSummaryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailySummary(summary: DailyAnalyticsSummaryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailySummaries(summaries: List<DailyAnalyticsSummaryEntity>)

    @Transaction
    suspend fun replaceProtocolSummaries(
        protocolId: String,
        daily: List<DailyAnalyticsSummaryEntity>,
        summary: ProtocolAnalyticsSummaryEntity?
    ) {
        deleteDailySummariesForProtocol(protocolId)
        deleteProtocolSummaryForProtocol(protocolId)
        insertDailySummaries(daily)
        if (summary != null) insertProtocolSummary(summary)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProtocolSummary(summary: ProtocolAnalyticsSummaryEntity)

    @Query("DELETE FROM analytics_daily_summary WHERE protocol_id = :protocolId")
    suspend fun deleteDailySummariesForProtocol(protocolId: String)

    @Query("DELETE FROM analytics_protocol_summary WHERE protocol_id = :protocolId")
    suspend fun deleteProtocolSummaryForProtocol(protocolId: String)

    @Query("DELETE FROM analytics_daily_summary")
    suspend fun deleteAllDailySummaries()

    @Query("DELETE FROM analytics_protocol_summary")
    suspend fun deleteAllProtocolSummaries()
}
