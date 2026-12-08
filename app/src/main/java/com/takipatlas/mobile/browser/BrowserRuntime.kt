package com.takipatlas.mobile.browser

import android.webkit.WebView
import kotlinx.coroutines.flow.StateFlow

interface BrowserRuntime {
    val view: WebView
    val state: StateFlow<BrowserUiState>
    fun present()
    fun openLoginPage()
    fun openExternalLogin()
    fun conceal()
    fun reload()
    fun checkSession()
    fun navigateBack()
    fun onHostResume()
    fun onHostPause()
    fun destroy()
}
