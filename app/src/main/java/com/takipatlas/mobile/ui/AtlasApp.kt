package com.takipatlas.mobile.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.takipatlas.mobile.browser.BrowserRuntime
import com.takipatlas.mobile.browser.BrowserUiState
import com.takipatlas.mobile.browser.SessionStatus

private val Ink = Color(0xFF0D1322)
private val Navy = Color(0xFF121D31)
private val Panel = Color(0xFF19253A)
private val Line = Color(0xFF304057)
private val White = Color(0xFFF3F6FD)
private val Muted = Color(0xFFA7B5CC)
private val Accent = Color(0xFF9AB8FF)
private val SoftBlue = Color(0xFF263B62)
private val Success = Color(0xFF78D8B1)
private val Warning = Color(0xFFF5C787)
private val Danger = Color(0xFFFF9AA0)

private val atlasScheme = darkColorScheme(
    primary = Accent,
    onPrimary = Ink,
    background = Ink,
    onBackground = White,
    surface = Navy,
    onSurface = White,
    surfaceVariant = Panel,
    onSurfaceVariant = Muted,
    outline = Line
)

/**
 * First release milestone: one complete, functional connection flow instead of
 * eight empty screens. Feature screens will be added only when implemented.
 */
@Composable
fun AtlasApp(browser: BrowserRuntime) {
    val status by browser.state.collectAsState()
    var showBrowser by rememberSaveable { mutableStateOf(false) }

    val returnToAtlas: () -> Unit = {
        browser.conceal()
        showBrowser = false
        browser.checkSession()
    }

    BackHandler(enabled = showBrowser) {
        if (browser.view.canGoBack() && status.error == null) browser.navigateBack()
        else returnToAtlas()
    }

    MaterialTheme(colorScheme = atlasScheme) {
        Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
            if (showBrowser) {
                BrowserScreen(
                    browser = browser,
                    status = status,
                    onClose = returnToAtlas
                )
            } else {
                ConnectionHome(
                    status = status,
                    onOpenBrowser = { showBrowser = true },
                    onCheckSession = browser::checkSession
                )
            }
        }
    }
}

@Composable
private fun AtlasBrand() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier.size(44.dp).background(
                Brush.linearGradient(listOf(Accent, Color(0xFF577FCB))),
                RoundedCornerShape(14.dp)
            ),
            contentAlignment = Alignment.Center
        ) {
            Text("A", fontSize = 23.sp, fontWeight = FontWeight.Black, color = Ink)
        }
        Column {
            Text("TAKİP ATLAS", color = White, fontSize = 14.sp, letterSpacing = 1.8.sp, fontWeight = FontWeight.Bold)
            Text("MOBILE", color = Muted, fontSize = 10.sp, letterSpacing = 2.8.sp)
        }
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier.border(1.dp, Line, RoundedCornerShape(40.dp)).padding(horizontal = 10.dp, vertical = 7.dp)
        ) {
            Text("0.2  /  ALPHA", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ConnectionHome(
    status: BrowserUiState,
    onOpenBrowser: () -> Unit,
    onCheckSession: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF16233A), Ink, Ink))
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 22.dp, end = 22.dp, top = 24.dp, bottom = 36.dp)
        ) {
            AtlasBrand()
            Spacer(Modifier.height(52.dp))

            Text(
                "BAĞLANTI MERKEZİ",
                color = Accent,
                fontSize = 11.sp,
                letterSpacing = 2.6.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Instagram hesabını\ngüvenle bağla.",
                color = White,
                fontSize = 34.sp,
                lineHeight = 41.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.1).sp
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Takip Atlas hesabına erişmek için cihazın içindeki Instagram tarayıcısını kullanır.",
                color = Muted,
                fontSize = 14.sp,
                lineHeight = 22.sp
            )
            Spacer(Modifier.height(30.dp))

            SessionCard(status = status, onOpenBrowser = onOpenBrowser, onCheckSession = onCheckSession)
            Spacer(Modifier.height(18.dp))
            SafetyPanel()
            Spacer(Modifier.height(34.dp))

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(5.dp).background(Success, CircleShape))
                Text("Yalnızca uygulama açıkken çalışır", color = Muted, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "İlk aşama: güvenilir giriş ve tarayıcı oturumu. Veri taraması henüz etkin değil.",
                color = Color(0xFF7F90AA),
                fontSize = 12.sp,
                lineHeight = 19.sp
            )
        }
    }
}

