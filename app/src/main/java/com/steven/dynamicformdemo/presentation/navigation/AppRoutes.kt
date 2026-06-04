package com.steven.dynamicformdemo.presentation.navigation

object AppRoutes {
    const val FORM_SELECTION = "form-selection"
    const val DYNAMIC_FORM = "dynamic-form/{formId}"

    fun dynamicForm(formId: String): String {
        return "dynamic-form/$formId"
    }
}