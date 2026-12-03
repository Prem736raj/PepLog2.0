package com.peplog.app.core.backup

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.peplog.app.core.backup.export.DatabaseExporter
import com.peplog.app.core.backup.importer.DatabaseImporter
import com.peplog.app.core.backup.model.*
import com.peplog.app.core.database.PepLogDatabase
import com.peplog.app.core.database.repository.*
import com.peplog.app.core.model.*
import com.peplog.app.core.model.repository.AnalyticsRepository
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CorrectionRestoreTest {
    @Test fun restoredReceiptAllowsDeletionToRefundExactlyOnce() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = Room.inMemoryDatabaseBuilder(context, PepLogDatabase::class.java).build()
        try {
            val analytics = AnalyticsRepositoryImpl(db.analyticsDao(), db.logDao(), db.protocolDao())
            val importer = DatabaseImporter(context, db, dagger.Lazy<AnalyticsRepository> { analytics })
            val backup = BackupData(
                customPeptides = listOf(Peptide("custom-sample", "Sample", "Custom", null, null, null, null, null, null, null)),
                protocols = listOf(ProtocolBackup("r", "Sample", status = "ACTIVE", startDate = 1000, createdAt = 1000, updatedAt = 1000)),
                protocolCompounds = listOf(ProtocolCompoundBackup("c", "r", "custom-sample", 1.0, "MG", "DAILY", timeOfDay = "08:00", adminRoute = "SUBQ", titrationEnabled = false, startDate = 1000, isActive = true)),
                doseLogs = listOf(DoseLogBackup("d", "c", 1000, 1000, 1.0, "MG", "TAKEN", createdAt = 1000)),
                inventoryItems = listOf(InventoryItemBackup("v", "custom-sample", vialStrengthMg = 10.0, quantity = 1, isReconstituted = true, bacWaterMl = 2.0, concentrationMgMl = 5.0, remainingVolumeMl = 1.8, status = "IN_USE")),
                doseInventoryChanges = listOf(DoseInventoryChangeBackup("d", "v", 0.2, 5.0)),
                scheduleExclusions = listOf(ScheduleExclusionBackup("c", 2000)),
            )
            importer.importBackup(backup)
            val exporter = DatabaseExporter(db)
            val roundTrip = exporter.fromJson(exporter.toJson(exporter.exportToBackupData()))
            assertEquals(backup.doseInventoryChanges, roundTrip.doseInventoryChanges)
            assertEquals(backup.scheduleExclusions, roundTrip.scheduleExclusions)
            importer.importBackup(roundTrip)
            val logs = LogRepositoryImpl(db.logDao(), db.protocolDao(), db.inventoryDao(), analytics, db)
            logs.deleteDoseLog("d")
            assertEquals(2.0, db.inventoryDao().getInventoryItemByIdSync("v")!!.remainingVolumeMl!!, 0.000001)
            val invalid = backup.copy(doseInventoryChanges = listOf(DoseInventoryChangeBackup("missing", "v", 1.0, 5.0)))
            try { importer.importBackup(invalid); fail("Invalid restore should be rejected") } catch (_: IllegalArgumentException) { }
            assertEquals(2.0, db.inventoryDao().getInventoryItemByIdSync("v")!!.remainingVolumeMl!!, 0.000001)
            assertNull(db.logDao().getDoseLogById("d"))
        } finally { db.close() }
    }
}
