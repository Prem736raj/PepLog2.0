package com.peplog.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.peplog.app.core.datastore.UserPreferencesDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppLockViewModel @Inject constructor(
    private val userPreferences: UserPreferencesDataSource,
) : ViewModel() {
    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError
    fun clearActionError() { _actionError.value = null }
    val isAppLockEnabled: StateFlow<Boolean> = userPreferences.isAppLockEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false,
        )

    fun setAppLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            try {
                userPreferences.setAppLockEnabled(enabled)
            } catch (error: Exception) {
                if (error is kotlinx.coroutines.CancellationException) throw error
                _actionError.value = "Could not save the app lock setting. Check available storage and try again."
            }
        }
    }
}
