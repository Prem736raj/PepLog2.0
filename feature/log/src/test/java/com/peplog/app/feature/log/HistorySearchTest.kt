package com.peplog.app.feature.log

import com.peplog.app.core.model.DoseLog
import com.peplog.app.core.model.DoseStatus
import com.peplog.app.core.model.DoseUnit
import org.junit.Assert.assertEquals
import org.junit.Test

class HistorySearchTest {
    private val now = 10_000L
    private fun record(id: String, time: Long, status: DoseStatus, name: String = "a", site: String? = null, notes: String? = null) =
        DoseLog(id, name, time, if (status == DoseStatus.TAKEN) time else null, 1.0, DoseUnit.MG, status, site, null, notes, time)
    private val records = listOf(
        record("taken", 1_000L, DoseStatus.TAKEN, site = "Left arm", notes = "Morning note"),
        record("missed", 2_000L, DoseStatus.PENDING, name = "b"),
        record("future", 20_000L, DoseStatus.PENDING, site = "Left arm"),
    )
    private val names = mapOf("a" to "Example", "b" to "Another")

    @Test fun matchesNamesSitesAndNotesIgnoringCase() {
        listOf("EXAMPLE", "left", "morning").forEach { query ->
            assertEquals(listOf("taken"), filterHistory(records, names, "All", query, now).map { it.id })
        }
    }

    @Test fun combinesStatusAndSearchWithoutShowingFuturePendingDoses() {
        assertEquals(listOf("missed"), filterHistory(records, names, "Missed", "another", now).map { it.id })
        assertEquals(emptyList<String>(), filterHistory(records, names, "Missed", "left", now).map { it.id })
        assertEquals(listOf("taken", "missed"), filterHistory(records, names, "All", "", now).map { it.id })
    }

    @Test fun filtersNotesAndSiteIndependently() {
        assertEquals(listOf("taken"), filterHistory(records, names, "All", "", now, HistoryOptions(notesOnly = true)).map { it.id })
        assertEquals(listOf("taken"), filterHistory(records, names, "All", "", now, HistoryOptions(siteOnly = true)).map { it.id })
        assertEquals(emptyList<String>(), filterHistory(records, names, "Missed", "", now, HistoryOptions(siteOnly = true)).map { it.id })
    }

    @Test fun dateRangeUsesActualDateForTakenRecords() {
        val zone = java.time.ZoneId.systemDefault()
        val today = java.time.LocalDate.of(2026, 11, 30)
        val current = today.atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
        val within = today.minusDays(6).atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
        val outside = today.minusDays(7).atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
        val adjusted = record("adjusted", outside, DoseStatus.TAKEN).copy(actualTime = within)
        val tooOld = record("old", outside, DoseStatus.TAKEN)
        assertEquals(listOf("adjusted"), filterHistory(listOf(adjusted, tooOld), names, "All", "", current, HistoryOptions(days = 7)).map { it.id })
    }

    @Test fun skippedIsSeparateFromMissed() {
        val skipped = record("skipped", 1000L, DoseStatus.SKIPPED)
        assertEquals(listOf("skipped"), filterHistory(records + skipped, names, "Skipped", "", now).map { it.id })
        assertEquals(listOf("missed"), filterHistory(records + skipped, names, "Missed", "", now).map { it.id })
    }
}
