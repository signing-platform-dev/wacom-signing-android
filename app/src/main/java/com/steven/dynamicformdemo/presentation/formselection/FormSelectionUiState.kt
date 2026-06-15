package com.steven.dynamicformdemo.presentation.formselection

import com.steven.dynamicformdemo.data.FormListItem

data class FormSelectionUiState(
    val forms: List<FormListItem> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val showOnlyActive: Boolean = true
) {
    val activeForms: List<FormListItem>
        get() = forms.filter { it.isActive }

    val filteredForms: List<FormListItem>
        get() {
            val sourceForms = if (showOnlyActive) {
                activeForms
            } else {
                forms
            }

            val query = searchQuery.trim()

            if (query.isBlank()) {
                return sourceForms
            }

            return sourceForms.filter { form ->
                form.title.contains(query, ignoreCase = true) ||
                        form.formId.contains(query, ignoreCase = true) ||
                        form.version.toString().contains(query, ignoreCase = true) ||
                        getStatusText(form).contains(query, ignoreCase = true)
            }
        }

    private fun getStatusText(form: FormListItem): String {
        return if (form.isActive) {
            "Active"
        } else {
            "Inactive"
        }
    }
}