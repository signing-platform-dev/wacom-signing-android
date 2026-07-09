package com.steven.dynamicformdemo.data

import android.content.Context
import com.steven.dynamicformdemo.data.FormLocalMapper.toEntity
import com.steven.dynamicformdemo.data.FormLocalMapper.toFormDefinition
import com.steven.dynamicformdemo.data.FormLocalMapper.toFormListItem
import com.steven.dynamicformdemo.data.PendingSubmissionLocalMapper.toFormSubmission
import com.steven.dynamicformdemo.data.PendingSubmissionLocalMapper.toPendingSubmissionEntity
import com.steven.dynamicformdemo.data.PendingSubmissionLocalMapper.toPendingSubmissionListItem
import com.steven.dynamicformdemo.data.SigningJobLocalMapper.toEntity
import com.steven.dynamicformdemo.data.SigningJobLocalMapper.toSigningJobDetails
import com.steven.dynamicformdemo.data.SigningJobLocalMapper.toSigningJobListItem
import com.steven.dynamicformdemo.data.connection.ConnectionStateHolder
import com.steven.dynamicformdemo.data.connection.ConnectionStatus
import com.steven.dynamicformdemo.data.local.AppDatabase
import com.steven.dynamicformdemo.data.local.entities.SigningJobEntity
import com.steven.dynamicformdemo.data.local.entities.SyncStatus
import java.io.IOException
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeout

object RealFormRepository {

    private const val STATUS_SAVED_OFFLINE = "SavedOffline"
    private const val JOB_STATUS_PENDING_SYNC = "PendingSync"
    private const val JOB_STATUS_REMOVED_FROM_SERVER = "RemovedFromServer"

    /*
        If local cache exists, do not wait too long for the backend.

        This improves offline use:
        - Forms load quickly from cache.
        - Jobs load quickly from cache.
        - Cached form details open faster.
        - Cached signing job details open faster.
    */
    private const val CACHE_BACKED_NETWORK_TIMEOUT_MS = 1_200L
    private const val LOCAL_STATUS_UPDATE_TIMEOUT_MS = 1_200L

    private var database: AppDatabase? = null

    private val autoSyncMutex = Mutex()

    fun initialize(context: Context) {
        database = AppDatabase.getInstance(context.applicationContext)
    }

    private fun getDatabase(): AppDatabase {
        return database ?: throw IllegalStateException(
            "RealFormRepository has not been initialized. Call RealFormRepository.initialize(context) first."
        )
    }

    suspend fun login(
        username: String,
        password: String,
        tenantSlug: String
    ): LoginResponse {
        val response = RetrofitInstance.api.login(
            LoginRequest(
                username = username,
                password = password,
                tenantSlug = tenantSlug
            )
        )

        if (response.token.isBlank()) {
            throw IllegalStateException("Login response did not contain a token.")
        }

        ConnectionStateHolder.markOnline("Login succeeded. Backend is reachable.")

        return response
    }

    suspend fun getForms(): List<FormListItem> {
        val formDao = getDatabase().formDefinitionDao()

        val cachedForms = formDao.getAllForms()
            .map { entity ->
                entity.toFormListItem()
            }

        if (cachedForms.isNotEmpty() && shouldUseCacheImmediately()) {
            ConnectionStateHolder.markOfflineCache(
                "Forms loaded instantly from offline cache."
            )

            return cachedForms
        }

        return try {
            val remoteForms = callBackendWithCacheTimeout(
                hasCache = cachedForms.isNotEmpty()
            ) {
                RetrofitInstance.api.getForms()
            }

            ConnectionStateHolder.markOnline("Forms loaded from backend.")

            cacheFullFormDefinitions(remoteForms)
            reconcileLocalFormsWithServer(remoteForms)

            runCatching {
                autoSyncPendingSubmissionsAfterServerContact()
            }

            remoteForms
        } catch (ex: Exception) {
            if (cachedForms.isNotEmpty()) {
                ConnectionStateHolder.markOfflineCache(
                    "Forms loaded from offline cache because backend is unavailable."
                )

                cachedForms
            } else {
                ConnectionStateHolder.markOfflineNoCache(
                    "Could not load forms from backend and no offline forms are cached yet."
                )

                throw IllegalStateException(
                    "Could not load forms from the server, and no offline forms are cached yet."
                )
            }
        }
    }

