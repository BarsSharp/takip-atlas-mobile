package com.takipatlas.mobile.ui

import android.view.ViewGroup
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.takipatlas.mobile.browser.AndroidWebViewRuntime

private val screens = listOf("Profil", "Kullanıcılar", "Arama", "Görevler", "İstatistikler", "Veritabanı", "Loglar", "Ayarlar")

@Composable
fun AtlasApp() {
    val context = LocalContext.current
    var current by remember { mutableStateOf("Profil") }
    var showBrowser by remember { mutableStateOf(false) }
    val browser = remember { AndroidWebViewRuntime(context) }

    DisposableEffect(browser) {
        onDispose { browser.destroy() }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text("Takip Atlas Mobile", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(20.dp))
            Column {
                androidx.compose.foundation.layout.Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    screens.forEach { screen ->
                        TextButton(onClick = { current = screen; showBrowser = false }) { Text(screen) }
                    }
                }
                HorizontalDivider()
            }
            if (showBrowser) {
                TextButton(onClick = { showBrowser = false; }) { Text("Tarayıcıdan çık") }
                AndroidView(
                    factory = { browser.view.apply { (parent as? ViewGroup)?.removeView(this) } },
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            } else {
                Column(modifier = Modifier.weight(1f).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(current, style = MaterialTheme.typography.headlineMedium)
                    if (current == "Profil") {
                        Text("Instagram hesabı henüz bağlanmadı.")
                        Text("Bu ilk sürüm yalnızca tarayıcı oturumunu ve yerel altyapıyı doğrulamak içindir.")
                        Button(onClick = { browser.openLogin(); showBrowser = true }) { Text("Instagram oturumunu aç") }
                    } else {
                        Text("$current ekranı sonraki geliştirme aşamasında uygulanacak.")
                    }
                }
            }
        }
    }
}
