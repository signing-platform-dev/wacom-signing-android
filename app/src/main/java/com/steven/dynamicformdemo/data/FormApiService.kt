package com.steven.dynamicformdemo.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface FormApiService {

    @POST("api/auth/mobile-login")
    suspend fun login(
        @Body request: LoginRequest
    ): LoginResponse

    @GET("api/forms")
    suspend fun getForms(): List<FormListItem>

    @GET("api/forms/{formId}")
    suspend fun getForm(
        @Path("formId") formId: String
    ): FormDefinition

    @POST("api/form-submissions")
    suspend fun submitForm(
        @Body submission: FormSubmission
    ): SubmissionResponse

    @GET("api/submission-directory")
    suspend fun getSubmissions(): List<FormSubmissionListItem>

    @GET("api/signing-jobs")
    suspend fun getSigningJobs(
        @Query("kind") kind: String = "DynamicForm"
    ): List<SigningJobListItem>

    @GET("api/signing-jobs/{jobId}")
    suspend fun getSigningJob(
        @Path("jobId") jobId: String
    ): SigningJobDetails

    @PATCH("api/signing-jobs/{jobId}/status")
    suspend fun updateSigningJobStatus(
        @Path("jobId") jobId: String,
        @Body request: UpdateSigningJobStatusRequest
    ): Response<Unit>
}