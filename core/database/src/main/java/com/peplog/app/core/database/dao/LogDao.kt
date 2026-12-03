package com.peplog.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.peplog.app.core.database.entity.BiomarkerLogEntity
import com.peplog.app.core.database.entity.CalculatorPresetEntity
import com.peplog.app.core.database.entity.DoseLogEntity
import com.peplog.app.core.database.entity.InjectionSiteLogEntity
import com.peplog.app.core.database.entity.ProgressPhotoEntity
import com.peplog.app.core.database.entity.SideEffectLogEntity
import com.peplog.app.core.database.entity.SiteFrequency
import kotlinx.coroutines.flow.Flow

/**
 * Database access object for logging operations (Doses, Sites, Biomarkers, Photos, Symptoms, Presets).
 */
@Dao
interface LogDao {
    @Query("SELECT scheduled_time FROM dose_log WHERE protocol_compound_id = :compoundId")
    suspend fun getScheduledTimes(compoundId: String): List<Long>

    @Query("SELECT * FROM dose_schedule_exclusion")
    suspend fun getScheduleExclusions(): List<com.peplog.app.core.database.entity.DoseScheduleExclusionEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertScheduleExclusion(entry: com.peplog.app.core.database.entity.DoseScheduleExclusionEntity)

    @Query("DELETE FROM dose_schedule_exclusion")
    suspend fun clearScheduleExclusions()

    @Query("SELECT * FROM dose_inventory_change WHERE dose_id = :id")
    suspend fun getInventoryChange(id: String): com.peplog.app.core.database.entity.DoseInventoryChangeEntity?

    @Query("SELECT * FROM dose_inventory_change")
    suspend fun getInventoryChanges(): List<com.peplog.app.core.database.entity.DoseInventoryChangeEntity>

    @Upsert
    suspend fun saveInventoryChange(change: com.peplog.app.core.database.entity.DoseInventoryChangeEntity)

    @Query("DELETE FROM dose_inventory_change WHERE dose_id = :id")
    suspend fun deleteInventoryChange(id: String)

    @Query("DELETE FROM injection_site_log WHERE dose_log_id = :id")
    suspend fun deleteSitesForDose(id: String)

    @Query("UPDATE injection_site_log SET timestamp = :time WHERE dose_log_id = :id")
    suspend fun updateSiteTime(id: String, time: Long)

    @Query("DELETE FROM dose_log WHERE id = :id")
    suspend fun deleteDoseLog(id: String)
    // Dose logs
    @Query("SELECT * FROM dose_log WHERE scheduled_time >= :startDate AND scheduled_time <= :endDate ORDER BY scheduled_time ASC")
    fun getDoseLogs(startDate: Long, endDate: Long): Flow<List<DoseLogEntity>>

    @Query("SELECT * FROM dose_log WHERE protocol_compound_id = :compoundId ORDER BY scheduled_time ASC")
    fun getDoseLogsForCompound(compoundId: String): Flow<List<DoseLogEntity>>

    @Query("SELECT dl.* FROM dose_log dl INNER JOIN protocol_compound pc ON dl.protocol_compound_id = pc.id WHERE pc.protocol_id = :protocolId ORDER BY dl.scheduled_time ASC")
    fun getDoseLogsForProtocol(protocolId: String): Flow<List<DoseLogEntity>>

    @Query("SELECT * FROM dose_log WHERE status = 'PENDING' AND scheduled_time <= :currentTime ORDER BY scheduled_time ASC")
    fun getPendingDoseLogs(currentTime: Long): Flow<List<DoseLogEntity>>

    @Query("SELECT * FROM dose_log WHERE id = :id LIMIT 1")
    suspend fun getDoseLogById(id: String): DoseLogEntity?

    @Upsert
    suspend fun insertDoseLog(log: DoseLogEntity)

    @Upsert
    suspend fun insertDoseLogs(logs: List<DoseLogEntity>)

    @Update
    suspend fun updateDoseLog(log: DoseLogEntity)

    @Query("DELETE FROM dose_log")
    suspend fun deleteAllDoseLogs()

    @Query("UPDATE dose_log SET actual_time = :actualTime, status = 'TAKEN', injection_site = :site, injection_side = :side WHERE id = :id AND status = 'PENDING'")
    suspend fun logDoseTakenIfPending(id: String, actualTime: Long, site: String?, side: String?): Int

    // Injection Site logs
    @Query("SELECT * FROM injection_site_log ORDER BY timestamp DESC")
    fun getInjectionSiteLogs(): Flow<List<InjectionSiteLogEntity>>

    @Query("SELECT * FROM injection_site_log WHERE body_area = :bodyArea ORDER BY timestamp DESC")
    fun getInjectionSiteLogsByArea(bodyArea: String): Flow<List<InjectionSiteLogEntity>>

    @Query("SELECT * FROM injection_site_log WHERE timestamp >= :sinceTimestamp ORDER BY timestamp DESC")
    fun getRecentInjectionSiteLogs(sinceTimestamp: Long): Flow<List<InjectionSiteLogEntity>>

