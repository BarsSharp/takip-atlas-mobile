package com.takipatlas.mobile.core

/** Same floor-percentage rule used by Takip Atlas v0.7.16. */
object ScanProgress {
    fun percent(scanned: Int, expected: Int): Int {
        require(scanned >= 0) { "scanned must not be negative" }
        require(expected >= 0) { "expected must not be negative" }
        if (expected == 0) return 0
        return ((scanned.toLong() * 100L) / expected.toLong()).coerceIn(0L, 100L).toInt()
    }
}
