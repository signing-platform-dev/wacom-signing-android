package com.steven.dynamicformdemo.presentation.success

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.steven.dynamicformdemo.data.SubmissionResponse

@Composable
fun SubmissionSuccessScreen(
    response: SubmissionResponse,
    onBackToForms: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Submission Successful",
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = response.message,
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = "Status: ${response.status}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Submission ID:",
                    style = MaterialTheme.typography.titleSmall
                )

                Text(
                    text = response.submissionId,
                    style = MaterialTheme.typography.bodySmall
                )

                Button(
                    onClick = onBackToForms,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Back to Forms")
                }
            }
        }
    }
}