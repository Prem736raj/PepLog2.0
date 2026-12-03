package com.peplog.app.feature.injection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.peplog.app.core.model.HealingStatus
import com.peplog.app.core.model.InjectionSiteArea
import com.peplog.app.core.model.InjectionSiteLog
import com.peplog.app.core.model.repository.LogRepository
import com.peplog.app.feature.injection.model.ReadinessLevel
import com.peplog.app.feature.injection.model.SiteStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class InjectionTrackerViewModel @Inject constructor(
    private val logRepository: LogRepository
) : ViewModel() {

    // UI state controls
    private val _selectedSite = MutableStateFlow<InjectionSiteArea?>(null)
    val selectedSite: StateFlow<InjectionSiteArea?> = _selectedSite

    private val _isShowingFront = MutableStateFlow(true)
    val isShowingFront: StateFlow<Boolean> = _isShowingFront

    private val _showLogDialog = MutableStateFlow(false)
    val showLogDialog: StateFlow<Boolean> = _showLogDialog

    // Load all injection site logs (last 90 days for status calculation)
    private val ninetyDaysAgo = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(90)

    val uiState: StateFlow<InjectionTrackerUiState> = combine(
        logRepository.getInjectionSiteLogs(),
        logRepository.getRecentInjectionSiteLogs(ninetyDaysAgo),
        _selectedSite
    ) { allLogs, recentLogs, selected ->
        val now = System.currentTimeMillis()

        // Keep older records visible too; a 90-day filter must not label a previously used site unused.
        val siteStatuses = buildSiteStatusMap(allLogs, now)

        // Selected site detail
        val selectedDetail = selected?.let { area ->
            val areaLogs = allLogs.filter { it.bodyArea == area.name }
            SelectedSiteDetail(
                area = area,
                status = siteStatuses[area],
                recentLogs = areaLogs.take(10),
                totalUsageCount = areaLogs.size
            )
        }

        InjectionTrackerUiState.Success(
            siteStatuses = siteStatuses,
            selectedDetail = selectedDetail,
            totalInjections = allLogs.size,
            recentInjections = recentLogs.filter {
                it.timestamp >= now - TimeUnit.DAYS.toMillis(7)
            }.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = InjectionTrackerUiState.Loading
    )

    fun selectSite(area: InjectionSiteArea) {
        _selectedSite.update { if (it == area) null else area }
    }

    fun clearSelection() {
        _selectedSite.update { null }
    }

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError
    private val savingAction = MutableStateFlow(false)
    fun clearActionError() { _actionError.value = null }

    private fun changeSite(action: suspend () -> Unit) {
        if (!savingAction.compareAndSet(false, true)) return
        _actionError.value = null
        viewModelScope.launch {
            try { action() }
            catch (error: Exception) {
                if (error is kotlinx.coroutines.CancellationException) throw error
                _actionError.value = "Could not save the site record. Check available storage and try again."
            } finally { savingAction.value = false }
        }
    }

    fun toggleBodyView() {
        _isShowingFront.update { !it }
        _selectedSite.update { null } // Clear selection on view toggle
    }

    fun showLogDialog() {
        _showLogDialog.update { true }
    }

    fun hideLogDialog() {
        _showLogDialog.update { false }
    }

    fun logInjectionSite(
        painLevel: Int,
        healingStatus: HealingStatus,
        reactionNotes: String?,
        doseLogId: String? = null
    ) {
        val site = _selectedSite.value ?: return
        changeSite {
            val siteLog = InjectionSiteLog(
                id = UUID.randomUUID().toString(),
                doseLogId = doseLogId,
                bodyArea = site.name,
                painLevel = painLevel,
                reactionNotes = reactionNotes?.takeIf { it.isNotBlank() },
                healingStatus = healingStatus,
                timestamp = System.currentTimeMillis()
            )
            logRepository.insertSiteLog(siteLog)
            _showLogDialog.update { false }
        }
    }

    fun updateHealingStatus(logId: String, newStatus: HealingStatus) {
        changeSite {
            // Read one snapshot. Collecting this hot database flow here would keep
            // the coroutine alive forever and re-run the update on every emission.
            val existing = logRepository.getInjectionSiteLogs().first()
                .firstOrNull { it.id == logId }
            if (existing != null) {
                logRepository.updateSiteLog(existing.copy(healingStatus = newStatus))
            }
        }
    }

    /**
     * Builds a map of InjectionSiteArea → SiteStatus from recorded history.
     */
    private fun buildSiteStatusMap(
        recentLogs: List<InjectionSiteLog>,
        now: Long
    ): Map<InjectionSiteArea, SiteStatus> {
        val statusMap = mutableMapOf<InjectionSiteArea, SiteStatus>()

        // Group logs by body area
        val grouped = recentLogs.groupBy { it.bodyArea }

        InjectionSiteArea.entries.forEach { area ->
            val areaLogs = grouped[area.name] ?: emptyList()
            val latestLog = areaLogs.maxByOrNull { it.timestamp }

            val daysSinceLastUse = latestLog?.let {
                TimeUnit.MILLISECONDS.toDays(now - it.timestamp).toInt().coerceAtLeast(0)
            }

            val latestHealingStatus = latestLog?.healingStatus ?: HealingStatus.OK

            statusMap[area] = SiteStatus(
                area = area,
                lastUsedTimestamp = latestLog?.timestamp,
                usageCount = areaLogs.size,
                healingStatus = latestHealingStatus,
                daysSinceLastUse = daysSinceLastUse
            )
        }

        return statusMap
    }
}

sealed interface InjectionTrackerUiState {
    data object Loading : InjectionTrackerUiState
    data class Success(
        val siteStatuses: Map<InjectionSiteArea, SiteStatus>,
        val selectedDetail: SelectedSiteDetail?,
        val totalInjections: Int,
        val recentInjections: Int
    ) : InjectionTrackerUiState
}

data class SelectedSiteDetail(
    val area: InjectionSiteArea,
    val status: SiteStatus?,
    val recentLogs: List<InjectionSiteLog>,
    val totalUsageCount: Int
)