    suspend fun getForm(formId: String): FormDefinition {
        val formDao = getDatabase().formDefinitionDao()
        val cachedForm = formDao.getLatestFormById(formId)

        if (cachedForm != null && cachedForm.isActive && shouldUseCacheImmediately()) {
            ConnectionStateHolder.markOfflineCache(
                "Form loaded instantly from offline cache."
            )

            return cachedForm.toFormDefinition()
        }

        return try {
            val remoteForm = callBackendWithCacheTimeout(
                hasCache = cachedForm != null
            ) {
                RetrofitInstance.api.getForm(formId)
            }

            ConnectionStateHolder.markOnline("Form loaded from backend.")

            val existingEntity = formDao.getLatestFormById(formId)

            formDao.upsertForm(
                remoteForm.toEntity(
                    existingEntity = existingEntity
                )
            )

            runCatching {
                autoSyncPendingSubmissionsAfterServerContact()
            }

            remoteForm
        } catch (ex: Exception) {
            if (cachedForm != null && cachedForm.isActive) {
                ConnectionStateHolder.markOfflineCache(
                    "Form loaded from offline cache because backend is unavailable."
                )

                cachedForm.toFormDefinition()
            } else if (cachedForm != null) {
                ConnectionStateHolder.markOfflineCache(
                    "Inactive local form found while backend is unavailable."
                )

                throw IllegalStateException(
                    "Form '$formId' exists locally, but it is inactive because it is no longer active on the server."
                )
            } else {
                ConnectionStateHolder.markOfflineNoCache(
                    "Could not load form from backend and it is not cached offline."
                )

                throw IllegalStateException(
                    "Could not load form '$formId' from the server, and it is not available offline yet."
                )
            }
        }
    }

    suspend fun submitForm(submission: FormSubmission): SubmissionResponse {
        return submitFormInternal(
            jobId = null,
            submission = submission
        )
    }

    suspend fun submitSigningJobForm(
        jobId: String,
        submission: FormSubmission
    ): SubmissionResponse {
        return submitFormInternal(
            jobId = jobId,
            submission = submission
        )
    }

    suspend fun getSubmissions(): List<FormSubmissionListItem> {
        val pendingSubmissionDao = getDatabase().pendingSubmissionDao()

        return try {
            val submissions = RetrofitInstance.api.getSubmissions()

            ConnectionStateHolder.markOnline("Submission history loaded from backend.")

            submissions
        } catch (ex: Exception) {
            val localSubmissions = pendingSubmissionDao
                .getAllSubmissions()
                .map { pendingSubmission ->
                    FormSubmissionListItem(
                        id = 0,
                        submissionId = pendingSubmission.serverSubmissionId
                            ?: pendingSubmission.localSubmissionId,
                        formId = pendingSubmission.formId,
                        formVersion = pendingSubmission.formVersion,
                        answersJson = pendingSubmission.answersJson,
                        submittedAtUtc = pendingSubmission.createdAtUtc
                    )
                }
                .sortedByDescending { submission ->
                    submission.submittedAtUtc
                }

            if (localSubmissions.isNotEmpty()) {
                ConnectionStateHolder.markOfflineCache(
                    "Submission history loaded from local offline records."
                )

                localSubmissions
            } else {
                ConnectionStateHolder.markOfflineNoCache(
                    "Could not load submission history because backend is unavailable and no local submissions exist."
                )

                throw IllegalStateException(
                    "Submission history is unavailable offline because no local submission records are stored on this tablet yet."
                )
            }
        }
    }

