package com.peplog.app.core.database.converters

import com.peplog.app.core.model.DoseStatus
import com.peplog.app.core.model.DoseUnit
import com.peplog.app.core.model.FrequencyType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DatabaseConvertersTest {
    private val converters = DatabaseConverters()

    @Test
    fun unknownPersistedEnumsUseSafeDefaults() {
        assertEquals(DoseStatus.SKIPPED, converters.toDoseStatus("removed_status"))
        assertEquals(DoseUnit.IU, converters.toDoseUnit("removed_unit"))
        assertEquals(FrequencyType.DAILY, converters.toFrequencyType("removed_frequency"))
    }

    @Test
    fun malformedCollectionDataDoesNotCrashRoomReads() {
        assertNull(converters.toIntList("not-json"))
        assertNull(converters.toStringDoubleMap("not-json"))
    }
}
