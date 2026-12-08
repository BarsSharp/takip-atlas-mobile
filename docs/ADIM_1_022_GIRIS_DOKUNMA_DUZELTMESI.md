# Adım 1.2 — Instagram giriş formu ve WebView dokunma düzeltmesi (v0.2.2)

## Cihazda gözlenen hata
Instagram mobil karşılama sayfası yüklense de kullanıcı sayfadaki "Giriş yap ya da kaydol" seçeneğine basarak giriş yapamıyordu. Önceki UI smoke testi yalnızca uygulamadaki giriş düğmesinin tarayıcı ekranını açtığını ölçüyordu; **WebView içeriğinin tıklanabilirliğini ölçmüyordu**.

## Düzeltme ve sınırlamalar
1. İlk sayfa: `https://www.instagram.com/accounts/login/` — Instagram'ın kendi resmî giriş rotası.
2. Native `Giriş formunu aç`: Instagram karşılama sayfasına düşülürse doğrudan login URL'sine gider. Native düğmeye dokunmak için web sayfasının scriptlerinin çalışması gerekmez.
3. WebView dokunma odağı: focusable/touch-mode etkin, ACTION_DOWN'da `requestFocus()`, listener `false` döndürür; kaydırma/link/form olayları tüketilmez.
4. `Dış tarayıcı`: kullanıcının seçebileceği son alternatif. Bu yolun oturum çerezleri Takip Atlas WebView ile paylaşılmaz.
5. Test: API 35 emülatöründe `LoginUiTest` native yönlendirmeyi doğrular. `WebViewTouchUiTest`, tamamen çevrimdışı sentetik HTML düğmesine Espresso ile gerçek tıklama yapıp JavaScript sonucunu okur. Gerçek Instagram hesabı kullanılmaz.

## Tamamlanma koşulları
- Kotlin birim testleri ve Debug APK üretimi başarılı.
- Emülatör UI testleri: giriş düğmesi, tarayıcı, native login düğmesi, geri dönüş ve WebView touch testi başarılı.
- Gerçek Instagram login akışı ayrıca kullanıcı telefonunda test edilir. Embedded WebView'de site kendisi engel koyarsa güvenlik/doğrulama atlatılmaz.
