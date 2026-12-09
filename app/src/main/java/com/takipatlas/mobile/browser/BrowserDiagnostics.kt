package com.takipatlas.mobile.browser

/**
 * Privacy-safe troubleshooting snapshot. Never store cookies, page HTML,
 * input values, full URLs, response bodies, or raw console messages here.
 */
data class BrowserDiagnostics(
    val sdk: Int = 0,
    val provider: String = "Bilinmiyor",
    val providerVersion: String = "?",
    val pageStarted: Int = 0,
    val pageFinished: Int = 0,
    val pageCommitted: Int = 0,
    val visualReady: Int = 0,
    val resourceErrors: Int = 0,
    val httpErrors: Int = 0,
    val jsErrors: Int = 0,
    val jsErrorKind: String = "Yok",
    val lastHttpCode: Int? = null,
    val lastNetworkCode: Int? = null,
    val readyState: String = "Ölçülmedi",
    val visibility: String = "Ölçülmedi",
    val bodyPresent: Boolean? = null,
    val elementCount: Int? = null,
    val textLength: Int? = null,
    val inputCount: Int? = null,
    val dialogCount: Int? = null,
    val ariaModalCount: Int? = null,
    val centerElement: String = "Ölçülmedi",
    val centerPosition: String = "?",
    val centerZIndex: String = "?",
    val centerOpacity: String = "?",
    val viewport: String = "Ölçülmedi",
    val isAttached: Boolean = false,
    val isAccelerated: Boolean = false,
    val viewSize: String = "?",
    val touchDowns: Int = 0,
    val probePage: Boolean = false,
    val probeClicks: Int? = null,
    val checkStatus: String = "Ölçüm yapılmadı"
) {
    fun safeReport(): String = listOf(
        "Takip Atlas tarayıcı tanısı • v0.2.3",
        "Android API: $sdk | WebView: $provider $providerVersion",
        "Kaynak: " + if (probePage) "Çevrimdışı motor testi" else "Instagram WebView",
        "Sayfa başladı/bitti/commit/çizim: $pageStarted / $pageFinished / $pageCommitted / $visualReady",
        "JS hata: $jsErrors (son tür: $jsErrorKind)",
        "Alt kaynak hata: $resourceErrors | HTTP hata: $httpErrors",
        "Son HTTP: ${lastHttpCode ?: "-"} | Ağ kodu: ${lastNetworkCode ?: "-"}",
        "DOM: $readyState / görünürlük: $visibility / body: ${bodyPresent ?: "-"}",
        "Eleman: ${elementCount ?: "-"} | Metin uzunluğu: ${textLength ?: "-"} | Alan: ${inputCount ?: "-"}",
        "Dialog: ${dialogCount ?: "-"} | Aria-modal: ${ariaModalCount ?: "-"}",
        "Orta öğe: $centerElement | pozisyon: $centerPosition | z: $centerZIndex | opaklık: $centerOpacity",
        "Viewport: $viewport | View boyutu: $viewSize",
        "View bağlı: $isAttached | Donanım çizimi: $isAccelerated | Dokunma: $touchDowns",
        "Yerel test tıklaması: ${probeClicks ?: "-"}",
        "Ölçüm: $checkStatus"
    ).joinToString("\n")
}

/** Do not retain console strings; classify them into bounded, non-secret categories. */
object ConsoleErrorKind {
    fun classify(message: String): String = when {
        message.contains("Content Security Policy", ignoreCase = true) -> "CSP"
        message.contains("Access to fetch", ignoreCase = true) ||
            message.contains("CORS", ignoreCase = true) -> "CORS"
        message.contains("net::", ignoreCase = true) ||
            message.contains("Failed to load resource", ignoreCase = true) -> "KAYNAK_AĞ"
        message.contains("ChunkLoadError", ignoreCase = true) -> "JS_CHUNK"
        message.contains("TypeError", ignoreCase = true) -> "TYPE_ERROR"
        message.contains("ReferenceError", ignoreCase = true) -> "REFERENCE_ERROR"
        message.contains("SyntaxError", ignoreCase = true) -> "SYNTAX_ERROR"
        else -> "DİĞER"
    }
}
