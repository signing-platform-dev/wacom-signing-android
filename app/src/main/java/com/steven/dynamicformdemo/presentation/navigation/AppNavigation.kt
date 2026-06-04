package com.steven.dynamicformdemo.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.steven.dynamicformdemo.presentation.common.ErrorScreen
import com.steven.dynamicformdemo.presentation.common.LoadingScreen
import com.steven.dynamicformdemo.presentation.dynamicform.DynamicFormRoute
import com.steven.dynamicformdemo.presentation.formselection.FormSelectionScreen
import com.steven.dynamicformdemo.presentation.formselection.FormSelectionViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.FORM_SELECTION
    ) {
        composable(AppRoutes.FORM_SELECTION) {
            val viewModel: FormSelectionViewModel = viewModel()
            val uiState = viewModel.uiState

            when {
                uiState.isLoading -> {
                    LoadingScreen()
                }

                uiState.errorMessage != null -> {
                    ErrorScreen(message = uiState.errorMessage)
                }

                else -> {
                    FormSelectionScreen(
                        forms = uiState.forms,
                        onFormSelected = { formItem ->
                            navController.navigate(
                                AppRoutes.dynamicForm(formItem.formId)
                            )
                        }
                    )
                }
            }
        }

        composable(AppRoutes.DYNAMIC_FORM) { backStackEntry ->
            val formId = backStackEntry.arguments?.getString("formId")

            if (formId == null) {
                ErrorScreen(message = "Form ID was missing.")
            } else {
                DynamicFormRoute(
                    formId = formId,
                    onFinished = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}