package com.takipatlas.mobile.browser

import java.net.URI
import java.util.Locale

/** Only genuine HTTPS Instagram or Facebook login pages remain inside the WebView. */
object BrowserOriginPolicy {
    fun isInstagramHost(host: String): Boolean {
        val h = host.lowercase(Locale.ROOT)
        return h == "instagram.com" || h.endsWith(".instagram.com")
    }

    fun isTrustedWebUrl(url: String): Boolean {
        val uri = runCatching { URI(url) }.getOrNull() ?: return false
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        if (uri.port != -1 && uri.port != 443) return false
        val host = uri.host?.lowercase(Locale.ROOT) ?: return false
        return isInstagramHost(host) || host == "facebook.com" || host.endsWith(".facebook.com")
    }

    fun displayHost(url: String?): String =
        runCatching { URI(url.orEmpty()).host?.lowercase(Locale.ROOT) }.getOrNull()
            ?: "instagram.com"
}
