# Takip Atlas Mobile

## v0.2.3 — Siyah ekranın nedenini ölçme

Bu sürümün amacı **Instagram girişindeki siyah ekranı düzelttiğini iddia etmek değil**, sorunun Android/WebView motorunda mı yoksa Instagram'ın web uygulamasında mı olduğunu ölçmektir.

- Tarayıcı ekranında **Tanı** → **Ölç**: WebView sürümü, ana sayfa/drawing olayları, JS hata türleri ve sayıları, kaynak hata kodları, DOM ve viewport sayıları.
- **Motor testi**: Aynı WebView içinde tamamen çevrimdışı, beyaz sayfalı büyük mavi test düğmesi. Ona dokun, sonra **Ölç**; `Yerel test tıklaması: 1` beklenir.
- **Kopyala**: yalnızca tanılama sayıları; şifre, çerez, profil, URL query, DOM metni veya ham console mesajı yok.
- Siyah Instagram ekranı varsa önce Tanı/Ölç/Kopyala, ardından Motor testi/Dokun/Ölç/Kopyala kıyaslaması yap.
- **Gerçek telefon verisi olmadan** site/renderer kök nedenine dair kesin hüküm verilemez.

Tam yorumlama matrisi: `docs/ADIM_1_023_SIYAH_EKRAN_TESHISI.md`.


## v0.2.2 — Giriş formu ve dokunma düzeltmesi

- İlk WebView ekranı Instagram'ın resmî `/accounts/login/` adresini açar.
- Gömülü Instagram karşılama ekranı çalışmazsa, uygulama üst çubuğundaki **Giriş formunu aç** düğmesi doğrudan giriş rotasına gider.
- WebView bağlantıları, form alanları ve kaydırma için dokunma olayları engellenmez; klavye odağı desteklenir.
- **Dış tarayıcı** yalnızca kullanıcı tarafından seçilebilen bir alternatif; harici tarayıcı oturumu uygulamanın çerez deposuna aktarılmaz.
- Gerçek Instagram girişinin tamamlanması fiziksel Android telefonda ayrıca test edilmelidir.


Android/Kotlin/Jetpack Compose uygulaması. **v0.2.0 bağlantı ve tarayıcı oturumu kilometre taşı**.

## Bu sürümde gerçekten çalışanlar

- Özenli, tek amaçlı bağlantı/profil başlangıç arayüzü.
- Büyük, açıkça tıklanabilir **Instagram'da giriş yap** düğmesi.
- Instagram girişini gerçek WebView içinde gösterme; geri, yenile, uygulamaya dön.
- Sadece Instagram/Facebook HTTPS sayfalarını içeride tutma; diğer HTTPS bağlantılarını sistem tarayıcısına yönlendirme.
- Sayfa yükleme ilerlemesi, bağlantı ve SSL hata mesajları, güvenli durdurma.
- Oturum çerezinin **varlığına** bakarak "oturum izi" gösterme; **girişin kesin doğrulandığı iddia edilmez**. Şifre, doğrulama kodu ve çerez değerleri loglanmaz veya SQLite'a yazılmaz.
- Oturum çerezlerinin WebView'in cihaz deposunda tutulması; açıkken/dönüşte yaşam döngüsü kontrolü.
- Instagram dosya seçici akışının Android sistem dosya seçicisine aktarılması.
- Room/SQLite hesap tablosu başlangıcı (henüz Instagram verileriyle doldurulmaz).
- GitHub Actions birim testleri ve Debug APK üretimi.

## Bu sürümde olmayanlar

Profil API'si, takipçi/takip edilen taraması, Instagram API bağlantısı, görevler, otomatik takipten çıkarma ve arka planda tarama **henüz yok**. Gerçek Instagram oturumu cihazda ayrıca denenmelidir; Instagram gömülü tarayıcıya kısıt koyabilir.

## Derleme

GitHub Actions > **Android — Debug APK** çalıştırması başarılıysa **Artifacts** altındaki `takip-atlas-mobile-debug-apk` ZIP'ini açıp içindeki APK'yı yükle.

Android SDK ile yerel: `./gradlew :app:testDebugUnitTest :app:assembleDebug`.

## Test planı (gerçek cihaz)

1. Android 10+ telefonda APK'yı aç.
2. **Instagram'da giriş yap** düğmesine bas: **tarayıcı görünmeli ve Instagram yüklenmeli**.
3. Giriş alanlarını doldur. Telefon klavyesi sayfayı kapatmamalı.
4. İki faktör/doğrulama istenirse Instagram sayfasında kendin tamamla.
5. **Bitir** ile ana ekrana dön. Oturum izi algılandıysa doğrulanmış hesap olarak gösterilmemeli.
6. Tekrar açınca mevcut WebView oturumuna dön.
7. Yenile, geri, kontrol et ve ağ kopması → tekrar dene işlevlerini test et.
8. Uygulamayı kapatıp açınca WebView oturumunun korunup korunmadığını kontrol et.

Bütün mimari ve geliştirme adımları: `docs/TEKNIK_SARTNAME_V1.md`. Bu sürümün ayrıntıları: `docs/ADIM_1_GIRIS_TARAYICI_V020.md`.
