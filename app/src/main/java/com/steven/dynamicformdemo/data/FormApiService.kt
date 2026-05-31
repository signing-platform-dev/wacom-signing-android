package com.steven.dynamicformdemo.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface FormApiService {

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
}