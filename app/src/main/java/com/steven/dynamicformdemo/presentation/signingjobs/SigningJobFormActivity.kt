package com.steven.dynamicformdemo.presentation.signingjobs

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.steven.dynamicformdemo.auth.AuthSessionManager
import com.steven.dynamicformdemo.data.FormDefinition
import com.steven.dynamicformdemo.data.FormSubmission
import com.steven.dynamicformdemo.data.RealFormRepository
import com.steven.dynamicformdemo.data.SigningEvidenceAssertionBuilder
import com.steven.dynamicformdemo.data.SigningJobDetails
import com.steven.dynamicformdemo.data.SubmissionResponse
import com.steven.dynamicformdemo.data.UpdateSigningJobStatusRequest
import com.steven.dynamicformdemo.ui.DynamicFormScreen
import com.steven.dynamicformdemo.ui.theme.DynamicFormDemoTheme

class SigningJobFormActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AuthSessionManager.initialize(applicationContext)

        val jobId = intent.getStringExtra(EXTRA_JOB_ID).orEmpty()

        setContent {
            DynamicFormDemoTheme {
                Surface {
                    SigningJobFormRoute(
                        jobId = jobId,
                        onFinished = {
                            finish()
                        },
                        onBack = {
                            finish()
                        }
                    )
                }
            }
        }
    }

    companion object {
        private const val EXTRA_JOB_ID = "job_id"

        fun createIntent(
            context: Context,
            jobId: String
        ): Intent {
            return Intent(context, SigningJobFormActivity::class.java)
                .putExtra(EXTRA_JOB_ID, jobId)
        }
    }
}

private data class SigningJobFormRouteState(
    val isLoading: Boolean = true,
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
    var state by remember {
        mutableStateOf(SigningJobFormRouteState())
    }

    LaunchedEffect(jobId) {
        if (jobId.isBlank()) {
            state = SigningJobFormRouteState(
                isLoading = false,
                errorMessage = "Signing job ID is missing."
            )
            return@LaunchedEffect
        }

        try {
            state = SigningJobFormRouteState(
                isLoading = true
            )

            val loadedJob = RealFormRepository.getSigningJob(jobId)

            if (loadedJob.status.equals("Completed", ignoreCase = true)) {
                state = SigningJobFormRouteState(
                    isLoading = false,
                    errorMessage = "This signing job has already been completed."
                )
                return@LaunchedEffect
            }

            runCatching {
                RealFormRepository.updateSigningJobStatus(
                    jobId = loadedJob.jobId,
                    request = UpdateSigningJobStatusRequest(
                        status = "InProgress"
                    )
                )
            }

            val loadedForm = RealFormRepository.getForm(loadedJob.formId)

            state = SigningJobFormRouteState(
                isLoading = false,
                job = loadedJob.copy(
                    status = "InProgress"
                ),
                form = loadedForm
            )
        } catch (ex: Exception) {
            state = SigningJobFormRouteState(
                isLoading = false,
                errorMessage = ex.message ?: "Could not open signing job."
            )
        }
    }

    if (state.isLoading) {
        SigningJobLoadingScreen()
        return
    }

    if (state.errorMessage.isNotBlank()) {
        SigningJobErrorScreen(
            message = state.errorMessage,
            onBack = onBack
        )
        return
    }

    val currentJob = state.job
    val currentForm = state.form

    if (currentJob == null || currentForm == null) {
        SigningJobErrorScreen(
            message = "Signing job or form could not be loaded.",
            onBack = onBack
        )
        return
    }

    DynamicFormScreen(
        form = currentForm,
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
    try {
        val evidence = submission.evidence
            ?: SigningEvidenceAssertionBuilder.fromAnswers(submission.answers)

        // Freeze the evidence assertion before the repository decides whether
        // this attempt is sent immediately or persisted for offline retry.
        val terminalSubmission = submission.copy(
            jobId = jobId,
            evidence = evidence
        )

        return RealFormRepository.submitSigningJobForm(
            jobId = jobId,
            submission = terminalSubmission
        )
    } catch (ex: Exception) {
        runCatching {
            RealFormRepository.updateSigningJobStatus(
                jobId = jobId,
                request = UpdateSigningJobStatusRequest(
                    status = "Failed",
                    failureReason = ex.message ?: "Submission failed."
                )
            )
        }

        throw ex
    }
}

@Composable
fun SigningJobLoadingScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = "Opening Signing Job",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black
        )

        CircularProgressIndicator()

        Text(
            text = "Loading job details and form definition...",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun SigningJobErrorScreen(
    message: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = "Could Not Open Signing Job",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(16.dp)
            )
        }

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back to Signing Jobs")
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Close")
        }
    }
}