    suspend fun getSigningJobs(): List<SigningJobListItem> {
        val jobDao = getDatabase().signingJobDao()

        val cachedJobs = jobDao.getAllJobs()
            .map { entity ->
                entity.toSigningJobListItem()
            }

        if (cachedJobs.isNotEmpty() && shouldUseCacheImmediately()) {
            ConnectionStateHolder.markOfflineCache(
                "Signing jobs loaded instantly from offline cache."
            )

            return cachedJobs
        }

        return try {
            val remoteJobs = callBackendWithCacheTimeout(
                hasCache = cachedJobs.isNotEmpty()
            ) {
                RetrofitInstance.api.getSigningJobs()
            }

            remoteJobs.forEach { remoteJob ->
                val existingEntity = jobDao.getJobById(remoteJob.jobId)

                /*
                    If this tablet completed a signing job offline,
                    local status becomes PendingSync.

                    Do not let the backend's older status overwrite that local PendingSync state.
                */
                if (existingEntity != null && isLocalPendingSyncJob(existingEntity)) {
                    return@forEach
                }

                jobDao.upsertJob(
                    remoteJob.toEntity(
                        existingEntity = existingEntity
                    )
                )
            }

            reconcileLocalSigningJobsWithServer(remoteJobs)

            val deletedStaleCompletedJobs = purgeLocalCompletedJobsMissingFromServer(remoteJobs)

            if (deletedStaleCompletedJobs > 0) {
                ConnectionStateHolder.markOnline(
                    "Signing jobs loaded from backend. Cleaned $deletedStaleCompletedJobs stale completed local job(s)."
                )
            } else {
                ConnectionStateHolder.markOnline(
                    "Signing jobs loaded from backend."
                )
            }

            runCatching {
                autoSyncPendingSubmissionsAfterServerContact()
            }

            /*
                Return local DB after merge.

                This makes the Jobs screen show locally completed offline jobs as PendingSync.
            */
            jobDao.getAllJobs()
                .map { entity ->
                    entity.toSigningJobListItem()
                }
        } catch (ex: Exception) {
            if (cachedJobs.isNotEmpty()) {
                ConnectionStateHolder.markOfflineCache(
                    "Signing jobs loaded from offline cache because backend is unavailable."
                )

                cachedJobs
            } else {
                ConnectionStateHolder.markOfflineNoCache(
                    "Could not load signing jobs from backend and no offline jobs are cached yet."
                )

                throw IllegalStateException(
                    "Could not load signing jobs from the server, and no offline jobs are cached yet."
                )
            }
        }
    }

    suspend fun getSigningJob(jobId: String): SigningJobDetails {
        val jobDao = getDatabase().signingJobDao()
        val cachedJob = jobDao.getJobById(jobId)

        if (
            cachedJob != null &&
            !cachedJob.status.equals(JOB_STATUS_REMOVED_FROM_SERVER, ignoreCase = true) &&
            shouldUseCacheImmediately()
        ) {
            ConnectionStateHolder.markOfflineCache(
                "Signing job loaded instantly from offline cache."
            )

            return cachedJob.toSigningJobDetails()
        }

        /*
            A job with local PendingSync status should not be opened again.
            It has already been completed offline and is waiting to upload.
        */
        if (cachedJob != null && isLocalPendingSyncJob(cachedJob)) {
            ConnectionStateHolder.markOfflineCache(
                "Signing job is completed locally and waiting for sync."
            )

            throw IllegalStateException(
                "This signing job has already been completed on this tablet and is waiting for sync."
            )
        }

        return try {
            val remoteJob = callBackendWithCacheTimeout(
                hasCache = cachedJob != null
            ) {
                RetrofitInstance.api.getSigningJob(jobId)
            }

            ConnectionStateHolder.markOnline("Signing job loaded from backend.")

            val existingEntity = jobDao.getJobById(jobId)

            if (existingEntity != null && isLocalPendingSyncJob(existingEntity)) {
                throw IllegalStateException(
                    "This signing job has already been completed on this tablet and is waiting for sync."
                )
            }

            jobDao.upsertJob(
                remoteJob.toEntity(
                    existingEntity = existingEntity
                )
            )

            runCatching {
                autoSyncPendingSubmissionsAfterServerContact()
            }

            remoteJob
        } catch (ex: Exception) {
            if (
                cachedJob != null &&
                !cachedJob.status.equals(JOB_STATUS_REMOVED_FROM_SERVER, ignoreCase = true)
            ) {
                ConnectionStateHolder.markOfflineCache(
                    "Signing job loaded from offline cache because backend is unavailable."
                )

                cachedJob.toSigningJobDetails()
            } else if (cachedJob != null) {
                ConnectionStateHolder.markOfflineCache(
                    "Removed local signing job found while backend is unavailable."
                )

                throw IllegalStateException(
                    "Signing job '$jobId' exists locally, but it was removed from the server."
                )
            } else {
                ConnectionStateHolder.markOfflineNoCache(
                    "Could not load signing job from backend and it is not cached offline."
                )

                throw IllegalStateException(
                    "Could not load signing job '$jobId' from the server, and it is not available offline yet."
                )
            }
        }
    }

