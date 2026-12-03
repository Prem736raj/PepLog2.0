package com.peplog.app.core.backup.export

import com.peplog.app.core.backup.model.BackupData
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertThrows
import org.junit.Test

class BackupDocumentTest {
    private val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }

    @Test
    fun rejectsUnrelatedJson() {
        assertThrows(IllegalArgumentException::class.java) { validateBackupDocument(json, "{}") }
        assertThrows(IllegalArgumentException::class.java) { validateBackupDocument(json, "[]") }
    }

    @Test
    fun acceptsAnExportedEmptyBackup() {
        validateBackupDocument(json, json.encodeToString(BackupData()))
    }
    @Test
    fun acceptsLegacyVersionOneWithoutNewCorrectionFields() {
        val fields = json.parseToJsonElement(json.encodeToString(BackupData(version = 1))) as kotlinx.serialization.json.JsonObject
        val legacy = kotlinx.serialization.json.JsonObject(fields.filterKeys { it != "doseInventoryChanges" && it != "scheduleExclusions" }).toString()
        validateBackupDocument(json, legacy)
    }

    @Test
    fun rejectsVersionTwoMissingCorrectionFields() {
        val fields = json.parseToJsonElement(json.encodeToString(BackupData(version = 2))) as kotlinx.serialization.json.JsonObject
        val incomplete = kotlinx.serialization.json.JsonObject(fields.filterKeys { it != "doseInventoryChanges" }).toString()
        assertThrows(IllegalArgumentException::class.java) { validateBackupDocument(json, incomplete) }
    }
}
