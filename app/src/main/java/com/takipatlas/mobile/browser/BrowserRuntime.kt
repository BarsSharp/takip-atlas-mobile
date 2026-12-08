package com.takipatlas.mobile.browser

import android.webkit.WebView

/** The runtime has no access to the user's Instagram password or raw session cookies. */
interface BrowserRuntime {
    val view: WebView
    fun openLogin()
    fun stop()
    fun destroy()
}