    suspend fun updateSigningJobStatus(
        jobId: String,
        request: UpdateSigningJobStatusRequest
    ) {
        val jobDao = getDatabase().signingJobDao()
        val now = Instant.now().toString()

        try {
            val response = withTimeout(LOCAL_STATUS_UPDATE_TIMEOUT_MS) {
                RetrofitInstance.api.updateSigningJobStatus(
                    jobId = jobId,
                    request = request
                )
            }

            if (!response.isSuccessful) {
                throw IllegalStateException(
                    "Could not update signing job status. HTTP ${response.code()}"
                )
            }

            ConnectionStateHolder.markOnline("Signing job status updated on backend.")

            jobDao.updateJobStatus(
                jobId = jobId,
                status = request.status,
                signedFileName = request.signedFileName,
                failureReason = request.failureReason,
                updatedAtUtc = now,
                lastUpdatedUtc = now
            )
        } catch (ex: Exception) {
            if (!isNetworkFailure(ex)) {
                throw ex
            }

            ConnectionStateHolder.markOfflineCache(
                "Backend unavailable. Signing job status was updated locally."
            )

            jobDao.updateJobStatus(
                jobId = jobId,
                status = request.status,
                signedFileName = request.signedFileName,
                failureReason = request.failureReason,
                updatedAtUtc = now,
                lastUpdatedUtc = now
            )
        }
    }

    suspend fun getPendingSubmissions(): List<PendingSubmissionListItem> {
        return getDatabase()
            .pendingSubmissionDao()
            .getAllSubmissions()
            .map { entity ->
                entity.toPendingSubmissionListItem()
            }
    }

    suspend fun countSubmissionsWaitingForSync(): Int {
        return getDatabase()
            .pendingSubmissionDao()
            .countSubmissionsWaitingForSync()
    }

    suspend fun clearSyncedSubmissions(): Int {
        return getDatabase()
            .pendingSubmissionDao()
            .deleteSyncedSubmissions()
    }

    suspend fun syncPendingSubmissions(): OfflineSyncSummary {
        val database = getDatabase()
        val pendingSubmissionDao = database.pendingSubmissionDao()
        val signingJobDao = database.signingJobDao()

        /*
            Retry both:
            - Pending items
            - Failed items

            If sync failed before, the user should be able to press Sync Now again.
        */
        val syncableSubmissions = pendingSubmissionDao
            .getAllSubmissions()
            .filter { pendingSubmission ->
                isSyncablePendingSubmission(pendingSubmission.syncStatus)
            }

        if (syncableSubmissions.isEmpty()) {
            return OfflineSyncSummary(
                totalAttempted = 0,
                syncedCount = 0,
                failedCount = 0,
                remainingWaitingCount = 0
            )
        }

        ConnectionStateHolder.markSyncing("Syncing offline submissions to backend.")

        var syncedCount = 0
        var failedCount = 0

        syncableSubmissions.forEach { pendingSubmission ->
            val attemptStartedAt = Instant.now().toString()

            pendingSubmissionDao.updateSyncStatus(
                localSubmissionId = pendingSubmission.localSubmissionId,
                syncStatus = SyncStatus.SYNCING,
                serverSubmissionId = pendingSubmission.serverSubmissionId,
                lastSyncAttemptUtc = attemptStartedAt,
                failureReason = null
            )

            try {
                val response = RetrofitInstance.api.submitForm(
                    pendingSubmission.toFormSubmission()
                )

                ConnectionStateHolder.markOnline("Offline submission synced to backend.")

                val completedAt = Instant.now().toString()

                pendingSubmissionDao.updateSyncStatus(
                    localSubmissionId = pendingSubmission.localSubmissionId,
                    syncStatus = SyncStatus.SYNCED,
                    serverSubmissionId = response.submissionId,
                    lastSyncAttemptUtc = completedAt,
                    failureReason = null
                )

                val jobId = pendingSubmission.jobId

                if (!jobId.isNullOrBlank()) {
                    val signedFileName = "submission-${response.submissionId}.pdf"

                    signingJobDao.updateJobStatus(
                        jobId = jobId,
                        status = "Completed",
                        signedFileName = signedFileName,
                        failureReason = null,
                        updatedAtUtc = completedAt,
                        lastUpdatedUtc = completedAt
                    )

                    runCatching {
                        updateSigningJobStatus(
                            jobId = jobId,
                            request = UpdateSigningJobStatusRequest(
                                status = "Completed",
                                signedFileName = signedFileName
                            )
                        )
                    }
                }

                syncedCount++
            } catch (ex: Exception) {
                ConnectionStateHolder.markOfflineCache(
                    "Backend unavailable or sync failed. Submission remains in offline queue."
                )

                val failedAt = Instant.now().toString()

                pendingSubmissionDao.updateSyncStatus(
                    localSubmissionId = pendingSubmission.localSubmissionId,
                    syncStatus = SyncStatus.FAILED,
                    serverSubmissionId = pendingSubmission.serverSubmissionId,
                    lastSyncAttemptUtc = failedAt,
                    failureReason = ex.message ?: "Sync failed. Please try again."
                )

                val jobId = pendingSubmission.jobId

                if (!jobId.isNullOrBlank()) {
                    signingJobDao.updateJobStatus(
                        jobId = jobId,
                        status = JOB_STATUS_PENDING_SYNC,
                        signedFileName = null,
                        failureReason = "Submission is still waiting for sync.",
                        updatedAtUtc = failedAt,
                        lastUpdatedUtc = failedAt
                    )
                }

                failedCount++
            }
        }

        val remainingWaitingCount = pendingSubmissionDao
            .getAllSubmissions()
            .count { pendingSubmission ->
                isSyncablePendingSubmission(pendingSubmission.syncStatus)
            }

        return OfflineSyncSummary(
            totalAttempted = syncableSubmissions.size,
            syncedCount = syncedCount,
            failedCount = failedCount,
            remainingWaitingCount = remainingWaitingCount
        )
    }

