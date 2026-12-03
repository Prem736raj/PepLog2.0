package com.peplog.app.feature.log

import com.peplog.app.core.common.kilogramsFromWeight
import com.peplog.app.core.common.weightFromKilograms
import org.junit.Assert.assertEquals
import org.junit.Test

class WeightConversionTest {
    @Test fun poundsAndKilogramsRoundTripWithoutChangingStoredUnits() {
        assertEquals(100.0, kilogramsFromWeight(220.462262185, true), 0.000001)
        assertEquals(220.462262185, weightFromKilograms(100.0, true), 0.000001)
        assertEquals(75.5, kilogramsFromWeight(75.5, false), 0.0)
    }
}
