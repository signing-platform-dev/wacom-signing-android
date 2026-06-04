package com.steven.dynamicformdemo.presentation.formselection

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.steven.dynamicformdemo.data.FormListItem
import com.steven.dynamicformdemo.presentation.common.AppCard
import com.steven.dynamicformdemo.presentation.common.AppScreenHeader
import com.steven.dynamicformdemo.presentation.common.PrimaryFullWidthButton

@Composable
fun FormSelectionScreen(
    forms: List<FormListItem>,
    onFormSelected: (FormListItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        AppScreenHeader(
            title = "Dynamic Forms",
            subtitle = "Select a form to begin a signing session."
        )

        if (forms.isEmpty()) {
            AppCard {
                Text(
                    text = "No forms available",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "There are currently no active forms from the server.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        forms.forEach { form ->
            FormListCard(
                form = form,
                onOpenForm = {
                    onFormSelected(form)
                }
            )
        }
    }
}

@Composable
fun FormListCard(
    form: FormListItem,
    onOpenForm: () -> Unit
) {
    AppCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = form.title,
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = "Form ID: ${form.formId}",
            style = MaterialTheme.typography.bodySmall
        )

        Text(
            text = "Version ${form.version}",
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = if (form.isActive) "Status: Active" else "Status: Inactive",
            style = MaterialTheme.typography.bodyMedium
        )

        PrimaryFullWidthButton(
            text = "Open Form",
            enabled = form.isActive,
            onClick = onOpenForm
        )
    }
}