    fun isSavedOfflineResponse(
        response: SubmissionResponse
    ): Boolean {
        return response.status.equals(
            STATUS_SAVED_OFFLINE,
            ignoreCase = true
        )
    }

    private suspend fun submitFormInternal(
        jobId: String?,
        submission: FormSubmission
    ): SubmissionResponse {
        return try {
            val response = RetrofitInstance.api.submitForm(submission)

            ConnectionStateHolder.markOnline("Submission sent to backend.")

            runCatching {
                autoSyncPendingSubmissionsAfterServerContact()
            }

            response
        } catch (ex: IOException) {
            ConnectionStateHolder.markOfflineCache(
                "Backend unavailable. Submission saved offline."
            )

            saveSubmissionOffline(
                jobId = jobId,
                submission = submission,
                failureReason = ex.message ?: "Network unavailable."
            )
        }
    }

    private suspend fun saveSubmissionOffline(
        jobId: String?,
        submission: FormSubmission,
        failureReason: String
    ): SubmissionResponse {
        val database = getDatabase()
        val pendingSubmissionDao = database.pendingSubmissionDao()
        val signingJobDao = database.signingJobDao()

        val localSubmissionId = UUID.randomUUID().toString()

        pendingSubmissionDao.upsertSubmission(
            submission.toPendingSubmissionEntity(
                localSubmissionId = localSubmissionId,
                jobId = jobId,
                failureReason = failureReason
            )
        )

        if (!jobId.isNullOrBlank()) {
            val now = Instant.now().toString()

            signingJobDao.updateJobStatus(
                jobId = jobId,
                status = JOB_STATUS_PENDING_SYNC,
                signedFileName = null,
                failureReason = "Submission saved offline and waiting for sync.",
                updatedAtUtc = now,
                lastUpdatedUtc = now
            )
        }

        return SubmissionResponse(
            submissionId = localSubmissionId,
            status = STATUS_SAVED_OFFLINE,
            message = "Saved offline. It will sync when internet is available."
        )
    }

    private suspend fun cacheFullFormDefinitions(
        remoteForms: List<FormListItem>
    ) {
        val formDao = getDatabase().formDefinitionDao()

        remoteForms.forEach { listItem ->
            try {
                val remoteFormDefinition = withTimeout(CACHE_BACKED_NETWORK_TIMEOUT_MS) {
                    RetrofitInstance.api.getForm(
                        formId = listItem.formId
                    )
                }

                val existingEntity = formDao.getFormByIdAndVersion(
                    formId = listItem.formId,
                    version = listItem.version
                )

                formDao.upsertForm(
                    remoteFormDefinition.toEntity(
                        existingEntity = existingEntity,
                        listItem = listItem
                    )
                )
            } catch (_: Exception) {
                /*
                    If one form fails to cache, do not block the whole forms list.
                    The app can still use forms already cached earlier.
                */
            }
        }
    }

    private suspend fun reconcileLocalFormsWithServer(
        remoteForms: List<FormListItem>
    ) {
        val formDao = getDatabase().formDefinitionDao()
        val now = Instant.now().toString()

        val activeRemoteKeys = remoteForms
            .filter { form ->
                form.isActive
            }
            .map { form ->
                buildFormKey(
                    formId = form.formId,
                    version = form.version
                )
            }
            .toSet()

        val localForms = formDao.getAllForms()

        localForms.forEach { localForm ->
            val localKey = buildFormKey(
                formId = localForm.formId,
                version = localForm.version
            )

            val stillActiveOnServer = activeRemoteKeys.contains(localKey)

            if (localForm.isActive && !stillActiveOnServer) {
                formDao.upsertForm(
                    localForm.copy(
                        isActive = false,
                        lastUpdatedUtc = now
                    )
                )
            }
        }
    }

