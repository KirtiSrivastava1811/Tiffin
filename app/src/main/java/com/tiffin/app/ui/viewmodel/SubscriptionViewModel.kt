package com.tiffin.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tiffin.app.analytics.Analytics
import com.tiffin.app.analytics.LogcatAnalytics
import com.tiffin.app.data.preferences.SubscriptionRepository
import com.tiffin.app.data.preferences.SubscriptionSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface SubscriptionUiState {
    data object Loading : SubscriptionUiState

    data class Ready(
        val snapshot: SubscriptionSnapshot,
        val isPurchasing: Boolean = false
    ) : SubscriptionUiState

    data class Error(
        val message: String
    ) : SubscriptionUiState
}

class SubscriptionViewModel(
    application: Application
) : AndroidViewModel(application) {
    private val repository = SubscriptionRepository(application)
    private val analytics: Analytics = LogcatAnalytics()
    private val operationMutex = Mutex()
    private var coldLaunchRecordedInProcess = false

    private val _uiState = MutableStateFlow<SubscriptionUiState>(SubscriptionUiState.Loading)
    val uiState: StateFlow<SubscriptionUiState> = _uiState.asStateFlow()

    fun initialize(countColdLaunch: Boolean) {
        viewModelScope.launch {
            operationMutex.withLock {
                val shouldRecordColdLaunch =
                    countColdLaunch && !coldLaunchRecordedInProcess

                runCatching {
                    if (shouldRecordColdLaunch) {
                        repository.recordColdLaunch()
                    } else {
                        repository.readSnapshot()
                    }
                }.onSuccess { snapshot ->
                    if (shouldRecordColdLaunch) {
                        coldLaunchRecordedInProcess = true
                    }
                    _uiState.value = SubscriptionUiState.Ready(snapshot)
                }.onFailure { error ->
                    _uiState.value = SubscriptionUiState.Error(
                        error.message ?: "Unable to load subscription state."
                    )
                }
            }
        }
    }

    fun purchase() {
        viewModelScope.launch {
            operationMutex.withLock {
                val current = (_uiState.value as? SubscriptionUiState.Ready)?.snapshot
                    ?: repository.readSnapshot()

                if (current.isPaid) {
                    _uiState.value = SubscriptionUiState.Ready(current)
                    return@withLock
                }

                _uiState.value = SubscriptionUiState.Ready(
                    snapshot = current,
                    isPurchasing = true
                )

                runCatching { repository.purchase() }
                    .onSuccess { result ->
                        if (result.purchasedNow) {
                            analytics.trackTrialPurchased()
                        }
                        _uiState.value = SubscriptionUiState.Ready(result.snapshot)
                    }.onFailure { error ->
                        _uiState.value = SubscriptionUiState.Error(
                            error.message ?: "Unable to complete purchase."
                        )
                    }
            }
        }
    }
}
