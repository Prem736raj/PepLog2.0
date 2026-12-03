package com.peplog.app.core.model.scheduling

import com.peplog.app.core.model.DoseLog
import com.peplog.app.core.model.DoseStatus
import com.peplog.app.core.model.FrequencyType
import com.peplog.app.core.model.ProtocolCompound
import com.peplog.app.core.model.TitrationStep
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit
import java.util.UUID

/** Creates a finite, timezone-aware set of pending dose rows for a new compound. */
object DoseScheduleGenerator {
    /** Keep enough future rows for normal use without creating an unbounded database. */
    const val HORIZON_DAYS = 365L

    fun nextQuickStartTime(
        now: Long,
        time: LocalTime,
        frequency: FrequencyType,
        weekdays: Set<Int>,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long? {
        if (frequency != FrequencyType.DAILY && frequency != FrequencyType.CUSTOM) return null
        if (frequency == FrequencyType.CUSTOM && (weekdays.isEmpty() || weekdays.any { it !in 1..7 })) return null
        val current = Instant.ofEpochMilli(now).atZone(zoneId)
        return (0L..7L).asSequence()
            .map { current.toLocalDate().plusDays(it).atTime(time).atZone(zoneId) }
            .firstOrNull { candidate ->
                candidate.toInstant().toEpochMilli() >= now &&
                    (frequency == FrequencyType.DAILY || (candidate.dayOfWeek.value % 7) + 1 in weekdays)
            }?.toInstant()?.toEpochMilli()
    }

    fun generate(
        compound: ProtocolCompound,
        now: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
        fromTime: Long = now,
    ): List<DoseLog> {
        val start = compound.startDate ?: now
        val firstDate = Instant.ofEpochMilli(start).atZone(zoneId).toLocalDate()
        val rangeStart = maxOf(start, fromTime)
        val rangeFirstDate = Instant.ofEpochMilli(rangeStart).atZone(zoneId).toLocalDate()
        val horizonEnd = rangeFirstDate.plusDays(HORIZON_DAYS - 1).atTime(LocalTime.MAX)
            .atZone(zoneId).toInstant().toEpochMilli()
        val end = minOf(compound.endDate ?: horizonEnd, horizonEnd)
        val lastDate = Instant.ofEpochMilli(end).atZone(zoneId).toLocalDate()
        val time = parseTimeOfDay(compound.timeOfDay)

        return generateSequence(rangeFirstDate) { it.plusDays(1) }
            .takeWhile { it <= lastDate }
            .mapIndexedNotNull { dayIndex, date ->
                if (!isScheduled(compound, date, firstDate, ChronoUnit.DAYS.between(firstDate, date).toInt())) return@mapIndexedNotNull null
                val scheduled = ZonedDateTime.of(date, time, zoneId).toInstant().toEpochMilli()
                if (scheduled < rangeStart || scheduled > end) return@mapIndexedNotNull null
                DoseLog(
                    id = UUID.nameUUIDFromBytes("${compound.id}:$scheduled".toByteArray(Charsets.UTF_8)).toString(),
                    protocolCompoundId = compound.id,
                    scheduledTime = scheduled,
                    actualTime = null,
                    doseAmount = doseAmountForDate(compound, firstDate, date),
                    doseUnit = compound.doseUnit,
                    status = DoseStatus.PENDING,
                    injectionSite = null,
                    injectionSide = null,
                    notes = compound.notes,
                    createdAt = now
                )
            }
            .toList()
    }

    private fun isScheduled(
        compound: ProtocolCompound,
        date: LocalDate,
        firstDate: LocalDate,
        dayIndex: Int
    ): Boolean = when (compound.frequencyType) {
        FrequencyType.DAILY -> true
        FrequencyType.WEEKLY -> date.dayOfWeek == firstDate.dayOfWeek
        FrequencyType.CUSTOM -> {
            // The stored convention is Sunday=1, Monday=2, ..., Saturday=7.
            val sundayBasedDay = (date.dayOfWeek.value % 7) + 1
            compound.frequencyDays.orEmpty().contains(sundayBasedDay)
        }
        FrequencyType.CYCLE -> {
            val onDays = compound.frequencyDays?.getOrNull(0)?.coerceAtLeast(1) ?: 5
            val offDays = compound.frequencyDays?.getOrNull(1)?.coerceAtLeast(0) ?: 2
            dayIndex % (onDays + offDays) < onDays
        }
    }

    private fun doseAmountForDate(
        compound: ProtocolCompound,
        firstDate: LocalDate,
        date: LocalDate
    ): Double {
        if (!compound.titrationEnabled) return compound.doseAmount
        val week = (ChronoUnit.DAYS.between(firstDate, date) / 7L).toInt() + 1
        return compound.titrationSchedule
            .orEmpty()
            .asSequence()
            .filter { it.week <= week && it.doseAmount.isFinite() && it.doseAmount > 0.0 }
            .maxByOrNull(TitrationStep::week)
            ?.doseAmount
            ?: compound.doseAmount
    }

    private fun parseTimeOfDay(value: String): LocalTime {
        return when (value.trim().lowercase()) {
            "morning" -> LocalTime.of(8, 0)
            "afternoon" -> LocalTime.of(13, 0)
            "evening" -> LocalTime.of(18, 0)
            "night", "bedtime" -> LocalTime.of(22, 0)
            else -> try {
                LocalTime.parse(value)
            } catch (_: DateTimeParseException) {
                LocalTime.of(8, 0)
            }
        }
    }
}