    private suspend fun reconcileLocalSigningJobsWithServer(
        remoteJobs: List<SigningJobListItem>
    ) {
        val jobDao = getDatabase().signingJobDao()
        val now = Instant.now().toString()

        val remoteJobIds = remoteJobs
            .map { job ->
                job.jobId
            }
            .toSet()

        val localJobs = jobDao.getAllJobs()

        localJobs.forEach { localJob ->
            val stillExistsOnServer = remoteJobIds.contains(localJob.jobId)

            if (!stillExistsOnServer && shouldMarkJobRemovedFromServer(localJob)) {
                jobDao.updateJobStatus(
                    jobId = localJob.jobId,
                    status = JOB_STATUS_REMOVED_FROM_SERVER,
                    signedFileName = localJob.signedFileName,
                    failureReason = "This signing job no longer exists on the server.",
                    updatedAtUtc = now,
                    lastUpdatedUtc = now
                )
            }
        }
    }

    private suspend fun purgeLocalCompletedJobsMissingFromServer(
        remoteJobs: List<SigningJobListItem>
    ): Int {
        val jobDao = getDatabase().signingJobDao()

        val serverJobIds = remoteJobs
            .map { job ->
                job.jobId
            }
            .filter { jobId ->
                jobId.isNotBlank()
            }

        return if (serverJobIds.isEmpty()) {
            jobDao.deleteAllCompletedJobs()
        } else {
            jobDao.deleteCompletedJobsMissingFromServer(
                serverJobIds = serverJobIds
            )
        }
    }

    private suspend fun autoSyncPendingSubmissionsAfterServerContact() {
        if (autoSyncMutex.isLocked) {
            return
        }

        autoSyncMutex.withLock {
            val waitingCount = getDatabase()
                .pendingSubmissionDao()
                .countSubmissionsWaitingForSync()

            if (waitingCount > 0) {
                runCatching {
                    syncPendingSubmissions()
                }
            }
        }
    }

    private fun shouldMarkJobRemovedFromServer(
        job: SigningJobEntity
    ): Boolean {
        if (job.status.equals(JOB_STATUS_PENDING_SYNC, ignoreCase = true)) {
            return false
        }

        if (job.status.equals("Completed", ignoreCase = true)) {
            return false
        }

        if (job.status.equals(JOB_STATUS_REMOVED_FROM_SERVER, ignoreCase = true)) {
            return false
        }

        return job.status.equals("Pending", ignoreCase = true) ||
                job.status.equals("Assigned", ignoreCase = true) ||
                job.status.equals("InProgress", ignoreCase = true) ||
                job.status.equals("In Progress", ignoreCase = true) ||
                job.status.equals("Failed", ignoreCase = true)
    }

    private fun isLocalPendingSyncJob(
        job: SigningJobEntity
    ): Boolean {
        return job.status.equals(
            JOB_STATUS_PENDING_SYNC,
            ignoreCase = true
        )
    }

    private fun isSyncablePendingSubmission(
        status: Any?
    ): Boolean {
        val cleanStatus = status
            ?.toString()
            ?.trim()
            .orEmpty()

        return cleanStatus.equals("PENDING", ignoreCase = true) ||
                cleanStatus.equals("Pending", ignoreCase = true) ||
                cleanStatus.equals("FAILED", ignoreCase = true) ||
                cleanStatus.equals("Failed", ignoreCase = true)
    }


    private fun buildFormKey(
        formId: String,
        version: Int
    ): String {
        return "$formId::$version"
    }

    private suspend fun <T> callBackendWithCacheTimeout(
        hasCache: Boolean,
        block: suspend () -> T
    ): T {
        return if (hasCache) {
            withTimeout(CACHE_BACKED_NETWORK_TIMEOUT_MS) {
                block()
            }
        } else {
            block()
        }
    }

    private fun shouldUseCacheImmediately(): Boolean {
        val status = ConnectionStateHolder.state.value.status

        return status == ConnectionStatus.OFFLINE_CACHE ||
                status == ConnectionStatus.OFFLINE_NO_CACHE
    }

    private fun isNetworkFailure(ex: Exception): Boolean {
        return ex is IOException || ex is TimeoutCancellationException
    }
}