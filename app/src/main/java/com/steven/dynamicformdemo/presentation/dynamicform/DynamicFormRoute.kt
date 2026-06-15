package com.steven.dynamicformdemo.presentation.dynamicform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.steven.dynamicformdemo.presentation.common.ErrorScreen
import com.steven.dynamicformdemo.presentation.common.LoadingScreen
import com.steven.dynamicformdemo.ui.DynamicFormScreen

@Composable
fun DynamicFormRoute(
    formId: String,
    onFinished: () -> Unit,
    onBack: () -> Unit,
    viewModel: DynamicFormViewModel = viewModel()
) {
    val uiState = viewModel.uiState

    LaunchedEffect(formId) {
        viewModel.loadForm(formId)
    }

    when {
        uiState.isLoading -> {
            LoadingScreen()
        }

        uiState.errorMessage != null -> {
            ErrorScreen(message = uiState.errorMessage)
        }

        uiState.form != null -> {
            DynamicFormScreen(
                form = uiState.form,
                onSubmit = { submission ->
                    viewModel.submitForm(submission)
                },
                onFinished = onFinished,
                onBack = onBack
            )
        }
    }
}