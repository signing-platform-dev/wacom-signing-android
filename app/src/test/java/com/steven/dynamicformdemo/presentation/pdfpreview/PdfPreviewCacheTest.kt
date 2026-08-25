package com.steven.dynamicformdemo.presentation.pdfpreview

import java.io.File
import org.junit.Assert.assertArrayEquals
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
    fun temporaryPdfUsesOpaqueNameAndIsDeletedAfterSuccess() {
        val expectedBytes = "%PDF-test".toByteArray()
        lateinit var observedFile: File

        val result = PdfPreviewCache.withTemporaryPdf(
            cacheDirectory = temporaryFolder.root,
            pdfBytes = expectedBytes
        ) { temporaryPdf ->
            observedFile = temporaryPdf

            assertTrue(temporaryPdf.exists())
            assertTrue(temporaryPdf.name.startsWith(PdfPreviewCache.TEMP_FILE_PREFIX))
            assertTrue(temporaryPdf.name.endsWith(PdfPreviewCache.TEMP_FILE_SUFFIX))
            assertFalse(temporaryPdf.name.contains("submission"))
            assertArrayEquals(expectedBytes, temporaryPdf.readBytes())

            "rendered"
        }

        assertSame("rendered", result)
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
}
