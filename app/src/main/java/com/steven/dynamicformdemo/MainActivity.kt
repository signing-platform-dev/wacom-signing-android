package com.steven.dynamicformdemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.steven.dynamicformdemo.data.FormDefinition
import com.steven.dynamicformdemo.data.FormListItem
import com.steven.dynamicformdemo.data.RealFormRepository
import com.steven.dynamicformdemo.ui.DynamicFormScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val coroutineScope = rememberCoroutineScope()

            var forms by remember {
                mutableStateOf<List<FormListItem>>(emptyList())
            }

            var selectedForm by remember {
                mutableStateOf<FormDefinition?>(null)
            }

            var isLoadingForms by remember {
                mutableStateOf(true)
            }

            var isLoadingSelectedForm by remember {
                mutableStateOf(false)
            }

            var errorMessage by remember {
                mutableStateOf<String?>(null)
            }

            LaunchedEffect(Unit) {
                try {
                    forms = RealFormRepository.getForms()
                } catch (e: Exception) {
                    errorMessage = "Could not load forms: ${e.message}"
                } finally {
                    isLoadingForms = false
                }
            }

            when {
                selectedForm != null -> {
                    DynamicFormScreen(
                        form = selectedForm!!,
                        onSubmit = { submission ->
                            RealFormRepository.submitForm(submission)
                        }
                    )
                }

                isLoadingForms || isLoadingSelectedForm -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                errorMessage != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = errorMessage!!,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                else -> {
                    FormSelectionScreen(
                        forms = forms,
                        onFormSelected = { formItem ->
                            coroutineScope.launch {
                                try {
                                    isLoadingSelectedForm = true
                                    errorMessage = null

                                    selectedForm = RealFormRepository.getForm(formItem.formId)
                                } catch (e: Exception) {
                                    errorMessage = "Could not load selected form: ${e.message}"
                                } finally {
                                    isLoadingSelectedForm = false
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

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
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Available Forms",
            style = MaterialTheme.typography.headlineSmall
        )

        if (forms.isEmpty()) {
            Text("No forms available.")
        }

        forms.forEach { form ->
            Button(
                onClick = {
                    onFormSelected(form)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("${form.title} - Version ${form.version}")
            }
        }
    }
}