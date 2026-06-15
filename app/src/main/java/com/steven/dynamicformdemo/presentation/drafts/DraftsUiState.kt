package com.steven.dynamicformdemo.presentation.drafts

import com.steven.dynamicformdemo.data.FormDraftListItem

data class DraftsUiState(
    val drafts: List<FormDraftListItem> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val actionMessage: String? = null,
    val searchQuery: String = ""
) {
    val filteredDrafts: List<FormDraftListItem>
        get() {
            val query = searchQuery.trim()

            if (query.isBlank()) {
                return drafts
            }

            return drafts.filter { draft ->
                draft.draftId.contains(query, ignoreCase = true) ||
                        draft.formId.contains(query, ignoreCase = true) ||
                        draft.formTitle.contains(query, ignoreCase = true) ||
                        draft.sourceType.contains(query, ignoreCase = true) ||
                        draft.jobId.orEmpty().contains(query, ignoreCase = true)
            }
        }

    val draftCount: Int
        get() = drafts.size

    val formDraftCount: Int
        get() = drafts.count { draft ->
            draft.sourceType.equals("Form", ignoreCase = true)
        }

    val jobDraftCount: Int
        get() = drafts.count { draft ->
            draft.sourceType.equals("SigningJob", ignoreCase = true)
        }
}