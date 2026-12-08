# Takip Atlas Mobile v0.2.0 — Adım 1: Giriş ve Tarayıcı

## Kullanıcı beklentisi

İlk aşamadaki giriş düğmesi **gerçekten çalışmalı**, tarayıcı açılmalı ve tüm oturum akışı kontrol edilebilmelidir. Geçici/boş sekmeler yerine daha sonra üzerine inşa edilecek tutarlı, kaliteli bir arayüz gerekiyor.

## İşlevsel kapsam

1. **Bağlantı ana ekranı:** İlk açılışta net bağlantı durumu. Tek büyük Instagram giriş düğmesi.
2. **Görünür tarayıcı:** Düğme Compose durumunu değiştirerek görünür tarayıcıya geçirir. WebView bileşeni `AndroidView` ile ekrana bağlanır, ardından `LaunchedEffect` ile `present()` çağrılır ve `WebView.post` üzerinden Instagram ana sayfası açılır.
3. **Tarayıcı kontrolü:** Geri, yenile, oturumu kontrol et ve Bitir. Sistem geri tuşu, tarayıcı geçmişi varsa önce sayfada geri gider.
4. **Oturum durumu:** Yalnızca Instagram `sessionid` çerezinin varlığına dair geçici, **gizli değerleri göstermeyen** kontrol. Bu durum gerçek hesap doğrulaması değildir. Giriş sayfası varsa LOGIN_REQUIRED; `challenge`, `checkpoint`, `two_factor` görünürse VERIFICATION_REQUIRED.
5. **Bağlantı sorunları:** Ana çerçeve ağ/HTTP/SSL hataları gösterilir. SSL hatasında bağlantı devam ettirilmez. Renderer çökünce WebView yeniden oluşturulur, kullanıcıdan tekrar denemesi istenir.
6. **Çerezler:** Android WebView'in özel uygulama deposunda kalır, `CookieManager.flush()` ile diske yazılır. Şifreler, doğrulama kodları, ham çerezler veya tarayıcı geçmişi SQLite'a veya loglara kaydedilmez.
7. **Dış bağlantılar:** Yalnızca HTTPS Instagram/Facebook gezinmesi uygulamanın tarayıcısında kalır; diğer HTTPS linkler Android varsayılan tarayıcısında açılır.
8. **Dosya seçici:** Instagram doğrulama sayfası dosya istediğinde sistem seçici gösterilir.
9. **Güvenlik:** HTTP ve karma içerik engellenir, dosya/Content erişimi kapalıdır, user agent değiştirilmez; kaynak doğrulaması olmayan JS–Android köprüsü eklenmez.
10. **Arayüz:** Koyu grafit/lacivert palet, sade başlık, tek bağlantı paneli, anlamlı durum renkleri; boş sekmeler gösterilmez.

## Yalnızca bu fazdan sonraya kalanlar

Instagram profil API/JSON veri çekme, kullanıcı listesi taraması, otomatik görevler, SQLite'a Instagram profili yazma. Bunlar henüz doğrulanmış işlev olarak gösterilmeyecek.

## Teknik kabul kriterleri

- Tüm saf durum sınıflandırma ve alan adı politikasının birim testleri geçmeli.
- GitHub Actions `testDebugUnitTest` ve `assembleDebug` işlemleri geçmeli ve APK artifact üretilmeli.
- Gerçek Android cihazında tıklama/giriş/geri/yenile/çerez koruma testi yapılmalı.
- Yeni sürüm eski `com.takipatlas.mobile` uygulama kimliğini korumalı, `versionCode` artmalı.
