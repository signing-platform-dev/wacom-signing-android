package com.steven.dynamicformdemo.presentation.pdfpreview

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.ParcelFileDescriptor
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.steven.dynamicformdemo.auth.AuthSessionManager
import com.steven.dynamicformdemo.data.RetrofitInstance
import com.steven.dynamicformdemo.presentation.common.SigningHeaderCard
import com.steven.dynamicformdemo.presentation.common.SigningMetric
import com.steven.dynamicformdemo.ui.theme.DynamicFormDemoTheme
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

class PdfPreviewActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AuthSessionManager.initialize(applicationContext)

        val submissionId = intent.getStringExtra(EXTRA_SUBMISSION_ID).orEmpty()

        setContent {
            DynamicFormDemoTheme {
                Surface {
                    PdfPreviewScreen(
                        submissionId = submissionId,
                        onClose = {
                            finish()
                        }
                    )
                }
            }
        }
    }

    companion object {
        private const val EXTRA_SUBMISSION_ID = "submission_id"

        fun createIntent(
            context: Context,
            submissionId: String
        ): Intent {
            return Intent(context, PdfPreviewActivity::class.java)
                .putExtra(EXTRA_SUBMISSION_ID, submissionId)
        }
    }
}

@Composable
fun PdfPreviewScreen(
    submissionId: String,
    onClose: () -> Unit
) {
    val context = LocalContext.current

    var isLoading by remember {
        mutableStateOf(true)
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    var pages by remember {
        mutableStateOf<List<Bitmap>>(emptyList())
    }

    LaunchedEffect(submissionId) {
        if (submissionId.isBlank()) {
            isLoading = false
            errorMessage = "Submission ID is missing."
            return@LaunchedEffect
        }

        try {
            isLoading = true
            errorMessage = ""

            pages = loadPdfPages(
                context = context.applicationContext,
                submissionId = submissionId
            )
        } catch (ex: Exception) {
            errorMessage = ex.message ?: "Could not load PDF."
        } finally {
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        OutlinedButton(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Back",
                fontWeight = FontWeight.Bold
            )
        }

        PdfPreviewHeader(
            submissionId = submissionId,
            pageCount = pages.size
        )

        if (isLoading) {
            LoadingPdfCard()
        }

        if (errorMessage.isNotBlank()) {
            ErrorPdfCard(message = errorMessage)
        }

        if (!isLoading && errorMessage.isBlank() && pages.isEmpty()) {
            EmptyPdfCard()
        }

        pages.forEachIndexed { index, bitmap ->
            PdfPageCard(
                pageNumber = index + 1,
                bitmap = bitmap
            )
        }
    }
}

@Composable
private fun PdfPreviewHeader(
    submissionId: String,
    pageCount: Int
) {
    SigningHeaderCard(
        label = "PDF Record",
        title = "PDF Preview",
        subtitle = "Preview the generated submission document before leaving the screen.",
        metrics = listOf(
            SigningMetric(
                label = "Pages",
                value = pageCount.toString()
            ),
            SigningMetric(
                label = "Submission",
                value = submissionId.take(8)
            )
        )
    )
}

@Composable
private fun LoadingPdfCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Downloading and rendering PDF...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ErrorPdfCard(
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.error.copy(alpha = 0.22f)
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Could not open PDF",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onErrorContainer
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}

@Composable
private fun EmptyPdfCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Text(
            text = "No PDF pages were rendered.",
            modifier = Modifier.padding(18.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun PdfPageCard(
    pageNumber: Int,
    bitmap: Bitmap
) {
    if (bitmap.isRecycled) {
        ErrorPdfCard(
            message = "Page $pageNumber could not be displayed because the bitmap was already released."
        )
        return
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Page $pageNumber",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(18.dp)
                    )
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "PDF page $pageNumber",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(
                            ratio = bitmap.width.toFloat() / bitmap.height.toFloat()
                        )
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}

private suspend fun loadPdfPages(
    context: Context,
    submissionId: String
): List<Bitmap> {
    return withContext(Dispatchers.IO) {
        val pdfBytes = downloadPdfBytes(submissionId)

        val pdfFile = File(
            context.cacheDir,
            "submission-$submissionId.pdf"
        )

        pdfFile.writeBytes(pdfBytes)

        renderPdfFileToBitmaps(pdfFile)
    }
}

private fun downloadPdfBytes(
    submissionId: String
): ByteArray {
    val client = OkHttpClient()

    val requestBuilder = Request.Builder()
        .url(RetrofitInstance.buildSubmissionPdfUrl(submissionId))
        .get()

    val token = AuthSessionManager.getToken()

    if (!token.isNullOrBlank()) {
        requestBuilder.addHeader(
            name = "Authorization",
            value = "Bearer $token"
        )
    }

    client.newCall(requestBuilder.build()).execute().use { response ->
        if (!response.isSuccessful) {
            throw IllegalStateException(
                "PDF request failed. HTTP ${response.code}"
            )
        }

        val body = response.body
            ?: throw IllegalStateException("PDF response was empty.")

        return body.bytes()
    }
}

private fun renderPdfFileToBitmaps(
    pdfFile: File
): List<Bitmap> {
    val fileDescriptor = ParcelFileDescriptor.open(
        pdfFile,
        ParcelFileDescriptor.MODE_READ_ONLY
    )

    val renderedPages = mutableListOf<Bitmap>()

    fileDescriptor.use { descriptor ->
        PdfRenderer(descriptor).use { renderer ->
            for (pageIndex in 0 until renderer.pageCount) {
                renderer.openPage(pageIndex).use { page ->
                    val scale = 2

                    val bitmap = Bitmap.createBitmap(
                        page.width * scale,
                        page.height * scale,
                        Bitmap.Config.ARGB_8888
                    )

                    bitmap.eraseColor(AndroidColor.WHITE)

                    page.render(
                        bitmap,
                        null,
                        null,
                        PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
                    )

                    renderedPages.add(bitmap)
                }
            }
        }
    }

    return renderedPages
}
