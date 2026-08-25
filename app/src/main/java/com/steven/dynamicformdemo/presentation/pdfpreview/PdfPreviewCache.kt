package com.steven.dynamicformdemo.presentation.pdfpreview

import java.io.File

internal interface PdfPreviewFileOperations {
    fun truncate(file: File)
    fun delete(file: File): Boolean
}

private object SystemPdfPreviewFileOperations : PdfPreviewFileOperations {
    override fun truncate(file: File) {
        file.outputStream().use { }
    }

    override fun delete(file: File): Boolean {
        return file.delete()
    }
}

internal object PdfPreviewCache {

    internal const val DIRECTORY_NAME = "pdf-previews"
    internal const val TEMP_FILE_PREFIX = "pdf-preview-"
    internal const val TEMP_FILE_SUFFIX = ".pdf"

    internal fun cleanupStalePreviews(
        cacheDirectory: File,
        fileOperations: PdfPreviewFileOperations = SystemPdfPreviewFileOperations
    ) {
        val previewDirectory = File(cacheDirectory, DIRECTORY_NAME)

        if (!previewDirectory.exists()) {
            return
        }

        check(previewDirectory.isDirectory) {
            "PDF preview cache path is not a directory."
        }

        val previewFiles = previewDirectory.listFiles()
            ?: throw IllegalStateException("PDF preview cache could not be inspected.")

        var firstFailure: Throwable? = null

        previewFiles
            .filter(::isManagedPreviewFile)
            .forEach { previewFile ->
                try {
                    removeTemporaryPdf(previewFile, fileOperations)
                } catch (failure: Throwable) {
                    val currentFailure = firstFailure
                    if (currentFailure == null) {
                        firstFailure = failure
                    } else {
                        currentFailure.addSuppressed(failure)
                    }
                }
            }

        firstFailure?.let { failure ->
            throw failure
        }
    }

    internal fun <T> withTemporaryPdf(
        cacheDirectory: File,
        pdfBytes: ByteArray,
        fileOperations: PdfPreviewFileOperations = SystemPdfPreviewFileOperations,
        usePdf: (File) -> T
    ): T {
        cleanupStalePreviews(cacheDirectory, fileOperations)

        val previewDirectory = requirePreviewDirectory(cacheDirectory)
        val temporaryPdf = File.createTempFile(
            TEMP_FILE_PREFIX,
            TEMP_FILE_SUFFIX,
            previewDirectory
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
                removeTemporaryPdf(temporaryPdf, fileOperations)
            } catch (cleanupFailure: Throwable) {
                val originalFailure = primaryFailure
                if (originalFailure == null) {
                    throw cleanupFailure
                }
                originalFailure.addSuppressed(cleanupFailure)
            }
        }
    }

    private fun requirePreviewDirectory(cacheDirectory: File): File {
        require(cacheDirectory.isDirectory || cacheDirectory.mkdirs()) {
            "Application cache directory is not available."
        }

        val previewDirectory = File(cacheDirectory, DIRECTORY_NAME)

        require(previewDirectory.isDirectory || previewDirectory.mkdirs()) {
            "PDF preview cache directory is not available."
        }

        return previewDirectory
    }

    private fun isManagedPreviewFile(file: File): Boolean {
        return file.isFile &&
            file.name.startsWith(TEMP_FILE_PREFIX) &&
            file.name.endsWith(TEMP_FILE_SUFFIX)
    }

    private fun removeTemporaryPdf(
        file: File,
        fileOperations: PdfPreviewFileOperations
    ) {
        if (!file.exists()) {
            return
        }

        var truncationFailure: Throwable? = null

        try {
            fileOperations.truncate(file)
        } catch (failure: Throwable) {
            truncationFailure = failure
        }

        var deletionFailure: Throwable? = null
        val removed = try {
            fileOperations.delete(file) || !file.exists()
        } catch (failure: Throwable) {
            deletionFailure = failure
            !file.exists()
        }

        if (removed) {
            return
        }

        val cleanupFailure = deletionFailure
            ?: IllegalStateException("Temporary PDF cleanup failed.")

        truncationFailure?.let { failure ->
            cleanupFailure.addSuppressed(failure)
        }

        throw cleanupFailure
    }
}
