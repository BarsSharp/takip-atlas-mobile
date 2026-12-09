package com.takipatlas.mobile.browser

import android.content.Intent
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.os.SystemClock
import android.webkit.ConsoleMessage
import org.json.JSONObject
import org.json.JSONTokener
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
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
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
        // Force Dark applied by Android 12 / OEM themes can make web dialogs invisible.
        isForceDarkAllowed = false
        isVerticalScrollBarEnabled = true
        isFocusable = true
        isFocusableInTouchMode = true
        setOnTouchListener { touchedView, event ->
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                touchedView.requestFocus()
                update { state -> state.copy(diagnostics = state.diagnostics.copy(
                    touchDowns = state.diagnostics.touchDowns + 1
                )) }
            }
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
            // Keep the embedded site on its own light rendering path, not Atlas Compose dark UI.
            if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
                WebSettingsCompat.setAlgorithmicDarkeningAllowed(this, false)
            }
            @Suppress("DEPRECATION")
            if (WebViewFeature.isFeatureSupported(WebViewFeature.FORCE_DARK)) {
                WebSettingsCompat.setForceDark(this, WebSettingsCompat.FORCE_DARK_OFF)
            }
        }

        webChromeClient = object : WebChromeClient() {
            override fun onConsoleMessage(message: ConsoleMessage): Boolean {
                if (message.messageLevel() == ConsoleMessage.MessageLevel.ERROR) {
                    // Do not log or persist the original console message: it may contain private data.
                    val kind = ConsoleErrorKind.classify(message.message())
                    update { s -> s.copy(diagnostics = s.diagnostics.copy(
                        jsErrors = s.diagnostics.jsErrors + 1, jsErrorKind = kind
                    )) }
                }
                return true
            }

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
                        canGoBack = view.canGoBack(),
                        diagnostics = it.diagnostics.copy(
                            pageStarted = it.diagnostics.pageStarted + 1,
                            checkStatus = "Sayfa yükleniyor"
                        )
                    )
                }
            }

            override fun onPageCommitVisible(view: WebView, url: String?) {
                update { s -> s.copy(diagnostics = s.diagnostics.copy(
                    pageCommitted = s.diagnostics.pageCommitted + 1
                )) }
            }

            override fun onPageFinished(view: WebView, url: String?) {
                update { s -> s.copy(diagnostics = s.diagnostics.copy(
                    pageFinished = s.diagnostics.pageFinished + 1
                )) }
                runCatching {
                    view.postVisualStateCallback(SystemClock.uptimeMillis(), object : WebView.VisualStateCallback() {
                        override fun onComplete(requestId: Long) {
                            update { s -> s.copy(diagnostics = s.diagnostics.copy(
                                visualReady = s.diagnostics.visualReady + 1
                            )) }
                        }
                    })
                }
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
                        session = if (it.diagnostics.probePage) SessionStatus.UNKNOWN else SessionSignals.classify(url, marker)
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
                update { s -> s.copy(diagnostics = s.diagnostics.copy(
                    resourceErrors = s.diagnostics.resourceErrors + 1,
                    lastNetworkCode = error.errorCode
                )) }
                if (request.isForMainFrame) {
                    showError("Sayfa yüklenemedi. İnternet bağlantını kontrol edip tekrar dene.")
                }
            }

            override fun onReceivedHttpError(
                view: WebView, request: WebResourceRequest, errorResponse: WebResourceResponse
            ) {
                if (errorResponse.statusCode >= 400) {
                    update { s -> s.copy(diagnostics = s.diagnostics.copy(
                        httpErrors = s.diagnostics.httpErrors + 1,
                        lastHttpCode = errorResponse.statusCode
                    )) }
                }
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
                        generation = it.generation + 1,
                        diagnostics = it.diagnostics.copy(checkStatus = "WebView renderer kapandı")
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
        update { it.copy(
            error = null, loading = true, progress = 0,
            diagnostics = it.diagnostics.copy(probePage = false)
        ) }
        webView.post {
            if (!destroyed && presented && foreground) webView.loadUrl(instagramLogin)
        }
    }

    override fun openExternalLogin() {
        if (destroyed) return
        runCatching { activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(instagramLogin))) }
            .onFailure { showError("Sistem tarayıcısı açılamadı.") }
    }


    /**
     * A safe comparison page: fully offline, same WebView instance, no Instagram code
     * or credentials. Press its large button and inspect again to verify event delivery.
     */
    override fun openLocalEngineTest() {
        if (destroyed || !presented) return
        update { s -> s.copy(
            error = null,
            diagnostics = s.diagnostics.copy(
                probePage = true, probeClicks = 0,
                checkStatus = "Çevrimdışı motor sayfası yükleniyor"
            )
        ) }
        val html = """
            <!doctype html><html lang="tr"><head><meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <style>
              html,body { background:#fff; color:#15243e; font:18px sans-serif; margin:0; height:100%; }
              main { padding:24px; }
              button { width:100%; min-height:86px; background:#315eb7; color:white;
                       border:0; border-radius:14px; font-size:21px; font-weight:bold; }
              #result { margin-top:24px; color:#143f2c; font-weight:bold; }
            </style></head><body><main>
            <h2>WebView motor testi</h2>
            <p>Bu sayfa internete veya Instagram'a bağlanmaz.</p>
            <button type="button" onclick="window.atlasProbeClicks=(window.atlasProbeClicks||0)+1;
              document.getElementById('result').textContent='DOKUNMA BAŞARILI: '+window.atlasProbeClicks">
              DOKUNMAYI DENE
            </button>
            <p id="result">Henüz basılmadı.</p></main>
            <script>window.atlasProbeClicks=0;</script></body></html>
        """.trimIndent()
        webView.post {
            if (!destroyed && presented) webView.loadDataWithBaseURL(
                null, html, "text/html", "UTF-8", null
            )
        }
    }

    /**
     * Read-only diagnostics: numeric DOM facts and lifecycle counters only.
     * Never access input values, cookies, HTML strings, or full URLs.
     */
    override fun inspectPage() {
        if (destroyed) return
        val provider = runCatching { WebView.getCurrentWebViewPackage() }.getOrNull()
        update { s -> s.copy(diagnostics = s.diagnostics.copy(
            sdk = Build.VERSION.SDK_INT,
            provider = provider?.packageName ?: "Bilinmiyor",
            providerVersion = provider?.versionName ?: "?",
            isAttached = webView.isAttachedToWindow,
            isAccelerated = webView.isHardwareAccelerated,
            viewSize = "${webView.width}x${webView.height}",
            checkStatus = "DOM incelemesi yapılıyor"
        )) }
        val script = """
            (function() {
                try {
                    var d=document, b=d.body;
                    return JSON.stringify({
                        ready:String(d.readyState||""),
                        visibility:String(d.visibilityState||""),
                        body:!!b,
                        nodes:b?b.getElementsByTagName("*").length:0,
                        visibleChars:b&&b.innerText?b.innerText.length:0,
                        inputs:d.querySelectorAll("input").length,
                        dialogs:d.querySelectorAll('[role="dialog"], dialog[open]').length,
                        ariaModal:d.querySelectorAll('[aria-modal="true"]').length,
                        center:(function(){
                            var e=d.elementFromPoint((innerWidth||0)/2,(innerHeight||0)/2);
                            if(!e) return {tag:"NONE",position:"?",z:"?",opacity:"?"};
                            var st=getComputedStyle(e);
                            return {
                                tag:String(e.tagName||"").slice(0,20),
                                position:String(st.position||"").slice(0,20),
                                z:String(st.zIndex||"").slice(0,12),
                                opacity:String(st.opacity||"").slice(0,12)
                            };
                        })(),
                        viewportW:Math.round(innerWidth||0),
                        viewportH:Math.round(innerHeight||0),
                        testClicks:Number(window.atlasProbeClicks||0)
                    });
                } catch(e) { return JSON.stringify({error:true}); }
            })()
        """.trimIndent()
        runCatching {
            webView.evaluateJavascript(script) { result ->
                if (destroyed) return@evaluateJavascript
                val parsed = runCatching {
                    val decoded = JSONTokener(result ?: "").nextValue()
                    JSONObject(decoded as String)
                }.getOrNull()
                update { s ->
                    s.copy(diagnostics = s.diagnostics.copy(
                        readyState = parsed?.optString("ready", "Belirsiz") ?: "JS yanıtı yok",
                        visibility = parsed?.optString("visibility", "Belirsiz") ?: "Bilinmiyor",
                        bodyPresent = parsed?.optBoolean("body"),
                        elementCount = parsed?.optInt("nodes"),
                        textLength = parsed?.optInt("visibleChars"),
                        inputCount = parsed?.optInt("inputs"),
                        dialogCount = parsed?.optInt("dialogs"),
                        ariaModalCount = parsed?.optInt("ariaModal"),
                        centerElement = parsed?.optJSONObject("center")?.optString("tag", "?") ?: "?",
                        centerPosition = parsed?.optJSONObject("center")?.optString("position", "?") ?: "?",
                        centerZIndex = parsed?.optJSONObject("center")?.optString("z", "?") ?: "?",
                        centerOpacity = parsed?.optJSONObject("center")?.optString("opacity", "?") ?: "?",
                        viewport = if (parsed != null)
                            "${parsed.optInt("viewportW")}x${parsed.optInt("viewportH")}"
                            else "Bilinmiyor",
                        probeClicks = if (s.diagnostics.probePage) parsed?.optInt("testClicks") else null,
                        checkStatus = if (parsed == null) "JS yanıtı alınamadı" else "Tamamlandı"
                    ))
                }
            }
        }.onFailure {
            update { s -> s.copy(diagnostics = s.diagnostics.copy(
                checkStatus = "WebView JS incelemesi başlatılamadı"
            )) }
        }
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
