package com.peplog.app.feature.protocol

import com.peplog.app.core.model.AdminRoute
import com.peplog.app.core.model.DoseStatus
import com.peplog.app.core.model.DoseUnit
import com.peplog.app.core.model.FrequencyType
import com.peplog.app.core.model.ProtocolCompound
import com.peplog.app.core.model.TitrationStep
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class DoseScheduleGeneratorTest {
    private val zone = ZoneOffset.UTC
    private val start = LocalDate.of(2026, 1, 1)
        .atStartOfDay(zone)
        .toInstant()
        .toEpochMilli()

    @Test
    fun dailyScheduleIsBoundedAndUsesTheCompoundIdentity() {
        val compound = compound(FrequencyType.DAILY)

        val result = DoseScheduleGenerator.generate(compound, start, zone)

        assertEquals(365, result.size)
        assertTrue(result.all { it.protocolCompoundId == "compound-id" })
        assertTrue(result.all { it.status == DoseStatus.PENDING })
        assertEquals(DoseUnit.MCG, result.first().doseUnit)
    }

    @Test
    fun weeklyScheduleUsesTheStartWeekday() {
        val compound = compound(FrequencyType.WEEKLY)

        val result = DoseScheduleGenerator.generate(compound, start, zone)

        assertEquals(53, result.size)
    }

    @Test
    fun scheduleUsesChosenTimeAndTitrationDoseByWeek() {
        val compound = compound(FrequencyType.DAILY).copy(
            timeOfDay = "22:30",
            titrationEnabled = true,
            titrationSchedule = listOf(
                TitrationStep(week = 1, doseAmount = 100.0),
                TitrationStep(week = 2, doseAmount = 200.0),
            ),
        )

        val result = DoseScheduleGenerator.generate(compound, start, zone)

        assertEquals(22, java.time.Instant.ofEpochMilli(result.first().scheduledTime)
            .atZone(zone).hour)
        assertEquals(30, java.time.Instant.ofEpochMilli(result.first().scheduledTime)
            .atZone(zone).minute)
        assertEquals(100.0, result[0].doseAmount, 0.0)
        assertEquals(200.0, result[7].doseAmount, 0.0)
    }

    @Test
    fun weeklyPreviewMatchesGeneratedDateAfterTimeHasPassedAcrossDst() {
        val localZone = java.time.ZoneId.of("America/New_York")
        val now = java.time.ZonedDateTime.of(2026, 3, 8, 10, 0, 0, 0, localZone)
            .toInstant().toEpochMilli()
        val schedule = compound(FrequencyType.CUSTOM).copy(
            startDate = now, timeOfDay = "08:00", frequencyDays = listOf(1)
        )
        val preview = DoseScheduleGenerator.nextQuickStartTime(
            now, java.time.LocalTime.of(8, 0), FrequencyType.CUSTOM, setOf(1), localZone
        )
        assertEquals(DoseScheduleGenerator.generate(schedule, now, localZone).first().scheduledTime, preview)
    }

    @Test
    fun dailyPreviewMatchesGeneratedDateAfterTimeHasPassed() {
        val now = start + java.util.concurrent.TimeUnit.HOURS.toMillis(12)
        val schedule = compound(FrequencyType.DAILY).copy(startDate = now, timeOfDay = "08:00")
        val preview = DoseScheduleGenerator.nextQuickStartTime(
            now, java.time.LocalTime.of(8, 0), FrequencyType.DAILY, setOf(1), zone
        )
        assertEquals(DoseScheduleGenerator.generate(schedule, now, zone).first().scheduledTime, preview)
    }

    @Test
    fun customPreviewMatchesTheFirstOfMultipleDays() {
        val now = start + java.util.concurrent.TimeUnit.HOURS.toMillis(12)
        val days = setOf(2, 5)
        val schedule = compound(FrequencyType.CUSTOM).copy(startDate = now, timeOfDay = "08:00", frequencyDays = days.toList())
        val preview = DoseScheduleGenerator.nextQuickStartTime(now, java.time.LocalTime.of(8, 0), FrequencyType.CUSTOM, days, zone)
        assertEquals(DoseScheduleGenerator.generate(schedule, now, zone).first().scheduledTime, preview)
    }

    @Test
    fun renewalBeyondFirstYearStaysWeeklyAndHasStableIds() {
        val now = LocalDate.of(2028, 1, 1).atStartOfDay(zone).toInstant().toEpochMilli()
        val weekly = compound(FrequencyType.WEEKLY)
        val logs = DoseScheduleGenerator.generate(weekly, now, zone)
        assertTrue(logs.isNotEmpty())
        assertTrue(logs.all { it.scheduledTime >= now })
        assertTrue(logs.all { java.time.Instant.ofEpochMilli(it.scheduledTime).atZone(zone).dayOfWeek == java.time.DayOfWeek.THURSDAY })
        assertEquals(logs.map { it.id }, DoseScheduleGenerator.generate(weekly, now, zone).map { it.id })
    }

    @Test
    fun distantExplicitEndIsBoundedAndCycleDoesNotRestartAtRenewal() {
        val now = start + java.util.concurrent.TimeUnit.DAYS.toMillis(370)
        val cycle = compound(FrequencyType.CYCLE).copy(frequencyDays = listOf(5, 2), endDate = start + java.util.concurrent.TimeUnit.DAYS.toMillis(20_000))
        val logs = DoseScheduleGenerator.generate(cycle, now, zone)
        assertTrue(logs.size <= 365)
        assertTrue(logs.all { ((it.scheduledTime - start) / java.util.concurrent.TimeUnit.DAYS.toMillis(1)) % 7 < 5 })
        val ended = cycle.copy(endDate = now - 1)
        assertTrue(DoseScheduleGenerator.generate(ended, now, zone).isEmpty())
    }

    private fun compound(frequencyType: FrequencyType) = ProtocolCompound(
        id = "compound-id",
        protocolId = "protocol-id",
        peptideId = "peptide-id",
        doseAmount = 250.0,
        doseUnit = DoseUnit.MCG,
        frequencyType = frequencyType,
        frequencyDays = null,
        timeOfDay = "Morning",
        adminRoute = AdminRoute.SUBQ,
        startDate = start,
        endDate = null,
        notes = null
    )
}