@Composable
private fun SessionCard(
    status: BrowserUiState,
    onOpenBrowser: () -> Unit,
    onCheckSession: () -> Unit
) {
    val indicator = when (status.session) {
        SessionStatus.SESSION_DETECTED -> Success
        SessionStatus.VERIFICATION_REQUIRED -> Warning
        SessionStatus.CONNECTION_ERROR -> Danger
        else -> Accent
    }
    val label = when (status.session) {
        SessionStatus.UNKNOWN -> "OTURUM DENETLENMEDİ"
        SessionStatus.LOGIN_REQUIRED -> "GİRİŞ GEREKİYOR"
        SessionStatus.SESSION_DETECTED -> "OTURUM İZİ ALGILANDI"
        SessionStatus.VERIFICATION_REQUIRED -> "DOĞRULAMA GEREKİYOR"
        SessionStatus.CONNECTION_ERROR -> "BAĞLANTI SORUNU"
    }
    val detail = when (status.session) {
        SessionStatus.UNKNOWN -> "Tarayıcı hazır. Instagram'a giriş yapmak için aşağıdaki düğmeyi kullan."
        SessionStatus.LOGIN_REQUIRED -> "Instagram girişini tarayıcı ekranında tamamla. Şifreni Takip Atlas istemez."
        SessionStatus.SESSION_DETECTED -> "Bu cihazda Instagram oturum çerezi bulundu. Hesabın gerçekten açık olduğunu tarayıcıda kontrol et."
        SessionStatus.VERIFICATION_REQUIRED -> "Instagram ek doğrulama istiyor. İşleme devam etmek için tarayıcıyı aç."
        SessionStatus.CONNECTION_ERROR -> status.error ?: "Bağlantıyı yeniden açarak kontrol et."
    }

    Surface(
        color = Panel,
        shape = RoundedCornerShape(23.dp),
        border = BorderStroke(1.dp, Line),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(21.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(9.dp).background(indicator, CircleShape))
                Spacer(Modifier.width(10.dp))
                Text(label, color = indicator, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
            }
            Spacer(Modifier.height(20.dp))
            Text(
                if (status.session == SessionStatus.SESSION_DETECTED) "Oturum bulundu."
                else "Instagram oturumu",
                color = White,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            )
            Spacer(Modifier.height(9.dp))
            Text(detail, color = Muted, fontSize = 13.sp, lineHeight = 21.sp)
            Spacer(Modifier.height(23.dp))

            Button(
                onClick = onOpenBrowser,
                modifier = Modifier.fillMaxWidth().height(55.dp)
                    .semantics { contentDescription = "Instagram tarayıcısını aç ve giriş yap" },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                Text(
                    when (status.session) {
                        SessionStatus.SESSION_DETECTED -> "Instagram oturumunu aç"
                        SessionStatus.VERIFICATION_REQUIRED -> "Doğrulamayı tamamla"
                        SessionStatus.CONNECTION_ERROR -> "Tarayıcıyı yeniden aç"
                        else -> "Instagram'da giriş yap"
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.weight(1f))
                Text("→", fontSize = 21.sp, fontWeight = FontWeight.Normal)
            }

            Spacer(Modifier.height(10.dp))
            TextButton(
                onClick = onCheckSession,
                modifier = Modifier.fillMaxWidth().height(42.dp)
            ) {
                Text("Oturum durumunu yeniden kontrol et", color = Accent, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun SafetyPanel() {
    Surface(
        color = Navy,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Color(0xFF27354B)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(19.dp)) {
            Text("OTURUM NASIL ÇALIŞIR?", color = Muted, fontSize = 11.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(15.dp))
            SafetyRow("01", "Instagram'ın kendi giriş ekranı açılır.")
            Spacer(Modifier.height(12.dp))
            SafetyRow("02", "Şifre ve doğrulama kodları uygulamaya aktarılmaz.")
            Spacer(Modifier.height(12.dp))
            SafetyRow("03", "Oturum bilgileri cihazın WebView deposunda kalır.")
        }
    }
}

@Composable
private fun SafetyRow(index: String, description: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(index, color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text(description, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun BrowserScreen(browser: BrowserRuntime, status: BrowserUiState, onClose: () -> Unit) {
    var showDiagnostics by remember { mutableStateOf(false) }
    // Browser gets maximum available height so third-party consent dialogs fit on Android 12.
    var showNavigation by remember { mutableStateOf(false) }
    val context = LocalContext.current
    LaunchedEffect(browser) { browser.present() }

    Column(
        modifier = Modifier.fillMaxSize().background(Ink).statusBarsPadding().navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("INSTAGRAM TARAYICISI", color = White, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.0.sp)
                Text(
                    "Giriş ve doğrulama işlemlerini burada tamamla",
                    color = Muted, fontSize = 11.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            TextButton(onClick = { showNavigation = !showNavigation }) {
                Text(if (showNavigation) "Daralt" else "Araçlar", color = Muted, fontSize = 12.sp)
            }
            TextButton(onClick = onClose) {
                Text("Bitir", color = Accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        // Maximise Instagram viewport during login; fixed/modals can otherwise be clipped.
        if (showNavigation || showDiagnostics) {
        Surface(
            color = Navy,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Line)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (status.diagnostics.probePage) "YEREL" else "HTTPS",
                    color = Success, fontSize = 10.sp, fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    if (status.diagnostics.probePage) "Çevrimdışı motor testi" else status.host,
                    modifier = Modifier.weight(1f), color = White, fontSize = 13.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    if (status.diagnostics.probePage) "TEST"
                    else if (status.loading) "${status.progress}%" else "İzleniyor",
                    color = Muted, fontSize = 11.sp
                )
            }
        }

        if (status.loading) {
            LinearProgressIndicator(
                progress = { status.progress / 100f },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 15.dp).height(3.dp),
                color = Accent,
                trackColor = SoftBlue
            )
        } else {
            Spacer(Modifier.height(3.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = browser::navigateBack,
                enabled = status.canGoBack,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Line)
            ) { Text("Geri", color = if (status.canGoBack) White else Muted) }

            OutlinedButton(
                onClick = browser::reload,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Line)
            ) { Text("Yenile", color = White) }

            Spacer(Modifier.weight(1f))
            TextButton(onClick = browser::checkSession) {
                Text("Kontrol et", fontSize = 12.sp, color = Accent)
            }
        }
        } // expanded browser tools


        // Native login action: reachable even if the embedded site's landing page is unresponsive.
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = browser::openLoginPage,
                modifier = Modifier.weight(1f).height(48.dp)
                    .semantics { contentDescription = "Instagram giriş formunu doğrudan aç" },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink)
            ) {
                Text("Giriş formunu aç", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = browser::openExternalLogin) {
                Text("Dış tarayıcı", color = Muted, fontSize = 11.sp)
            }
            TextButton(onClick = {
                showDiagnostics = !showDiagnostics
                if (showDiagnostics) browser.inspectPage()
            }) {
                Text("Tanı", color = Warning, fontSize = 11.sp)
            }
        }

        if (showDiagnostics) {
            Surface(
                color = Panel,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Line),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 5.dp)
                    .heightIn(max = 255.dp)
            ) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(13.dp)) {
                    Text("TARAYICI TANI PANELİ", color = Warning, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 0.9.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("Siyah ekranı tanımlamak için sayfa durumunu ölç. Giriş bilgileri ve çerezler rapora girmez.",
                        color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        TextButton(onClick = browser::inspectPage) {
                            Text("Ölç", color = Accent, fontSize = 11.sp)
                        }
                        TextButton(onClick = browser::openLocalEngineTest) {
                            Text("Motor testi", color = Accent, fontSize = 11.sp)
                        }
                        TextButton(onClick = browser::openLoginPage) {
                            Text("Instagram", color = Accent, fontSize = 11.sp)
                        }
                        TextButton(onClick = {
                            val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            manager?.setPrimaryClip(
                                ClipData.newPlainText("Atlas tanı raporu", status.diagnostics.safeReport())
                            )
                        }) {
                            Text("Kopyala", color = Success, fontSize = 11.sp)
                        }
                    }
                    Text(status.diagnostics.safeReport(), color = White, fontSize = 10.sp, lineHeight = 16.sp)
                }
            }
        }

        if (status.error != null) {
            Surface(
                color = Color(0xFF3B2634), shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 5.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(status.error, modifier = Modifier.weight(1f), color = Color(0xFFFFD1D1), fontSize = 12.sp)
                    TextButton(onClick = browser::reload) { Text("Tekrar dene", color = White) }
                }
            }
        }

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 4.dp)
                .background(Color.White, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
        ) {
            key(status.generation) {
                AndroidView(
                    factory = {
                        browser.view.also { web ->
                            (web.parent as? ViewGroup)?.removeView(web)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (showNavigation) {
            Text(
                "Giriş Instagram\'a aittir • Dış tarayıcı oturumu paylaşılmaz",
                color = Muted,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth().padding(vertical = 11.dp, horizontal = 10.dp)
            )
        }
    }
}
