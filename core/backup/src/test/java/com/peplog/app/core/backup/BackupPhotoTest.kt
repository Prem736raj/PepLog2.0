package com.peplog.app.core.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BackupPhotoTest {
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
