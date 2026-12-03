package com.peplog.app.feature.protocol

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.peplog.app.core.model.ProtocolWithCompounds
import com.peplog.app.core.model.repository.PeptideRepository
import com.peplog.app.core.model.repository.ProtocolRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProtocolDetailViewModel @Inject constructor(
    private val protocolRepository: ProtocolRepository,
    peptideRepository: PeptideRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val protocolId: String = checkNotNull(savedStateHandle["protocolId"])
    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError
    fun clearActionError() { _actionError.value = null }

    val uiState: StateFlow<ProtocolDetailUiState> = combine(
        protocolRepository.getProtocolById(protocolId),
        peptideRepository.getAllPeptides()
    ) { protocolWithCompounds, peptides ->
            if (protocolWithCompounds == null) {
                ProtocolDetailUiState.Error("Protocol not found")
            } else {
                ProtocolDetailUiState.Success(
                    protocolWithCompounds = protocolWithCompounds,
                    peptideNames = peptides.associate { it.id to it.name }
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ProtocolDetailUiState.Loading
        )

    fun deleteCompound(compoundId: String) {
        viewModelScope.launch {
            try {
                protocolRepository.deleteCompound(compoundId)
            } catch (error: Exception) {
                if (error is kotlinx.coroutines.CancellationException) throw error
                _actionError.value = "Could not update this plan. Check available storage and try again."
            }
        }
    }
}

sealed interface ProtocolDetailUiState {
    object Loading : ProtocolDetailUiState
    data class Success(
        val protocolWithCompounds: ProtocolWithCompounds,
        val peptideNames: Map<String, String>
    ) : ProtocolDetailUiState
    data class Error(val message: String) : ProtocolDetailUiState
}
