package com.steven.dynamicformdemo

import com.steven.dynamicformdemo.data.FormSubmission
import com.steven.dynamicformdemo.data.PendingSubmissionLocalMapper.toFormSubmission
import com.steven.dynamicformdemo.data.PendingSubmissionLocalMapper.toPendingSubmissionEntity
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class SubmissionDeliveryIdentityTest {

    @Test
    fun newSubmissionGetsStableUuidBeforeNetworkDelivery() {
        val submission = FormSubmission(
            formId = "employee-intake",
            formVersion = 1,
            answers = mapOf("name" to "Peace Gbemu")
        )

        assertNotNull(UUID.fromString(submission.clientSubmissionId))
    }

    @Test
    fun separateLogicalSubmissionsGetDifferentClientIds() {
        val first = FormSubmission(
            formId = "employee-intake",
            formVersion = 1,
            answers = mapOf("name" to "Peace Gbemu")
        )
        val second = FormSubmission(
            formId = "employee-intake",
            formVersion = 1,
            answers = mapOf("name" to "Peace Gbemu")
        )

        assertNotEquals(first.clientSubmissionId, second.clientSubmissionId)
    }

    @Test
    fun offlineQueuePreservesTheIdAlreadySentToCloud() {
        val clientId = UUID.randomUUID().toString()
        val submission = FormSubmission(
            formId = "employee-intake",
            formVersion = 1,
            answers = mapOf("name" to "Peace Gbemu"),
            jobId = "job-123",
            clientSubmissionId = clientId
        )

        val queued = submission.toPendingSubmissionEntity(
            localSubmissionId = UUID.randomUUID().toString(),
            jobId = submission.jobId,
            failureReason = "response lost"
        )

        assertEquals(clientId, queued.localSubmissionId)
        assertEquals(clientId, queued.toFormSubmission().clientSubmissionId)
    }
}
