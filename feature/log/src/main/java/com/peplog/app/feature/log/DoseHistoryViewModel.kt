package com.peplog.app.feature.log

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.peplog.app.core.model.DoseLog
import com.peplog.app.core.model.repository.LogRepository
import com.peplog.app.core.model.repository.PeptideRepository
import com.peplog.app.core.model.repository.ProtocolRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class DoseHistoryViewModel @Inject constructor(
    private val logRepository: LogRepository,
    protocolRepository: ProtocolRepository,
    peptideRepository: PeptideRepository
) : ViewModel() {

    private val _filterStatus = MutableStateFlow<String?>("All") // "All", "Taken", "Missed"
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery
    val filterStatus: StateFlow<String?> = _filterStatus
    private val _options = MutableStateFlow(HistoryOptions())
    val options: StateFlow<HistoryOptions> = _options

    val uiState: StateFlow<DoseHistoryUiState> = combine(
        combine(_filterStatus, _searchQuery, _options) { status, query, options -> Triple(status, query, options) },
        logRepository.getDoseLogs(0, Long.MAX_VALUE),
        protocolRepository.getAllCompounds(),
        peptideRepository.getAllPeptides()
    ) { filter, logs, compounds, peptides ->
        val (status, query, options) = filter
        val peptideNames = peptides.associateBy { it.id }
        val compoundNames = compounds.associate { compound ->
            compound.id to (peptideNames[compound.peptideId]?.name ?: compound.peptideId)
        }
        val filtered = filterHistory(logs, compoundNames, status, query, System.currentTimeMillis(), options)
        
        // Sort descending by time
        DoseHistoryUiState.Success(
            logs = if (options.oldestFirst) filtered.sortedBy { it.actualTime ?: it.scheduledTime }
                else filtered.sortedByDescending { it.actualTime ?: it.scheduledTime },
            compoundNames = compoundNames
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DoseHistoryUiState.Loading
    )

    private val _editError = MutableStateFlow<String?>(null)
    val editError: StateFlow<String?> = _editError
    private val _savingEdit = MutableStateFlow(false)
    val savingEdit: StateFlow<Boolean> = _savingEdit

    fun clearEditError() { _editError.value = null }

    fun updateRecord(log: DoseLog, timestamp: Long, site: String?, notes: String?, amount: Double, unit: com.peplog.app.core.model.DoseUnit, onSuccess: () -> Unit) {
        if (!_savingEdit.compareAndSet(expect = false, update = true)) return
        _editError.value = null
        viewModelScope.launch {
            try {
                require(log.status == com.peplog.app.core.model.DoseStatus.TAKEN)
                require(timestamp in 0..System.currentTimeMillis())
                require(amount.isFinite() && amount > 0.0 && amount <= 1_000_000.0)
                logRepository.updateDoseLog(log.copy(actualTime = timestamp, injectionSite = site, notes = notes, doseAmount = amount, doseUnit = unit))
                onSuccess()
            } catch (error: Exception) {
                if (error is kotlinx.coroutines.CancellationException) throw error
                _editError.value = "Could not update this record. Please try again."
            } finally {
                _savingEdit.value = false
            }
        }
    }

    fun removeOrUndo(log: DoseLog, delete: Boolean, onSuccess: () -> Unit) {
        if (!_savingEdit.compareAndSet(false, true)) return
        _editError.value = null
        viewModelScope.launch {
            try {
                if (delete) logRepository.deleteDoseLog(log.id)
                else logRepository.updateDoseLog(log.copy(status = com.peplog.app.core.model.DoseStatus.PENDING, actualTime = null, injectionSite = null, injectionSide = null))
                onSuccess()
            } catch (error: Exception) {
                if (error is kotlinx.coroutines.CancellationException) throw error
                _editError.value = error.message ?: "Could not change this record"
            } finally { _savingEdit.value = false }
        }
    }

    fun updateFilter(status: String) {
        _filterStatus.update { status }
    }

    fun updateSearch(query: String) { _searchQuery.value = query }
    fun updatePeriod(days: Int?) { _options.update { it.copy(days = days) } }
    fun toggleSort() { _options.update { it.copy(oldestFirst = !it.oldestFirst) } }
    fun toggleNotesOnly() { _options.update { it.copy(notesOnly = !it.notesOnly) } }
    fun toggleSiteOnly() { _options.update { it.copy(siteOnly = !it.siteOnly) } }
    fun resetFilters() { _filterStatus.value = "All"; _searchQuery.value = ""; _options.value = HistoryOptions() }
}

data class HistoryOptions(val days: Int? = null, val oldestFirst: Boolean = false, val notesOnly: Boolean = false, val siteOnly: Boolean = false)

internal fun filterHistory(
    logs: List<DoseLog>, names: Map<String, String>, status: String?, query: String, now: Long,
    options: HistoryOptions = HistoryOptions(),
): List<DoseLog> {
    val search = query.trim()
    val firstDay = options.days?.let {
        java.time.Instant.ofEpochMilli(now).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            .minusDays((it - 1).toLong()).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
    return logs.filter { log ->
        val statusMatches = when (status) {
            "Taken" -> log.status == com.peplog.app.core.model.DoseStatus.TAKEN
            "Missed" -> log.status == com.peplog.app.core.model.DoseStatus.MISSED ||
                (log.status == com.peplog.app.core.model.DoseStatus.PENDING && log.scheduledTime < now)
            "Skipped" -> log.status == com.peplog.app.core.model.DoseStatus.SKIPPED
            else -> log.status != com.peplog.app.core.model.DoseStatus.PENDING || log.scheduledTime < now
        }
        val recordTime = if (log.status == com.peplog.app.core.model.DoseStatus.TAKEN) log.actualTime ?: log.scheduledTime else log.scheduledTime
        statusMatches && (firstDay == null || recordTime >= firstDay) &&
            (!options.notesOnly || !log.notes.isNullOrBlank()) && (!options.siteOnly || !log.injectionSite.isNullOrBlank()) &&
            (search.isEmpty() || listOfNotNull(names[log.protocolCompoundId], log.injectionSite, log.injectionSide, log.notes)
            .any { it.contains(search, ignoreCase = true) })
    }
}

sealed interface DoseHistoryUiState {
    object Loading : DoseHistoryUiState
    data class Success(
        val logs: List<DoseLog>,
        val compoundNames: Map<String, String>
    ) : DoseHistoryUiState
    data class Error(val message: String) : DoseHistoryUiState
}
