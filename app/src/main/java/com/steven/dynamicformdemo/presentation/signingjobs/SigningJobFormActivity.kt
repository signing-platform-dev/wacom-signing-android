package com.steven.dynamicformdemo.presentation.signingjobs

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.steven.dynamicformdemo.auth.AuthSessionManager
import com.steven.dynamicformdemo.data.FormDefinition
import com.steven.dynamicformdemo.data.FormSubmission
import com.steven.dynamicformdemo.data.RealFormRepository
import com.steven.dynamicformdemo.data.SigningJobDetails
import com.steven.dynamicformdemo.data.SubmissionResponse
import com.steven.dynamicformdemo.data.UpdateSigningJobStatusRequest
import com.steven.dynamicformdemo.presentation.common.SigningAdaptiveScrollableScreen
import com.steven.dynamicformdemo.ui.DynamicFormScreen
import com.steven.dynamicformdemo.ui.theme.DynamicFormDemoTheme

class SigningJobFormActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AuthSessionManager.initialize(applicationContext)
        RealFormRepository.initialize(applicationContext)

        val jobId = intent.getStringExtra(EXTRA_JOB_ID).orEmpty()
        setContent {
            DynamicFormDemoTheme {
                Surface {
                    SigningJobFormRoute(
                        jobId = jobId,
                        onFinished = { finish() },
                        onBack = { finish() }
                    )
                }
            }
        }
    }

    companion object {
        private const val EXTRA_JOB_ID = "job_id"
        fun createIntent(context: Context, jobId: String): Intent =
            Intent(context, SigningJobFormActivity::class.java).putExtra(EXTRA_JOB_ID, jobId)
    }
}

private data class SigningJobFormRouteState(
    val isLoading: Boolean = true,
    val errorTitle: String = "",
    val errorMessage: String = "",
    val job: SigningJobDetails? = null,
    val form: FormDefinition? = null
)

@Composable
fun SigningJobFormRoute(
    jobId: String,
    onFinished: () -> Unit,
    onBack: () -> Unit
) {
    var state by remember { mutableStateOf(SigningJobFormRouteState()) }

    LaunchedEffect(jobId) {
        if (jobId.isBlank()) {
            state = SigningJobFormRouteState(
                isLoading = false,
                errorTitle = "Signing Request Missing",
                errorMessage = "Signing request ID is missing."
            )
            return@LaunchedEffect
        }

        try {
            state = SigningJobFormRouteState(isLoading = true)
            var loadedJob = RealFormRepository.getSigningJob(jobId)
            val canonicalStatus = canonicalOpenableStatus(loadedJob.status)

            if (canonicalStatus == null) {
                state = SigningJobFormRouteState(
                    isLoading = false,
                    errorTitle = "Signing Request Is Not Openable",
                    errorMessage = terminalOrUnknownMessage(loadedJob.status)
                )
                return@LaunchedEffect
            }

            if (canonicalStatus == "Pending") {
                // Do not locally pretend pickup succeeded. The authoritative
                // server transition must succeed before the form is opened.
                RealFormRepository.updateSigningJobStatus(
                    jobId = loadedJob.jobId,
                    request = UpdateSigningJobStatusRequest(status = "InProgress")
                )
                loadedJob = RealFormRepository.getSigningJob(jobId)
                if (!loadedJob.status.equals("InProgress", ignoreCase = true)) {
                    state = SigningJobFormRouteState(
                        isLoading = false,
                        errorTitle = "Request State Changed",
                        errorMessage = "The server did not confirm In Progress. Return to the request list and refresh before continuing."
                    )
                    return@LaunchedEffect
                }
            }

            val loadedForm = RealFormRepository.getForm(loadedJob.formId)
            state = SigningJobFormRouteState(
                isLoading = false,
                job = loadedJob,
                form = loadedForm
            )
        } catch (ex: Exception) {
            state = SigningJobFormRouteState(
                isLoading = false,
                errorTitle = "Could Not Open Signing Request",
                errorMessage = ex.message ?: "The request could not be loaded or safely claimed. Refresh the request list before trying again."
            )
        }
    }

    if (state.isLoading) {
        SigningJobLoadingScreen()
        return
    }

    if (state.errorMessage.isNotBlank()) {
        SigningJobErrorScreen(
            title = state.errorTitle.ifBlank { "Could Not Open Signing Request" },
            message = state.errorMessage,
            onBack = onBack
        )
        return
    }

    val currentJob = state.job
    val currentForm = state.form
    if (currentJob == null || currentForm == null) {
        SigningJobErrorScreen(
            title = "Signing Request Unavailable",
            message = "The signing request or its form definition could not be loaded.",
            onBack = onBack
        )
        return
    }

    val signerName = currentJob.customerName?.trim().orEmpty()
    val semanticPrefillAnswers = remember(currentForm, signerName) {
        if (signerName.isBlank()) {
            emptyMap()
        } else {
            currentForm.fields
                .filter { field -> field.prefillSource == "signer.name" }
                .associate { field -> field.id to signerName }
        }
    }

    DynamicFormScreen(
        form = currentForm,
        initialAnswers = semanticPrefillAnswers,
        draftJobId = currentJob.jobId,
        draftSourceType = "SigningJob",
        onSubmit = { submission ->
            submitSigningJobForm(
                jobId = currentJob.jobId,
                submission = submission
            )
        },
        onFinished = onFinished,
        onBack = onBack
    )
}

private suspend fun submitSigningJobForm(
    jobId: String,
    submission: FormSubmission
): SubmissionResponse {
    // A network/transport exception is not proof that the authoritative
    // signing request failed. The repository submission/offline path owns
    // retry/unknown-outcome handling; this UI must not invent a terminal
    // Failed transition merely because the client call threw.
    return RealFormRepository.submitSigningJobForm(
        jobId = jobId,
        submission = submission.copy(jobId = jobId)
    )
}

private fun canonicalOpenableStatus(status: String): String? {
    return when {
        status.equals("Pending", ignoreCase = true) -> "Pending"
        status.equals("InProgress", ignoreCase = true) -> "InProgress"
        else -> null
    }
}

private fun terminalOrUnknownMessage(status: String): String {
    return when {
        status.equals("Completed", ignoreCase = true) ->
            "This request is Completed. Terminal server records are not reopened."
        status.equals("Failed", ignoreCase = true) ->
            "This request is Failed. A new traceable request is required instead of retrying the terminal record."
        status.equals("Cancelled", ignoreCase = true) ->
            "This request is Cancelled. Terminal server records are not reopened."
        else ->
            "Server status '$status' is not part of the reviewed openable workflow states. Return to the list and refresh before continuing."
    }
}

@Composable
fun SigningJobLoadingScreen() {
    SigningAdaptiveScrollableScreen(contentAlignment = Alignment.Center) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Text("Opening Signing Request", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                Text("Checking the authoritative request state and loading the assigned form.", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun SigningJobErrorScreen(
    title: String,
    message: String,
    onBack: () -> Unit
) {
    SigningAdaptiveScrollableScreen(contentAlignment = Alignment.Center) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onErrorContainer)
                Text(message, color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }

        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back to Signing Requests")
        }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Close")
        }
    }
}
