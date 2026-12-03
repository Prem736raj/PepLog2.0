package com.peplog.app.core.database.repository

import com.peplog.app.core.database.dao.InventoryDao
import com.peplog.app.core.database.PepLogDatabase
import androidx.room.withTransaction
import com.peplog.app.core.database.entity.toDomain
import com.peplog.app.core.database.entity.toEntity
import com.peplog.app.core.model.InventoryItem
import com.peplog.app.core.model.InventoryStatus
import com.peplog.app.core.model.repository.InventoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Database implementation of [InventoryRepository] mapping database operations to Domain.
 */
@Singleton
class InventoryRepositoryImpl @Inject constructor(
    private val inventoryDao: InventoryDao,
    private val database: PepLogDatabase
) : InventoryRepository {

    override fun getAllInventoryItems(): Flow<List<InventoryItem>> {
        return inventoryDao.getAllInventoryItems().map { list -> list.map { it.toDomain() } }
    }

    override fun getInventoryItemById(id: String): Flow<InventoryItem?> {
        return inventoryDao.getInventoryItemById(id).map { it?.toDomain() }
    }

    override fun getInUseItems(): Flow<List<InventoryItem>> {
        return inventoryDao.getInUseItems().map { list -> list.map { it.toDomain() } }
    }

    override fun getInventoryItemsByPeptide(peptideId: String): Flow<List<InventoryItem>> {
        return inventoryDao.getInventoryItemsByPeptide(peptideId).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun insertInventoryItem(item: InventoryItem) {
        validate(item)
        inventoryDao.insertInventoryItem(item.toEntity())
    }

    override suspend fun updateInventoryItem(item: InventoryItem) {
        validate(item)
        inventoryDao.updateInventoryItem(item.toEntity())
    }

    override suspend fun deleteInventoryItem(id: String) {
        inventoryDao.deleteInventoryItem(id)
    }

    override suspend fun adjustRemainingVolume(id: String, volumeMl: Double) {
        require(volumeMl.isFinite() && volumeMl >= 0.0) { "Remaining volume must be a finite value of zero or greater" }
        database.withTransaction {
            val current = inventoryDao.getInventoryItemByIdSync(id)
                ?: error("This vial no longer exists")
            val status = when {
                volumeMl <= 0.001 -> InventoryStatus.EMPTY
                current.status == InventoryStatus.EMPTY -> InventoryStatus.IN_USE
                else -> current.status
            }
            inventoryDao.updateRemainingVolume(id, volumeMl)
            inventoryDao.updateInventoryStatus(id, status.name)
        }
    }

    override suspend fun reconstituteVial(id: String, bacWaterMl: Double, reconstitutionDate: Long) {
        require(reconstitutionDate >= 0L) { "Enter a valid recorded date" }
        database.withTransaction {
            val entity = inventoryDao.getInventoryItemByIdSync(id) ?: error("This vial no longer exists")
            require(bacWaterMl.isFinite() && bacWaterMl > 0.0) {
                "Bacteriostatic water volume must be a finite value greater than zero"
            }
            require(entity.vialStrengthMg.isFinite() && entity.vialStrengthMg > 0.0) {
                "Vial strength must be a finite value greater than zero"
            }
            val concentration = entity.vialStrengthMg / bacWaterMl
            require(concentration.isFinite() && concentration > 0.0) { "Invalid reconstitution concentration" }
            val expirationDate = entity.expirationDate

            val updated = entity.copy(
                isReconstituted = true,
                reconstitutionDate = reconstitutionDate,
                bacWaterMl = bacWaterMl,
                concentrationMgMl = concentration,
                expirationDate = expirationDate,
                remainingVolumeMl = bacWaterMl,
                status = InventoryStatus.IN_USE
            )
            inventoryDao.updateInventoryItem(updated)
        }
    }

    private fun validate(item: InventoryItem) {
        require(item.id.isNotBlank()) { "Inventory item ID is required" }
        require(item.peptideId.isNotBlank()) { "Inventory item must reference a peptide" }
        require(item.vialStrengthMg.isFinite() && item.vialStrengthMg > 0.0) {
            "Vial strength must be a finite value greater than zero"
        }
        require(item.quantity > 0) { "Inventory quantity must be greater than zero" }
        val bacWaterMl = item.bacWaterMl
        val concentrationMgMl = item.concentrationMgMl
        val remainingVolumeMl = item.remainingVolumeMl
        require(bacWaterMl == null || (bacWaterMl.isFinite() && bacWaterMl > 0.0)) {
            "Bacteriostatic water volume is invalid"
        }
        require(concentrationMgMl == null || (concentrationMgMl.isFinite() && concentrationMgMl > 0.0)) {
            "Inventory concentration is invalid"
        }
        require(remainingVolumeMl == null || (remainingVolumeMl.isFinite() && remainingVolumeMl >= 0.0)) {
            "Remaining volume is invalid"
        }
    }
}
