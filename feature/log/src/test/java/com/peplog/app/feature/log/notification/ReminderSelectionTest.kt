package com.peplog.app.feature.log.notification

import com.peplog.app.core.model.DoseLog
import com.peplog.app.core.model.DoseStatus
import com.peplog.app.core.model.DoseUnit
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderSelectionTest {
    @Test fun includesRecentlyDueAndUpcomingActivePendingDosesOnly() {
        val now = 10_000_000L
        fun dose(id: String, time: Long, compound: String = "active", status: DoseStatus = DoseStatus.PENDING) =
            DoseLog(id, compound, time, null, 1.0, DoseUnit.MG, status, null, null, null, now)
        val candidates = listOf(
            dose("late", now - 60_000), dose("upcoming", now + 60_000),
            dose("too-late", now - REMINDER_WINDOW_MS - 1),
            dose("too-early", now + REMINDER_WINDOW_MS + 1),
            dose("inactive", now, "inactive"), dose("taken", now, status = DoseStatus.TAKEN),
        )
        assertEquals(listOf("late", "upcoming"), selectReminderDoses(candidates, setOf("active"), now).map { it.id })
    }
}
