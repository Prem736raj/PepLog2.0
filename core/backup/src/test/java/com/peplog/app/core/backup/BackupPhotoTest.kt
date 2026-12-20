package com.peplog.app.core.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class BackupPhotoTest {
    @get:Rule val storage = TemporaryFolder()

    @Test fun reservesUniqueFilesInTheChosenDirectory() {
        val directory = storage.newFolder("photos")
        val first = createRestoredPhoto(directory, "jpg")
        first.writeText("original")
        val second = createRestoredPhoto(directory, "jpg")
        assertEquals("original", first.readText())
        assertEquals(true, second.isFile)
        assertEquals(directory.canonicalFile, second.canonicalFile.parentFile)
        assertEquals("jpg", second.extension)
        assertEquals(2, directory.listFiles()?.size)
        assertThrows(IllegalArgumentException::class.java) { createRestoredPhoto(directory, "other") }
    }

    @Test fun normalizesSupportedPhotoTypesAndPreservesIds() {
        for (suffix in listOf("jpeg", "jpg", "png", "webp", "heic", "heif", "bin")) {
            assertEquals("photo.42" to suffix, parseBackupPhoto("photo.42." + suffix.uppercase()))
        }
    }

    @Test fun rejectsInvalidIdsAndUnsupportedFormats() {
        for (name in listOf(".png", "folder/photo.png", "photo", "photo.txt", "photo.")) {
            assertThrows(IllegalArgumentException::class.java) { parseBackupPhoto(name) }
        }
    }
}
