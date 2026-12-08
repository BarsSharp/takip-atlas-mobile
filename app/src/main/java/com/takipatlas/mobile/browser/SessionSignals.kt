package com.takipatlas.mobile.browser

import java.net.URI
import java.util.Locale

/** Session detection is a hint, NOT a verified account/API connection. */
object SessionSignals {
    fun classify(pageUrl: String?, cookieHeader: String?): SessionStatus {
        val uri = runCatching { URI(pageUrl.orEmpty()) }.getOrNull()
        val host = uri?.host?.lowercase(Locale.ROOT).orEmpty()
        val path = uri?.path?.lowercase(Locale.ROOT).orEmpty()
        if (host.isNotEmpty() && !BrowserOriginPolicy.isInstagramHost(host)) {
            return SessionStatus.UNKNOWN
        }
        if (path.contains("/challenge") ||
            path.contains("/checkpoint") ||
            path.contains("/two_factor") ||
            path.contains("/suspended")) {
            return SessionStatus.VERIFICATION_REQUIRED
        }
        if (path.contains("/accounts/login") || path == "/login/") {
            return SessionStatus.LOGIN_REQUIRED
        }
        return if (hasSessionMarker(cookieHeader)) SessionStatus.SESSION_DETECTED
        else SessionStatus.LOGIN_REQUIRED
    }

    /** Inspect cookie names transiently; do not log, save or expose raw values. */
    fun hasSessionMarker(cookieHeader: String?): Boolean =
        cookieHeader?.split(';')?.any {
            val value = it.trim()
            value.startsWith("sessionid=") && value.substringAfter("sessionid=").isNotBlank()
        } == true
}
