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

    private fun loadForms() {
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                val forms = RealFormRepository.getForms()

                uiState = uiState.copy(
                    forms = forms,
                    isLoading = false,
                    errorMessage = null
                )
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = "Could not load forms. Please check your connection."
                )
            }
        }
    }
}