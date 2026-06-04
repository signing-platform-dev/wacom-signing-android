package com.steven.dynamicformdemo.presentation.dynamicform

import com.steven.dynamicformdemo.data.FormDefinition

data class DynamicFormUiState(
    val form: FormDefinition? = null,
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)