package com.steven.dynamicformdemo.presentation.pdfpreview

import java.io.File

internal object PdfPreviewCache {

    internal const val TEMP_FILE_PREFIX = "pdf-preview-"
    internal const val TEMP_FILE_SUFFIX = ".pdf"

    internal fun <T> withTemporaryPdf(
        cacheDirectory: File,
        pdfBytes: ByteArray,
        usePdf: (File) -> T
    ): T {
        require(cacheDirectory.isDirectory || cacheDirectory.mkdirs()) {
            "PDF cache directory is not available."
        }

        val temporaryPdf = File.createTempFile(
            TEMP_FILE_PREFIX,
            TEMP_FILE_SUFFIX,
            cacheDirectory
        )
        var primaryFailure: Throwable? = null

        try {
            temporaryPdf.outputStream().use { output ->
                output.write(pdfBytes)
            }

            return usePdf(temporaryPdf)
        } catch (failure: Throwable) {
            primaryFailure = failure
            throw failure
        } finally {
            try {
                removeTemporaryPdf(temporaryPdf)
            } catch (cleanupFailure: Throwable) {
                val originalFailure = primaryFailure
                if (originalFailure == null) {
                    throw cleanupFailure
                }
                originalFailure.addSuppressed(cleanupFailure)
            }
        }
    }

    private fun removeTemporaryPdf(file: File) {
        if (!file.exists()) {
            return
        }

        // Truncate before deletion so a failed delete cannot leave PDF content
        // available in the application cache.
        file.outputStream().use { }

        check(file.delete() || !file.exists()) {
            "Temporary PDF cleanup failed."
        }
    }
}
