package com.steven.dynamicformdemo.presentation.pdfpreview

import java.io.File
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PdfPreviewCacheTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun temporaryPdfUsesDedicatedDirectoryAndIsDeletedAfterSuccess() {
        val expectedBytes = "%PDF-test".toByteArray()
        lateinit var observedFile: File

        val result = PdfPreviewCache.withTemporaryPdf(
            cacheDirectory = temporaryFolder.root,
            pdfBytes = expectedBytes
        ) { temporaryPdf ->
            observedFile = temporaryPdf

            assertTrue(temporaryPdf.exists())
            assertEquals(PdfPreviewCache.DIRECTORY_NAME, temporaryPdf.parentFile?.name)
            assertTrue(temporaryPdf.name.startsWith(PdfPreviewCache.TEMP_FILE_PREFIX))
            assertTrue(temporaryPdf.name.endsWith(PdfPreviewCache.TEMP_FILE_SUFFIX))
            assertFalse(temporaryPdf.name.contains("submission"))
            assertArrayEquals(expectedBytes, temporaryPdf.readBytes())

            "rendered"
        }

        assertEquals("rendered", result)
        assertFalse(observedFile.exists())
    }

    @Test
    fun temporaryPdfIsDeletedWhenRenderingFails() {
        val renderingFailure = IllegalStateException("rendering failed")
        lateinit var observedFile: File

        val thrown = try {
            PdfPreviewCache.withTemporaryPdf(
                cacheDirectory = temporaryFolder.root,
                pdfBytes = "%PDF-test".toByteArray()
            ) { temporaryPdf ->
                observedFile = temporaryPdf
                throw renderingFailure
            }
            null
        } catch (failure: Throwable) {
            failure
        }

        assertSame(renderingFailure, thrown)
        assertFalse(observedFile.exists())
    }

    @Test
    fun staleSweepDeletesOnlyManagedPreviewFiles() {
        val previewDirectory = File(
            temporaryFolder.root,
            PdfPreviewCache.DIRECTORY_NAME
        ).apply {
            assertTrue(mkdirs())
        }
        val stalePreview = File(
            previewDirectory,
            PdfPreviewCache.TEMP_FILE_PREFIX + "orphan" + PdfPreviewCache.TEMP_FILE_SUFFIX
        ).apply {
            writeText("sensitive PDF bytes")
        }
        val unrelatedPreviewDirectoryFile = File(
            previewDirectory,
            "keep.txt"
        ).apply {
            writeText("unrelated")
        }
        val unrelatedCacheFile = File(
            temporaryFolder.root,
            PdfPreviewCache.TEMP_FILE_PREFIX + "outside" + PdfPreviewCache.TEMP_FILE_SUFFIX
        ).apply {
            writeText("unrelated")
        }

        PdfPreviewCache.cleanupStalePreviews(temporaryFolder.root)

        assertFalse(stalePreview.exists())
        assertTrue(unrelatedPreviewDirectoryFile.exists())
        assertTrue(unrelatedCacheFile.exists())
    }

    @Test
    fun deletionIsAttemptedWhenTruncationFails() {
        val truncationFailure = IllegalStateException("truncate failed")
        var truncateAttempted = false
        var deleteAttempted = false
        lateinit var observedFile: File

        val fileOperations = object : PdfPreviewFileOperations {
            override fun truncate(file: File) {
                truncateAttempted = true
                throw truncationFailure
            }

            override fun delete(file: File): Boolean {
                deleteAttempted = true
                return file.delete()
            }
        }

        val result = PdfPreviewCache.withTemporaryPdf(
            cacheDirectory = temporaryFolder.root,
            pdfBytes = "%PDF-test".toByteArray(),
            fileOperations = fileOperations
        ) { temporaryPdf ->
            observedFile = temporaryPdf
            "rendered"
        }

        assertEquals("rendered", result)
        assertTrue(truncateAttempted)
        assertTrue(deleteAttempted)
        assertFalse(observedFile.exists())
    }

    @Test
    fun cleanupFailuresAreSuppressedOntoRenderingFailure() {
        val renderingFailure = IllegalStateException("rendering failed")
        val truncationFailure = IllegalStateException("truncate failed")
        val deletionFailure = IllegalStateException("delete failed")

        val fileOperations = object : PdfPreviewFileOperations {
            override fun truncate(file: File) {
                throw truncationFailure
            }

            override fun delete(file: File): Boolean {
                throw deletionFailure
            }
        }

        val thrown = try {
            PdfPreviewCache.withTemporaryPdf(
                cacheDirectory = temporaryFolder.root,
                pdfBytes = "%PDF-test".toByteArray(),
                fileOperations = fileOperations
            ) {
                throw renderingFailure
            }
            null
        } catch (failure: Throwable) {
            failure
        }

        assertSame(renderingFailure, thrown)
        assertSame(deletionFailure, thrown?.suppressed?.single())
        assertSame(truncationFailure, deletionFailure.suppressed.single())
    }
}
