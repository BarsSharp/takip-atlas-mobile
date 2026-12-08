package com.takipatlas.mobile.browser

import android.content.Intent
import android.net.Uri
import android.net.http.SslError
import android.view.MotionEvent
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.SslErrorHandler
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

/**
 * Foreground-only Instagram browser. The real page handles login and verification.
 * No request interception, user-agent spoofing, credential capture or DOM scraping.
 */
class AndroidWebViewRuntime(
    private val activity: ComponentActivity,
    private val fileChooser: (ValueCallback<Array<Uri>>, WebChromeClient.FileChooserParams) -> Boolean
) : BrowserRuntime {
    private val instagramHome = "https://www.instagram.com/"
    private val instagramLogin = "https://www.instagram.com/accounts/login/"
    private val cookies = CookieManager.getInstance()
    private val mutable = MutableStateFlow(BrowserUiState())
    override val state: StateFlow<BrowserUiState> = mutable

    private var foreground = true
    private var presented = false
    private var destroyed = false
    private var webView: WebView = createView()
    override val view: WebView get() = webView

    init {
        cookies.setAcceptCookie(true)
        checkSession()
    }

    private fun update(transform: (BrowserUiState) -> BrowserUiState) {
        mutable.value = transform(mutable.value)
    }

    private fun createView(): WebView = WebView(activity).apply {
        setBackgroundColor(android.graphics.Color.WHITE)
        isVerticalScrollBarEnabled = true
        isFocusable = true
        isFocusableInTouchMode = true
        setOnTouchListener { touchedView, event ->
            if (event.actionMasked == MotionEvent.ACTION_DOWN) touchedView.requestFocus()
            false // Do not swallow touches: links, input fields and scrolling must work.
        }
        settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            cacheMode = WebSettings.LOAD_DEFAULT
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            allowFileAccess = false
            allowContentAccess = false
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            mediaPlaybackRequiresUserGesture = true
            builtInZoomControls = false
            displayZoomControls = false
            safeBrowsingEnabled = true
        }

        webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                update { it.copy(progress = newProgress.coerceIn(0, 100)) }
            }

            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>,
                fileChooserParams: FileChooserParams
            ): Boolean = fileChooser(filePathCallback, fileChooserParams)
        }

        webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView, url: String?, favicon: android.graphics.Bitmap?) {
                update {
                    it.copy(
                        openedOnce = true,
                        loading = true,
                        progress = 0,
                        error = null,
                        host = BrowserOriginPolicy.displayHost(url),
                        canGoBack = view.canGoBack()
                    )
                }
            }

            override fun onPageFinished(view: WebView, url: String?) {
                cookies.flush()
                if (mutable.value.error != null) return
                val marker = safeCookie()
                update {
                    it.copy(
                        openedOnce = true,
                        loading = false,
                        progress = 100,
                        canGoBack = view.canGoBack(),
                        host = BrowserOriginPolicy.displayHost(url),
                        session = SessionSignals.classify(url, marker)
                    )
                }
            }

            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                if (!request.isForMainFrame) return false
                val url = request.url.toString()
                if (BrowserOriginPolicy.isTrustedWebUrl(url)) return false
                if (request.url.scheme?.lowercase(Locale.ROOT) == "https") {
                    runCatching {
                        activity.startActivity(Intent(Intent.ACTION_VIEW, request.url))
                    }.onFailure {
                        update { it.copy(error = "Bu bağlantı için harici tarayıcı bulunamadı.") }
                    }
                }
                return true
            }

            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (request.isForMainFrame) {
                    showError("Sayfa yüklenemedi. İnternet bağlantını kontrol edip tekrar dene.")
                }
            }

            override fun onReceivedHttpError(
                view: WebView, request: WebResourceRequest, errorResponse: WebResourceResponse
            ) {
                if (request.isForMainFrame && errorResponse.statusCode >= 400) {
                    val message = if (errorResponse.statusCode == 429 || errorResponse.statusCode == 403)
                        "Instagram erişimi sınırladı. İşlem yapmadan hesabını kontrol et."
                    else "Instagram sayfası şu anda açılamıyor (HTTP ${errorResponse.statusCode})."
                    showError(message)
                }
            }

            override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: SslError) {
                handler.cancel()
                showError("Güvenli bağlantı doğrulanamadı. İşlem durduruldu.")
            }

            override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                if (view !== webView) return true
                (view.parent as? ViewGroup)?.removeView(view)
                view.destroy()
                webView = createView()
                update {
                    it.copy(
                        session = SessionStatus.CONNECTION_ERROR,
                        loading = false,
                        progress = 0,
                        canGoBack = false,
                        error = "Tarayıcı işlemi kapandı. Yeniden açarak devam edebilirsin.",
                        generation = it.generation + 1
                    )
                }
                return true
            }
        }
    }

    private fun safeCookie(): String? =
        runCatching { cookies.getCookie(instagramHome) }.getOrNull()

    private fun showError(message: String) {
        update { it.copy(session = SessionStatus.CONNECTION_ERROR, loading = false, error = message) }
    }

    override fun checkSession() {
        if (destroyed) return
        val url = if (BrowserOriginPolicy.isTrustedWebUrl(webView.url.orEmpty()))
            webView.url else instagramHome
        val session = SessionSignals.classify(url, safeCookie())
        update { current ->
            if (current.error == null) current.copy(session = session)
            else current
        }
    }

    override fun present() {
        if (destroyed) return
        presented = true
        if (foreground) webView.onResume()
        webView.post {
            if (destroyed || !presented) return@post
            if (webView.url.isNullOrBlank()) {
                update { it.copy(error = null, loading = true, openedOnce = true) }
                // Avoid the Instagram mobile app-promotion landing screen.
                webView.loadUrl(instagramLogin)
            } else checkSession()
        }
    }

    override fun conceal() {
        if (destroyed) return
        presented = false
        webView.onPause()
        cookies.flush()
        checkSession()
    }

    override fun openLoginPage() {
        if (destroyed) return
        update { it.copy(error = null, loading = true, progress = 0) }
        webView.post {
            if (!destroyed && presented && foreground) webView.loadUrl(instagramLogin)
        }
    }

    override fun openExternalLogin() {
        if (destroyed) return
        runCatching { activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(instagramLogin))) }
            .onFailure { showError("Sistem tarayıcısı açılamadı.") }
    }

    override fun reload() {
        if (destroyed) return
        update { it.copy(error = null, progress = 0, loading = true) }
        webView.post {
            if (destroyed) return@post
            if (webView.url.isNullOrBlank() || mutable.value.session == SessionStatus.CONNECTION_ERROR) {
                webView.loadUrl(instagramLogin)
            } else {
                webView.reload()
            }
        }
    }

    override fun navigateBack() {
        if (!destroyed && webView.canGoBack()) webView.goBack()
    }

    override fun onHostResume() {
        foreground = true
        if (!destroyed && presented) webView.onResume()
    }

    override fun onHostPause() {
        foreground = false
        if (!destroyed) {
            webView.onPause()
            cookies.flush()
        }
    }

    override fun destroy() {
        if (destroyed) return
        destroyed = true
        presented = false
        cookies.flush()
        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.stopLoading()
        webView.destroy()
    }
}
