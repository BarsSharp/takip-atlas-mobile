package com.takipatlas.mobile.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ScanProgressTest {
    @Test fun followsFloorPercentage() {
        assertEquals(6, ScanProgress.percent(15, 220))
        assertEquals(9, ScanProgress.percent(20, 220))
    }

    @Test fun handlesZeroAndClamp() {
        assertEquals(0, ScanProgress.percent(0, 0))
        assertEquals(100, ScanProgress.percent(999, 220))
    }

    @Test fun rejectsNegativeCounts() {
        assertThrows(IllegalArgumentException::class.java) { ScanProgress.percent(-1, 200) }
    }
}
