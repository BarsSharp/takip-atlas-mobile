package com.takipatlas.mobile.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BrowserDiagnosticsTest {
    @Test fun consoleMessagesAreClassifiedWithoutRetainingContents() {
        assertEquals("CSP", ConsoleErrorKind.classify("Content Security Policy blocked private-url?token=example"))
        assertEquals("CORS", ConsoleErrorKind.classify("Access to fetch blocked by CORS"))
        assertEquals("JS_CHUNK", ConsoleErrorKind.classify("ChunkLoadError"))
        assertEquals("TYPE_ERROR", ConsoleErrorKind.classify("Uncaught TypeError"))
    }

    @Test fun safeReportContainsOnlySummaryData() {
        val message = "private-sessionid-token"
        val kind = ConsoleErrorKind.classify("Uncaught TypeError: $message")
        val report = BrowserDiagnostics(jsErrors = 1, jsErrorKind = kind).safeReport()
        assertTrue(report.contains("TYPE_ERROR"))
        assertFalse(report.contains(message))
        assertTrue(report.contains("JS hata: 1"))
    }
}
