package com.takipatlas.mobile.browser

enum class SessionStatus {
    UNKNOWN, LOGIN_REQUIRED, SESSION_DETECTED, VERIFICATION_REQUIRED, CONNECTION_ERROR
}

/** No passwords, cookies or token values are ever stored in this state. */
data class BrowserUiState(
    val session: SessionStatus = SessionStatus.UNKNOWN,
    val openedOnce: Boolean = false,
    val loading: Boolean = false,
    val progress: Int = 0,
    val host: String = "instagram.com",
    val canGoBack: Boolean = false,
    val error: String? = null,
    val generation: Int = 0,
    val diagnostics: BrowserDiagnostics = BrowserDiagnostics()
)
