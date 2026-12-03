package com.peplog.app.core.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.peplog.app.core.database.entity.*
import com.peplog.app.core.database.repository.*
import com.peplog.app.core.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecordReliabilityTest {
    private lateinit var db: PepLogDatabase
    private lateinit var logs: LogRepositoryImpl
    private lateinit var protocols: ProtocolRepositoryImpl
    private val now = 1_798_761_600_000L
    private val start = now - 800L * 86_400_000L
    private fun dose(id: String = "dose") = DoseLog(id, "compound", now, now, 1.0, DoseUnit.MG, DoseStatus.TAKEN, null, null, null, now)

    @Before fun setup() = runBlocking {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), PepLogDatabase::class.java).build()
        val analytics = AnalyticsRepositoryImpl(db.analyticsDao(), db.logDao(), db.protocolDao())
        logs = LogRepositoryImpl(db.logDao(), db.protocolDao(), db.inventoryDao(), analytics, db)
        protocols = ProtocolRepositoryImpl(db.protocolDao(), analytics, db)
        db.peptideDao().insertAll(listOf(Peptide("custom-test", "Sample", "Custom", null, null, null, null, null, null, null).toEntity()))
        db.protocolDao().insertProtocol(Protocol("protocol", "Sample", null, ProtocolStatus.ACTIVE, start, null, null, start, start).toEntity())
        db.protocolDao().insertCompound(ProtocolCompound("compound", "protocol", "custom-test", 1.0, DoseUnit.MG, FrequencyType.DAILY, null, "08:00", AdminRoute.SUBQ, startDate = start, endDate = null, notes = null).toEntity())
        db.inventoryDao().insertInventoryItem(InventoryItemEntity("vial", "custom-test", null, null, now, 10.0, 1, null, true, now, 2.0, 5.0, null, 2.0, null, InventoryStatus.IN_USE))
    }
    @After fun close() { db.close() }
    private suspend fun volume() = db.inventoryDao().getInventoryItemByIdSync("vial")!!.remainingVolumeMl!!

    @Test fun amountEditUndoAndDeleteReverseExactStockOnce() = runBlocking {
        logs.insertDoseLog(dose())
        assertEquals(1.8, volume(), 0.000001)
        logs.updateDoseLog(dose().copy(doseAmount = 2.0))
        assertEquals(1.6, volume(), 0.000001)
        logs.updateDoseLog(dose().copy(status = DoseStatus.PENDING, actualTime = null, doseAmount = 2.0))
        assertEquals(2.0, volume(), 0.000001)
        logs.logDoseTaken("dose", now, null, null)
        assertEquals(1.6, volume(), 0.000001)
        logs.deleteDoseLog("dose")
        logs.deleteDoseLog("dose")
        assertEquals(2.0, volume(), 0.000001)
        assertNull(db.logDao().getDoseLogById("dose"))
        assertEquals(1, db.logDao().getScheduleExclusions().size)
    }

    @Test fun concurrentDoubleTapOnlyDeductsOnce() = runBlocking {
        logs.insertDoseLog(dose().copy(status = DoseStatus.PENDING, actualTime = null))
        coroutineScope { List(8) { async(Dispatchers.Default) { logs.logDoseTaken("dose", now, null, null) } }.awaitAll() }
        assertEquals(1.8, volume(), 0.000001)
    }

    @Test fun correctingEmptyVolumeRestoresInUseAndPreservesOtherFields() = runBlocking {
        val inventory = InventoryRepositoryImpl(db.inventoryDao(), db)
        val original = db.inventoryDao().getInventoryItemByIdSync("vial")!!
        inventory.adjustRemainingVolume("vial", 0.0)
        assertEquals(InventoryStatus.EMPTY, db.inventoryDao().getInventoryItemByIdSync("vial")!!.status)
        inventory.adjustRemainingVolume("vial", 0.75)
        val corrected = db.inventoryDao().getInventoryItemByIdSync("vial")!!
        assertEquals(0.75, corrected.remainingVolumeMl!!, 0.000001)
        assertEquals(InventoryStatus.IN_USE, corrected.status)
        assertEquals(original.concentrationMgMl, corrected.concentrationMgMl)
        assertEquals(original.vialStrengthMg, corrected.vialStrengthMg, 0.0)
        try { inventory.adjustRemainingVolume("vial", Double.NaN); fail("Invalid volume should fail") }
        catch (_: IllegalArgumentException) { }
        assertEquals(0.75, volume(), 0.000001)
    }

    @Test fun insufficientVolumeAndUnitChangeDoNotInventStock() = runBlocking {
        db.inventoryDao().updateRemainingVolume("vial", 0.1)
        logs.insertDoseLog(dose())
        assertEquals(0.0, volume(), 0.000001)
        assertEquals(0.1, db.logDao().getInventoryChange("dose")!!.volumeMl, 0.000001)
        logs.updateDoseLog(dose().copy(doseUnit = DoseUnit.IU))
        assertEquals(0.1, volume(), 0.000001)
        logs.updateDoseLog(dose().copy(doseUnit = DoseUnit.MCG, doseAmount = 500.0))
        assertEquals(0.0, volume(), 0.000001)
        logs.deleteDoseLog("dose")
        assertEquals(0.1, volume(), 0.000001)
    }

    @Test fun derivedSummaryFailureDoesNotTurnASavedRecordIntoAFailedSave() = runBlocking {
        val real = AnalyticsRepositoryImpl(db.analyticsDao(), db.logDao(), db.protocolDao())
        val failing = object : com.peplog.app.core.model.repository.AnalyticsRepository by real {
            override suspend fun recomputeAnalyticsForProtocol(protocolId: String) {
                error("Simulated report-cache failure")
            }
        }
        val plans = ProtocolRepositoryImpl(db.protocolDao(), failing, db)
        plans.updateProtocol(plans.getAllProtocols().first().single().copy(name = "Corrected name"))
        assertEquals("Corrected name", db.protocolDao().getAllProtocolsSync().single().name)
        val records = LogRepositoryImpl(db.logDao(), db.protocolDao(), db.inventoryDao(), failing, db)
        records.insertBiomarkerLog(BiomarkerLog("metric", "Example", 5.0, "unit", now, "protocol", null, null))
        assertEquals("metric", records.getBiomarkerLogs().first().single().id)
    }

    @Test fun legacyRecordNeverGuessesWhichVialToRefund() = runBlocking {
        db.logDao().insertDoseLog(dose().toEntity())
        logs.updateDoseLog(dose().copy(doseAmount = 2.0))
        logs.deleteDoseLog("dose")
        assertEquals(2.0, volume(), 0.000001)
    }

    @Test fun iuRecordCanBeCorrectedToMassWithoutGuessingAConversion() = runBlocking {
        logs.insertDoseLog(dose().copy(doseUnit = DoseUnit.IU))
        assertEquals(2.0, volume(), 0.000001)
        assertEquals(0.0, db.logDao().getInventoryChange("dose")!!.volumeMl, 0.0)
        logs.updateDoseLog(dose())
        assertEquals(1.8, volume(), 0.000001)
        logs.deleteDoseLog("dose")
        assertEquals(2.0, volume(), 0.000001)
    }

    @Test fun renewalBeyondTwoYearsIsIdempotentAndHonorsDeletionAndPause() = runBlocking {
        protocols.renewDoseSchedules(now)
        val first = db.logDao().getAllDoseLogsSync()
        assertTrue(first.isNotEmpty())
        assertTrue(first.size <= 365)
        protocols.renewDoseSchedules(now)
        assertEquals(first.size, db.logDao().getAllDoseLogsSync().size)
        logs.deleteDoseLog(first.first().id)
        protocols.renewDoseSchedules(now)
        assertEquals(first.size - 1, db.logDao().getAllDoseLogsSync().size)
        db.protocolDao().archiveProtocol("protocol", now)
        protocols.renewDoseSchedules(now + 800L * 86_400_000L)
        assertEquals(first.size - 1, db.logDao().getAllDoseLogsSync().size)
    }

    @Test fun largeHistoryAndRepeatedCorrectionsRemainConsistent() = runBlocking {
        db.logDao().insertDoseLogs((1..5000).map {
            dose("historical-$it").copy(scheduledTime = now - it * 86_400_000L, actualTime = now - it * 86_400_000L).toEntity()
        })
        assertEquals(5000, logs.getDoseLogs(0, Long.MAX_VALUE).first().size)
        logs.insertDoseLog(dose())
        repeat(20) { logs.updateDoseLog(dose().copy(doseAmount = if (it % 2 == 0) 2.0 else 1.0)) }
        assertEquals(1.8, volume(), 0.000001)
    }
}
