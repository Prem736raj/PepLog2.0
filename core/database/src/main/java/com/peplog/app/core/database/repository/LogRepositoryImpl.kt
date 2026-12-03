package com.peplog.app.core.database.repository

import com.peplog.app.core.database.dao.InventoryDao
import com.peplog.app.core.database.dao.LogDao
import com.peplog.app.core.database.dao.ProtocolDao
import com.peplog.app.core.database.PepLogDatabase
import com.peplog.app.core.database.entity.toDomain
import com.peplog.app.core.database.entity.toEntity
import com.peplog.app.core.model.BiomarkerLog
import com.peplog.app.core.model.DoseLog
import com.peplog.app.core.model.DoseStatus
import com.peplog.app.core.model.DoseUnit
import com.peplog.app.core.model.InjectionSiteLog
import com.peplog.app.core.model.InjectionSiteArea
import com.peplog.app.core.model.InventoryStatus
import com.peplog.app.core.model.ProgressPhoto
import com.peplog.app.core.model.SideEffectLog
import com.peplog.app.core.model.repository.AnalyticsRepository
import com.peplog.app.core.model.repository.LogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import androidx.room.withTransaction
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Database implementation of [LogRepository] mapping database operations to Domain.
 * Automatically triggers analytics updates when new metrics or doses are logged.
 */
