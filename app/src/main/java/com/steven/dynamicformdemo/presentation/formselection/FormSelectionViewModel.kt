package com.steven.dynamicformdemo.presentation.formselection

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.steven.dynamicformdemo.data.RealFormRepository
import kotlinx.coroutines.launch

class FormSelectionViewModel : ViewModel() {

    var uiState by mutableStateOf(FormSelectionUiState())
        private set

    init {
        loadForms()
    }

    fun loadForms() {
        viewModelScope.launch {
            try {
                uiState = uiState.copy(
                    isLoading = true,
                    errorMessage = null
                )

                val forms = RealFormRepository.getForms()

                uiState = uiState.copy(
                    isLoading = false,
                    forms = forms,
                    errorMessage = null
                )
            } catch (ex: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = ex.message ?: "Could not load forms."
                )
            }
        }
    }

    fun updateSearchQuery(value: String) {
        uiState = uiState.copy(
            searchQuery = value
        )
    }

    fun updateShowOnlyActive(value: Boolean) {
        uiState = uiState.copy(
            showOnlyActive = value
        )
    }
}