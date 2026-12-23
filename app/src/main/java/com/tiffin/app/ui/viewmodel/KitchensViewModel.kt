package com.tiffin.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.tiffin.app.data.model.Kitchen
import com.tiffin.app.data.repository.KitchenRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface KitchensUiState {
    data object Loading : KitchensUiState

    data class Success(
        val kitchens: List<Kitchen>
    ) : KitchensUiState

    data object Empty : KitchensUiState

    data class Error(
        val message: String
    ) : KitchensUiState
}

class KitchensViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {
    private val repository = KitchenRepository(application.assets)

    private val _uiState = MutableStateFlow<KitchensUiState>(KitchensUiState.Loading)
    val uiState: StateFlow<KitchensUiState> = _uiState.asStateFlow()

    val selectedKitchenId: StateFlow<String?> =
        savedStateHandle.getStateFlow(SELECTED_KITCHEN_ID_KEY, null)

    init {
        loadKitchens()
    }

    fun loadKitchens() {
        viewModelScope.launch {
            _uiState.value = KitchensUiState.Loading

            runCatching { repository.loadKitchens() }
                .onSuccess { kitchens ->
                    _uiState.value = if (kitchens.isEmpty()) {
                        KitchensUiState.Empty
                    } else {
                        KitchensUiState.Success(kitchens)
                    }
                }
                .onFailure { error ->
                    _uiState.value = KitchensUiState.Error(
                        message = error.message ?: "Unable to load kitchens."
                    )
                }
        }
    }

    fun selectKitchen(kitchenId: String) {
        savedStateHandle[SELECTED_KITCHEN_ID_KEY] = kitchenId
    }

    fun kitchenById(kitchenId: String?): Kitchen? {
        if (kitchenId == null) return null
        return (uiState.value as? KitchensUiState.Success)
            ?.kitchens
            ?.firstOrNull { it.id == kitchenId }
    }

    private companion object {
        const val SELECTED_KITCHEN_ID_KEY = "selectedKitchenId"
    }
}
