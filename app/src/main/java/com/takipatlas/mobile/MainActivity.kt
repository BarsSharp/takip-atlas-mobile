package com.takipatlas.mobile

import android.net.Uri
import android.os.Bundle
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import com.takipatlas.mobile.browser.AndroidWebViewRuntime
import com.takipatlas.mobile.ui.AtlasApp

class MainActivity : ComponentActivity() {
    private var pendingFileChooser: ValueCallback<Array<Uri>>? = null
    private val chooserLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        pendingFileChooser?.onReceiveValue(
            WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
        )
        pendingFileChooser = null
    }

    private val browser by lazy { AndroidWebViewRuntime(this, ::openFilePicker) }

    private fun openFilePicker(
        callback: ValueCallback<Array<Uri>>,
        params: WebChromeClient.FileChooserParams
    ): Boolean {
        pendingFileChooser?.onReceiveValue(null)
        pendingFileChooser = callback
        return try {
            chooserLauncher.launch(params.createIntent())
            true
        } catch (_: Exception) {
            pendingFileChooser?.onReceiveValue(null)
            pendingFileChooser = null
            false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(13, 19, 34)
        window.navigationBarColor = android.graphics.Color.rgb(13, 19, 34)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        setContent { AtlasApp(browser = browser) }
    }

    override fun onResume() {
        super.onResume()
        browser.onHostResume()
    }

    override fun onPause() {
        browser.onHostPause()
        super.onPause()
    }

    override fun onDestroy() {
        pendingFileChooser?.onReceiveValue(null)
        pendingFileChooser = null
        browser.destroy()
        super.onDestroy()
    }
}
