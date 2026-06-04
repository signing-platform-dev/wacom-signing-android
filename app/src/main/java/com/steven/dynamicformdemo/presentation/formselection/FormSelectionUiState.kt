package com.steven.dynamicformdemo.presentation.formselection

import com.steven.dynamicformdemo.data.FormListItem

data class FormSelectionUiState(
    val forms: List<FormListItem> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)