@Singleton
class LogRepositoryImpl @Inject constructor(
    private val logDao: LogDao,
    private val protocolDao: ProtocolDao,
    private val inventoryDao: InventoryDao,
    private val analyticsRepository: AnalyticsRepository,
    private val database: PepLogDatabase
) : LogRepository {

    private suspend fun refreshProtocolSummaries(protocolId: String) {
        try { analyticsRepository.recomputeAnalyticsForProtocol(protocolId) }
        catch (error: Exception) {
            if (error is kotlinx.coroutines.CancellationException) throw error
            timber.log.Timber.w(error, "Could not refresh derived report summaries")
        }
    }

    // Helper to find protocol ID for a compound
    private suspend fun getProtocolIdForCompound(compoundId: String): String? {
        return protocolDao.getCompoundById(compoundId)?.protocolId
    }

    // Helper to trigger recompute for a compound
    private suspend fun triggerRecomputeForCompound(compoundId: String) {
        getProtocolIdForCompound(compoundId)?.let { protocolId ->
            refreshProtocolSummaries(protocolId)
        }
    }

    private suspend fun refreshDoseSummaries(compoundId: String) {
        try {
            triggerRecomputeForCompound(compoundId)
        } catch (error: Exception) {
            if (error is kotlinx.coroutines.CancellationException) throw error
            timber.log.Timber.w(error, "Could not update dose summaries")
        }
    }

    private suspend fun deductInventoryForDose(log: DoseLog, preferred: com.peplog.app.core.database.entity.DoseInventoryChangeEntity? = null) {
        val compound = protocolDao.getCompoundById(log.protocolCompoundId) ?: return
        val vial = if (preferred != null) inventoryDao.getInventoryItemByIdSync(preferred.vialId)
            else inventoryDao.getActiveInUseVialForPeptide(compound.peptideId)
        vial ?: return
        val concentration = preferred?.concentrationMgMl ?: vial.concentrationMgMl ?: return
        if (!concentration.isFinite() || concentration <= 0.0) return
        val doseMg = when (log.doseUnit) {
            DoseUnit.MG -> log.doseAmount
            DoseUnit.MCG -> log.doseAmount / 1000.0
            DoseUnit.IU -> {
                // No IU-to-mass conversion is assumed. Remember that this vial
                // lost zero volume, so a later user correction to mg/mcg is traceable.
                logDao.saveInventoryChange(com.peplog.app.core.database.entity.DoseInventoryChangeEntity(log.id, vial.id, 0.0, concentration))
                return
            }
        }
        val requested = doseMg / concentration
        if (!requested.isFinite() || requested <= 0.0) return
        val before = vial.remainingVolumeMl ?: return
        val applied = minOf(before.coerceAtLeast(0.0), requested)
        inventoryDao.deductRemainingVolume(vial.id, applied)
        if (before - applied <= 0.001) inventoryDao.updateInventoryStatus(vial.id, InventoryStatus.EMPTY.name)
        logDao.saveInventoryChange(com.peplog.app.core.database.entity.DoseInventoryChangeEntity(log.id, vial.id, applied, concentration))
    }

    private suspend fun restoreInventory(id: String): com.peplog.app.core.database.entity.DoseInventoryChangeEntity? {
        val change = logDao.getInventoryChange(id) ?: return null
        inventoryDao.getInventoryItemByIdSync(change.vialId)?.let { vial ->
            inventoryDao.updateRemainingVolume(vial.id, (vial.remainingVolumeMl ?: 0.0) + change.volumeMl)
            if (vial.status == InventoryStatus.EMPTY && change.volumeMl > 0.0) {
                inventoryDao.updateInventoryStatus(vial.id, InventoryStatus.IN_USE.name)
            }
        }
        logDao.deleteInventoryChange(id)
        return change
    }

    private suspend fun reconcileDose(existing: com.peplog.app.core.database.entity.DoseLogEntity?, incoming: DoseLog) {
        val wasTaken = existing?.status == DoseStatus.TAKEN
        val taken = incoming.status == DoseStatus.TAKEN
        val amountChanged = existing != null && (existing.doseAmount != incoming.doseAmount || existing.doseUnit != incoming.doseUnit)
        if (wasTaken && taken && !amountChanged) return
        val previous = if (wasTaken) restoreInventory(incoming.id) else null
        // Older records have no exact stock receipt. Never guess their historical vial.
        if (taken && (!wasTaken || previous != null)) deductInventoryForDose(incoming, previous)
    }

    // Dose logs
    override fun getDoseLogs(startDate: Long, endDate: Long): Flow<List<DoseLog>> {
        return logDao.getDoseLogs(startDate, endDate).map { list -> list.map { it.toDomain() } }
    }

    override fun getDoseLogsForCompound(compoundId: String): Flow<List<DoseLog>> {
        return logDao.getDoseLogsForCompound(compoundId).map { list -> list.map { it.toDomain() } }
    }

    override fun getPendingDoseLogs(currentTime: Long): Flow<List<DoseLog>> {
        return logDao.getPendingDoseLogs(currentTime).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun insertDoseLog(log: DoseLog) {
        database.withTransaction {
            requireCompoundExists(log.protocolCompoundId)
            validateDoseLog(log)
            val existing = logDao.getDoseLogById(log.id)
            validateDoseReplacement(existing, log)
            logDao.insertDoseLog(log.toEntity())
            reconcileDose(existing, log)
        }
        refreshDoseSummaries(log.protocolCompoundId)
    }

    override suspend fun insertDoseLogs(logs: List<DoseLog>) {
        if (logs.isEmpty()) return
        require(logs.map { it.id }.distinct().size == logs.size) {
            "Dose records must have unique IDs"
        }
        database.withTransaction {
            logs.forEach { log ->
                requireCompoundExists(log.protocolCompoundId)
                validateDoseLog(log)
                validateDoseReplacement(logDao.getDoseLogById(log.id), log)
            }
            logs.forEach { log ->
                val existing = logDao.getDoseLogById(log.id)
                logDao.insertDoseLog(log.toEntity())
                reconcileDose(existing, log)
            }
        }
        for (compoundId in logs.map { it.protocolCompoundId }.distinct()) {
            refreshDoseSummaries(compoundId)
        }
    }

    override suspend fun updateDoseLog(log: DoseLog) {
        database.withTransaction {
            requireCompoundExists(log.protocolCompoundId)
            validateDoseLog(log)
            val existing = logDao.getDoseLogById(log.id)
                ?: error("The selected dose log no longer exists")
            validateDoseReplacement(existing, log)
            logDao.updateDoseLog(log.toEntity())
            reconcileDose(existing, log)
            if (log.status != DoseStatus.TAKEN || existing.injectionSite != log.injectionSite || existing.injectionSide != log.injectionSide) {
                logDao.deleteSitesForDose(log.id)
            } else log.actualTime?.let { logDao.updateSiteTime(log.id, it) }
        }
        refreshDoseSummaries(log.protocolCompoundId)
    }

    override suspend fun deleteDoseLog(id: String) {
        var compoundId: String? = null
        database.withTransaction {
            val log = logDao.getDoseLogById(id) ?: return@withTransaction
            compoundId = log.protocolCompoundId
            restoreInventory(id)
            logDao.insertScheduleExclusion(com.peplog.app.core.database.entity.DoseScheduleExclusionEntity(log.protocolCompoundId, log.scheduledTime))
            logDao.deleteSitesForDose(id)
            logDao.deleteDoseLog(id)
        }
        compoundId?.let { refreshDoseSummaries(it) }
    }

    override suspend fun logDoseTaken(id: String, actualTime: Long, site: String?, side: String?) {
        require(actualTime >= 0L) { "Dose time must be a valid timestamp" }
        // The conditional update is important: a double tap, retry, or two
        // simultaneous UI callers can only transition a pending dose once.
        var compoundId: String? = null
        database.withTransaction {
            val updatedRows = logDao.logDoseTakenIfPending(id, actualTime, site, side)
            if (updatedRows > 0) {
                compoundId = logDao.getDoseLogById(id)?.protocolCompoundId
                logDao.getDoseLogById(id)?.let { log ->
                    deductInventoryForDose(log.toDomain())
                }
            }
        }
        compoundId?.let {
            refreshDoseSummaries(it)
        }
    }

    // Injection Site logs
    override fun getInjectionSiteLogs(): Flow<List<InjectionSiteLog>> {
        return logDao.getInjectionSiteLogs().map { list -> list.map { it.toDomain() } }
    }

    override fun getInjectionSiteLogsByArea(bodyArea: String): Flow<List<InjectionSiteLog>> {
        return logDao.getInjectionSiteLogsByArea(bodyArea).map { list -> list.map { it.toDomain() } }
    }

    override fun getRecentInjectionSiteLogs(sinceTimestamp: Long): Flow<List<InjectionSiteLog>> {
        return logDao.getRecentInjectionSiteLogs(sinceTimestamp).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getInjectionSiteFrequency(sinceTimestamp: Long): Map<String, Int> {
        return logDao.getInjectionSiteFrequency(sinceTimestamp).associate { it.bodyArea to it.count }
    }

    override suspend fun insertSiteLog(log: InjectionSiteLog) {
        validateInjectionSiteLog(log)
        logDao.insertSiteLog(log.toEntity())
        log.doseLogId?.let { doseLogId ->
            logDao.getDoseLogById(doseLogId)?.let { doseLog ->
                triggerRecomputeForCompound(doseLog.protocolCompoundId)
            }
        }
    }

    override suspend fun updateSiteLog(log: InjectionSiteLog) {
        validateInjectionSiteLog(log)
        logDao.updateSiteLog(log.toEntity())
        log.doseLogId?.let { doseLogId ->
            logDao.getDoseLogById(doseLogId)?.let { doseLog ->
                triggerRecomputeForCompound(doseLog.protocolCompoundId)
            }
        }
    }

    override suspend fun deleteSiteLog(id: String) {
        logDao.deleteSiteLog(id)
    }

    // Side Effect logs
    override fun getSideEffectLogs(): Flow<List<SideEffectLog>> {
        return logDao.getSideEffectLogs().map { list -> list.map { it.toDomain() } }
    }

    override fun getSideEffectLogsForProtocol(protocolId: String): Flow<List<SideEffectLog>> {
        return logDao.getSideEffectLogsForProtocol(protocolId).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun insertSideEffectLog(log: SideEffectLog) {
        validateSideEffectLog(log)
        logDao.insertSideEffectLog(log.toEntity())
        log.protocolId?.let { refreshProtocolSummaries(it) }
    }

    override suspend fun deleteSideEffectLog(id: String) {
        val log = logDao.getSideEffectLogById(id)
        logDao.deleteSideEffectLog(id)
        log?.protocolId?.let { refreshProtocolSummaries(it) }
    }

    // Biomarker logs
    override fun getBiomarkerLogs(): Flow<List<BiomarkerLog>> {
        return logDao.getBiomarkerLogs().map { list -> list.map { it.toDomain() } }
    }

    override fun getBiomarkerLogsForProtocol(protocolId: String): Flow<List<BiomarkerLog>> {
        return logDao.getBiomarkerLogsForProtocol(protocolId).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun insertBiomarkerLog(log: BiomarkerLog) {
        validateBiomarkerLog(log)
        logDao.insertBiomarkerLog(log.toEntity())
        log.protocolId?.let { refreshProtocolSummaries(it) }
    }

    override suspend fun deleteBiomarkerLog(id: String) {
        val log = logDao.getBiomarkerLogById(id)
        logDao.deleteBiomarkerLog(id)
        log?.protocolId?.let { refreshProtocolSummaries(it) }
    }

    // Progress Photos
    override fun getProgressPhotos(): Flow<List<ProgressPhoto>> {
        return logDao.getProgressPhotos().map { list -> list.map { it.toDomain() } }
    }

    override fun getProgressPhotosForProtocol(protocolId: String): Flow<List<ProgressPhoto>> {
        return logDao.getProgressPhotosForProtocol(protocolId).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun insertProgressPhoto(photo: ProgressPhoto) {
        require(photo.photoUri.isNotBlank()) { "A progress photo must reference an image" }
        require(photo.date >= 0L) { "Photo date must be a valid timestamp" }
        logDao.insertProgressPhoto(photo.toEntity())
        photo.protocolId?.let { refreshProtocolSummaries(it) }
    }

    override suspend fun deleteProgressPhoto(id: String) {
        val photo = logDao.getProgressPhotoById(id)
        logDao.deleteProgressPhoto(id)
        photo?.protocolId?.let { refreshProtocolSummaries(it) }
    }

    private suspend fun requireCompoundExists(compoundId: String) {
        require(compoundId.isNotBlank()) { "A dose must reference a protocol compound" }
        require(protocolDao.getCompoundById(compoundId) != null) {
            "The selected protocol compound no longer exists"
        }
    }

    private fun validateDoseLog(log: DoseLog) {
        require(log.scheduledTime >= 0L) { "Dose schedule must be a valid timestamp" }
        require(log.createdAt >= 0L) { "Dose creation time must be a valid timestamp" }
        val actualTime = log.actualTime
        require(actualTime == null || actualTime >= 0L) {
            "Dose time must be a valid timestamp"
        }
        require(log.doseAmount.isFinite() && log.doseAmount > 0.0) {
            "Dose amount must be a finite value greater than zero"
        }
        if (log.status == DoseStatus.TAKEN) {
            require(log.actualTime != null) { "A taken dose must have an actual time" }
        }
    }

    private fun validateDoseReplacement(existing: com.peplog.app.core.database.entity.DoseLogEntity?, incoming: DoseLog) {
        require(existing == null || existing.protocolCompoundId == incoming.protocolCompoundId) {
            "A dose cannot be moved to another compound"
        }
    }

    private fun validateInjectionSiteLog(log: InjectionSiteLog) {
        require(InjectionSiteArea.fromString(log.bodyArea) != null) {
            "Select a valid injection site"
        }
        require(log.timestamp >= 0L) { "Injection time must be a valid timestamp" }
        require(log.painLevel == null || log.painLevel in 1..5) {
            "Pain level must be between 1 and 5"
        }
    }

    private fun validateSideEffectLog(log: SideEffectLog) {
        require(log.type in setOf("side_effect", "mood", "energy", "sleep", "pain", "libido")) {
            "Unsupported wellness log type"
        }
        require(log.severity in 1..10) { "Severity must be between 1 and 10" }
        require(log.date >= 0L && log.createdAt >= 0L) {
            "Wellness log times must be valid timestamps"
        }
        if (log.type == "side_effect") {
            require(!log.category.isNullOrBlank()) { "A side effect needs a category" }
        }
    }

    private fun validateBiomarkerLog(log: BiomarkerLog) {
        require(log.biomarkerName.isNotBlank()) { "A biomarker needs a name" }
        require(log.unit.isNotBlank()) { "A biomarker needs a unit" }
        require(log.value.isFinite()) { "Biomarker value must be finite" }
        require(log.date >= 0L) { "Biomarker date must be a valid timestamp" }
    }
}
