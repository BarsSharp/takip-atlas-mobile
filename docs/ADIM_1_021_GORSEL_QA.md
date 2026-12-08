# Takip Atlas Mobile v0.2.1 — Güvenli alan / görsel QA

Gerçek Android API 35 emülatörünün 824×1848 görüntüsünde Android 15 edge-to-edge davranışından dolayı logo üst durum çubuğuna, alt bilgilendirme yazısı sistem gezinme alanına yaklaşıyordu.

- Ana bağlantı görünümüne `statusBarsPadding()` ve `navigationBarsPadding()` eklendi.
- Aynı güvenli ekran boşluğu tarayıcı görünümüne de uygulandı.
- `versionCode = 3`; `versionName = 0.2.1`; uygulama paketi `com.takipatlas.mobile` değişmedi.
- WebView giriş/geri/dönüş testleri ve Debug APK otomasyonu korunur.
- Gerçek Instagram hesabıyla oturum doğrulaması hâlâ cihazda kullanıcı tarafından yapılmalıdır.
