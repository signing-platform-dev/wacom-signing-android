package com.steven.dynamicformdemo.presentation.drafts

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.steven.dynamicformdemo.data.DraftRepository
import kotlinx.coroutines.launch

class DraftsViewModel : ViewModel() {

    var uiState by mutableStateOf(DraftsUiState())
        private set

    init {
        loadDrafts()
    }

    fun loadDrafts() {
        viewModelScope.launch {
            try {
                uiState = uiState.copy(
                    isLoading = true,
                    errorMessage = null
                )

                val drafts = DraftRepository.getDrafts()

                uiState = uiState.copy(
                    drafts = drafts,
                    isLoading = false,
                    errorMessage = null
                )
            } catch (ex: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = ex.message ?: "Could not load drafts."
                )
            }
        }
    }

    fun updateSearchQuery(
        value: String
    ) {
        uiState = uiState.copy(
            searchQuery = value
        )
    }

    fun deleteDraft(
        draftId: String
    ) {
        viewModelScope.launch {
            try {
                val deletedCount = DraftRepository.deleteDraft(draftId)
                val drafts = DraftRepository.getDrafts()

                uiState = uiState.copy(
                    drafts = drafts,
                    errorMessage = null,
                    actionMessage = if (deletedCount > 0) {
                        "Draft deleted."
                    } else {
                        "Draft was not found."
                    }
                )
            } catch (ex: Exception) {
                uiState = uiState.copy(
                    errorMessage = ex.message ?: "Could not delete draft."
                )
            }
        }
    }

    fun clearActionMessage() {
        uiState = uiState.copy(
            actionMessage = null
        )
    }
}