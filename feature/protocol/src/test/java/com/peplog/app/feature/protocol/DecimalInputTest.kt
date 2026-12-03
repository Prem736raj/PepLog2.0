package com.peplog.app.feature.protocol

import com.peplog.app.core.common.toUserDecimalOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DecimalInputTest {
    @Test fun acceptsDotAndCommaAsDecimalSeparators() {
        assertEquals(0.25, "0.25".toUserDecimalOrNull()!!, 0.0)
        assertEquals(0.25, " 0,25 ".toUserDecimalOrNull()!!, 0.0)
        assertEquals(-0.5, "-,5".toUserDecimalOrNull()!!, 0.0)
    }

    @Test fun rejectsAmbiguousAndNonFiniteInput() {
        listOf("", "1,234.5", "1,2,3", "NaN", "Infinity", "1e4").forEach {
            assertNull(it.toUserDecimalOrNull())
        }
    }
}
