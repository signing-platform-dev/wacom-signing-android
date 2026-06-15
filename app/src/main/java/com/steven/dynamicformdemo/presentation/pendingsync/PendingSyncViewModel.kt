package com.steven.dynamicformdemo.presentation.pendingsync

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.steven.dynamicformdemo.data.OfflineSyncSummary
import com.steven.dynamicformdemo.data.RealFormRepository
import kotlinx.coroutines.launch

class PendingSyncViewModel : ViewModel() {

    var uiState by mutableStateOf(PendingSyncUiState())
        private set

    init {
        loadPendingSubmissions()
    }

    fun loadPendingSubmissions() {
        viewModelScope.launch {
            try {
                uiState = uiState.copy(
                    isLoading = true,
                    errorMessage = null
                )

                val submissions = RealFormRepository.getPendingSubmissions()

                uiState = uiState.copy(
                    submissions = submissions,
                    isLoading = false,
                    errorMessage = null
                )
            } catch (ex: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = ex.message ?: "Could not load pending sync items."
                )
            }
        }
    }

    fun syncNow() {
        if (uiState.isSyncing) {
            return
        }

        viewModelScope.launch {
            try {
                uiState = uiState.copy(
                    isSyncing = true,
                    errorMessage = null,
                    syncMessage = null
                )

                val summary = RealFormRepository.syncPendingSubmissions()
                val submissions = RealFormRepository.getPendingSubmissions()

                uiState = uiState.copy(
                    submissions = submissions,
                    isLoading = false,
                    isSyncing = false,
                    errorMessage = null,
                    syncMessage = summary.toMessage()
                )
            } catch (ex: Exception) {
                uiState = uiState.copy(
                    isSyncing = false,
                    errorMessage = ex.message ?: "Sync failed. Please try again."
                )
            }
        }
    }

    fun clearSyncedItems() {
        if (uiState.isSyncing) {
            return
        }

        viewModelScope.launch {
            try {
                val deletedCount = RealFormRepository.clearSyncedSubmissions()
                val submissions = RealFormRepository.getPendingSubmissions()

                uiState = uiState.copy(
                    submissions = submissions,
                    errorMessage = null,
                    syncMessage = "Cleared $deletedCount synced item(s)."
                )
            } catch (ex: Exception) {
                uiState = uiState.copy(
                    errorMessage = ex.message ?: "Could not clear synced items."
                )
            }
        }
    }

    fun updateSearchQuery(value: String) {
        uiState = uiState.copy(
            searchQuery = value
        )
    }

    fun updateShowWaitingOnly(value: Boolean) {
        uiState = uiState.copy(
            showWaitingOnly = value
        )
    }

    private fun OfflineSyncSummary.toMessage(): String {
        if (totalAttempted == 0) {
            return "There are no offline submissions waiting for sync."
        }

        return "Sync finished. Attempted: $totalAttempted. Synced: $syncedCount. Failed: $failedCount. Still waiting: $remainingWaitingCount."
    }
}