package com.peplog.app.feature.injection.model

import com.peplog.app.core.model.HealingStatus
import com.peplog.app.core.model.InjectionSiteArea

/**
 * Represents the visual state of a single injection site zone on the body map.
 * Used by the body map Canvas to render color-coded overlays.
 */
data class SiteStatus(
    val area: InjectionSiteArea,
    val lastUsedTimestamp: Long?,
    val usageCount: Int = 0,
    val healingStatus: HealingStatus = HealingStatus.OK,
    val daysSinceLastUse: Int? = null
) {
    /** Display buckets based only on whole days since the last record; not a healing assessment. */
    val readinessLevel: ReadinessLevel
        get() = when {
            daysSinceLastUse == null -> ReadinessLevel.UNUSED
            daysSinceLastUse <= 2 -> ReadinessLevel.RECENT
            daysSinceLastUse <= 7 -> ReadinessLevel.HEALING
            else -> ReadinessLevel.READY
        }
}

enum class ReadinessLevel {
    RECENT,   // Red — within 48h
    HEALING,  // Yellow — 2-7 days
    READY,    // Green — 7+ days
    UNUSED    // Neutral — never used
}