    @Query("SELECT body_area, COUNT(*) as count FROM injection_site_log WHERE timestamp >= :sinceTimestamp GROUP BY body_area ORDER BY count DESC")
    suspend fun getInjectionSiteFrequency(sinceTimestamp: Long): List<SiteFrequency>

    @Upsert
    suspend fun insertSiteLog(log: InjectionSiteLogEntity)

    @Upsert
    suspend fun insertSiteLogs(logs: List<InjectionSiteLogEntity>)

    @Update
    suspend fun updateSiteLog(log: InjectionSiteLogEntity)

    @Query("DELETE FROM injection_site_log WHERE id = :id")
    suspend fun deleteSiteLog(id: String)

    @Query("DELETE FROM injection_site_log")
    suspend fun deleteAllSiteLogs()


    // Side Effect logs
    @Query("SELECT * FROM side_effect_log ORDER BY date DESC")
    fun getSideEffectLogs(): Flow<List<SideEffectLogEntity>>

    @Query("SELECT * FROM side_effect_log WHERE protocol_id = :protocolId ORDER BY date DESC")
    fun getSideEffectLogsForProtocol(protocolId: String): Flow<List<SideEffectLogEntity>>

    @Upsert
    suspend fun insertSideEffectLog(log: SideEffectLogEntity)

    @Upsert
    suspend fun insertSideEffectLogs(logs: List<SideEffectLogEntity>)

    @Query("SELECT * FROM side_effect_log WHERE id = :id LIMIT 1")
    suspend fun getSideEffectLogById(id: String): SideEffectLogEntity?

    @Query("DELETE FROM side_effect_log WHERE id = :id")
    suspend fun deleteSideEffectLog(id: String)

    @Query("DELETE FROM side_effect_log")
    suspend fun deleteAllSideEffectLogs()

    // Biomarker logs
    @Query("SELECT * FROM biomarker_log ORDER BY date DESC")
    fun getBiomarkerLogs(): Flow<List<BiomarkerLogEntity>>

    @Query("SELECT * FROM biomarker_log WHERE protocol_id = :protocolId ORDER BY date DESC")
    fun getBiomarkerLogsForProtocol(protocolId: String): Flow<List<BiomarkerLogEntity>>

    @Upsert
    suspend fun insertBiomarkerLog(log: BiomarkerLogEntity)

    @Upsert
    suspend fun insertBiomarkerLogs(logs: List<BiomarkerLogEntity>)

    @Query("SELECT * FROM biomarker_log WHERE id = :id LIMIT 1")
    suspend fun getBiomarkerLogById(id: String): BiomarkerLogEntity?

    @Query("DELETE FROM biomarker_log WHERE id = :id")
    suspend fun deleteBiomarkerLog(id: String)

    @Query("DELETE FROM biomarker_log")
    suspend fun deleteAllBiomarkerLogs()

    // Progress Photos
    @Query("SELECT * FROM progress_photo ORDER BY date DESC")
    fun getProgressPhotos(): Flow<List<ProgressPhotoEntity>>

    @Query("SELECT * FROM progress_photo WHERE protocol_id = :protocolId ORDER BY date DESC")
    fun getProgressPhotosForProtocol(protocolId: String): Flow<List<ProgressPhotoEntity>>

    @Upsert
    suspend fun insertProgressPhoto(photo: ProgressPhotoEntity)

    @Upsert
    suspend fun insertProgressPhotos(photos: List<ProgressPhotoEntity>)

    @Query("SELECT * FROM progress_photo WHERE id = :id LIMIT 1")
    suspend fun getProgressPhotoById(id: String): ProgressPhotoEntity?

    @Query("DELETE FROM progress_photo WHERE id = :id")
    suspend fun deleteProgressPhoto(id: String)

    @Query("DELETE FROM progress_photo")
    suspend fun deleteAllProgressPhotos()

    // Legacy calculator data is preserved in portable backups.
    @Upsert
    suspend fun insertCalculatorPresets(presets: List<CalculatorPresetEntity>)

    @Query("DELETE FROM calculator_preset")
    suspend fun deleteAllCalculatorPresets()

    // Sync queries for backup export
    @Query("SELECT * FROM dose_log ORDER BY scheduled_time DESC")
    suspend fun getAllDoseLogsSync(): List<DoseLogEntity>

    @Query("SELECT * FROM injection_site_log ORDER BY timestamp DESC")
    suspend fun getAllInjectionSiteLogsSync(): List<InjectionSiteLogEntity>

    @Query("SELECT * FROM side_effect_log ORDER BY date DESC")
    suspend fun getAllSideEffectLogsSync(): List<SideEffectLogEntity>

    @Query("SELECT * FROM biomarker_log ORDER BY date DESC")
    suspend fun getAllBiomarkerLogsSync(): List<BiomarkerLogEntity>

    @Query("SELECT * FROM progress_photo ORDER BY date DESC")
    suspend fun getAllProgressPhotosSync(): List<ProgressPhotoEntity>

    @Query("SELECT * FROM calculator_preset ORDER BY created_at DESC")
    suspend fun getAllCalculatorPresetsSync(): List<CalculatorPresetEntity>
}
