package com.takipatlas.mobile.browser

import android.content.Context
import android.content.Intent
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebSettings

/**
 * Minimal browser spike. No injection, network interception, automated scanning,
 * credential capture, or requests to undocumented endpoints are implemented.
 * WebView must be used while this Activity is foregrounded.
 */
class AndroidWebViewRuntime(context: Context) : BrowserRuntime {
    private val appContext = context
    override val view: WebView = WebView(context).apply {
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        webChromeClient = WebChromeClient()
        webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val uri = request.url
                val host = uri.host?.lowercase() ?: return true
                val allowed = uri.scheme == "https" && (host == "instagram.com" || host.endsWith(".instagram.com"))
                if (allowed) return false
                if (uri.scheme == "https") {
                    runCatching { appContext.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                }
                return true
            }
        }
    }

    override fun openLogin() {
        view.onResume()
        if (view.url == null) view.loadUrl("https://www.instagram.com/")
    }
    override fun stop() { view.stopLoading(); view.onPause() }
    override fun destroy() { view.destroy() }
}
