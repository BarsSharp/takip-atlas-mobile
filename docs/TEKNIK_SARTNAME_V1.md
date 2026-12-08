---
title: "TAKİP ATLAS MOBILE — TAM UYGULAMA ŞARTNAMESİ"
subtitle: "Android tarayıcı çalışma zamanı, Instagram veri bağlantısı, SQLite, ekranlar, görevler, güvenlik, migrasyon ve doğrulama"
author: "Teknik tasarım ve kaynak kod incelemesi"
date: "7 Aralık 2026"
lang: tr-TR
---

# TAKİP ATLAS MOBILE
## Uçtan Uca Teknik Uygulama Şartnamesi — Sürüm 1.0

**Belgenin amacı:** Takip Atlas v0.7.16 Chrome uzantısının mevcut işlevlerini temel alarak, uzantıya bağımlı olmayan **yerel Android uygulamasının** tasarlanması, geliştirilmesi, test edilmesi ve kullanıma hazırlanması için tek başvuru belgesi sağlamak. Belgede gereksinimler, veri sözleşmeleri, modül tasarımı, giriş/çıkışlar, ekranlar, Android tarayıcı çalışma zamanı, bağlantılar, saklama ve kurtarma, doğrulama, riskler ve teslim kriterleri bulunur.

**Temel kullanıcı kararı:** Uygulama **telefonun arka planında çalışmayacak**. Kullanıcı Takip Atlas uygulamasını **ön planda kullanırken**, uygulamanın içindeki Chromium tabanlı tarayıcı oturumu normalde arayüzde görünmeden çalışacak; giriş, doğrulama ve kullanıcı müdahalesi gerektiğinde görünür olacak. Uygulama kapatıldığında otomatik tarama yapılmayacak. **Mobil uygulama bir Chrome uzantısı olmayacak ve uzantıyı çalıştırmaya ihtiyaç duymayacak.**

> **Gerçeklik sınırı / uygulanabilirlik:** Android, Room/SQLite, arayüz, arşiv, import/export ve güvenilir iş yürütme mekanizmalarının bu şartnameyle uygulanması mümkündür. Ancak Instagram'ın web oturumundan tam takipçi listelerini okumaya veya takipten çıkarmaya izin verip vermeyeceği ve üçüncü taraf otomasyonu hangi koşullarda kısıtlayacağı **dış bağımlılıktır**. Gömülü Chromium kullanılması, Instagram'ın uygulamayı Chrome ile aynı görmesini, doğrulama istememesini veya hesap kısıtlaması uygulamamasını garanti etmez. Bu nedenle belge, **kanıtlanmış işlevleri**, **tasarım kararlarını** ve **gerçek cihazda doğrulanması gereken entegrasyonları** ayırır. Erişim engellerini, CAPTCHA'yı veya hesap güvenliği kontrollerini aşan bir uygulama tasarlanmaz.

### Belge kaynakları ve doğrulama sınırı

- **İncelenen gerçek kaynak:** `takip-atlas-v0.7.16-otomatik-sqlite-esitleme(1).zip`, SHA-256 `1faeeb0af5d4a1abe07f85578ba37a5dad562460c2149d84b89901924be9e6ba`, 161 ZIP girdisi; `manifest.json` sürüm **0.7.16**.
- **Windows yardımcı programı:** `TakipAtlasHost/atlas_host.py`, host sürüm **0.7.8**, SQLite şema **2**.
- **Başlıca kaynaklar:** `core.js`, `modules/instagram-user.js`, `modules/instagram-user.d.ts`, `modules/scan-checkpoint.js`, `modules/follow-list-archive.js`, `modules/change-diff.js`, `modules/relationship-overrides.js`, `modules/durable-sync.js`, `content.js`, `page-bridge.js`, `background.js`, `dashboard.js`, `dashboard.html` ve `TakipAtlasHost/atlas_host.py`.
- **Mevcut doğrulama kanıtı:** Paketteki `docs/TEST_RAPORU_V0716.md` ve bağımsız kaynak incelemesindeki test sonucu **351 JS testi / 350 başarılı / 0 başarısız / 1 atlanan**. Bu **mobil uygulamanın test edildiği anlamına gelmez**.
- **[K]** = v0.7.16 **kaynak koduyla doğrulanan** davranış. **[T]** = mobil uygulama için **tasarım ve kabul kararı**. **[D]** = Instagram veya gerçek Android cihazıyla **doğrulanacak dış koşul**. Belgedeki örnek JSON'lar biçim sözleşmesidir; canlı servis yanıtı veya gerçek hesap verisi değildir.

---

# 1. Ürün vizyonu, kapsam ve kesin kararlar

## 1.1. Ürünün tanımı

Takip Atlas Mobile; kullanıcının kendi Instagram hesabındaki erişilebilir takip ilişkilerini yerel olarak izlemesine, zaman içinde değişiklikleri karşılaştırmasına, kayıtlı kullanıcılarını aramasına, listeler oluşturmasına, görevlerini yönetmesine, arşivleri incelemesine ve dışa aktarıp geri yüklemesine yönelik **yerel veri yönetimi uygulamasıdır**. Kullanıcıya gösterilen arayüz Instagram web sayfası değil, Takip Atlas'ın özgün Android ekranlarıdır. Tarayıcı motoru bir **alt sistem** olarak hizmet verir.

## 1.2. Kesin gereksinimler

| Kimlik | Gereksinim | Kaynak / Kabul ölçütü |
|---|---|---|
| ÜR-01 | Bağımsız Android uygulaması; MV3 uzantısı kurma gereği yok | [T] APK/AAB tek başına açılır |
| ÜR-02 | Chromium tabanlı uygulama içi tarayıcı; tek kullanıcı oturumu | [T] Android System WebView + AndroidX WebKit |
| ÜR-03 | Kullanıcı uygulamadayken tarayıcı çalışır, normal ekranlar tarayıcı göstermez | [T][D] görünür/gizli durum cihaz testleriyle kanıtlanır |
| ÜR-04 | Uygulama kapalıyken otomatik veri toplama, gizli servis, daemon, sürekli bildirim yok | [T] foreground yaşam döngüsü testi |
| ÜR-05 | Giriş, 2FA, challenge ve doğrulama her zaman kullanıcı tarafından görünür ekranda yapılır | [T] engel varken otomatik iş yok |
| ÜR-06 | Veri anahtarı değişmez sayısal Instagram PK; kullanıcı adı değişebilir | [K] `InstagramUser.pk` |
| ÜR-07 | Takip edilen / takipçi arşivi, iki bağımsız ilerleme göstergesi, kontrol noktası | [K] `core.js`, `scan-progress-ui.js` |
| ÜR-08 | Eksik tarama ile değişiklik veya yıkıcı eylem kararı üretme | [K][T] otomatik engelleme |
| ÜR-09 | Yerel veritabanı uygulamanın ana kayıt kaynağı; internet yokken arşive erişim | [T] Room/SQLite, tamamen çevrimdışı okuma |
| ÜR-10 | Profildeki takipçi/takip edilen sayıları tıklanabilir; tekrar liste kartları yok | Kullanıcının son tasarım talebi |
| ÜR-11 | Menüde gereksiz marka açıklaması/Yardım bölümü yok; tek ana kaydırma alanı | Kullanıcının son tasarım talebi |
| ÜR-12 | Grafit/lacivert + mavi tema, açık/koyu mod; anlaşılır hata ve durum göstergeleri | [K] v0.7.15/16 görünümü |
| ÜR-13 | Kullanıcılar, Arama, Görevler, İstatistikler, Veritabanı, Loglar, Ayarlar, Profil | [K] 8 bölüm |
| ÜR-14 | Gerçek veriye dokunan riskli işlem açık kullanıcı onayı ve sonucun bağımsız doğrulanmasıyla yürür | [T] asla belirsiz POST tekrarı yok |
| ÜR-15 | Eski uzantı yedeklerini ve v0.7.16 SQLite'yı **veri kaybetmeden** içe aktarabilme | [T] şema/kimlik/uzlaşma testleri |
| ÜR-16 | Dışa aktarım, bütünlük doğrulaması, geri yükleme önizlemesi, açık onay, test edilmiş kurtarma | [T] restore drill |
| ÜR-17 | Oturum şifresi, çerez, CSRF, özel token vb. loga, analiz dosyasına, düz metin SQLite'a yazılmaz | [K][T] güvenlik testleri |
| ÜR-18 | Etkin kısıtlamayı, CAPTCHA'yı, 2FA'yı, güvenlik kontrolünü veya 429'u geçmeye yönelik gizleme/atlatma yok | [T] risk politikası |

## 1.3. Kapsam dışı

- iOS, bulut arka ucu, abonelik, kullanıcı takip sunucusu, uzaktaki cron taramaları, hesap kiralama, proxy havuzu.
- Instagram ile hesap parolası paylaşan özel giriş formları; kullanıcının şifresi yalnızca Instagram'ın kendi giriş ekranına girilir.
- Sahte cihaz parmak izi/UA taklidi, CAPTCHA çözme, doğrulama atlatma, anti-bot algılama kaçınması, resmi erişim sınırlamasını zorla aşma.
- Toplu/kontrolsüz takipten çıkarma, sessiz hesap değiştirme, doğrulanmamış ilişki durumuna göre otomatik yıkıcı işlem.
- Kaynağı doğrulanmadan Instagram'ın tüm özel web API'lerini kalıcı/kamusal sözleşme kabul etmek.

## 1.4. Dağıtım stratejisi

**Birinci hedef:** Android 10+ (API 29+) üzerinde iç test; gerçek pazar dağıtımı için minimum/target SDK, Google Play gereklilikleri, güvenlik ve politika değerlendirmesi son geliştirme döneminde güncellenir. Android uygulama kimliği sabit bir paket adı seçildikten sonra değiştirilmez; imza anahtarı güvenle saklanır. Play Store yayını ayrıca politika kontrolünden geçer; ilk sürüm yan yüklenen APK ile test edilebilir.

---

# 2. Teknoloji, mimari ve modüler proje ağacı

## 2.1. Teknoloji seçimi [T]

| Katman | Seçim | Gerekçe |
|---|---|---|
| İşletim sistemi | Android, Kotlin | Android yaşam döngüsüne, WebView'e ve SQLite'a doğrudan erişim |
| Arayüz | Jetpack Compose + Material 3 | Tek etkin sayfa/akış, erişilebilirlik, reaktif ekranlar |
| Mimari | Modüler Clean Architecture + MVVM/UDF | Tarayıcı ile veri/sunum sınırlarını ayırma |
| Tarayıcı motoru | Android System WebView (Chromium) | OS ile güncellenen gerçek web motoru; fork bakım yükü yok |
| Tarayıcı kontrolü | AndroidX WebKit | Feature-gated belge başlangıcı script, köken kontrollü mesajlaşma vb. |
| Kimlik/oturum | Android WebView CookieManager'ın izole uygulama profili | Çerezler uygulama sandbox'ında; Chrome'dan çerez aktarma yok |
| Kalıcı depo | Room 2.8.5 / SQLite ve açık migration testleri | 7 Aralık 2026 için Room 2.x belgeli kararlı yol; Room 3'ü ayrı teknik kararla değerlendirme |
| Async | Kotlin Coroutines, StateFlow | Sıralı iş yürütme ve ekran durum akışları |
| Küçük ayarlar | DataStore Preferences | Tema, onaylar ve kullanıcı ayarları |
| Hassas sırlar | Android Keystore ile anahtar yönetimi | Yedek şifreleme ve gerekliyse uygulama sırları |
| Arşiv | SQLite transaction + dışa aktarılabilir `.atlasmobile` ZIP | Snapshot, özdeşlik, ilişkiler ve yedeklerin tutarlılığı |
| Test | JUnit, Turbine, Robolectric, Compose UI testleri, gerçek Android cihazları | Saf çekirdek + WebView gerçek ortam farklılıkları |
| Ağ gözlemi | WebView navigation/error callbacks + kendi tanımlı sözleşmelerin metaverisi | Çerez/yanıt gövdelerini toplu olarak kopyalamamak |

**Bağımlılık sabitleme:** `libs.versions.toml` içinde **kararlı sürümler** sabitlenir; AndroidX WebKit API'lerinde her kullanımdan önce `WebViewFeature.isFeatureSupported(...)` çağrılır. `document start` ve mesajlaşma desteği cihazdaki WebView sağlayıcısına da bağlıdır. Room 3.x 2026'da ayrı paket adında bulunduğu için, Room 2.x'ten yükseltme **ayrı migration işidir**; sessiz değiştirilmez. Resmi kaynaklar bölüm 21'de verilmiştir.

## 2.2. Birincil veri akışı

```text
[Android Compose UI]
    | Kullanıcı: giriş / tarama / arama / arşiv / onay
    v
[Application Coordinator / ViewModels]
    |                     ^ SQLite StateFlow
    v                     |
[Browser Runtime]         [Repositories + Room DB]
    |  session / nav      ^  ^                 |
    v                     |  | transaction     v
[Chromium System WebView]--+ [Parser/Normalizer/Diff] [Backup/Import/Export]
    | Same-origin site page
    v
[Instagram web / yetki verilen veri]
```

**Birincil gerçek:** SQLite, kullanılabilir hesap verilerinin tek yerel otoritesi. WebView bir *veri kaynağı* ve oturum bileşenidir; dahili Chrome `storage.local`, IndexedDB outbox veya Windows Native Messaging **mobilde bulunmaz**. Bu, v0.7.16'da görülen host-instance ve eski snapshot outbox kilitlenmelerini tekrar etmemek içindir.

## 2.3. Önerilen modül ağacı

```text
TakipAtlasMobile/
  settings.gradle.kts
  build.gradle.kts
  gradle/libs.versions.toml
  app/
    AndroidManifest.xml
    MainActivity.kt
    TakipAtlasApp.kt
    navigation/AtlasNavGraph.kt
    theme/{Color,Type,Theme}.kt
    ui/{profile,users,search,tasks,stats,database,logs,settings,auth}/
  core/model/
    InstagramUser.kt,Account.kt,Snapshot.kt,ScanJob.kt,Action.kt
    ResultEnvelope.kt,ErrorCode.kt,DataSource.kt
  core/domain/
    NormalizeUserUseCase.kt,CompareRelationshipsUseCase.kt
    RunScanUseCase.kt,CheckResumeUseCase.kt,UnfollowEligibilityUseCase.kt
    ImportBackupUseCase.kt,ExportBackupUseCase.kt
  core/browser-api/
    BrowserRuntime.kt,BrowserSession.kt,BrowserEvent.kt
    BrowserCommand.kt,BrowserResult.kt,ConnectionAdapter.kt
  browser-webview/
    AtlasWebViewRuntime.kt,InstagramNavigationClient.kt
    BrowserSessionManager.kt,AtlasBridge.kt,WebViewFeatureGate.kt
    BrowserLifecycle.kt,RendererRecovery.kt,SessionHealthMonitor.kt
  data/db/
    AtlasDatabase.kt,entities/,dao/,migrations/,DbIntegrity.kt
  data/repository/
    AccountRepository.kt,UserRepository.kt,ScanRepository.kt
    RelationshipRepository.kt,JobRepository.kt,LogRepository.kt
    BackupRepository.kt
  integration/instagram/
    InstagramAdapter.kt,AllowedCapabilities.kt
    WebDataParser.kt,ResponseValidator.kt,UserIdentityVerifier.kt
    InstagramSessionStatus.kt
  feature/importlegacy/
    V0716PortableBackupImporter.kt,LegacySqliteImporter.kt
  tests/
    unit/,instrumented/,integration/,fixtures/,recovery/,security/
  docs/
    ADR/,contracts/,test-plans/,release/
```

**Bağımlılık yönü:** `ui -> domain -> repository interfaces`; `browser-webview` domain API'sini uygular fakat domain Android/WebView sınıfı bilmez. `integration/instagram` yalnızca `BrowserRuntime` üzerinden iletişim kurar. `data/db` Instagram'a doğrudan ağ isteği atmaz. `TaskEngine` hiçbir zaman doğrudan UI'dan WebView'e rastgele JavaScript göndermez.

## 2.4. Uygulama kontrol ilkeleri

1. Her hesap ve aktif tarama için **tek seri iş yürütücüsü**; çakışan `START_SCAN` çağrıları reddedilir.
2. Tüm ağ bağlantıları HTTPS. Giriş ve hesap doğrulaması sadece izin verilen gerçek Instagram adreslerinde.
3. Özellikle tarama durumunda **önce veritabanı transaction commit**, sonra ilerleme/durum güncellemesi.
4. Oturum hatası veya site kısıtı bulunduğunda tüm entegrasyon işleri durur; kullanıcıya görünür neden verilir.
5. Kapatılan uygulamada `ScanJob` `paused_app_background`/`paused_app_closed` durumuna alınır; yeniden açılınca **otomatik yeniden başlatılmaz**, kullanıcının devam onayı gerekir.
6. Verinin kaynağı (`source`) ve gözlemlenme zamanı (`observedAt`) her yerde saklanır; boş/eksik alan önceki doğru alanı silmez.
7. Hesap değişiminde tarama/işlem sırası durur; başka hesaba ait veriler asla birleştirilmez.

---

# 3. Android Browser Runtime — eksiksiz tasarım

## 3.1. Neden sadece bir WebView nesnesi değil?

**WebView motor**, **Atlas Browser Runtime ise motorun çevresinde inşa edilen uygulama altyapısıdır**. Runtime şunları kapsar: tek oturum yönetimi, izinli gezinme, login/challenge görünürlük yönetimi, durum makinesi, kontrollü JS köprüsü, komut-yanıt kimlikleri, zaman aşımı, tek seferlik işleme, event logları, renderer recovery, foreground yaşam döngüsü, oturum sağlık denetimi ve hata sınıflandırması.

### Bileşenler

| Bileşen | Sorumluluk | Girdi | Çıktı |
|---|---|---|---|
| `WebViewFactory` | Güvenli WebView kurulumunu üretir | Activity, config | WebView / hata |
| `BrowserLifecycle` | foreground/stop/destroy olayları | Lifecycle events | aktif/pasif, cleanup |
| `NavigationPolicy` | Yalnızca izinli navigasyonu değerlendirir | URL, redirect, initiator | ALLOW/EXTERNAL/BLOCK |
| `SessionManager` | Giriş durumunu ve hesap eşleşmesini izler | DOM/sayfa değişimi, hesap PK | SessionState |
| `VisibilityController` | Giriş gerektiğinde tarayıcıyı gösterir | auth state, user action | Visible/Embedded/Unavailable |
| `CommandQueue` | Tek seri komut, süre sınırı ve iptal | BrowserCommand | BrowserResult |
| `Bridge` | Onaylı JS→Kotlin mesajlarını doğrular | event, origin, requestId | typed event |
| `RendererRecovery` | Çöken WebView'i güvenli yeniler | onRenderProcessGone | paused job + fresh view |
| `HealthMonitor` | Site / oturum / bağlantı sağlık durumunu tanımlar | navigation, heartbeat | ready/degraded/challenge/offline |
| `AuditLogger` | Gizli verisiz tanılama | sanitized event | SQLite event |

## 3.2. WebView kurulumu — uygulama talimatları

1. Activity oluşturulduğunda `AtlasWebViewRuntime` tekil UI-scope nesne olarak hazırlanır. Çoklu oturum ancak açık ürün gereksinimi ve gerçek test sonrası değerlendirilebilir. Android `WebView` metodlarının çoğu **UI thread** üzerinde çalıştırılır.
2. `WebView(context = Activity)` kullan; yalnızca `Application` context'e güvenme: doğrulama penceresi, dosya seçici, autofill gibi bileşenler Activity isteyebilir.
3. `settings.javaScriptEnabled = true` yalnızca gerçek Instagram sayfasına ihtiyaç olduğu için; başka kaynaklarda kapalı/izole. `domStorageEnabled = true` gerektiğinde. `allowFileAccess = false`, `allowContentAccess` yalnızca gerekirse, `allowFileAccessFromFileURLs=false`, `allowUniversalAccessFromFileURLs=false`, `mixedContentMode=MIXED_CONTENT_NEVER_ALLOW`, `javaScriptCanOpenWindowsAutomatically=false` varsayılan. Gereksiz medya, kamera, mikrofon ve konum izinlerini verme.
4. `CookieManager` ile tarayıcının **kendi** yerel oturum deposu kullanılır; `setAcceptCookie(true)` ihtiyaca göre; üçüncü taraf çerezlerini varsayılan engelli tut, giriş akışı gerektiriyorsa somut gerekçe ile gözden geçir. Giriş tamamlandığında veya uygulama kontrollü kapandığında `CookieManager.flush()`; çerez değerlerini asla loglama.
5. `WebViewClient` yönlendirme, sayfa bitişi, ana çerçeve HTTP hatası, TLS hatası, ağ hatası, renderer kaybı ve Safe Browsing hatalarını gözler. Sertifika hatalarında **`handler.proceed()` çağrısı yapma**; işlemi durdur.
6. `WebChromeClient` JS uyarıları, kullanıcıya görünmesi gereken izin istemleri ve dosya seçici olaylarını yönetir; oturum doğrulaması sırasında tarayıcı görünür olur.
7. `WebView.getCurrentWebViewPackage()` ile sağlayıcı/sürüm loglanabilir; kullanıcı kimliği/oturum materyali loglanmaz. Sistem WebView güncelliği kontrol edilebilir, fakat kullanıcıyı **sahte Chrome** gibi göstermek için UA manipülasyonu yapılmaz.
8. `WebViewFeature.WEB_MESSAGE_LISTENER` ve `DOCUMENT_START_SCRIPT` desteklerini **runtime** tespit et; destek yoksa gizlice güvensiz `addJavascriptInterface` yoluna geçme. İlgili özellik devre dışı/hata olarak göster ve alternatif yöntem değerlendir.
9. Sayfa yüklenmesi tamamlandı demek, oturumun kimliği doğrulandı demek değildir. `READY` için gerçek oturum/kimlik eşleşmesi ve istenen yetkinin çalışması **ayrıca** gerekir.
10. Güvenilir, tek bir WebView örneği kullan; login için başka uygulamaya geçmek istiyorsa kullanıcıya karar verdir. Instagram uygulamasının veya Chrome'un çerezleri otomatik paylaşılmaz.

### Kotlin yapılandırma örneği (uyarlanacak iskelet)

```kotlin
fun createInstagramWebView(activity: Activity): WebView = WebView(activity).apply {
    settings.javaScriptEnabled = true
    settings.domStorageEnabled = true
    settings.allowFileAccess = false
    settings.allowFileAccessFromFileURLs = false
    settings.allowUniversalAccessFromFileURLs = false
    settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
    settings.javaScriptCanOpenWindowsAutomatically = false
    settings.setSupportMultipleWindows(false)
    webViewClient = AtlasNavigationClient(/* runtime callbacks */)
    webChromeClient = AtlasChromeClient(/* user-visible prompts */)
    setBackgroundColor(android.graphics.Color.TRANSPARENT)
}
```

> Bu kod **başlangıç şablonudur**, tek başına güvenli bağlantı uygulaması değildir. Uygulamada güvenli navigasyon, izinler, köprü ve lifecycle kuralları ayrı sınıflarda tamamlanacaktır. Üçüncü taraf web sayfasına açılan Native bridge'in vereceği yetkiler **minimal** kalmalıdır.

## 3.3. Görünmeyen tarayıcı nasıl kullanılacak?

- **Görünürlük durumları:** `AUTH_VISIBLE` (giriş/2FA), `RUNNING_EMBEDDED` (uygulama içi veri işi), `SUSPENDED` (foreground değil), `FAILED` (renderer/site hatası), `DESTROYED`.
- WebView'in `GONE`, `INVISIBLE`, view ağacından çıkarılmış veya 1×1 görünümlü olması halinde JavaScript/timer/ağ davranışlarının **garanti edilmediğini** varsay. Belirli bir “görünmez hack” üzerine ürün gereksinimi inşa etme. Tam ekran olmayan oturum kapsayıcısını gerçek cihazlarda test et; kötü davranış gözlenirse işlem sırasında kullanıcıya tarayıcıya ayrılmış dar/görünür bir çalışma paneli göster.
- Tarayıcı *başka uygulamadayken* çalışmak zorunda değil. `ProcessLifecycleOwner` ON_STOP/ON_PAUSE durumunda scheduler yeni adım başlatmaz; mevcut ağ adımını kontrolsüz uzatmaz, yerel checkpoint tutar ve UI'ya son durumu bildirir.
- Giriş/2FA ekranı çıkarsa modal veya tam sayfa **Instagram'a ait gerçek WebView** görünür; kullanıcı müdahalesi tamamlanana kadar iş yapma.
- Uygulama öldürülürse WebView belleği yok olur. Tekrar açıldığında çerez deposu üzerinden aynı hesabın geri gelip gelmediği **yeniden** doğrulanır.
- Android WebView renderer süreci Activity'den ayrı olabilir; `onRenderProcessGone` çağrısından sonra eski `WebView` kullanılmaz; referanslar temizlenir, yeni örnek oluşturulur, iş `PAUSED_RENDERER` olur; otomatik yıkıcı işlem tekrarlanmaz.

## 3.4. Runtime durumu — açık sonlu durum makinesi

```text
NOT_CREATED
  -> CREATING
  -> NAVIGATING
  -> AUTH_REQUIRED ----(user opens)----> AUTH_VISIBLE
  -> IDENTITY_CHECK
  -> READY_IDLE <----> READY_WORKING
  -> PAUSED_NETWORK / PAUSED_APP / PAUSED_POLICY / PAUSED_RENDERER
  -> REPAIRING (ONLY bounded explicit recovery)
  -> READY_IDLE or BLOCKED
  -> DESTROYING -> DESTROYED
```

| Mevcut | Olay | Yeni | Veri/eylem |
|---|---|---|---|
| NAVIGATING | Login ekranına yönlendi | AUTH_REQUIRED | tarama durur; giriş görünür |
| AUTH_VISIBLE | Kullanıcı giriş yaptı | IDENTITY_CHECK | viewer PK'yi doğrula |
| IDENTITY_CHECK | PK beklenen hesapla eşleşti | READY_IDLE | hesap bağlandı |
| IDENTITY_CHECK | PK değişti veya belirsiz | BLOCKED_ACCOUNT | hiçbir veri aktarma; seçim iste |
| READY_WORKING | Ana frame 401/403/challenge | PAUSED_POLICY | otomatik tekrar yok |
| READY_WORKING | 429 / Retry-After | PAUSED_POLICY | sunucu sınırlamasına uy; kullanıcıya bildir |
| READY_WORKING | Ağ geçici koptu | PAUSED_NETWORK | checkpoint commit, sınırlı retry |
| READY_WORKING | Renderer kapandı | PAUSED_RENDERER | WebView yeniden oluştur, mutasyon belirsiz |
| READY_WORKING | Kullanıcı durdurdu | PAUSED_USER | güvenli adım sınırında iptal |
| READY_WORKING | Tüm veriler doğrulandı | READY_IDLE | atomik snapshot tamamla |
| Any | App background/destroy | PAUSED_APP/DESTROYED | yeni ağ işi başlatma |

## 3.5. Köprü: sayfa ↔ Android iletişim modeli

**Öncelik:** WebView ile Android arasında açıkça tanımlanmış, yönü sınırlı, en az yetki veren mesajlaşma. AndroidX `WebViewCompat.addWebMessageListener` bir sayfaya köprü nesnesi sunar; **Instagram'a ait scriptler de bu nesneyi görebileceğinden**, köprü **dosya, SQLite sorgusu, token okuma, keychain, Android intent veya keyfi HTTP isteği** gibi güçlü yöntemler sağlamaz.

**Native'e kabul edilebilecek dar mesajlar:** `BRIDGE_READY`, `PAGE_STATUS`, `DATA_PAGE_RESULT` (izin verilen ve doğrulanmış kaynak/işleme bağlı), `PAGE_ERROR`, `AUTH_REQUIRED`. Her mesajda `protocolVersion`, `requestId`, `sessionEpoch`, `accountPk`, `kind`, `payload`, `observedAt` bulunur. Android tarafında kayıtlı outstanding command yoksa `DATA_PAGE_RESULT` **atılır**. Hesap kimliği ve URL kökeni her cevapta yeniden kontrol edilir.

Örnek sonuç zarfı [T]:

```json
{
  "protocolVersion": 1,
  "requestId": "f470b0cb-76f2-4cf4-8e88-2a086a09c06a",
  "sessionEpoch": 8,
  "accountPk": "1234567890",
  "kind": "DATA_PAGE_RESULT",
  "observedAt": 1796600000000,
  "payload": {
    "listKind": "following",
    "users": [{"pk":"7654321098","username":"ornek_hesap"}],
    "hasMore": false,
    "nextCursor": null
  }
}
```

Bu mesaj **gerçek Instagram yanıtının garantili biçimi değildir**; `InstagramAdapter` için Takip Atlas'ın **kendi normalize edilmiş iç sözleşmesidir**. Özel web isteklerinin parametreleri/hassas oturum belirteçleri bu yapıya taşınmaz.

**Bridge doğrulaması, sırasıyla:** (1) yalnızca `https://www.instagram.com` ve açıkça izin verilmiş eşdeğer HTTPS kökeni; (2) `isMainFrame` ve oturum navigasyonunun izinli oluşu; (3) `protocolVersion` desteklenir; (4) `requestId` pending tablosunda; (5) `sessionEpoch` eşit; (6) `accountPk` doğrulanmış aktif hesaba eşit; (7) tür ve JSON şema geçerli; (8) payload byte/öğe limitleri uygun; (9) ilgili komut zaman aşımına uğramamış; (10) sonuç Room transaction ile yazılır. Bridge **uzak sayfayı güvenilir bir uygulama sunucusuna dönüştürmez**; bu yüzden en az yetki zorunludur.

## 3.6. `BrowserRuntime` Kotlin arayüz sözleşmesi

```kotlin
interface BrowserRuntime {
    val state: StateFlow<BrowserState>
    val events: SharedFlow<BrowserEvent>
    suspend fun initialize(): BrowserResult<Unit>
    suspend fun showLogin(): BrowserResult<Unit>
    suspend fun verifyIdentity(expectedPk: String?): BrowserResult<ViewerIdentity>
    suspend fun runReadOnly(command: ReadCommand): BrowserResult<ReadPayload>
    suspend fun cancel(requestId: String): BrowserResult<Unit>
    suspend fun pause(reason: PauseReason)
    suspend fun close()
}

sealed interface BrowserState {
    data object NotCreated : BrowserState
    data object AuthRequired : BrowserState
    data class Ready(val viewerPk: String, val epoch: Long) : BrowserState
    data class Busy(val jobId: String, val epoch: Long) : BrowserState
    data class Paused(val reason: PauseReason) : BrowserState
    data class Failed(val code: String) : BrowserState
}

data class ReadCommand(
    val requestId: String,
    val accountPk: String,
    val capability: DataCapability,
    val cursor: String? = null,
    val deadlineMillis: Long
)
```

Her methodun dönüşünde `ok`, `code`, `messageKey`, `data?`, `elapsedMs`, `requestId`, `observedAt`, `retryClass` bulunur. `retryClass` = `NEVER`, `AFTER_USER`, `AFTER_CONNECTIVITY`, `AFTER_SERVER_PERMISSION`, `SAFE_IDEMPOTENT` seçeneklerinden biri; **otomatik mutasyon tekrarı** için hiçbir zaman tek başına izin sayılmaz.

## 3.7. Tarayıcı alternatifine geçiş sözleşmesi

`BrowserRuntime` platformdan bağımsız olduğu için gerektiğinde `GeckoBrowserRuntime` prototipi yazılabilir. Alternatif motoru devreye alma şartı: en az 3 gerçek Android cihazında WebView görünürlük/oturum/üçüncü taraf sayfa uyumluluğu testinin başarısız olması ve GeckoView deneyinin aynı şartlarda ölçülebilir biçimde daha iyi çıkmasıdır. İki motor **aynı veri doğrulama, politika ve SQLite sözleşmelerini** kullanır.

---
# 4. Instagram bağlantıları, web veri akışı ve erişim sözleşmeleri

## 4.1. Bağlantı türleri ve ağ sahipliği

**Bağlantı A — Instagram web oturumu:** Android `WebView.loadUrl("https://www.instagram.com/")` ile HTTPS sayfasına gider. Kullanıcının girdiği kimlik bilgileri Instagram sayfasına aittir; Takip Atlas bunları toplamaz. Oturum çerezlerini WebView altyapısı kendi sandbox'ında tutar; app tarafında `Cookie` header'ını üretip kopyalamak tasarım gereği yasaktır.

**Bağlantı B — WebView ↔ Android:** Uygulama içi `BrowserRuntime` komutları ve sınırlı olay mesajları. Yerel süreç sınırı; yalnızca onaylı türler, hesap ve origin doğrulaması; çok büyük yanıtları küçük sayfa sonuçlarına bölme. Instagram'a gönderilecek **keyfi URL/HTTP header** komutu desteklenmez.

**Bağlantı C — Android ↔ SQLite:** Room DAO üzerinden **doğrudan** transaction. Ağ portu, ayrı localhost sunucu, Windows Native Messaging veya Python host **yok**. Room yazmaları worker thread/coroutine üzerinde; UI sadece `StateFlow` dinler.

**Bağlantı D — İçe/dışa aktarma:** Kullanıcının Android dosya seçici (Storage Access Framework) üzerinden seçtiği JSON/ZIP/SQLite yedekleri. Kullanıcı seçimi olmadan dosya tarama veya Google Drive bağlantısı kurulmaz.

**Bağlantı E — Dış profiller/CDN:** Profil resmi, Instagram veya izin verilen CDN adreslerinden HTTPS üzerinden WebView'in standart yükleyicisiyle gelir. Uygulama profil URL'sini doğrular; medya dosyasını indirmek ve uzun süre saklamak için ayrıca veri minimizasyonu kararı gerekir. Profil resimlerinin erişimi de servis politikasına tabidir.

**Bağlantı F — Meta resmi API (opsiyonel):** Desteklenen izinler ve hesap türleri için **ayrı** OAuth/Graph API adaptörü. Resmî Instagram API'nin erişemediği tam kişi listeleri için çalışıyormuş gibi sunulmaz. Kullanıcı arayüzü başarısız/izin dışı işlemleri açıkça gösterir.

## 4.2. Canlı servis için sözleşme gerçeği

**[K]** Eski uzantı, Instagram'ın **belgelenmemiş web uç noktalarını** ve aynı oturumun site istemcisini kullanıyor. **[D]** Bu uç noktaların gelecekte çalışacağı, mobil WebView'de aynı şekilde erişilebileceği, otomasyona izin verileceği veya hesabı kısıtlamayacağı **doğrulanmış değildir**. Bu nedenle aşağıdaki envanter **eski kaynakta mevcut davranışın haritasıdır**, yeni uygulamaya üretim garantisi veren resmî API listesi değildir. Veri erişimi, uygulamanın gerçek cihazdaki prototipiyle test edilmeden ürünün kilit fonksiyonu “hazır” kabul edilmeyecek.

### v0.7.16 gerçek uç nokta envanteri [K]

| Niyet | Eski kaynak ve metot | Girdi (özet) | Çıktı (eski kodun kullandığı) | Mobil karar |
|---|---|---|---|---|
| Oturumu tanıma | `modules/headless-session.js`: `GET /api/v1/accounts/current_user/?edit=true` | Geçerli oturum | doğrulanmış viewer hesabı veya hata | **[D]** WebView'de desteklenmesi doğrulanır; kullanıcı onayı / resmi yollar tercih edilir |
| Web profil bilgisi | `content.js`, `modules/search-transport.js`: `GET /api/v1/users/web_profile_info/?username=...` | doğru kullanıcı adı | `data.user` / profil alanları | **[D]** isim–PK eşleşmesi zorunlu |
| Takip edilenler | `page-bridge.js`, `headless-session.js`: `GET /api/v1/friendships/{PK}/following/` | hedef PK, cursor, sayfa isteği | `users[]`, `has_more`, `next_max_id` | **[D]** hesabın erişim yetkisi ve şema test edilmeli |
| Takipçiler | aynı: `GET /api/v1/friendships/{PK}/followers/` | hedef PK, cursor | `users[]`, `has_more`, `next_max_id` | **[D]** kısmi/engellenmiş sayfa tamamlanmış sayılmaz |
| Arama | `modules/search-transport.js`: `GET /web/search/topsearch/` ve `GET /api/v1/web/search/topsearch/` | query | normalleştirilmiş arama kullanıcıları | **[D]** şema değişir; URL asla serbest kullanıcı girdisinden oluşturulmaz |
| Arama | `modules/search-transport.js`: `POST /api/graphql` (query sınıfı `PolarisSearchBoxRefetchableQuery`) | kullanıcı sorgusu / servis tarafından üretilen dinamik istek bilgisi | arama sonuç zarfı | **[D]** GraphQL doküman kimliği değişkendir; hardcode bakım/erişim garantisi değildir |
| Hesap zenginleştirme | `page-bridge.js`: `POST /api/graphql` (profil/hover sorguları) | PK, onaylı profil yeteneği | profil alanları | **[D]** profile/hover sorgusu site sürümüyle değişebilir |
| İlişki durumu | `page-bridge.js`: `POST /api/v1/friendships/show_many/` | PK listesi | relationship status | **[D]** hesap/işlem yetkisi kontrol edilir |
| Takipten çıkarma | `page-bridge.js`: `POST /api/v1/friendships/destroy/{PK}/` | açık kullanıcı onayı, hedef PK, servis kimlik doğrulaması | kabul + bağımsız ilişki doğrulaması | **[D] / yüksek risk**; belirsiz sonuçta mutasyon **tekrar edilmez** |

**Bu tablodan özel POST isteklerini yeniden üretmek için hazır header/token tarifi çıkarılmamalıdır.** Eski kodda `fb_dtsg`, CSRF, site revizyonu ve GraphQL belge ID'si gibi oturuma özel değerler bulunuyor. Bunların dinamik olması, resmî erişim sözleşmesi oldukları anlamına gelmez. Mobil tasarım, bu tür değerleri **ele geçirerek kullanıcı doğrulamasını aşmaya çalışmaz**. Servis ve platform koşulları uyumlu bir entegrasyon doğrulanmazsa ilgili canlı özelliğin yerini **kullanıcının seçtiği dışa aktarılmış veriyi analiz etme** akışı alır.

## 4.3. Instagram veri adaptörünün tek giriş noktası

```kotlin
interface InstagramDataAdapter {
    suspend fun capabilities(): CapabilityReport
    suspend fun currentViewer(): AtlasResult<ViewerIdentity>
    suspend fun readOwnProfile(): AtlasResult<InstagramUser>
    suspend fun searchUsers(query: String): AtlasResult<List<InstagramUser>>
    suspend fun readListPage(
        viewerPk: String, kind: RelationshipKind, cursor: String?
    ): AtlasResult<ListPage>
    suspend fun readRelationship(viewerPk: String, subjectPk: String): AtlasResult<RelationshipStatus>
    suspend fun requestUserConfirmedUnfollow(
        approval: UnfollowApproval, subjectPk: String
    ): AtlasResult<MutationReceipt>
}
```

**Girdi doğrulama:** `viewerPk` ve `subjectPk` = yalnızca `^[0-9]{1,30}$`; `kind` = `FOLLOWING` veya `FOLLOWERS`; `cursor` UTF-8 <=1024 ve yalnızca önceki doğrulanmış sayfa yanıtından alınmış; `query` trimlenmiş makul uzunlukta metin; `approval` yalnızca kullanıcı onayı ekranının tek kullanımlık transaction kaydıyla eşleşir.

**Çıktı doğrulama:** Her read `ok/partial/error`, servis yeteneği, `requestId`, `viewerPk`, `observedAt`, `source`, `schemaVersion` ve normalleştirilmiş payload sunar. Android UI doğrudan internet JSON'unu render etmez; parse → validate → normalize → SQLite → ekran.

## 4.4. Oturum açma ve hesabı bağlama — adım adım

1. İlk açılışta `SessionStatus=UNBOUND`, SQLite'da aktif hesap seçimi bulunmaz.
2. Kullanıcı **“Instagram'a giriş yap”** düğmesine basar. WebView gerçek `https://www.instagram.com/` sayfasını **görünür** açar; gereksiz otomatik form doldurma yapılmaz.
3. Login tamamlanınca tarayıcı login sayfasından çıkar; uygulama kimlik doğrulama kontrolünü başlatır. Sadece çerez varlığı `AUTHENTICATED` sayılmaz.
4. `currentViewer()` ile dönen sayısal PK ve kullanıcı adı doğrulanır. `pk` geçerli değilse `IDENTITY_UNVERIFIED`; profil resmi yok diye kullanıcı reddedilmez. Hesap adını sessizce başka PK ile birleştirme.
5. İsteğe bağlı kullanıcı hesabı kaydı: PK, username, fullName, avatarUrl, source, `verifiedAt`, `lastConnectedAt`; SQLite transaction; `activeAccountPk` DataStore'a yazılır.
6. Kullanıcı daha önce farklı bir PK bağladıysa `ACCOUNT_SWITCH_REVIEW`; tarama ve riskli görevler durur; yeni hesap için ayrı arşiv açılır.
7. Hesap bağlıysa ve veri okuma yeteneği varsa normal Takip Atlas UI'ya dön. WebView oturumunu yok etme; tekrar açmada oturum geçerli mi kontrol et.
8. Instagram 2FA, checkpoint, şifre sıfırlama, hesap onayı, “suspicious login” vb. isterse `AUTH_ACTION_REQUIRED`. Tarayıcıyı kullanıcıya göster; tamamlandıktan sonra `currentViewer()` ile tekrar doğrula. Otomatik tekrar veya doğrulama atlatma yok.
9. Çıkış yapma: Kullanıcı açık onayı; öncelikle işleri durdur, SQLite arşivini **silme**; oturum/cookie temizliği açık “Instagram'dan çıkış” işlemi üzerinden ayrı yönetilir. Birden fazla hesap istenirse her biri için **ayrı hesap veri modeli** ve güvenli oturum geçişi gerekir; WebView'in tek varsayılan çerez profilinin hesaba göre otomatik ayrılmadığı unutulmaz.

### Ekrana gösterilecek oturum durumları

`Giriş yapılmadı`; `Giriş bekleniyor`; `Hesap doğrulanıyor`; `Bağlı: @kullanıcı`; `Bağlantı zayıf`; `Instagram doğrulaması gerekiyor`; `Yetki yok`; `İstek sınırlandı`; `Çevrimdışı arşiv açık`; `Beklenen hesap farklı`; `Tarayıcı yeniden başlatılmalı`.

## 4.5. Tam tarama iş akışı — iki bağımsız liste

**Önkoşullar:** Uygulama ön planda; `READY_IDLE` + viewer PK eşleşiyor; `READ_OWN_FOLLOWING`/`READ_OWN_FOLLOWERS` yetenekleri gerçek cihaz testinde kullanılabilir; bir aktif tarama yok; yeterli disk alanı; SQLite integrity OK. Bunlardan biri eksikse “başlat” etkinleşmez veya açıklayıcı hata gösterir.

**İşlem:**

1. `ScanJob` UUID oluştur; `accountPk`, `startedAt`, `status=RUNNING`, `stage=FOLLOWING`, `progress` sıfır, `nextCursor=null`, `pageNumber=0`, `seenCursorHashes=[]`.
2. `readListPage(accountPk, FOLLOWING, null)` komutunu sıradaki tek göreve ver. Gerçek ağ sonucu yalnızca browser oturumunun izinli/kullanılabilir veri adaptöründen gelir.
3. Yanıt parse: `users[]` dizi, `hasMore` boolean, `nextCursor` (hasMore ise zorunlu), servis tarafından liste kısıtlandı işareti yok, parse hatası yok. Bir kullanıcı geçersizse `INVALID_USERS`: *tamamlandı* durumuna geçme.
4. Kullanıcıları `InstagramUser.pk` ile **deduplikasyon**; mevcut alanların kaynak/tarih önceliğini koruyarak normalize et. Kullanıcı adı PK yerine geçmez.
5. **Tek SQLite transaction:** `users` upsert, `account_users`/gözlem, `scan_pages` (sayfa kontrol kaydı), `scan_job_members` (PK referansları), `ScanJob.stage`, `cursor`, `pages`, `counts`, `seenCursors`; ancak commit başarılıysa sonraki sayfaya geç.
6. `hasMore=true` ise `nextCursor` öncekiyle aynı / zaten görülmüş / boş olamaz. Aksi halde `CURSOR_LOOP` / `MISSING_CURSOR`; tarama `PAUSED_INVALID_RESPONSE`.
7. `hasMore=false` olduğunda FOLLOWING `done=true`; `stage=FOLLOWERS` olarak benzer tüm adımları işle.
8. Her iki liste `done=true`, tüm PK'ler mevcut ve hiçbir sayfa sınırlanmamışsa **yeni immutable `Snapshot`** yarat. Eski snapshot **silinmez**. `activeSnapshotId` yeni snapshot'a transaction içinde işaret eder, ilişki projeksiyonu güncellenir.
9. Önceki **tam** snapshot ile fark üret, sonra kullanıcıya `Tamamlandı` göster. İşlem sırasında mobil uygulama kapanırsa yalnızca `ScanJob` durumu ve kayıtlı sayfalar vardır; **kısmi snapshot asla başarıyla tamamlanmış gibi gösterilmez**.
10. Yeniden devam: kullanıcı `Devam et` der; accountPk, cursor, görülen cursor kümesi, PK kayıtlarının sağlamlığı kontrol edilir; eksikse `RESUME_BLOCKED`, açıklama ve yeni tarama seçeneği sunulur.

### Tarama ilerleme formülü [K]

`uniqueSeen = count(distinct PK)`; `profileTotalKnown` = güvenilir profil sayacı veya `null`; `percent = min(100, floor(100 * uniqueSeen / profileTotal))` (total >0). Örn. 15/220 → **%6**, 20/220 → **%9**. 0/0 ancak *done* ise %100; toplam bilinmiyorsa **tahmin uydurma** ve “Toplam bilinmiyor”. Takip edilenler ve takipçiler için **iki ayrı çubuk** kullan. Sayı farklı çıkarsa `Tarama bitti, sayı farklı` mesajı göster; *tamamlanma ölçütü yüzde 100 değil, sayfalama bitişi ve doğrulanmış bütünlüktür*.

### Sayfa sonucu iç veri yapısı

```json
{
  "accountPk": "1234567890", "listKind": "FOLLOWING", "pageNumber": 2,
  "requestId": "3f4ab016-74bb-49b1-91cc-143fa6bf86a0",
  "users": [
    {"pk":"7654321098","id":"7654321098","username":"ornek_1","is_private":true},
    {"pk":"7654321099","id":"7654321099","username":"ornek_2","is_verified":false}
  ],
  "hasMore": true, "nextCursor": "opaque-service-cursor",
  "observedAt": 1796600000000, "status": "OK", "source": "instagram_web"
}
```

**Hata/sonuç:** `SCAN_STARTED`, `PAGE_ACCEPTED`, `PAGE_COMMITTED`, `STAGE_COMPLETE`, `SCAN_COMPLETE`, `SCAN_CANCELLED`, `PAGE_REJECTED`, `AUTH_REQUIRED`, `LIST_RESTRICTED`, `STORAGE_ERROR`, `SESSION_CHANGED`. Hangi durumda disk commit olduğu ayrı event alanı `committed: true/false` ile belirlenir.

## 4.6. İstek zamanlama stratejisi ve güvenlik sınırları

- **Tek aktif ağ işi / hesap**; okuma işleri seri. Kısa aralıkta birden çok UI ekranı aynı veriyi istiyorsa cache'e yönlendir; aynı ağ işini çoğaltma (`single-flight`).
- Sayfa başına ve işlem başına **değiştirilebilir timeout**: ör. UI durum denetimi için 15 s, tarama sayfası için 25 s başlangıç varsayımı; gerçek telemetriyle ayarlanır. Bu sayılar Instagram'ın güvenli işlem limiti değildir.
- `429`, servis `Retry-After`, challenge, login redirect, 401/403 durumlarında **otomatik yeniden deneme yok**; sunucunun isteğini ve kullanıcı müdahalesini bekle.
- Geçici DNS/ağ kopması gibi `SAFE_IDEMPOTENT` okumalarda en fazla sınırlı retry (ör. 2 kez) ve uygulama ön plandayken; toplam iş bütçesi aşılınca dur. Her yeniden denemenin aynı komut ID/önceki durum bağıyla geldiği doğrulanır.
- Özel otomasyon hız eşiği “ban yememek için X saniye” şeklinde **vaat edilmez**; platformun yayımladığı servis kuralları ve gerçek cihaz ölçümü esas alınır.
- Başarısız/şüpheli doğrulama durumunda gürültülü tekrar, sayfa yenileme döngüsü, değişen başlık/parmak izi, IP/proxy döndürme, güvenlik engelini geçme girişimi **yok**.
- Kullanıcı işi durdurabilir; disk tutarlılığını korumak için `PAGE_COMMITTED` sınırında güvenli iptal uygulanır.
- Veriyi kullanmak için çevrimiçi yeni tarama zorunlu değildir; SQLite son güvenilir snapshot'ı göstermeye devam eder.

## 4.7. Arama bağlantısı

**Girdi:** `query` (2–70 karakter, trim), opsiyonel `scope=LOCAL/REMOTE/BOTH`. **Süreç:** ilk olarak yerel SQLite `username/full_name/pk` sorgusu; kullanıcı uzaktan aramayı açıkça seçerse yalnızca kullanılabilir ve izinli web kapasitesi kullanılır. Sonuçta PK bazında birleştir; `local`, `remote`, `both` provenance göster. **Çıktı:** `SearchResult { pk, username, displayName, avatarUrl?, source, observedAt, relationship? }[]`, `status`, `errorCode`, `requestId`. Yanıt kısmi veya şema farklıysa alakasız profili “tahmini doğru” diye gösterme. Sonuçlar ayrı `search_history` tablosunda kullanıcı tercihiyle saklanabilir.

## 4.8. Profil bağlantısı ve kimlik doğruluğu

**Girdi:** viewer PK veya kullanıcıdan gelen kesin username. **Çıktı:** `InstagramUser` alanları; `source`, `observedAt`, `identityVerified`, `partial`. `web_profile_info` veya diğer kaynaklardan gelen `pk` ile kullanıcı adı başka hesaba aitse `ACCOUNT_MISMATCH`. Avatar yoksa yalnızca `avatarUnavailable=true`; kullanıcı hesabının PK doğruluğu başarılıysa profil yine gösterilir. İstenmeyen adreslere otomatik yönlendirme yoktur.

## 4.9. İlişki doğrulaması ve kullanıcı onaylı takipten çıkarma

**Riskli özelliği canlıya alma koşulu:** Platform koşullarına uygunluğu, hesap sahibinin açık rızası, doğru viewer PK / subject PK, *tam ve güvenilir snapshot*, protected listesinde olmama, bekleyen sonucun bulunmaması, tek hedefi gösteren doğrulama ekranı ve güvenilir işlem sonrası kontrol. Koşullar sağlanmazsa buton devre dışı; kullanıcının hesabında farklı yollardan işlem yapmasına yönlendirme yapılabilir.

1. Kullanıcı belirli kullanıcı kartından “Takibi bırak” seçer; hedef PK, görünen kullanıcı adı ve mevcut ilişkinin kaynağı sunulur.
2. Uygulama `UnfollowEligibility` ile PK, snapshot complete, protected, mevcut ilişki ve user consent denetimi yapar. Gerekirse son ilişkiyi **salt okunur** tekrar doğrular.
3. Kullanıcı ayrı onay verir; `MutationIntent` UUID ile **ilk olarak SQLite'a** `PREPARED` kaydedilir.
4. Yalnızca mevcut entegrasyon ortamında yetki ve servis desteği doğrulanmışsa **tek** işlem gönderilir; `SENT_UNVERIFIED` durumuna geçilir. Aksi halde `UNSUPPORTED` ile güvenli duruş.
5. Yanıt/bağımsız okunur ilişki doğrulaması kabul ederse `CONFIRMED`; `actions` audit kaydı ve `relation_overrides` aktif snapshot/job kimliğiyle yazılır. **Tarihsel snapshot değiştirilmez.**
6. Timeout, renderer crash, HTML, beklenmeyen yanıt gibi belirsizlikte `VERIFICATION_PENDING`. **Yeni bir mutasyon POST'u otomatik gönderilmez**; salt okunur ilişki denetimi veya kullanıcıya manuel inceleme sunulur.
7. `CONFIRMED` değilse kullanıcı kartı takipten çıkmış gibi görünmez; görev “Sonuç bekleniyor” kalır. Aynı işlem için tekrar onay istenirse önce pending durumu çözülür.

**Toplu iş akışı:** Mevcut v0.7.16'da en çok 50 öğelik kuyruğu destekleyen `batch-core.js` vardır; 10/15/25 saniye seçenekleri **eski UI özelliğidir**, bunların güvenli Instagram aralıkları olduğuna dair kanıt **yoktur**. Mobil ilk sürümde **toplu otomatik gönderim varsayılan KAPALI** olur; yalnızca manuel onay ve politika/cihaz testi sonrası ayrı feature gate ile açılabilir. İki yıkıcı işlem eşzamanlı çalışmaz ve belirsiz eylem otomatik tekrar edilmez.

## 4.10. Bağlantı özellik matrisi — prototip geçiş kapısı [D]

| Kapasite | UI davranışı | Kanıt olmadan üretimde |
|---|---|---|
| `SIGN_IN` | Giriş tarayıcısını göster | var; kullanıcı etkileşimli |
| `READ_SELF_IDENTITY` | Hesabı doğrula | **bloklu**; gerçek test bekler |
| `READ_SELF_PROFILE` | Profil göster | offline geçmiş gösterilebilir |
| `READ_FOLLOWING_PAGES` | İki aşamalı tarama | **bloklu**; gerçek yanıt/policy kanıtı bekler |
| `READ_FOLLOWER_PAGES` | Aynı | **bloklu** |
| `READ_REMOTE_SEARCH` | “Instagram'da ara” | **bloklu**; yerel arama kullanılabilir |
| `READ_RELATIONSHIP` | ilişki doğrulama | **bloklu** |
| `REQUEST_UNFOLLOW` | tek hedefe onaylı işlem | **bloklu**, ayrıca politika/uyum ve güvenlik incelemesi gerekli |
| `IMPORT_LOCAL_DATA` | arşivi içe al | bağımsız çalışır |
| `COMPARE_SNAPSHOTS` | takip değişimi hesapla | bağımsız çalışır |
| `BACKUP_RESTORE` | yedekle/geri yükle | bağımsız çalışır |

**Kullanıcı vaatleri:** UI “bağlı” bilgisini “veri çekme erişimi mevcut” bilgisiyle karıştırmaz. `Session = authenticated`, `Capability = denied` birlikte olabilir. Başarı ekranında hangi verinin **canlı**, hangi verinin **arşivden** geldiği açıkça belirtilir.

---

# 5. Veri modelleri — girdiler, çıktılar, validasyon

## 5.1. Temel tipler

| Tür | Alanlar | Kimlik / invariants |
|---|---|---|
| `Account` | `pk`, `username?`, `fullName?`, `avatarUrl?`, `linkedAt`, `verifiedAt`, `active`, `sessionState` | `pk` 1–30 haneli sayısal string |
| `InstagramUser` | `pk`, `id`, `username?`, `full_name?`, `profile_pic_url?`, `is_private?`, `is_verified?`, biyografi, sayımlar, ek izinli profil alanları | `pk=id`; hiçbir null alan önceki güvenilir alanı silmez |
| `UserFieldObservation` | `pk`, `field`, `value`, `source`, `rank`, `observedAt` | provenance zaman/rank ile güçlendirilir |
| `Snapshot` | `snapshotId`, `accountPk`, `jobId`, `scannedAt`, `complete`, `followingCount`, `followerCount`, `source` | tam snapshot immutable; iki listenin ikisi de tam |
| `SnapshotMember` | `snapshotId`, `kind`, `pk`, `position` | PK ilişkisi; aynı snapshot+kind+PK tek |
| `Relationship` | `accountPk`, `subjectPk`, `isFollowing?`, `isFollower?`, `observedAt`, `snapshotId` | null = bilinmiyor; false = doğrulanmış hayır |
| `ScanJob` | `jobId`, `accountPk`, `state`, `stage`, `cursor`, `pages`, `seenCursors`, `updatedAt`, `error?` | kaydedilmiş PK referansları eksiksiz |
| `ScanPage` | `jobId`, `kind`, `pageNumber`, `cursorHash?`, `recordCount`, `committedAt` | yalnızca commit sonrası ilerleme |
| `Task` | `taskId`, `accountPk`, `kind`, `subjectPk`, `state`, `approvalId?`, `createdAt` | onaysız yıkıcı iş yok |
| `ActionEvent` | `eventId`, `accountPk`, `subjectPk?`, `action`, `state`, `at`, `source`, `receiptHash?` | idempotent audit |
| `Protected/Blacklist/Request` | `accountPk`, `pk`, `kind`, `addedAt` | aynı PK listede tekrar yok |
| `LocalOverride` | `accountPk`, `snapshotJobId`, `subjectPk`, `reason`, `confirmedAt` | yalnızca ilgili snapshot'ın efektif görünümüne uygulanır |
| `LogEvent` | `id`, `at`, `category`, `event`, `level`, `code`, `contextJson` | hassas oturum alanları yok |
| `BackupManifest` | `format`, `version`, `exportedAt`, `appVersion`, `counts`, `files`, `checksums` | geri yüklemeden önce tam doğrulama |

## 5.2. `InstagramUser` kaynak sözleşmesi [K]

v0.7.16'daki `modules/instagram-user.d.ts` ve `modules/instagram-user.js` alanları normalize eder. Eski davranış: sayısal PK, username formatı, bool ve sayı türü denetimi, URL'lerde yalnızca HTTPS, `__atlas` içindeki alan bazlı provenance. Eski kaynak öncelikleri: `legacy=0`, `search=1`, `followers/following/mutual_followers=2`, `viewer=3`, `web_profile/hover=4`, `profile=5`; bu sıralama **kaynağın doğrulanabilirliği** için başlangıç olup mobilde uyumluluk testiyle korunur.

```json
{
  "pk": "7654321098",
  "id": "7654321098",
  "username": "ornek_hesap",
  "full_name": "Örnek Hesap",
  "profile_pic_url": "https://example.invalid/avatar.jpg",
  "is_private": false,
  "is_verified": false,
  "follower_count": 220,
  "following_count": 180,
  "media_count": 12,
  "__atlas": {
    "firstSeenAt": 1796600000000,
    "lastSeenAt": 1796600000000,
    "sources": ["profile"],
    "fieldMeta": {"username":{"at":1796600000000,"source":"profile","rank":5}}
  }
}
```

**Not:** `example.invalid` yalnızca güvenli örnek adresidir, gerçek fotoğraf kaynağı değildir. Android'de model `pk: String`, `followerCount: Long?`, `isPrivate: Boolean?` vb. olarak saklanır. `null`, `false` veya 0 ile aynı şey değildir.

## 5.3. Normalizasyon algoritması

1. `raw.pk ?? raw.id ?? raw.pk_id ?? raw.strong_id__` üzerinden PK adayı oluştur; `^[0-9]{1,30}$` dışındaysa reddet. Gelen `pk` ile `id` birbirine zıt ise reddet.
2. `username` varsa `^[A-Za-z0-9._]{1,30}$`; gelen boş alan “kullanıcı adı bilinmiyor” olarak kalır, önceki adı silmez.
3. Sayımlar için negatif olmayan güvenli tam sayı; `is_*` için gerçekten boolean; URL için HTTPS, kullanıcı/parola gömülü URL kabul edilmez.
4. Önceden belirlenmiş veri alanlarını allowlist'ten geçir; anahtarında `cookie`, `authorization`, `sessionid`, `csrftoken`, `password`, `secret` vb. bulunan öğeleri dışla. Tüm ham API cevabını veya header'larını veritabanına kaydetme.
5. Alan bazında provenance ekle; gözlem zamanı daha eski veya daha zayıf kaynaktan geliyorsa güçlü/yeni veriyi ezme.
6. Aynı `pk` üzerindeki değişen kullanıcı adı `username_history` içine eklenir; yeni PK gibi yeni kullanıcı üretmez.
7. Kullanıcı kartında avatar URL'si bozulduysa placeholder göster; görsel eksikliği hesap kimliği veya tarama bütünlüğünü otomatik geçersiz kılmaz.
8. `upsertUsers(batch)` sonucu `{accepted,invalid,updated,unchanged}` üret. `invalid>0` ve tam tarama sırasında görülmüşse o sayfa `PAGE_REJECTED`; sessiz atlama yok.

## 5.4. Snapshot ve tarihsel karşılaştırma

`Snapshot.complete=true` için şu şartların hepsi gerekir: aynı accountPk; iki aşama tamam; her sayfa geçerli; döngü/kısıt yok; tüm referans PK'ler `users` tablosunda; distinct üyelikler doğru; en az bir `scannedAt` UTC timestamp; commit başarılı. Eski `snapshotId` güncellenemez. Aynı job ID ile farklı üyelik seti gelirse `SNAPSHOT_IMMUTABLE`.

```text
following = A'nın takip ettiği PK kümesi
followers = A'yı takip eden PK kümesi
nonFollowers = following \ followers
mutuals = following ∩ followers
fans = followers \ following
newFollowers = new.followers \ old.followers
lostFollowers = old.followers \ new.followers
newFollowing = new.following \ old.following
removedFollowing = old.following \ new.following
```

`old` ve `new` **aynı hesaba ait iki ayrı complete snapshot** değilse karşılaştırma yapılamaz. Kullanıcı adlarının farklılığı değişiklik olarak değerlendirilmez; PK değişmez. Takipten çıkarma sonrası `LocalOverride`, belirli snapshot'ın *etkin görünümünde* following üyeliğini kaldırabilir; ancak veri kaynağı olarak saklanan tarihsel snapshot sabit kalır.

## 5.5. Koruma ve takip ilişkileri

- Güvenli liste: kullanıcının kalıcı koruduğu PK'ler. Bir kişinin kullanıcı adı değişse de koruma devam eder.
- Kara liste: kullanıcının analizde işaretlediği PK'ler; Instagram'a otomatik blok isteği anlamına gelmez.
- İstek listesi: kullanıcı tarafından elle tutulan kayıtlar; profilin aktif arkadaşlık bilgisiyle karıştırılmaz.
- Takibi bırakılanlar: ancak `CONFIRMED` eylem geçmişinden türetilir; belirsiz eylemler dahil edilmez.
- Değişiklikler: yalnızca iki *tam* snapshot farkı; önceki tam arşiv yoksa ekran “karşılaştırma için iki tam tarama gerekli” der.

## 5.6. Hata sonuç zarfı — tüm modüller için

```json
{
  "ok": false,
  "operation": "READ_FOLLOWER_PAGE",
  "requestId": "a6ba6037-8824-44c3-9de8-7727aa53ec8a",
  "accountPk": "1234567890",
  "code": "LIST_RESTRICTED",
  "category": "PLATFORM_POLICY",
  "retryClass": "AFTER_USER",
  "status": 403,
  "messageKey": "scan.listRestricted",
  "partial": true,
  "safeToResume": false,
  "at": 1796600000000
}
```

Tüm ekranlar aynı zarfı işler. `messageKey` yerelleştirme anahtarıdır; geliştirici ham sunucu HTML'sini/to­kenlerini kullanıcı ekranına dökmez. `status` yalnızca gerçek HTTP cevap kodu varsa atanır; ağ yoksa `0`/`null` olarak tutulur.

---
# 6. Mobil SQLite/Room — fiziksel şema ve transaction kuralları

## 6.1. Neden Windows host altyapısını taşımıyoruz?

**[K]** v0.7.16'daki veri zinciri `chrome.storage.local` → IndexedDB `TakipAtlasDurableOutboxV1` (`entries`, `fingerprints`, `state`) → 48 KiB parçalı Native Messaging → Windows Python host → SQLite. Otomatik eşitleme alarmları 1 dakikalık gönderim, 10 dakikalık karşılaştırma ve günlük SQLite yedek olarak çalışır. Android'de doğrudan SQLite'a erişim bulunduğundan **bu zincir mobilde kurulmamalıdır**. Aynı kullanıcı verisinin iki ayrı yazılabilir kopyasını ve yeniden eşitleme kilitlerini taşımaya gerek yoktur. SQLite tek kalıcı ana kaynaktır; ekranlar onu dinler, tarayıcı sonuçları doğrudan transaction'a girer.

## 6.2. Şema sürümü ve ilişkiler [T]

- Dosya: uygulamanın özel `databases/takip_atlas_mobile.db` yolunda; dışarıdan doğrudan açılabilir varsayma. `RoomDatabase(version=1, exportSchema=true)` ile başla; `schema/` JSON'larını Git'e ekle.
- `PRAGMA foreign_keys=ON`, `journal_mode=WAL`; mümkün olduğunda `synchronous=FULL` seçiminin performans/bozulma maliyeti test edilir. Kullanıcı verisini tek büyük JSON kolonu olarak saklama; kaynakta bulunan `value_json` kopyası yalnızca **import provenance** amacıyla opsiyoneldir.
- `INTEGER` zamanlar **Unix epoch ms UTC**; `TEXT pk` hep sayısal string. `Boolean?` için `INTEGER NULL/0/1`; null ve false farklıdır. Tarih ve username sıralaması locale kurallarına göre UI'da yapılır.
- Tablo adları ve kolonlar **yeni Android şema tasarımıdır**, eski Windows host tablosuyla birebir aynı olmak zorunda değildir. Aşağıdaki DDL, Room entity/DAO'larının üreteceği şemaya uygulanacak bir **referans**tır; Room'un ürettiği DDL ayrıca migration testleriyle karşılaştırılmalıdır.

### Mantıksal tablo envanteri

| Tablo | Anahtar ve içerik | Temel sorgu |
|---|---|---|
| `accounts` | PK, hesap adı/profil özeti, linkedAt, verifiedAt | aktif hesap / hesap seçimi |
| `users` | `pk` PK, son normalize profil alanları + `profile_json` | PK, username veya ad arama |
| `account_users` | `(account_pk,user_pk)` | hesaba bağlı kayıtlı kişiler |
| `user_field_observations` | `(user_pk,field)` + kaynak,rank,zaman | alan bazlı merge |
| `username_history` | `(user_pk,username)` + ilk/son görülme | isim değişiklik geçmişi |
| `snapshots` | snapshotId PK, accountPk, jobId, scannedAt, complete | tam arşiv sıralaması |
| `snapshot_members` | `(snapshot_id,list_kind,user_pk)` + position | tarihsel iki liste |
| `relationships` | `(account_pk,user_pk)` + nullable states, activeSnapshotId | güncel karşılaştırma |
| `scan_jobs` | jobId PK, status, stage, epoch, cursor, seen hashes, counters | kaldığı yerden devam |
| `scan_pages` | `(job_id,list_kind,page_number)` + cursor, accepted, committedAt | sayfa commit kaydı |
| `scan_members` | `(job_id,list_kind,user_pk)` + position | devam eden tarama kayıtları |
| `saved_list_entries` | `(account_pk,list_kind,user_pk)` | güvenli/kara/istek listesi |
| `relation_overrides` | `(account_pk,snapshot_job_id,user_pk)` | doğrulanmış yerel değişiklik |
| `tasks` | taskId PK, accountPk, kind, state, createdAt | işlem kuyruğu |
| `pending_mutations` | intentId PK, onay ID, state, receipt, verifiedAt | belirsiz sonuçları kurtarma |
| `action_events` | eventId PK, action, subject, state, at | tarihsel işlemler |
| `log_events` | eventId PK, type,level,code, safe_context_json | tanılama |
| `search_cache` | `(account_pk,query_key,user_pk)` + source,observedAt | yerel / uzak sonuç cache |
| `external_profile_archives` | `(account_pk,external_pk,kind,archive_id)` | dış profil arşivleri |
| `backup_records` | backupId PK, path/Uri, status, sha256, verifiedAt | yedek sağlığı |
| `media_assets` | digest PK, path,mime,length,lastAccess | izinli avatar cache |
| `import_batches` | importId PK, format, sourceHash, status, counts,conflicts | geri yükleme audit |
| `conflict_items` | conflictId PK, accountPk, recordKind, old/new hashes, resolution | kontrollü uzlaştırma |

### Referans SQL — çekirdek tablolar

```sql
PRAGMA foreign_keys=ON;

CREATE TABLE accounts (
  pk TEXT PRIMARY KEY NOT NULL,
  username TEXT, full_name TEXT, avatar_url TEXT,
  linked_at INTEGER NOT NULL, verified_at INTEGER,
  last_connected_at INTEGER, session_state TEXT NOT NULL DEFAULT 'UNBOUND'
);
CREATE TABLE users (
  pk TEXT PRIMARY KEY NOT NULL,
  username TEXT, full_name TEXT, avatar_url TEXT,
  is_private INTEGER, is_verified INTEGER,
  follower_count INTEGER, following_count INTEGER, media_count INTEGER,
  biography TEXT, profile_json TEXT NOT NULL,
  first_seen_at INTEGER NOT NULL, last_seen_at INTEGER NOT NULL
);
CREATE INDEX idx_users_username ON users(username COLLATE NOCASE);
CREATE TABLE account_users (
  account_pk TEXT NOT NULL REFERENCES accounts(pk),
  user_pk TEXT NOT NULL REFERENCES users(pk),
  last_source TEXT NOT NULL, updated_at INTEGER NOT NULL,
  PRIMARY KEY(account_pk,user_pk)
);
CREATE TABLE user_field_observations (
  user_pk TEXT NOT NULL REFERENCES users(pk),
  field TEXT NOT NULL, value_json TEXT NOT NULL,
  source TEXT NOT NULL, source_rank INTEGER NOT NULL,
  observed_at INTEGER NOT NULL,
  PRIMARY KEY(user_pk,field)
);
CREATE TABLE username_history (
  user_pk TEXT NOT NULL REFERENCES users(pk),
  username TEXT NOT NULL, first_seen_at INTEGER NOT NULL,
  last_seen_at INTEGER NOT NULL,
  PRIMARY KEY(user_pk,username)
);
CREATE TABLE snapshots (
  id TEXT PRIMARY KEY NOT NULL,
  account_pk TEXT NOT NULL REFERENCES accounts(pk),
  job_id TEXT NOT NULL, scanned_at INTEGER NOT NULL,
  complete INTEGER NOT NULL CHECK(complete IN (0,1)),
  following_count INTEGER NOT NULL, follower_count INTEGER NOT NULL,
  source TEXT NOT NULL, imported_from TEXT,
  UNIQUE(account_pk,job_id)
);
CREATE INDEX idx_snapshots_account_time ON snapshots(account_pk,scanned_at DESC);
CREATE TABLE snapshot_members (
  snapshot_id TEXT NOT NULL REFERENCES snapshots(id) ON DELETE CASCADE,
  list_kind TEXT NOT NULL CHECK(list_kind IN ('following','followers')),
  user_pk TEXT NOT NULL REFERENCES users(pk),
  position INTEGER NOT NULL,  PRIMARY KEY(snapshot_id,list_kind,user_pk)
);
CREATE INDEX idx_snapshot_member_pk ON snapshot_members(user_pk);
CREATE TABLE relationships (
  account_pk TEXT NOT NULL REFERENCES accounts(pk),
  user_pk TEXT NOT NULL REFERENCES users(pk),
  is_following INTEGER CHECK(is_following IN (0,1) OR is_following IS NULL),
  is_follower INTEGER CHECK(is_follower IN (0,1) OR is_follower IS NULL),
  observed_at INTEGER NOT NULL, snapshot_id TEXT NOT NULL REFERENCES snapshots(id),
  PRIMARY KEY(account_pk,user_pk)
);
CREATE TABLE scan_jobs (
  id TEXT PRIMARY KEY NOT NULL,
  account_pk TEXT NOT NULL REFERENCES accounts(pk),
  state TEXT NOT NULL, stage TEXT NOT NULL,
  created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL,
  cursor TEXT, page_number INTEGER NOT NULL DEFAULT 0,
  seen_cursor_hashes_json TEXT NOT NULL DEFAULT '[]',
  following_count INTEGER NOT NULL DEFAULT 0,
  followers_count INTEGER NOT NULL DEFAULT 0,
  browser_epoch INTEGER NOT NULL DEFAULT 0,
  error_code TEXT
);
CREATE TABLE scan_pages (
  job_id TEXT NOT NULL REFERENCES scan_jobs(id),
  list_kind TEXT NOT NULL,
  page_number INTEGER NOT NULL,
  cursor_hash TEXT, user_count INTEGER NOT NULL,
  committed_at INTEGER NOT NULL,
  PRIMARY KEY(job_id,list_kind,page_number)
);
CREATE TABLE scan_members (
  job_id TEXT NOT NULL REFERENCES scan_jobs(id),
  list_kind TEXT NOT NULL,
  user_pk TEXT NOT NULL REFERENCES users(pk),
  position INTEGER NOT NULL,
  PRIMARY KEY(job_id,list_kind,user_pk)
);
CREATE TABLE saved_list_entries (
  account_pk TEXT NOT NULL REFERENCES accounts(pk),
  list_kind TEXT NOT NULL CHECK(list_kind IN ('protected','blacklist','requestList')),
  user_pk TEXT NOT NULL REFERENCES users(pk),
  added_at INTEGER NOT NULL,
  PRIMARY KEY(account_pk,list_kind,user_pk)
);
CREATE TABLE relation_overrides (
  account_pk TEXT NOT NULL REFERENCES accounts(pk),
  snapshot_job_id TEXT NOT NULL,
  user_pk TEXT NOT NULL REFERENCES users(pk),
  reason TEXT NOT NULL, confirmed_at INTEGER NOT NULL,
  PRIMARY KEY(account_pk,snapshot_job_id,user_pk)
);
CREATE TABLE tasks (
  id TEXT PRIMARY KEY NOT NULL,
  account_pk TEXT NOT NULL REFERENCES accounts(pk),
  kind TEXT NOT NULL, subject_pk TEXT,
  state TEXT NOT NULL, created_at INTEGER NOT NULL,
  updated_at INTEGER NOT NULL
);
CREATE TABLE pending_mutations (
  id TEXT PRIMARY KEY NOT NULL,
  account_pk TEXT NOT NULL REFERENCES accounts(pk),
  subject_pk TEXT NOT NULL, approval_id TEXT NOT NULL,
  state TEXT NOT NULL, sent_at INTEGER, verified_at INTEGER,
  receipt_digest TEXT, error_code TEXT
);
CREATE TABLE action_events (
  id TEXT PRIMARY KEY NOT NULL,
  account_pk TEXT NOT NULL REFERENCES accounts(pk),
  subject_pk TEXT, action TEXT NOT NULL,
  state TEXT NOT NULL, at INTEGER NOT NULL,
  receipt_digest TEXT
);
CREATE TABLE log_events (
  id TEXT PRIMARY KEY NOT NULL,
  account_pk TEXT, at INTEGER NOT NULL,
  category TEXT NOT NULL, event TEXT NOT NULL,
  level TEXT NOT NULL, code TEXT,
  safe_context_json TEXT NOT NULL DEFAULT '{}'
);
```

**Ek 6.2:** Kalan tabloların (`search_cache`, `external_profile_archives`, `backup_records`, `media_assets`, `import_batches`, `conflict_items`) Room entity alanları yukarıdaki envanter ve bölüm 9–12 sözleşmelerine göre oluşturulur; `PK`, `accountPk`, zaman, kaynak ve import referansı eksiksiz bulunur. Bu tabloların tam migration DDL'si uygulama repo'sunda `schema/` ile üretilip sürüm kontrolüne alınmalıdır. Bu belge **mimarinin değişmez sözleşmesini** belirtir; üretilen Room şema dosyası nihai fiziksel DDL kaynağıdır.

## 6.3. Room transaction / DAO kuralları

- **Her sayfa commit'i** `@Transaction` veya `db.withTransaction {}`: `users` → `user_field_observations` → `account_users` → `scan_members` → `scan_pages` → `scan_jobs`. İlerleme olayı yalnızca transaction başarılıysa yayımlanır.
- **Snapshot finalize**: iki complete liste; yeni snapshot; tüm `scan_members`'ı snapshot üyeliğine tek seferde taşı/kopyala; ilişki projeksiyonu yenile; eskisini **güncelleme/silme**. İşlem atomik değilse eski aktif snapshot korunur.
- **İçeri aktarma**: önce geçici staging / parse / checksum / identity / conflict listesi; ardından transaction. Tek bir uygunsuz üye yüzünden yarım import olamaz.
- **İşlem geçmişi** `INSERT OR IGNORE` / idempotent event ID ile yazılır; PK'nin ayrı hesaplarda aynı kişi olabilmesi nedeniyle `accountPk` ayırıcıdır.
- **Hesap silme**: yanlışlıkla tek dokunuşla yapılamaz. Kullanıcıya arşiv/backup etkisi, hesap PK, son yedek sağlığı gösterilir; güvenli dışa aktarım önerilir.
- `migrationTo` yükseltmeleri test edilmeden dağıtılmaz; `fallbackToDestructiveMigration()` **kullanılmaz**. Room migration otomatik/manual olabilir, fakat veri kaybı kabul edilmez.
- Veritabanının `PRAGMA integrity_check` sonucuna göre `HEALTHY`, `CORRUPT`, `READ_ONLY_RECOVERY`, `RESTORE_REQUIRED` durumları vardır. Bozuk DB'nin üstüne yeni/veri silici şema oluşturma.

### Beklenen DAO imzaları

```kotlin
interface UserRepository {
  suspend fun upsertObservations(accountPk: String, users: List<InstagramUser>, source: String, at: Long): UpsertStats
  fun observeUser(pk: String): Flow<InstagramUser?>
  fun search(accountPk: String?, query: String, limit: Int, offset: Int): Flow<PagedUsers>
}
interface SnapshotRepository {
  suspend fun savePage(jobId: String, kind: RelationshipKind, page: VerifiedListPage): PageCommitReceipt
  suspend fun completeScan(jobId: String): SnapshotReceipt
  fun observeRecent(accountPk: String): Flow<List<SnapshotSummary>>
  suspend fun compare(accountPk: String, fromId: String, toId: String): ChangeSet
}
interface TaskRepository {
  suspend fun prepareMutation(accountPk: String, userPk: String, approvalId: String): MutationIntent
  suspend fun markUnknown(id: String, reason: String)
  suspend fun markVerified(id: String, newFollowing: Boolean, receipt: String?): Unit
  fun pending(accountPk: String): Flow<List<MutationIntent>>
}
```

## 6.4. Aynı anda gelen olaylarda tutarlılık

| Yarış durumu | Doğru davranış |
|---|---|
| Aynı sayfa iki kez yanıtlandı | `scan_pages(jobId,kind,page)` PK ve `requestId` ile idempotent; distinct kullanıcılar |
| Sayfa geldi, uygulama kapandı | commit tamamlandıysa resume o cursor'dan; tamamlanmadıysa aynı idempotent okuma adımı tekrar doğrulanır |
| İki farklı kullanıcı hesabı açık gibi göründü | session epoch + PK eşleşmediğinde tüm yazımlar durur |
| Eski profil alanı yeni bilgiyi ezmek istiyor | field provenance karşılaştırması; eski gözlem reddedilir |
| Daha yeni snapshot varken eski import geldi | yeni snapshot bozulmaz; eski farklı ID'yle tarihsel arşive alınır veya conflict UI'ya düşer |
| Tek PK iki snapshota ait | her üyelik kendi snapshotID ile bağımsızdır |
| Yarım importtan sonra uygulama çöktü | staging/import_batch durumu; ana snapshot değişmedi |
| Belirsiz takipten çıkarma sonucu | `VERIFICATION_PENDING`, **POST tekrar yok** |

---

# 7. v0.7.16'dan mobil uygulamaya veri taşıma ve uyumluluk

## 7.1. Eski kayıt anahtarları [K]

Eski tarayıcı kayıt anahtarları `ta:account:{viewerPk}:{kind}` biçimindedir. **18 hesap türü** + `ta:lastAccount`. Mobilde bunlar kalıcı key-value API olarak kullanılmaz, fakat **import adaptörü** bu anahtarları anlamalıdır.

| Eski tür | Eski yapı/amaç | Yeni depolama/karar |
|---|---|---|
| `snapshot` | son tarama snapshot'ı, gerektiğinde `ids-v1` | `snapshots`, `snapshot_members` |
| `history` | tarihsel tam snapshot dizisi | aynı, immutable tarihsel kayıt |
| `actions` | doğrulanmış / geçmiş kullanıcı eylemleri | `action_events` |
| `protected` | korunan PK dizisi | `saved_list_entries(kind=protected)` |
| `blacklist` | kara liste PK dizisi | `saved_list_entries(kind=blacklist)` |
| `queue` | planlı işlem aday PK'leri | `tasks`; **eski kuyruğu otomatik başlatma** |
| `logs` | olay günlükleri | `log_events`, gizli alan temizliği |
| `job` | devam eden tarama checkpoint | `scan_jobs`, `scan_members`, `scan_pages`; önce `validateResume` uyumu |
| `test` | ağ testi sonuçları | yalnızca gizli veri olmayan özet log |
| `profile` | viewer profil özeti | `accounts` + `users` |
| `batch` | görev çalıştırma durumu | `tasks`; eski aktif iş `PAUSED_IMPORTED` |
| `networkTraces` | istek tanılama bilgisi | **varsayılan içeri aktarma yok**, yalnızca güvenli/anonimleştirilmiş teknik log |
| `externalProfiles` | diğer profil önbellekleri/arşivi | `external_profile_archives`, kaynak ve tarih |
| `requestList` | kullanıcı tarafından izlenen istek listesi | `saved_list_entries(kind=requestList)` |
| `searchArchive` | arama geçmişi/cache | `search_cache` |
| `userStore` | PK ile normalize kullanıcı sözlüğü | `users` + `user_field_observations` + `username_history` |
| `relationOverrides` | job ID'ye bağlı doğrulanmış takipten çıkarma | `relation_overrides` |
| `pendingUnfollows` | belirsiz takipten çıkarma, `verification_pending` | `pending_mutations=VERIFICATION_PENDING`; **yeniden POST yok** |
| `ta:lastAccount` | son viewer PK | DataStore `activeAccountPk`, import sonrası seçimi onaylat |

**Ek Chrome ayarları:** `ta:backup:auto`, `ta:backup:lastAt`, `ta:backup:lastError`, `ta:theme` vb. eski masaüstü ayarları yeni Android Settings ile birebir birebir taşınmaz; sadece taşınabilir kullanıcı tercihleri (tema gibi) için kullanıcı isteğiyle dönüştürme yapılabilir. SQLite `kv_state` bütün uzantı ayarlarını içermez; bunu “tam sistem yedeği” gibi gösterme.

## 7.2. Desteklenecek import formatları

1. **`TakipAtlasPortableBackup` v3 JSON**: `format`, `version=3`, `items: [[key,value], ...]`, `integrity.algorithm=SHA-256`, `sha256`, `byteLength`, `itemCount`, `accountIds`; kaynak `modules/archive-core.js`. Mevcut checksum **bütünlük** denetimidir, kimlik doğrulamalı imza değildir.
2. **Portable v2 JSON**: aynı `items` anahtarları; `version=2`, hash şartı yok, UI “Eski doğrulanmamış yedek” diye açıkça bildirir.
3. **`takip-atlas-backup` v1**: hesap bazlı snapshot, history (en çok 4), protected, blacklist, actions; kaynak `modules/backup-core.js`. Kaynakta geçerli ve tamamlanmış snapshot gerektirilir.
4. **`TakipAtlasSQLiteBackup` v1 `.atlasbackup`**: Windows host `atlas_host.py:backup`; ZIP içinde `database/atlas.sqlite3`, varsa `media/avatars/...` ve manifest. Hem SHA-256 hem uzunluk doğrulanır. ZIP path traversal/symlink, boyut sınırı, SQLite `integrity_check`, şema 2 doğrulaması zorunlu.
5. **Doğrudan eski `atlas.sqlite3`** (ileri düzey): kullanıcının dosya seçiciyle **açıkça** sağladığı salt okunur kopya; `schema`/tablo envanteri doğrulanır; varsayılan kullanıcı akışında `.atlasbackup` tercih edilir.
6. **Kullanıcı veri dışa aktarımı**: resmî Instagram/Meta kullanıcı veri dışa aktarımının belirli formatları ayrıca haritalanabilir; **bu mevcut v0.7.16 kaynakta hazır değil**, ayrı importer/fixture gerektirir.

### Portable v3 biçimi — örnek

```json
{
  "format": "TakipAtlasPortableBackup",
  "version": 3,
  "exportedAt": "2026-12-07T12:00:00.000Z",
  "items": [
    ["ta:lastAccount", "1234567890"],
    ["ta:account:1234567890:protected", ["7654321098"]],
    ["ta:account:1234567890:userStore", {
      "version": 1,
      "users": {"7654321098": {"pk":"7654321098","id":"7654321098","username":"ornek_1"}}
    }]
  ],
  "integrity": {
    "algorithm": "SHA-256",
    "sha256": "<64 hex karakter: gerçek items bytes üzerinden hesaplanacak>",
    "itemCount": 3,
    "byteLength": 0,
    "accountIds": ["1234567890"]
  }
}
```

**Uyarı:** Yukarıdaki `sha256` ve `byteLength` **yer tutucudur**, bu haliyle import geçmez. Gerçek parser `items` dizisinin **kaynak `JSON.stringify(items)` byte sırasını** kullanır; JSON'u key-sort ederek yeniden serileştirip checksum doğrulamak eski v3 yedekleri yanlışlıkla reddedebilir. Sürüm yükseltmelerinde kanonik JSON gerekliliğini ayrıca tasarla.

## 7.3. Güvenli import algoritması

1. `ACTION_OPEN_DOCUMENT` ile URI al; okuma izni kontrol et. Orijinal dosyayı asla yerinde değiştirme.
2. MIME, başlık ve magic bytes doğrula; ZIP ise yalnızca whitelist path'leri aç, sıkıştırılmış/açılmış byte kotası ve toplam dosya sayısı limiti belirle.
3. Geçici sandbox'a kopyala; hash ve JSON schema/SQLite integrity doğrula; account ID / PK uyumlarını denetle.
4. Import önizlemesini hesapla: `accounts`, `users`, `completeSnapshots`, `incompleteJobs`, `protected`, `blacklist`, `actions`, `conflicts`, `potentialOverwrite`. Kullanıcıya göster.
5. Aynı hesap PK için yeni ve mevcut verileri **son başarılı gözlem ve kaynak gücüne** göre uzlaştır; tarihsel snapshot ID aynı fakat içerik farklıysa **karantinaya al**. Yeni arşivi eski snapshot ile değiştirme.
6. Kullanıcı “Birleştir / Ayrı arşive al / İptal” kararı verir. Varsayılan **iptal veya salt okunur karşılaştırma**; sessiz overwrite yok.
7. `BEGIN TRANSACTION` ile tüm uygun kayıtları ekle. Hata olursa tüm transaction rollback. Sonra bağımsız `PRAGMA foreign_key_check` ve integrity kontrolü.
8. Import report yaz: kaynak SHA, format, hesaplar, eklenen/tutulan/çakışan kayıt sayısı, zaman; gizli veri olmadan.
9. Önceden aktif olmamış pending mutasyonlar **yeniden gönderilmez**. Eski aktif tarama checkpoint'i doğrudan yeni BrowserRuntime'a otomatik bağlanmaz; `PAUSED_IMPORTED` olur; hesap ve tarayıcı uyumu yeniden doğrulanmalıdır.

## 7.4. Windows SQLite hostundan özel koruma kuralları [K] → [T]

Eski `atlas_host.py` şunları doğrular: **kısmi snapshot tam olanı ezemez**, tarihsel üyelik immutable, daha eski `scannedAt` ile güncel snapshot değişmez (`STALE_SNAPSHOT`), `userStore` daha yeni alanları koruyacak şekilde merge edilir, PK referansları geçerli olmalı. Yeni importer da bunları korumalı, fakat eski implementasyondaki **outbox kilidini** mobilde tekrarlamamalı: uyumsuz ithalat **ayrı conflict kaydı + kullanıcıya açıklama** olarak tutulur, unrelated hesabın mevcut SQLite ekranını kilitlemez.

---

# 8. Yedekleme, veri kurtarma ve veri sahipliği

## 8.1. Yeni mobil yedek formatı [T]

**Uzantı:** `.atlasmobile`; ZIP arşivi; `manifest.json`, veritabanının tutarlı SQLite yedeği (`database/atlas.sqlite3`) ve varsa whitelisted `media/avatars/` dosyaları. Alternatif JSON arşivi ayrıca sunulabilir; kapsamının farklı olduğu açıkça gösterilir.

**Manifest şeması:**

```json
{
  "format": "TakipAtlasMobileBackup",
  "version": 1,
  "createdAt": "2026-12-07T12:00:00Z",
  "appVersion": "1.0.0",
  "databaseSchema": 1,
  "accounts": ["1234567890"],
  "files": {
    "database/atlas.sqlite3": {
      "sha256": "<actual 64 hex>",
      "byteLength": 1024
    }
  },
  "encrypted": false
}
```

Bu örnekte uzunluk ve hash **temsili**dir. Gerçek exporter `SQLite backup API` / Room kapatılmış tutarlı kopya yolunu kullanır; WAL etkin veritabanının yalnızca `.db` dosyasını kopyalamak **güvenli yedek değildir**. Bütünlük kontrolü (`PRAGMA integrity_check`) ve dosya başına SHA-256 zorunlu. SHA-256 bir **sahteciliğe dayanıklı imza değil**, bozulma denetimidir; kullanıcı isterse güçlü parola ile şifrelenmiş yedek seçeneği sunulur. Şifreleme için Android Keystore güvenli anahtar saklama veya taşınabilir paroladan güçlü KDF + AES-256-GCM kullan; nonce her dosyada benzersiz, salt manifestte, parolayı diske/loga yazma.

## 8.2. Yedek iş akışı

- Kullanıcı **“Şimdi yedekle”** der. `Room` üzerinde tutarlı snapshot al, integrity-check, checksum, manifest yaz; geçici ZIP tamamlanmadan hedefe “başarılı” deme.
- Android `ACTION_CREATE_DOCUMENT` ile kullanıcı hedef dosyayı seçer. Dosya akışı bitince yazım doğrulanır ve yedek kaydı `VERIFIED` yapılır.
- Uygulama yalnızca açıkken yedek alabilir. Kullanıcı isterse uygulama açıldığında **hatırlatma** ve **elle başlatma**; kapalıyken otomatik yedek yok.
- Yedek sağlık ekranı: son deneme zamanı, son başarılı doğrulanmış zaman, kapsanan hesaplar, dosya boyutu, dosya URI bilgisi (özel path gizliliği), hata. SQLite yerel verinin varlığı **harici yedek var** anlamına gelmez.
- Geri yükle: mevcut DB'den önce **kurtarma kopyası** al; geçici doğrulama, preview, hesap seçimi ve onaydan sonra restore. Önceki DB atomik biçimde korunur; başarısızlıkta geri döner.

## 8.3. En az iki bağımsız koruma düzeyi

1. **Yerel ana SQLite:** uygulamanın tüm arşivi; cihazda çevrimdışı çalışır.
2. **Kullanıcı kontrollü dış yedek:** dosya sağlayıcısına aktarılır; uygulama kaldırılırsa iç SQLite kaybolabileceğinden gerçekten gereklidir.

`sharedPreferences`, WebView çerez deposu, önbellek ya da tek bir Google Drive dosyasının varlığı **yedek doğrulama değildir**. Hesap oturumunu dışa aktarma/yedekleme önerilmez; kullanıcı Instagram'a yeniden giriş yapabilir, ancak takip geçmişi sağlam kalmalıdır.

---
# 9. Android arayüzü — ekranlar, kullanıcı girdi/çıktıları

**Tasarım yönü:** Kullanıcının yönlendirdiği v0.7.15/16 sade görünüm. **Çift scrollbar yok, menü kaydırılmaz, normal ekran içinde yalnızca ana içerik kayar.** Android telefonda kalıcı geniş sol sidebar zorunlu değildir: 360–600 dp'de alt navigasyon veya Drawer, tablet/geniş pencerede NavigationRail/Drawer. Ürün için sekiz ana bölüm korunur, fakat telefon düzeninde ilk 4 erişilebilir kısayol + “Diğer” menüsü kullanılabilir. Liste kartı gibi gereksiz yinelenen bilgi yoktur. Material 3 sistem fontları ve ekran okuyucu erişilebilirliği uygulanır.

## 9.1. Tema tokenları

| Token | Açık | Koyu | Kullanımı |
|---|---|---|---|
| `background` | `#F3F5F8` | `#101720` | sayfa |
| `surface` | `#FFFFFF` | `#1B2532` | kart |
| `surfaceVariant` | `#F5F7FB` | `#263345` | alt yüzey |
| `outline` | `#DCE3ED` | `#3A485A` | çizgi |
| `onSurface` | `#1D2737` | `#EDF2F9` | ana metin |
| `muted` | `#57677B` | `#B7C5D6` | yardımcı metin |
| `primary` | `#315EB7` | `#9ABAFF` | eylem |
| `secondaryContainer` | `#EAF0FC` | `#2C4264` | seçili |
| `positive` | `#16835D` | `#78D7AE` | başarı/değişim |
| `negative` | `#C74050` | `#FF929A` | hata/kayıp |
| `sidebar` | `#1A2431` | `#131B26` | tablet sol menü |

**Tema yalnızca renk değildir:** aynı sekmede okunabilir kontrast, odak halkası, ekran okuyucu label'ları, kullanıcı kartı yüklenme skeleton'ı, boş durum, belirsiz/engelli durum ayrımları tanımlanır. `DynamicColor` kullanılırsa marka tokenlarının etkin karşılığı UI testleriyle doğrulanır; varsayılan grafit–mavi tema korunur.

## 9.2. Ekran navigasyonu (8 ana bölüm)

| Ekran | Kullanıcı girdisi | Görüntülenen çıktı | Boş / engelli / hata durumu |
|---|---|---|---|
| **Profil** | hesap seç, nick'e dokun, yenile, takipçi/takip edilen sayılarına bas, tarama başlat/durdur/devam | avatar, `@username`, gönderi/takipçi/takip edilen sayısı, bağlantı durumu, iki progress bar | giriş gerekli, tarama yok, belirsiz toplam, bağlantı kısıtı |
| **Ara** | yerel sorgu, kapsam, uzaktan arama onayı | PK eşleşen profiller, kaynak ve gözlem zamanı | sorgu çok kısa, ağ yok, kapasite yok, sonuç yok |
| **Kullanıcılar** | liste seç, filtre/sırala, kişi ara, çoklu seç, koru/kara/istek, detay | takip edilenler, takipçiler, değişiklikler, takibi bırakılanlar, güvenli/kara/istek | tam snapshot yok, ilişki bilinmiyor |
| **Görevler** | plan oluştur, duraklat, onayla, belirsiz işlemi kontrol et | hazırlanan/gönderilen/doğrulanan işler, son işlem geçmişi | onay yok, platform entegrasyonu kapalı, doğrulama bekliyor |
| **İstatistikler** | hesap/snapshot seç | takipçi, takip edilen, karşılıklı, geri takip oranı, farklar | yeterli tam snapshot yok |
| **Veritabanı** | yenile, hesap seç, PK/isim ara, kullanıcı aç, yedekle | SQLite tablo sayıları, dosya boyutu, arşiv/yedek sağlığı, kullanıcı alan kaynakları | DB bozuk, restore gerekli |
| **Loglar** | seviye/kaynak/tarih/sorgu, dışa aktar, temizle | masked event listesi, hata kodları, korelasyon | kayıt yok, hassas alan bloke |
| **Ayarlar** | tema, hesap/oturum, yedekleme, veri aktarımı, gizlilik, uygulama bilgisi | aktif ayarlar, sürüm, veri saklama bilgisi | uygulama ön planı/oturum ve izin sorunları |

### Profil ekranı — piksel yerine davranış sözleşmesi

- Kullanıcı giriş yapmadan üstte “Instagram'a giriş yap” ve alt tarafta **çevrimdışı arşiv görüntüleme** sunulur.
- Hesap bağlandıysa avatar, `@username` (dokununca Instagram hesabı tarayıcı görünümünde açılır), küçük “profili yenile” ikonu; profil adı veya bilgisi iki yerde tekrarlanmaz.
- Gönderi sayısı bilgi amaçlı; **takipçiler** ve **takip edilenler** kendi kullanıcı listelerine navigasyon yapar; alt kısımda ayrı iki kısayol kartı yoktur.
- `Ağ testi` veya `Yeniden bağlan` eylemleri tarama kartının içinde değil, bağlantı durumunun yanındaki menüde.
- Tek tarama panelinde **Takip edilenler** ve **Takipçiler** için ayrı `(seen/knownTotal)` ve yüzde; başlanmadı, taranıyor, duraklatıldı, tamamlandı, hata durumları.
- `Başlat`, `Durdur`, `Devam et` duruma göre görünür ve erişilebilir; `Durdur` veritabanındaki son commit'i bozmaz. İlerleme bilgisi hem görsel bar hem metin hem semantik `progressBarRangeInfo` ile erişilebilir.
- Profil ekranında **“Hesap genel bakışı”, “Profilim”, “Instagram çalışma alanı”, tekrarlanan “Listeler/Tüm listeler”** gibi gereksiz giriş etiketleri yok.

### Kullanıcılar ekranı — detaylar

1. Sekmeler: Takip edilenler (`followingAll`), Takipçiler (`followersAll`), Takibi bırakılanlar (`unfollowed`), Değişiklikler (`changes`), Güvenli (`protected`), İstek (`requestList`), Kara Liste (`blacklisted`). İç filtreler: `all`, `mutuals`, `nonFollowers`; sıralama `default`, `az`, `za`.
2. Kullanıcı kartı: avatar, kullanıcı adı, tam ad, doğrulama/özel hesap işareti **yalnızca gözlendiyse**, takip ilişkisi, veri güncelliği, isteğe bağlı detay. Eylem menüsü yalnızca izinli durumlarda.
3. Seçim durumu ayrı `Set<pk>`; kullanıcı hesabı veya liste değişince seçim temizlenir. `Tümünü seç` yalnızca o an filtrelenen, yüklenmiş öğeleri seçer; ağdan görünmeyen kişileri seçmiş gibi davranmaz.
4. Protected/blacklist/istek listesine yazma tamamen yerel SQLite transaction'dır, Instagram'a ağ isteği atmaz. Değişiklik ekranında `added/removed` bilgisi snapshot kimliği ve zaman aralığıyla birlikte görünür.
5. Avatar/ilişki belirsizse renkli doğrulanmış rozet uydurulmaz. “Son gözlem tarihi” açılır detayda görülebilir.
6. Büyük listelerde Paging 3/LazyColumn ve keyed item (`pk`) kullan; kaydırma arayüzünü tek container yönetir.

### Arama ekranı

- Varsayılan **Yerel** sorgu; **Instagram'da ara** ayrı eylem. Yerel sonuçların kullanıcının SQLite verisi olduğunu açıkça göster.
- Uzak arama yoksa kullanıcı yine yerel arama kullanabilmeli. `SEARCH_ENDPOINT_UNAVAILABLE` durumda sessiz başka endpoint denemesiyle sınırsız dolaşma yok.
- 2 karakter minimum, 70 karakter maksimum; boş sonuç, bağlantı bekleme, giriş gerekli ve kısıtlama ayrı durumlar.
- Harici hesap profil arşivleri ayrıca kaydediliyorsa tarih/güncellik ve kaynağı görünür.

### Görevler ekranı

- Varsayılan ilk sürümde yalnızca **kuyruğu hazırlama** ve önceki işlem geçmişini inceleme her cihazda çalışır.
- Canlı hesap değişikliği için ayrıca capability ve açık onay gerekir. Görev durumları: `DRAFT`, `AWAITING_APPROVAL`, `PREPARED`, `SENT_UNVERIFIED`, `VERIFICATION_PENDING`, `CONFIRMED`, `REJECTED`, `PAUSED`, `CANCELLED`, `UNSUPPORTED`.
- Kullanıcıya “X başarılı, Y belirsiz, Z yapılmadı” ayrımı; ham belirsiz POST'u tekrar başlatan “yeniden dene” düğmesi yok.
- İşlem geçmişi var fakat gerçek Instagram bağlantısı yoksa listelenebilir; eski kayıtta eksik kaynak bilgisi “imported” olarak işaretlenir.

### İstatistikler ekranı

- `followingCount`, `followersCount`, `mutualCount`, `nonFollowerCount`, `fanCount` = distinct PK'ler; yüzdelerde sıfıra bölünme yok.
- `geri takip oranı = mutualCount / followingCount * 100` (following=0 ise “—” / anlamsız; %0 uydurma). Zaman serisi için en az iki complete snapshot; artış/azalışı önceki snapshot ile karşılaştır.
- Tekrarlanan KPI kartları kullanıcıyı rahatsız ediyorsa az sayıda anlamlı bilgi ve “Detay” paneli; eski web dashboard'ın gereksiz tekrarı mobilde taşınmaz.

### Veritabanı ekranı

- İlk kart: `Sağlam`, `Sorun tespit edildi`, `Salt okunur kurtarma`, `Yedek gerekiyor`; son doğrulanmış yedek ve kaynak sayısı.
- Metrikler: hesap, kullanıcı, tam tarama, tarihsel üyelik, görev, eylem, log, DB byte, yedek sayısı.
- Kişi araması PK/ad/username ve hesap filtresi; ör. limit 25, sonraki sayfa; kullanıcı detayında field provenance ve güncelleme zamanı.
- “Teknik kayıt dökümü” advanced accordion altında; varsayılan ana ekranda ham SQL / oturum cookie / servis header yok.
- Yeni SQLite yerel olduğu için **Windows Native Messaging tanı/kurulum panelleri bu ekranda olmayacak**. Onların yerine Room/SQLite migration, disk ve doğrulanmış yedek sağlığı gösterilecek.

### Loglar ekranı

- Seviye: `DEBUG`, `INFO`, `WARN`, `ERROR`; kategori: `browser`, `session`, `scan`, `search`, `database`, `backup`, `task`, `security`, `ui`.
- Sütunlar: zaman, kategori, olay, kod, hesap için tercihe bağlı masked PK, isteğe ait `requestId`, süre. 1h/24h/7d/tümü, artan/azalan sıralama.
- “Gelişmiş detay” ekranında bile çerez, CSRF, parola, login HTML, özel header, fotoğraf URL'sinin erişim parametreleri, üçüncü taraf kullanıcıların tam ham yanıtları saklanmaz. Tanılama export'u varsayılan redacted.

### Ayarlar ekranı

- Açık/koyu/sistem tema; giriş/çıkış; aktif hesap; çevrimdışı çalışma; disk kullanımı; yedek dışa aktarma/içe aktarma; otomatik tarama **kapalı/yok**; izin politikası ve veri gizliliği.
- “Tarayıcı test et” butonu: sadece kurulu WebView sağlayıcısı, sürüm, JS bridge feature desteği, HTTPS navigasyon, oturum yönlendirmesi, Android renderer durumu gibi bilgileri raporlar. Instagram güvenlik testi yapıyor gibi gereksiz istek göndermez.
- Uygulama/kod sürümü, DB şema sürümü, son migration ve güvenli destek raporu dışa aktarma.

## 9.3. Navigasyon ve UI state

```text
MainState = {
  accountPk, sessionState, browserState, activePage,
  activeSnapshotId, selectedUserPks,
  scanJobState, pendingMutationCount,
  dbHealth, lastVerifiedBackupAt, offline
}
```

Her ekran `ViewModel` ve `StateFlow<UiState>` üzerinden yeniden oluşturulur; Compose process death sonrası SQLite yeniden okur. Tarama sayfadan bağımsızdır ama **uygulama ön planda olmalıdır**; kullanıcı Profil'den Kullanıcılar'a geçtiğinde tarama devam edebilir çünkü kontrolör tek Activity/uygulama yaşam döngüsüne bağlıdır. Ekran değişimi yeni tarayıcı oturumu oluşturmaz. Yatay scroll üretmemek için responsive `LazyColumn`/`LazyVerticalGrid` kullan. Android geri düğmesi `auth visible` durumunda iş/kurtarma kararını göstermeden tarayıcıyı yok etmez.

---

# 10. Uygulama yaşam döngüsü, oturum ve hata kurtarma

## 10.1. Foreground-only kuralı

- `MainActivity.onStart` / `ProcessLifecycleOwner.ON_START`: UI aktif; `BrowserRuntime` hazır hale getirilebilir. **Tarama otomatik başlamaz**.
- `onResume`: kısa, yan etkisiz oturum sağlık denetimi; gerekiyorsa kullanıcı doğrulamasını göster. Gereksiz yeniden login/refresh yok.
- `onStop`: yeni ağ işi başlatma; seri komut kuyruğunu güvenli durdur; `ScanJob=PAUSED_APP`, yapılan son sayfa commit kaydı korunur. WebView/cookie flush ihtiyaca göre; cihaz/Android kısıtlarına uygun davran.
- `onDestroy` / process death: WebView destroy, coroutine iptal, özel token kopyası kalmaz. OS process kill halinde callback garantisi yok; **bir sonraki açılışta** DB'deki `RUNNING` durumlu iş `PAUSED_UNCLEAN_SHUTDOWN` olarak yeniden değerlendirilir.
- Cihaz yeniden başlatılması veya uygulama zorla kapatılması sonucu **otomatik tarama yeniden başlatılmaz**.

## 10.2. Renderer kurtarma

1. `onRenderProcessGone` ile olay gelir. Üzerinde çalışılan `BrowserCommand` hemen `UNKNOWN/INTERRUPTED` olur.
2. İşin tipi **READ_ONLY** ise SQLite son commit sınırı üzerinden ilerleme korunur; kullanıcıya `Devam et` gösterilebilir.
3. İşin tipi **MUTATION** ise `VERIFICATION_PENDING`, tekrar gönderme yok.
4. Eski WebView view ağacından çıkarılır ve `destroy()` edilir; yeni WebView güvenli ayarlarla oluşturulur.
5. Chrome/WebView sağlayıcısı, oturum ve viewer PK yeniden doğrulanır; otomatik başka hesapta devam etme yok.
6. Arka arkaya aynı sayfada renderer çökmesi tekrar ederse sürekli reload döngüsünü kes; `BROWSER_UNSTABLE` kullanıcı hatası ve daha sonra dene/manuel arşiv kullan.

## 10.3. Genel hata taksonomisi

| Kod | Kaynak | Aksiyon |
|---|---|---|
| `NO_WEBVIEW_PROVIDER` | Android | uygun WebView sağlayıcısı yükle/güncelle uyarısı |
| `WEBKIT_FEATURE_UNSUPPORTED` | AndroidX | özellik kapalı/alternatif; güvensiz fallback yok |
| `BROWSER_RENDERER_GONE` | Android | checkpoint; yeniden yarat; mutasyon bilinmiyor |
| `NAVIGATION_BLOCKED` | URL policy | yerel event, kullanıcı açıklaması |
| `TLS_ERROR` | ağ | iptal; sertifika atlama yok |
| `NETWORK_OFFLINE` | cihaz | bekle; local arşive devam |
| `TIMEOUT` | istek | READ için sınırlı retry / mutation için UNKNOWN |
| `AUTH_REQUIRED` | Instagram | web oturumu görünür; kullanıcı müdahalesi |
| `IDENTITY_MISMATCH` | hesap | hesaba ait verileri ayır, işleri durdur |
| `CHALLENGE_REQUIRED` | Instagram | etkileşimli doğrulama dışında otomasyon yok |
| `UNAUTHORIZED` / `FORBIDDEN` | site | kapatılmış capability; kullanıcıya açık durum |
| `RATE_LIMIT` | site | dur, servis koşullarına uy; atlatma yok |
| `LIST_RESTRICTED` | site | kısmi veriyi complete sayma |
| `HTML_RESPONSE` | parser | JSON sanma; dur, şema kontrolü |
| `BAD_JSON` / `BAD_PAGINATION` | parser | sayfayı reddet; mevcut snapshot korunsun |
| `INVALID_USERS` | parser | eksik kimlikli kullanıcıyla taramayı tamamlanmış sayma |
| `CURSOR_LOOP` / `MISSING_CURSOR` | scanner | job durur; yeni tarama veya tanı |
| `CHECKPOINT_USER_MISSING` | DB/import | otomatik resume yasak; kurtarma ekranı |
| `SNAPSHOT_IMMUTABLE` | DB | çakışma karantinaya, tarihsel arşiv bozulmaz |
| `STALE_SNAPSHOT` | import | eski arşiv ayrı tutulur, son aktif snapshot korunur |
| `DB_FULL` / `DB_IO_ERROR` | SQLite | taramayı durdur; boş yer/backup sorunu |
| `DB_INTEGRITY_FAILED` | SQLite | read-only kurtarma; otomatik reset yok |
| `BACKUP_CHECKSUM_MISMATCH` | importer | hiç commit yapma |
| `IMPORT_ACCOUNT_CONFLICT` | importer | hesap + yedek karşılaştırma UI |
| `UNFOLLOW_RESULT_UNKNOWN` | task | yeniden POST yok, salt okunur kontrol |
| `APP_BACKGROUND` | lifecycle | güvenli pause; otomatik background servis yok |

**Olay sözleşmesi:** `eventId`, `timestampMs`, `requestId?`, `jobId?`, `accountPk?`, `component`, `code`, `severity`, `durationMs?`, `databaseCommitted?`, `safeContext`. Log seviyesini artırmak sır/personal HTML kaydetmeye yetki vermez.

## 10.4. İzleme metrikleri

| Metrik | Hesaplama | Kabul / yorum |
|---|---|---|
| `browserStartSuccess` | hazır WebView / deneme | cihaz/test örnekleminde yüksek olmalı |
| `sessionResumeSuccess` | doğrulanmış viewer / foreground giriş | Android/WebView sürümüne göre kırılım |
| `readCapabilityRate` | kullanılabilir izinli okuma / deneme | yalnızca desteklenen şartlarda ölçülür |
| `scanPageCommitRate` | commit edilen doğrulanmış sayfa / geçerli sayfa | hedef %100 veri tutarlılığı |
| `completeScanRate` | iki liste tamamlanan job / başlanan job | giriş/erişim nedenleri ayrı sınıflanır |
| `unverifiedMutationRate` | belirsiz mutasyon / işlem | sıfır otomatik yeniden gönderim |
| `restoreSuccessRate` | doğrulanmış restore / deneme | recovery drill ile ölçülür |
| `dbMismatchCount` | import/integrity çatışması | her biri görülebilir ve çözülür |
| `browserRendererCrash` | renderer crash / oturum saati | cihaz/providera göre izlenir |
| `challengeOrRestriction` | güvenlik ekranı/kısıt / test kohortu | hesap güvenliği takibi; garanti/ban yok iddiası değil |

**İstatistik dürüstlüğü:** Daha önce konuşulan %68,9 gibi tek birleşik başarı yüzdesi, belirli varsayımlara dayanıyordu; **ölçülmüş sonuç değildir**. Gerçek Android prototipinde teknik çalışma oranları ve platform kısıtlaması ayrı takip edilmelidir. Kısıtlama yaşanmayan az sayıda test, “ban garantisi” üretmez.

---
# 11. Güvenlik modeli, gizlilik ve platform uyumluluğu

## 11.1. Tehdit ve azaltma tablosu

| Tehdit | Önlem | Test |
|---|---|---|
| Sahte giriş formu veya kötü niyetli redirect | HTTPS origin allowlist, host doğrulama, bilinen login navigasyonu görünür | attacker.example redirect bloke |
| Üçüncü taraf web sayfasından Native bridge'e komut | minimal read-only mesajlar, exact origin, requestId, account, sessionEpoch, payload schema | sahte mesaj hiçbir DB yazımı tetikleyemez |
| `addJavascriptInterface` üzerinden ayrıcalık yükseltme | güvensiz genel amaçlı JS interface yok; destek yoksa yetenek kapalı | yüklü alt frame keyfi dosya okuyamaz |
| Token veya cookie log sızıntısı | raw header/body loglanmaz; allowlist + deep scrub | `sessionid`, `csrftoken`, `Authorization`, `fb_dtsg`, `lsd` dizi/nesne içinde maskelenir |
| Eski hesabın verisinin yeni hesapta görünmesi | PK + active session epoch + transaction izolasyonu | oturum değişimi sırasında eski cevap reddi |
| Otomatik istek tekrarı kısıtlama büyütür | 401/403/429/challenge durumunda fail closed | repeated requests=0 |
| Ağdan gelen bozuk kullanıcı / HTML | JSON schema/PK doğrulama; transaction öncesi reddet | bozuk kayıt tam tarama üretmez |
| SQLite migration veri siler | sürümlü migration, backup, destructive fallback yasak | eski DB yükseltme karşılaştırması |
| ZIP zip-slip/zip bomb | whitelist path, byte/file sayısı limitleri, checksum | `../` ve orantısız ZIP reddi |
| Eski veya çakışan arşiv yeniyi ezer | immutable snapshot ve conflict quarantine | `STALE_SNAPSHOT` ile son snapshot kalır |
| Şifrelenmemiş yedek yanlış paylaşılır | isteğe bağlı parola/AES-GCM, açık uyarı, SAF | parola/log yok, restore doğru |
| Çoklu hesap çerez karışması | bir aktif oturum; hesap değişimi PK ile doğrulanır | iki hesap birbirine bağlanmaz |
| Ekran görüntüsü / bildirim önizlemesi | hesap/ilişki ayrıntılarında kullanıcı gizlilik tercihi; hassas auth ekranı görünür ve paylaşıma kapalı seçenek | screenshot politikası / erişilebilirlik testi |
| Dependency supply-chain | sürüm sabitleme, SBOM, license/security taraması | CI dependency audit |
| WebView sağlayıcı zafiyeti | OS Play System WebView güncelliği, sağlayıcı sürüm raporu | eski/bozuk WebView testleri |

## 11.2. WebView güvenlik kuralları

- `loadUrl()` yalnızca HTTPS; giriş sayfası URL'si Instagram'ın resmî adresinden açılır. `http:` veya `file:` kaynaklarına otomatik yönlendirme yok. `intent:`/`market:`/dış ödeme bağlantıları yalnızca kontrollü kullanıcı kararıyla harici uygulamaya geçer.
- `shouldOverrideUrlLoading` navigation kararı verir, ancak HTTP yanıt gövdesini eksiksiz gözlemleyen bir API **değildir**. `shouldInterceptRequest` de tüm dinamik fetch yanıtlarının anahtarlarını/gövdelerini güvenilir biçimde alma garantisi sağlamaz; veri toplama tasarımında genel bir ağ MITM gibi değerlendirilmez.
- `WebMessageListener` origin allowlist ve `isMainFrame` doğrulanır; izinli origin içinde bile çalışan üçüncü taraf script'e geniş Native ayrıcalık verilmez.
- `WebViewCompat.addDocumentStartJavaScript` yalnızca desteklendiği cihazlarda, izinli origin ve minimal işlevle kullanılır; servis güvenlik kontrollerini taklit/atlatmak için enjekte edilmez.
- WebView debugging üretim derlemesinde kapalı; debug sürümünde hassas oturumun gerçek ağ trafiğini herkese açık tanı çıktısına yazma.
- SSL hatasını “devam et” ile geçme, şifreyi uygulama koduna/SQLite'a kaydetme, çerezleri HTTP istemcisine elle kopyalama, başka uygulamanın çerez deposuna erişim denemesi yapma.
- Android `INTERNET` izni gereklidir; `ACCESS_NETWORK_STATE` durum göstergeleri için kullanılabilir. Kişi listesi, SMS, konum, kamera, mikrofon ve arka plan servis izinleri **varsayılan olarak istenmez**; kullanıcı 2FA cihaz izniyle ilgili özel akış gerekirse açık izin ekranı gerekir.

## 11.3. Veri saklama ve silme politikası

- Hesap kullanıcıları ve değişiklikler **yerel cihazda** saklanır; varsayılan sunucu gönderimi/telemetri yok. Çevrimdışı analiz tam çalışır.
- Verinin kiminle ilişkili olduğu, taramayı hangi hesabın başlattığı ve verinin ilk/son kaynağı kayıtlıdır. Aynı kullanıcı birden fazla viewer hesabında görünse de üyelik ayrı tutulur.
- Kullanıcı “Arşivi sil” derse silinecek tablolar/hesaplar/yedekler ekran üzerinde listelenir; dış yedeğin otomatik silinmeyeceği belirtilir. Genel “log temizle” veri arşivini silmez.
- Kullanıcı kendi verilerini dışa aktarabilir; export otomatik olarak cookie veya Instagram şifresi içermez. Üçüncü şahıs hesap verilerinin kişisel bilgi niteliği nedeniyle paylaşma/retention politikası ürün içinde açıklanır.
- Saklama süresi ürün kararı: tarihsel snapshot **kullanıcı silene kadar** kalabilir, teknik `network traces` kısa süre (ör. 7 gün) ve yalnızca sanitize edilmiş alanlar, tarama içi geçici çözümler tamamlanınca temizlenebilir; kesin süre ayarlar/politika ekranında açıklanır.

## 11.4. Platform kullanım koşulları ve çıkış planı

Instagram'ın resmi geliştirici API'si ile kullanıcıya açık web sayfası **aynı erişim sözleşmesi değildir**. Kullanıcının manuel olarak görüntüleyebildiği bir bilgi de her zaman otomatik toplama için izinli değildir. Ürün gerçek kullanıma sunulmadan platform şartları, geliştirici politikaları ve dağıtım kuralları yeniden gözden geçirilmelidir. Servis açıkça reddettiğinde uygulama güvenlik mekanizmasını aşmaya değil, **yerel import/analiz moduna** geçer. Bu madde isteğe bağlı bir etik not değil, `InstagramDataAdapter.capabilities()` için teknik bir **release gate**'tir.

---

# 12. İşin geliştirilme sırası — görev listesi ve tamamlanma ölçütleri

Aşağıdaki sıra **zorunludur**: önce verinin doğruluğu ve gerçek tarayıcı davranışı kanıtlanır, sonra tüm görsel ekranlar ve riskli özellikler açılır. Aksi halde çalışmayan bir entegrasyonun çevresinde büyük arayüz geliştirilmiş olur.

## Faz 0 — Kaynakların dondurulması ve kararlar

**Adım 0.1.** v0.7.16 ZIP'i değişmez kaynak olarak sakla; SHA-256 ve 161 dosyalık envanteri `docs/legacy-source.md`'ye yaz. Önceki host şemasını ve 18 kayıt türünü test fixture'a ayır. **Çıktı:** `legacy-source-manifest.json`, source SHA doğrulama testi.

**Adım 0.2.** Android Studio/Gradle/Kotlin/JDK/AGP kararlı sürümlerini derleme tarihinde seç, `libs.versions.toml` ve lock dosyalarına sabitle. **Çıktı:** tekrarlanabilir boş Android derlemesi.

**Adım 0.3.** ADR-001 (WebView+AndroidX), ADR-002 (Room ana kaynak), ADR-003 (foreground-only), ADR-004 (legacy import), ADR-005 (platform capability gate), ADR-006 (riskli işlem tek seferlik onay), ADR-007 (gizlilik) oluştur. **Çıktı:** onaylanmış mimari karar kayıtları.

**Adım 0.4.** En az 3 gerçek Android cihaz, farklı OS/WebView sağlayıcı sürümü, ağ ortamı ve ekran boyutu seç; tüm testlerde **kişisel ana hesabın yerine rıza gösteren test hesabı** ve sentetik fixture'lar kullan. **Çıktı:** cihaz matrisi, test hesabı kapsam belgesi.

## Faz 1 — Browser Runtime prototipi [en kritik kapı]

**Adım 1.1.** Kotlin `:core:browser-api` arayüzlerini ve `BrowserState`, `BrowserCommand`, `BrowserResult` modellerini uygula. **Çıktı:** mock BrowserRuntime ile unit test.

**Adım 1.2.** `:browser-webview` içinde WebViewFactory: güvenli ayarlar, cookie, `WebViewClient`, `WebChromeClient`, allowed origin, navigation logları. **Çıktı:** test URL'si yükleyebilen runtime.

**Adım 1.3.** Görünür Instagram giriş ekranını kur. Login ve iki faktör adımı tamamen kullanıcı tarafından yapılır. Giriş çıkışlarını otomatik formla yönetme. **Çıktı:** `AUTH_REQUIRED → IDENTITY_CHECK` akışı.

**Adım 1.4.** Kullanıcı kimliği doğrulamasını ve PK/username kontrolünü uygula. **Çıktı:** başarılı eşleme / çelişkili hesap / doğrulama gerekir testleri.

**Adım 1.5.** JS–Native mesajlaşma feature gate, origin, requestId, epoch, pending command tablosu. **Çıktı:** sahte kaynaktan gelen mesajların reddedildiği güvenlik testi.

**Adım 1.6.** Üç görünürlük koşulunu test et: giriş görünür, normal app UI'da gömülü oturum, uygulama ON_STOP. Her durumda gerçek yükleme/JS davranışını kaydet; “gizli render daima çalışır” varsayma. **Çıktı:** cihaz başına süre/başarı matrisi.

**Adım 1.7.** `onRenderProcessGone` ile yeniden oluşturma, paused job işareti ve crash-loop breaker. **Çıktı:** kontrollü renderer sonlandırma testi.

**Faz 1 çıkış kapısı:** Tarayıcı kullanıcıya gerçek giriş gösterebiliyor, görünen hesabı doğrulayabiliyor, şüpheli/başka hesaba geçişi algılıyor ve uygulama ön planda kullanılmadığında yeni iş yürütmüyor. **Bu gerçekleşmezse Faz 2'ye geçilmez.**

## Faz 2 — Çekirdek veri modelleri ve Room

**Adım 2.1.** `InstagramUser`, `UserFieldObservation`, `Snapshot`, `ScanJob`, `Relationship`, `Action` ve error envelope'larını Kotlin tiplerine çevir. Eski JS saf modüllerine karşı fixture / property test oluştur. **Çıktı:** parser/compare test paketi.

**Adım 2.2.** Room entities/DAO ve şema version=1. Bütün dış anahtarları, indeksleri, PK doğrulamalarını tanımla. **Çıktı:** DB migration export.

**Adım 2.3.** `upsertObservations`, `savePage`, `completeScan`, `compareSnapshots`, `markVerifiedMutation` transaction sınırlarını uygula. **Çıktı:** deterministik transaction ve process-interruption testleri.

**Adım 2.4.** `scan-checkpoint.js` ve `follow-list-archive.js` davranışlarını Kotlin'e taşı: cursor/PK validity, hydrate/compact, missing canonical user fail closed. **Çıktı:** eski test vektörleriyle uyum.

**Adım 2.5.** v0.7.16'da görülen stale snapshot/host conflict problemlerini yeni DB'de karantinaya alma/çözüm kuralları olarak uygula. **Çıktı:** newest snapshot hiçbir durumda overwrite edilmiyor.

**Faz 2 çıkış kapısı:** İnternet olmadan import edilmiş kullanıcıları/listeyi/snapshot farklarını sorgulayan çalışan veri katmanı.

## Faz 3 — Bağlantı adaptörü ve veri okunabilirliği [dış koşul kapısı]

**Adım 3.1.** `InstagramDataAdapter` ve `CapabilityReport` uygula. UI için `SUPPORTED`, `UNSUPPORTED`, `AUTH_REQUIRED`, `REQUIRES_REVIEW`, `UNKNOWN` durumları. **Çıktı:** test fixture'larıyla tüm API yanıtları.

**Adım 3.2.** Gerçek Android cihazda **izin verilen** profil okuma kapasitesi ve şema/doğrulama testini yap. Profil PK eşleşmediğinde dur. **Çıktı:** sonuç raporu; izinsiz erişim mekanizması eklenmez.

**Adım 3.3.** Takip edilen/takipçi sayfa okuma kapasitesi gerçek cihazda varsa doğrula; yoksa canlı tarama feature gate kapalı kalır ve offline import/analiz devam eder. **Çıktı:** `capabilities.json`, sanitizeli yanıt şeması/fixture.

**Adım 3.4.** `RunScanUseCase`'i browser adaptörü ve Room ile bağla. Tek seri iş, abort, timeout, 429/challenge'da durma, sayfa kontrol noktası. **Çıktı:** 15/220 ve 20/220 ilerleme testi, 1000+ PK içeren tam fixture testi.

**Adım 3.5.** Arama yerel/uzak kaynak birleşimi; bozuk JSON, HTML fallback, exact identity. **Çıktı:** bilinmeyen kullanıcı gösterilmiyor, çelişkili PK reddi.

**Faz 3 çıkış kapısı:** Desteklenen veri yetenekleri gerçek cihazda şeffaf biçimde çalışıyor **veya ürün offline-only olarak dürüstçe sınırlandırılıyor**; otomatik güvenlik atlatma yok.

## Faz 4 — Tüm mobil ekranların yapılması

**Adım 4.1.** Material 3 tema, NavigationRail/Drawer/BottomBar, Türkçe metinler; küçük ekran ve tablet uyumu. **Çıktı:** dark/light snapshot testleri.

**Adım 4.2.** Profil, bağlantı/giriş ve iki progress bar. **Çıktı:** tıklanabilir sayılar, gereksiz kartlar yok.

**Adım 4.3.** Kullanıcılar listesi, liste/filtre/sıralama/arama, PK bazlı detay, değişiklik ve koruma. **Çıktı:** 10K+ kullanıcıda scroll performansı.

**Adım 4.4.** Yerel arama / uzak kaynak statüleri; arşiv tarihi. **Çıktı:** çevrimdışı arama tam çalışır.

**Adım 4.5.** Görevler, pending verification ve audit. **Çıktı:** riskli buton ancak capability+onay ile görünür.

**Adım 4.6.** İstatistikler, Veritabanı salt okunur explorer, Loglar filtre/export, Ayarlar backup/import. **Çıktı:** sekiz ekran, ekran okuyucu ve dar pencere testleri.

**Faz 4 çıkış kapısı:** Hiçbir ekranda yanlış hesabın verisi yok, çift kaydırma yok, yanlış başarı bildirimi yok.

## Faz 5 — İçe/dışa aktarım ve kurtarma

**Adım 5.1.** Portable v2/v3 importer; v3 checksum exact byte kuralları. **Çıktı:** geçerli/bozuk fixture testleri.

**Adım 5.2.** `.atlasbackup` importer ve SQLite schema 2 to schema 1 mapping. **Çıktı:** kullanıcı, snapshot, ilişki, eylem, protected listesi sayım karşılaştırması.

**Adım 5.3.** Import preview/conflict decision UI; import transaction, rollback, undo before new writes. **Çıktı:** yanlış host/hesap verisi asla otomatik overwrite olmaz.

**Adım 5.4.** `.atlasmobile` verified backup ve `ACTION_CREATE_DOCUMENT`/`ACTION_OPEN_DOCUMENT`, sağlamlık ekranı. **Çıktı:** gerçek başka Android cihaza sıfır veri kaybıyla restore testi.

**Adım 5.5.** Disk full / process crash / yarım export / bozuk manifest kurtarma. **Çıktı:** otomatik veri silme yok.

## Faz 6 — İzinli/yıkıcı işlem gate'i (opsiyonel)

**Adım 6.1.** Platform ve policy incelemesi, risk kararı ve gerçek cihazla açık rızalı küçük test. Uyum kanıtı yoksa özellik kapalı. **Çıktı:** ADR ve capability flag.

**Adım 6.2.** Onay ekranı, eligibility denetimi, `MutationIntent` durable PREPARED, tek eylem, bağımsız salt okunur doğrulama. **Çıktı:** success/unknown/failure testleri.

**Adım 6.3.** Belirsiz sonuçta mutasyon yeniden göndermeyen recovery; aynı PK'yi yanlış hesaptan etkilememe. **Çıktı:** `doubleSubmitCount=0`.

**Adım 6.4.** Toplu eylemler gerekirse ayrı ürün sürümüne bırak; önce kullanıcının tekil eyleminde doğrulanabilirlik. **Çıktı:** test, politika ve kullanıcı onayı olmadan batch özelliği aktif değil.

## Faz 7 — Kalite, güvenlik, dağıtım

**Adım 7.1.** Birim ve migration testleri, Compose UI, gerçek cihaz, geçmiş yedek fixtures, kaynak bağımlılık taraması. **Çıktı:** CI yeşil.

**Adım 7.2.** Erişilebilirlik, arka plan yasağı, pil/bellek, 30 dakikalık gerçek ön plan oturumu, çok uzun listeler, düşük bağlantı. **Çıktı:** donma/çökme test raporu.

**Adım 7.3.** Kullanıcı gizliliği, tanılama dışa aktarma, hesap çıkışı, tüm veri silme, kötü niyetli URL/ZIP testi. **Çıktı:** güvenlik kapıları geçti.

**Adım 7.4.** Signed APK/AAB, sürüm notları, migration/backup geri dönüş planı, kurtarma talimatları. **Çıktı:** dağıtıma hazır release adayı.

**Her faz için zorunlu `Done`:** Kod + test + örnek fixture + kullanıcıya görünen durum + hata yolu + kaynak bağlantısı + README + veri güvenliği kontrolü. Yalnızca ekranın görünmesi yeterli değil.

---
# 13. Test stratejisi, fixture'lar ve kabul senaryoları

## 13.1. Test katmanları

1. **Saf Kotlin unit**: PK, kullanıcı alanı normalize, provenance merge, snapshot delta, yüzdeler, liste seçimi, cursor doğrulaması, görev eligibility, yedek checksum.
2. **Room in-memory/instrumented**: foreign keys, transaction rollback, migration, import, önceki snapshot'ı ezmeme, idempotent sayfa ekleme, DB integrity.
3. **Fake BrowserRuntime**: gecikmiş yanıt, farklı session epoch, yanlış origin, onay yok, kısıt 429, HTML, timeout, kötü JSON, iptal ve tekrar.
4. **Gerçek Android WebView**: farklı API/WebView sürümleri, Google/Android System WebView farklı sağlayıcılar, ekran gizleme, foreground→background, 2FA görünürlük, renderer process death.
5. **End-to-end offline fixture**: 220 kişi, 245 kullanıcı, 10.000 kullanıcı, iki tam snapshot, eski yedek dosyası, çakışan hesabın PK'si; tüm UI ekranları.
6. **Kullanıcı onaylı canlı entegrasyon**: ayrı test hesabı ve servis koşulları değerlendirmesi; dinamik şema değişimi ve erişim kısıtı testleri; kişisel hesapta kontrolsüz test yok.

## 13.2. Zorunlu BDD/QA senaryoları

| ID | Test | Beklenen çıktı |
|---|---|---|
| U-01 | `pk` geçerli `"012345"` | sayısal string olduğu için kimlik korunsun; baştaki sıfırı Number'a çevirme |
| U-02 | `pk` 31 hane, harfli veya `pk != id` | kullanıcı reddedilsin |
| U-03 | `is_private` eksik | `null`, `false` uydurulmasın |
| U-04 | zayıf eski kaynaktan `username` | daha yeni/kuvvetli alan korunur |
| U-05 | aynı PK iki sayfada | count distinct PK, iki kart yok |
| U-06 | `null` avatar | placeholder, profil kimliği korunur |
| S-01 | toplam 220, görülen 15 | %6, 15/220 |
| S-02 | toplam 220, görülen 20 | %9, 20/220 |
| S-03 | total unknown | yüzde gösterme, `Toplam bilinmiyor` |
| S-04 | 0/0 ve sayfalama bitmemiş | %0 / bilinmeyen tamamlanma |
| S-05 | `hasMore=true, nextCursor=null` | MISSING_CURSOR, snapshot yok |
| S-06 | tekrar eden cursor | CURSOR_LOOP, son commit korunur |
| S-07 | `users` JSON dışı / HTML | BAD_JSON/HTML_RESPONSE, sahte başarı yok |
| S-08 | list-restricted bayrağı | `LIST_RESTRICTED`, compare ve riskli eylem engelli |
| S-09 | ilk liste tam, ikinci liste yarım | `ScanJob` checkpoint, complete snapshot yok |
| S-10 | uygulama 3. sayfadan sonra kapanır | sonraki açılışta manual resume, 1–3 sayfa korunur |
| S-11 | geçersiz/hidrasyonu olmayan PK | `CHECKPOINT_USER_MISSING`, otomatik devam yok |
| S-12 | yeni snapshot commit anında çökme | ya önceki aktif ya yeni tam; kısmi aktif yok |
| S-13 | iki tam snapshot ve aynı PK/isim değişimi | kişi değişikliği değil username history |
| D-01 | eski tarihli complete snapshot import | yeni aktif snapshot korunur; eski arşive/çatışmaya |
| D-02 | aynı ID farklı üye seti | `SNAPSHOT_IMMUTABLE` |
| D-03 | import sırasında DB dolu | rollback; eski DB sağlam |
| D-04 | aynı `scan_page` iki kez yazılır | idempotent, tekrar üyelik yok |
| D-05 | foreign key olmayan snapshot member | transaction reddi |
| D-06 | iki ayrı hesapta aynı PK | ortak `users`, bağımsız ilişki/arka plan hesapları |
| B-01 | uygulama ilk açılır, internet yok | arşiv açılır, oturum offline |
| B-02 | Instagram login sayfası | gerçek WebView görünür |
| B-03 | 2FA/challenge | iş durur, kullanıcı ekranı görünür |
| B-04 | beklenen PK ≠ viewer PK | bağlantı BLOCKED_ACCOUNT, veri yanlış hesaba yazılmaz |
| B-05 | WebView GONE/INVISIBLE/offscreen cihaz testi | gerçek davranış ölçülür; garanti varsayılmaz |
| B-06 | app ON_STOP | yeni tarama işi başlamaz; checkpoint var |
| B-07 | renderer crash | eski view destroy, job pause, yeni view/PK doğrulama |
| B-08 | origin `https://evil.example` → bridge | olay reddi |
| B-09 | valid origin, yanlış `requestId` | olay reddi |
| B-10 | doğru request, eski session epoch | olay reddi |
| B-11 | HTTPS sertifika hatası | devam etme/yoksayma yok |
| B-12 | sistem WebView JS messaging feature yok | güvenli supported-feature fallback / açıklayıcı hata |
| I-01 | 401/403/429 veya challenge | dur; otomatik tekrar yok |
| I-02 | bağlantı kopması (safe read) | sınırlı retry / manuel devam |
| I-03 | POST yanıtı timeout | verification pending, tekrar POST=0 |
| I-04 | protected listesinde kişi | unfollow onayı engelli |
| I-05 | snapshot yarım veya eski ilişki | yıkıcı işlem engelli |
| I-06 | başka hesabın PK'sine geçiş | pending işlem durdurulur |
| P-01 | portable v3 SHA değişmiş | import başlamaz |
| P-02 | v2 eski JSON | uyarılı preview + veri koruma |
| P-03 | `.atlasbackup` ZIP path traversal | import reddi |
| P-04 | bozuk SQLite integrity | geri yükleme reddi; ana DB sağlam |
| P-05 | farklı hesap/import conflict | karşılaştırma UI; sessiz overwrite yok |
| P-06 | aktif yarım job import | `PAUSED_IMPORTED`; otomatik web işi yok |
| P-07 | yedek son deneme hata | “başarılı yedek” olarak görünmez |
| P-08 | yedek alındı ve başka cihazda restore | hash, tüm counts ve üyelik kümeleri eşit |
| UI-01 | 360/390 dp küçük ekran | yatay taşma/çift scroll yok |
| UI-02 | profil takipçi sayısına dokun | doğru Kullanıcılar listesi açılır |
| UI-03 | tarama kartında ağ test düğmesi | yok; bağlantı göstergesi üstünde |
| UI-04 | profil altında takipçi/takip edilen tekrar kartı | yok |
| UI-05 | açık/koyu mod ve büyük font | okunabilir, buton kesilmez |
| UI-06 | 10K+ listede LazyColumn | scroll hızı ve bellek test hedefi |
| UI-07 | bağlantı yokken UI | doğru hata ve offline arşiv |
| SEC-01 | debug/log export içinde auth alanı | 0 eşleşme |
| SEC-02 | WebView uygunsuz izinler | varsayılan kapalı, açıklama var |
| SEC-03 | kullanıcı çıkış yaptı | yerel arşiv korunur, oturum temizliği açık eylem |

## 13.3. Test fixture isimleri ve kaynağı

```text
tests/fixtures/
  users/valid_profile.json
  users/invalid_pk.json
  users/profile_partial.json
  scan/following_page_1.json
  scan/following_page_final.json
  scan/followers_restricted.json
  scan/cursor_loop.json
  scan/zero_user_total_unknown.json
  snapshot/complete_old.json
  snapshot/complete_new.json
  snapshot/incomplete.json
  import/portable_v2.json
  import/portable_v3_valid.json
  import/portable_v3_bad_sha.json
  import/windows_schema2_backup.atlasbackup
  import/malicious_zip_path.atlasbackup
  errors/unauthorized.json
  errors/limit_429.json
  errors/html_response.txt
  browser/bridge_origin_mismatch.json
  browser/session_epoch_stale.json
```

Gerçek Instagram/HAR örnekleri kullanılıyorsa **sadece gizli alanları silinmiş ve izinli test verileri** fixture'a girer. Source ZIP'e kullanıcıların gerçek fotoğrafları, çerezler veya tarayıcı kayıtları eklenmez. Public CI bu fixture'larla çalışır; gerçek hesap testleri ayrıca yerel cihazlarda ve açık onayla yapılır.
## 13.4. Performans ve dayanıklılık hedefleri [T]

- Yerel 10.000 kullanıcı araması uygun indeksle referans cihazda ör. **<250 ms** median; cihaz testinde hedef güncellenir, mutlak garanti değil.
- 10.000 kullanıcı için liste scroll Android profillemede 60 fps hedefler; düşük cihazlar için jank metriği ayrı tutulur.
- Tek bir sayfa transaction'ı: küçük partilerde kullanıcıya ilerleme gösterimi donmamalı; main thread I/O yok.
- Örnek büyük arşiv: 250K kullanıcı (eski `userStore` üst sınırı), 100 arşiv, 1M üyelik için disk/bellek kapasite testi; bu gerçek kullanıcının tipik büyüklüğü iddiası değil, stres testidir.
- SQLite yedeğinde akış yazımı (streaming), bütün dosyayı RAM'e yüklememe; ZIP dosyası kota kontrolü.
- Ekran navigasyonu WebView'i tekrar oluşturmaz, oturum kimliği değişmez; aktif tarama jobID sabit.
- Gerçek sistem performansı ve hesap güvenliği metrikleri **dış platform değişkenlerine göre** ayrıca raporlanır.

---

# 14. Derleme, AndroidManifest, izinler ve örnek konfigürasyon

## 14.1. Örnek AndroidManifest

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <application
        android:name=".TakipAtlasApp"
        android:allowBackup="false"
        android:usesCleartextTraffic="false"
        android:theme="@style/Theme.TakipAtlas">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:launchMode="singleTop">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

`allowBackup=false` bu ürünün **kullanıcı kontrollü, doğrulanmış arşiv** politikasına yönelik başlangıç kararıdır; ileride Android Auto Backup / cihaz geçişi için kapsamı netleştirilmiş `dataExtractionRules` ve şifreleme politikasıyla değiştirilebilir. Gereksiz `FOREGROUND_SERVICE`, `QUERY_ALL_PACKAGES`, `READ_EXTERNAL_STORAGE`, `MANAGE_EXTERNAL_STORAGE`, SMS ve accessibility service izinleri isteme. APK/AAB için gerçek paket adı, imza ve son `targetSdk` değeri geliştirici repo'sunda sabitlenir.

## 14.2. Gradle sürüm sabitleme örneği

```toml
[versions]
room = "2.8.5"
# webkit, kotlin, AGP, Compose BOM: build gününde doğrulanmış stable sürüm ile sabitle

[libraries]
room-runtime = { module = "androidx.room:room-runtime", version.ref = "room" }
room-compiler = { module = "androidx.room:room-compiler", version.ref = "room" }
room-ktx = { module = "androidx.room:room-ktx", version.ref = "room" }
# androidx.webkit:webkit = stable release (sürüm katalogundan)
```

**Örnek komutlar:**

```bash
./gradlew clean :app:assembleDebug
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
./gradlew :app:lintDebug
./gradlew :app:bundleRelease
```

`connectedDebugAndroidTest` **gerçek cihaz veya emulator** ister. Burada kaynak kodu üzerinde mobil uygulama oluşturulmadığından bu komutlar **henüz çalıştırılmış test sonuçları değildir**. CI, signing secret'ını kaynak depoya yazmaz; release signing yalnızca güvenli ortamda.

## 14.3. Derleme ve çalıştırma sırası

1. Android Studio'da boş Kotlin+Compose proje aç; minSdk ve targetSdk kararını sürüm politikasıyla sabitle.
2. Gradle modüllerini bölüm 2.3 ağacına göre kur; AndroidX WebKit ve Room bağımlılıklarını catalog'a ekle.
3. `core/model` ve `core/domain` modüllerini saf Kotlin olarak derle; Android bağımlılığı olmadan unit test.
4. Room schema ve DB testlerini tamamla; `Schema JSON` kaynak kontrolüne girsin.
5. `browser-webview` runtime'ı mock sayfayla kur; origin/bridge/renderer testlerini geç.
6. Compose profil ve auth ekranları BrowserRuntime durum akışını gözlemlesin; gerçek Instagram bağlantısı olmadan da **fake adapter** ile UI testleri geçsin.
7. Canlı entegrasyon için ayrı `IntegrationPolicy` config seç; capability kanıtı olmadan tüm live-read eylemleri `UNSUPPORTED` kalsın.
8. Mobil cihazda manuel izinli test, güvenlik kontrolü ve performans raporu tamamlanmadan otomatik yayın yapma.

## 14.4. Üretim özelliği açma matrisi

```yaml
features:
  localArchive: true
  localSearch: true
  importLegacy: true
  backupRestore: true
  instagramLoginWebView: true
  liveProfileRead: false           # gerçek test / platform onayı bekliyor
  liveRelationshipScan: false     # gerçek test / platform onayı bekliyor
  remoteSearch: false             # gerçek test / platform onayı bekliyor
  userConfirmedUnfollow: false    # yüksek risk; ayrı gate
  automatedBatchUnfollow: false   # ilk sürümde kapalı
  backgroundPhoneWorker: false    # kullanıcı gereksinimi gereği yok
```

Bu YAML sadece **önerilen build-time feature policy örneğidir**; uygulamanın gerçek config loader'ı Kotlin'de tanımlanmalıdır. Özelliği sadece uzaktan config ile açmak riskli ise derleme zamanı + onaylı local gate birlikte kullanılır.

---

# 15. Instagram dışındaki tüm bağlantı/sözleşme ayrıntıları

## 15.1. Compose ↔ ViewModel

- **Girdi:** `UiIntent` sealed class (`OpenProfile`, `StartScan`, `PauseScan`, `ResumeScan`, `Search`, `SelectList`, `ProtectUser`, `ConfirmUnfollow`, `StartBackup`, `ImportFile`, `OpenLogin`, `SwitchAccount`, `ChangeTheme`).
- **İşleme:** ViewModel niyeti tek reducer/command handler'a aktarır; domain use-case doğrular; repository transaction; `UiState` güncellenir.
- **Çıktı:** `UiState` + `OneShotEvent` (toast/snackbar/navigation/dialog), doğru `loading/success/error` ayrımı. Çift tıklamada idempotency; sayfa değişiminde pending hesap PK'si korunur.

## 15.2. ViewModel ↔ domain

Domain metotları `suspend fun`, iptal destekli; `AtlasResult<T>` döner. `AtlasResult` içerisinde `operation`, `requestId`, `accountPk`, `retryClass`, `source`, `observedAt` alanları bulunur. UI doğrudan Raw WebView JS veya SQLite cursor ile konuşmaz.

## 15.3. Domain ↔ Repository

Repository, Room DAO transaction sınırlarını saklar. Domain `savePage` çağrısından gelen `PageCommitReceipt.committed=true` görmeden sonraki cursor'a geçemez. `users` tablo alan kaynağı ile snapshot üyelik kaynağı ayrı tutulur. UI gösterimi Flow üzerinden kendiliğinden güncellenir; periyodik bütün DB `SELECT *` poll döngüsü yok.

## 15.4. Browser Runtime ↔ Instagram adapter

1. Domain bir yetenek sorar (`READ_FOLLOWING_PAGES`).
2. Adapter `CapabilityReport` ile izin/policy/oturum kontrolü yapar.
3. BrowserRuntime komut başlatır (`requestId`, `accountPk`, `deadline`); **yalnızca tek komut** çalışır.
4. WebView session state hazırsa erişimi izinli web akışı yürütür; servis cevap vermediyse sonuç `TIMEOUT/UNSUPPORTED`.
5. Yanıt normalize edilir, `ResultEnvelope` üretir; parser valid değilse Room'a hiçbir sayfa yazılmaz.
6. Domain doğru transaction üzerinden kaydeder; sonucu UI'ya aktarır.
7. Her hata `requestId` ile loga bağlanır. Native message API'si **keyfi network request taşıyan generic tünel değildir**.

## 15.5. Backup FileProvider / SAF

- `ACTION_CREATE_DOCUMENT` / `ACTION_OPEN_DOCUMENT`, `ActivityResultContracts.CreateDocument` / `OpenDocument`.
- `contentResolver.openOutputStream(uri)` ve `openInputStream(uri)`; hedef URI dışındaki dosyaları tarama yok.
- Streaming, checksum ve atomik copy stratejisiyle sonuç denetimi; seçilmiş belge sağlayıcı atomik rename desteklemeyebilir, bu nedenle önce **geçici dosyayı doğrula**, sonra provider'a aktar ve mümkünse tekrar okuyarak doğrula.
- URI yetkileri süreli olabilir; kalıcı yetki gerekiyorsa kullanıcı üzerinden `takePersistableUriPermission` koşulları doğrulanır.
- Şifrelenmiş yedek keychain ile taşınabilir parola arasında fark anlatılır: yalnızca cihaz Keystore anahtarıyla şifrelenen dosya başka cihazda çözülemeyebilir. Gerçek taşınabilir yedek için kullanıcı parolası gerekir.

## 15.6. Test/simülasyon adaptörü

`FakeInstagramAdapter` internet yokken şemaya uygun sayfalar döndürür; URI'ler `example.invalid` veya yerel test sunucusuyla sınırlandırılır. **Gerçek uygulamadaki kullanıcı hesabını simülasyon kayıtlarıyla karıştırmaz**: örnek verinin accountPk'si ayrı test namespace'inde. “Demo modu” görsel olarak etiketlenir, gerçek arşive yazmaz.

---

# 16. Nihai teslim ve kabul matrisi

Bu bölüm **geliştiriciye yapılacak iş** ile **kullanıcının göreceği çıktı** arasındaki bağlayıcı eşlemedir. Belirli bir satır başarısızsa ilgili modül "tamamlandı" sayılmaz.

| Kabul ID | Girdi / eylem | Zorunlu çıktı | Doğrulama |
|---|---|---|---|
| AK-01 | Temiz Android kurulumu, internet kapalı | Uygulama çökmeksizin açılır; boş arşiv gösterir | Cold start/emülatör/fiziksel cihaz |
| AK-02 | Kullanıcı `Instagram'a giriş` der | Resmî Instagram sayfası gömülü tarayıcı görünümünde açılır | Manuel gerçek cihaz testi |
| AK-03 | Instagram MFA/challenge gösterir | Tarama durur; kullanıcıya doğrulama ekranı görünür; hiçbir gizli retry yok | Fixture + manuel test |
| AK-04 | Kullanıcı oturumu tamamlar | `READY` önkoşulları sağlanırsa yalnızca doğru viewer PK'siyle eşleşir | Oturum/PK testi |
| AK-05 | Gömülü oturum açık, dashboard görünür | WebView session lifecycle korunur; UI tarayıcıyı ana yüzey gibi göstermez | Cihaz ve durum testi |
| AK-06 | Uygulama `ON_STOP`/arka plana geçer | Aktif tarama güvenli duraklatılır; fon servisi yok | Lifecycle testi |
| AK-07 | `Takip edilenleri tara` basılır ve yetenek doğrulanır | `scan_jobs` açılır, sayfa commit'leri ve ilerleme durumları oluşur | İzinli uçtan uca test |
| AK-08 | Takip edilen 15/220 | İlgili ilerleme **%6** gösterir; öteki liste bağımsızdır | Saf hesaplama testi |
| AK-09 | Takip edilen 20/220 | **%9** gösterilir | Saf hesaplama testi |
| AK-10 | API/yetenek doğrulanamadı | `UNSUPPORTED`/`BLOCKED`; sahte ilerleme veya eksik listeye 'tamamlandı' denmez | Mock |
| AK-11 | Orta sayfada bağlantı kesilir | Yalnızca commit edilmiş PK'ler korunur; son cursor kaydedilir | Ağ kesintisi |
| AK-12 | Tekrar gelen aynı page/hash | Kaynak tekilleştirme ile ikinci kez üye eklenmez | Repository idempotency |
| AK-13 | Aynı PK farklı kullanıcı adıyla gelir | Kullanıcı tek kalır; isim geçmişi tutulur | Core/Room testi |
| AK-14 | Eksik snapshot | İlişki değişimi ve tehlikeli işlem için tek başına delil sayılmaz | Güvenlik testi |
| AK-15 | Eski tam arşiv sonra daha yeni tam arşiv | İkisi tarihsel arşiv olarak korunur, güncel seçim belirgin | DB testi |
| AK-16 | Yeni verinin üstüne daha eski kayıt | Sessizce overwrite yok; `STALE_CONFLICT` veya tarihsel import | DB testi |
| AK-17 | Korunan PK | Toplu/tek eylemlerde korunmuş olarak işaretli; yanlış eylem engelli | UI/domain testi |
| AK-18 | Listede takipçi sayısına basılır | Doğru hesap ve doğru `followersAll` listesi açılır | UI testi |
| AK-19 | Listede takip edilen sayısına basılır | Doğru hesap ve `followingAll` listesi açılır | UI testi |
| AK-20 | Sekiz ana ekran arasında gezinme | Aynı profile yeniden login yaratılmaz; geri tuşu doğru çalışır | Compose UI |
| AK-21 | Kullanıcıya ait `.atlasbackup` seçilir | Önizleme, checksum/schema denetimi; onaydan önce DB değişmez | Import/restore drill |
| AK-22 | İçinde path traversal bulunan ZIP | Dosya dışına yazılmaz; import reddedilir | Security fixture |
| AK-23 | Şifreli `.atlasmobile` dışa aktarılır | Parola ile başka cihazda açılır; yanlış parola başarısız | Kripto doğrulama |
| AK-24 | Renderer ölür | WebView yok edilir; yeni oturum kontrollü açılır; scan checkpoint kaybolmaz | ProcessGone testi |
| AK-25 | Hesap PK'si değişti | Önceki hesabın verisi otomatik yeni hesaba bağlanmaz | Hesap izolasyonu |
| AK-26 | Eylem sonucu belirsizleşti | `VERIFICATION_PENDING`, **otomatik yeniden gönderim yok** | Simüle timeout |
| AK-27 | Instagram izin verilmeyen istek/429 üretir | Yeni istek kesilir, uyarı ve log kaydı oluşur | Fixture |
| AK-28 | Çıkış/günlük dışa aktarım | Kullanıcı adı dahil hassas içerik için opt-in/sanitizasyon; çerez/token çıkmaz | DLP grep + test |
| AK-29 | Kullanıcı verileri silmeyi seçer | Onaylanan account scope verisi, ilgili medya ve anahtarlar kaldırılır | Veri silme testi |
| AK-30 | Dağıtım | Release APK/AAB imzalı, test raporlu, restore yedeği doğrulanmış | CI/release gate |

**Tamamlanmış ürün tanımı:** AK-01–AK-30 içerisinde etkin özelliğe ait tüm satırlar geçecek. Canlı Instagram özelliğine ilişkin AK-02–AK-10 ve AK-27 testleri dış platform nedeniyle tamamlanamazsa, ürün **sadece offline veri yöneticisi** olarak paketlenebilir; o özellikler menüde yapılıyormuş gibi sunulamaz. Hiçbir `UNSUPPORTED` sonuç başarı sayaçlarına katılmaz.

---

# 17. Kaynak → mobil modül dönüşüm haritası

Bu bölümdeki yollar **mevcut v0.7.16 ZIP içerisindeki gerçek dosyalardır**. Android'de bu JavaScript'leri kopyalamak yerine iş kurallarını yeni testlerle yeniden uygulamak önerilir. Salt saf fonksiyonlar önce referans davranış olarak kullanılabilir.

| Mevcut kaynak dosyası [K] | Sorumluluğu | Mobil uygulama hedefi [T] | Strateji |
|---|---|---|---|
| `modules/instagram-user.js` ve `.d.ts` | PK, normalize kullanıcı, kaynak alanları | `:domain/model/InstagramUser.kt`, `UserNormalizer.kt` | Test davranışı birebir, model Kotlin |
| `modules/scan-checkpoint.js` | İlerleme/cursor/resume | `:domain/scan/ScanCheckpoint.kt`, `ScanCoordinator.kt` | Saf koşullar korunur |
| `modules/headless-scan.js` | Headless tarama yönetimi | `:domain/scan/ScanCoordinator.kt` | Chrome başlatma mantığı **taşınmaz** |
| `modules/headless-session.js` | Background/oturum yönetimi | `:browser-webview/SessionController.kt` | Android lifecycle ile yeniden tasarla |
| `modules/scan-progress-ui.js` | İki progress hesaplaması | `:feature-profile/ScanProgressState.kt` | Tabanı tam sayı `floor` testleri |
| `modules/follow-list-archive.js` | Sayfalı liste, arşiv | `:domain/scan/ScanReducer.kt` + `SnapshotRepository` | Immutable snapshot ve tekilleştirme |
| `modules/change-diff.js` | Tarihsel farklar | `:domain/diff/DiffEngine.kt` | Saf fonksiyon testlerini port et |
| `modules/relationship-overrides.js` | Doğrulanmış ilişki override | `:domain/relation/RelationPolicy.kt` | Yalnızca job-scoped override |
| `modules/pending-verification.js` | Belirsiz takipten çıkarma | `:domain/mutation/PendingMutation.kt` | Koruma seviyesi artırılır |
| `modules/unfollow-request.js` | İstek/sonuç kontrolü | `:instagram-adapter/MutationGateway.kt` | Üretim özelliği varsayılan kapalı |
| `modules/batch-core.js` | İşlem sıralama | `:domain/tasks/TaskScheduler.kt` | Yıkıcı batch otomasyonu ilk sürüm yok |
| `modules/search-core.js` | Arama/sonuç normalizasyonu | `:feature-search/SearchUseCase.kt` | Öncelik offline arama |
| `modules/search-transport.js` | Web arama transportu | `:instagram-adapter/SearchGateway.kt` | Canlı endpoint sabit kabul edilmez |
| `modules/profile-core.js` | Profil veri dönüştürme | `:domain/profile/ProfileParser.kt` | Field trust ve timestamp |
| `modules/profile-lookup.js` | Profil edinimi | `:instagram-adapter/ProfileGateway.kt` | Site uygunluğu test edilene dek gate |
| `modules/profile-enrichment.js` ve `.d.ts` | Zengin alanlar | `:domain/profile/UserFieldMerger.kt` | Kaynak rütbesi/audit |
| `modules/profile-view.js` | Sunum verisi | `:feature-profile/ProfileUiMapper.kt` | Compose state |
| `modules/self-identity.js` | Kendi hesabını ayırma | `:domain/account/ViewerIdentity.kt` | PK doğrulama şart |
| `modules/user-card-policy.js` | Kullanıcı kartı aksiyonları | `:domain/relation/ActionPolicy.kt` | Koruma/blacklist kararları |
| `modules/view-selectors.js` | Filtre/selector | `:domain/selectors/UserFilter.kt` | DB indexed query |
| `modules/external-view-core.js` | Harici profil görüntüleme | `:feature-search/ExternalProfileScreen` | Cache ve izinli erişim |
| `modules/archive-core.js` | Portable v2/v3 | `:importer/LegacyPortableReader.kt` | Byte/hash/format testleri |
| `modules/backup-core.js` | eski v1 backup | `:importer/LegacyBackupV1Reader.kt` | Salt okunur decoder |
| `modules/restore-core.js` | Geri yükleme | `:data/RestoreCoordinator.kt` | Önizleme ve transaction |
| `modules/durable-sync.js` | Chrome→Native kuyruk/sync | **Mobilde yok** | Room tek DB; legacy uyumluluğu importer'da |
| `modules/native-diagnostics.js` | Windows host teşhisi | `:feature-database/DatabaseHealth.kt` | `ping` yerine Room sağlık testi |
| `modules/log-core.js` | Olay günlüğü | `:data/LoggingRepository.kt` | Redaksiyon zorunlu |
| `modules/network-trace.js` | Ağ iz/teşhis | `:browser-webview/NavigationDiagnostics.kt` | Response/cookie dump kapalı |
| `modules/tab-connection.js` | Instagram sekmesi bulma | **Mobilde yok** | Uygulama kendi WebView session'ını kontrol eder |
| `content.js`, `page-bridge.js` | MV3 içerik köprüsü | `:browser-webview/AtlasBridge.kt` | Yeni origin ve mesaj protokolü |
| `background.js` | Uzantı service worker | `:app/AtlasCoordinator.kt` | Android foreground lifecycle |
| `dashboard.js`, `dashboard.html` | Sekiz ekran, etkileşim | Compose `:feature-*` | UI yeniden yazılır |
| `dashboard.css`, `premium-ui.css`, `profile-step*.css`, `theme-step3.css` | Görünüm | `:designsystem/AtlasTheme.kt` | Renk/yerleşim mantığı korunur |
| `TakipAtlasHost/atlas_host.py` | Windows SQLite import/export ve native host | **Mobil host yok**; `:importer/AtlasSqliteV2Reader.kt` | Yalnızca veri şeması ve tarihsel sözleşme import edilir |

## 17.1. Windows host komutlarının mobil karşılığı

| Windows Native Messaging eylemi [K] | Mobil alternatif [T] |
|---|---|
| `ping` | `DatabaseHealthCheck` / `PRAGMA quick_check` + uygulama versiyon |
| `begin`, `chunk`, `commit` | Aynı process içindeki Room transaction / streaming import |
| `stats`, `inventory`, `browse_users`, `user_fields` | Indexed DAO queries + Flow paged list |
| `backup`, `verify_backup` | `.atlasmobile` export + ZIP SHA doğrulama |
| `export_begin`, `export_key` | Eski `.atlasbackup` importer ve SAF file reader |

**Önemli:** Windows host'un `instance_id`, `latest_snapshot:<viewer>`, `committed_operations`, `staging` gibi alanları eski yedekten okunabilir. Yeni mobil Room şemasında aynı kuyruk/operation altyapısı sürdürülmez. Legacy `instance_id` cihaz bağlayıcı / veto koşulu olarak kullanılmaz; **kaynak işaretleyicisi** olarak tutulur. Gerçek verinin kendisi, checksum, tarama tamlığı ve tarih önceliği uzlaştırmada kullanılır.

## 17.2. Kaynak doğrulama dizisi

```text
[1] modules/instagram-user.js        -> Normalizasyon ve sabit PK
[2] modules/scan-checkpoint.js      -> Özdeş/resume checkpoint
[3] modules/follow-list-archive.js  -> Listelerin tamlık/tekrar ilkeleri
[4] modules/change-diff.js         -> Önce/sonra farkı
[5] modules/archive-core.js        -> Portable yedek checksum
[6] TakipAtlasHost/atlas_host.py    -> Legacy SQLite şema 2 / import
[7] modules/pending-verification.js -> Belirsiz işlemde otomatik tekrar yok
[8] dashboard.js ve CSS            -> UI özellik envanteri
[9] tests/*.test.cjs                -> Eski davranış fixture referansı
```

Her port edilen iş kuralı için kaynak girdisi/çıktısını sabitleyen **golden fixture** oluştur; Kotlin test sonucu aynıysa port kabul edilir. Windows/Chrome'ye özel ağ/sekme servisleri için birebir golden test gerekmeyebilir; Android'deki eşdeğer **davranış sözleşmesi** yeni testle ispatlanır.

---

# 18. Risk sicili, alternatif planlar ve karar eşikleri

| Risk ID / düzey | Somut arıza | Etki | Tespit | Zorunlu reaksiyon |
|---|---|---|---|---|
| R-01 / P0 | Instagram kullanıcıyı 2FA/challenge ile durdurdu | Güvenli veri erişimi durur | Oturum state / login page | Tarama pause, tarayıcıyı göster, otomatik deneme yok |
| R-02 / P0 | Canlı takip listesi okumaya erişim yok | Temel canlı işlev kullanılamaz | Capability smoke / `UNSUPPORTED` | Feature kapalı, offline/import sürümü; erişimi zorlamama |
| R-03 / P0 | PK karıştı veya diğer hesap seçildi | Hesaplar arası veri sızıntısı | `viewerPk != activeAccountPk` | İşi iptal et, işlemi hiçbir hesaba commit etme |
| R-04 / P0 | Kısmi tarama tam gibi yorumlandı | Yanlış değişim/yıkıcı işlem | `complete=false` / missing page | Karşılaştırma/eylem engeli |
| R-05 / P0 | Belirsiz takipten çıkarma yanıtı | Çift POST, beklenmeyen eylem | Timeout sonrası endpoint durumu belirsiz | `VERIFICATION_PENDING`, yeniden POST yok |
| R-06 / P0 | Import ZIP zararlı yolu/ZIP bomb | Veri güvenliği, depolama | Entry canonical path + size budget | Import reddi, mevcut DB dokunulmaz |
| R-07 / P0 | Site içeriği native bridge istismar eder | Yetkisiz native eylem | Origin/URI/nonce şema | Fail closed; generic bridge kapalı |
| R-08 / P1 | WebView renderer sürecinin ölmesi | Tarama bölünür | `onRenderProcessGone` | WebView yeniden oluştur, checkpoint resume gate |
| R-09 / P1 | Login çerezi / oturum süresi dolar | Bağlantı kesilir | Session `AUTH_REQUIRED` | UI login, bekleyen iş duraklatılır |
| R-10 / P1 | Storage full / transaction hata | Veri kaybı/eksik commit | SQLite IOException/constraint | Rollback, alan uyarısı, güvenli read-only |
| R-11 / P1 | Eski arşiv yeni arşivi ezer | Tarihsel hasar | Snapshot order + immutable ID | Replace yerine append + conflict result |
| R-12 / P1 | Eski `.atlasbackup` şema varyantı | İçe aktarma başarısız | Schema inventory, integrity_check | Compat importer veya anlaşılır unsupported |
| R-13 / P1 | Hesap kısıtlama/429 | Kullanıcı hesabı riski | HTTP/kullanıcı uyarısı | Otomatik istekleri durdur, kullanıcıya bildir |
| R-14 / P2 | Büyük listede bellek artışı | OOM / donma | Heap trend / Paging3 | Sayfalı DAO, thumbnail cache sınırı |
| R-15 / P2 | İkili scroll/yan menü taşması | Kullanılabilirlik | 360/390px UI test | Tek Compose LazyColumn, responsive nav |
| R-16 / P2 | AndroidX WebKit feature cihazda yok | JS bridge çalışmıyor | `WebViewFeature.isFeatureSupported` | Güvenli destekli yola fallback ya da gate |

### 18.1. Motor kararı için somut eşik

- **AndroidX WebKit ile devam:** auth/logout; gizli/görünür uygulama-içi oturum; origin-kısıtlı bridge; renderer recovery ve iki farklı Android sürümünde çalışan örnek senaryolar başarılı.
- **Alternatif GeckoView denemesi:** WebView yaşam döngüsü veya desteklenen bağlantı gereksinimi hedef cihaz sınıfında **tekrarlanabilir biçimde** başarısızsa, fakat aynı izinli iş GeckoView'da başarıyla ispatlanabiliyorsa.
- **Chromium fork değerlendirmesi:** ancak her iki gömülebilir motor belirli, ölçülmüş bir gereksinimi sağlayamıyorsa; fork güvenlik/otomatik güncelleme bütçesi, build/reproducibility ve personel planı hazırlanır. **Başlangıç kararı değildir.**

### 18.2. Hesap güvenliği değerlendirmesi

"Başarı" tek yüzde değildir. Her ölçüm ayrı loglanır: `browserReadyRate`, `sessionRecoveryRate`, `completeScanRate`, `rowIntegrityRate`, `accountChallengeRate` (manuel/opt-in) ve `restrictionObservationCount`. Yasaklanan veya başarısız olan bir erişim yönteminin başarısını yüksek göstermek için test dağılımını seçme, güvenlik uyarılarını görmezden gelme veya cihaz/kimlik sahteciliği tasarlanmaz. Instagram'ın hesap kısıtlamama oranı uygulama kodunun kendi başına garanti edebileceği bir değer değildir.

---

# 19. Teslimat paketleri, CI ve geliştirici devir dosyaları

## 19.1. Nihai repo yapısı

```text
takip-atlas-mobile/
  README.md
  LICENSE                 # seçilecek lisans / üçüncü tarafların lisansları
  settings.gradle.kts
  build.gradle.kts
  gradle/libs.versions.toml
  gradle/wrapper/...
  app/
  core/model/
  core/database/
  core/domain/
  core/designsystem/
  browser/runtime-webview/
  browser/adapter-instagram/
  feature/profile/
  feature/users/
  feature/search/
  feature/tasks/
  feature/stats/
  feature/database/
  feature/logs/
  feature/settings/
  feature/auth/
  legacy-importer/
  backup/
  test-fixtures/
  docs/
    architecture.md
    browser-runtime-contract.md
    instagram-capability-matrix.md
    data-schema.md
    migrations.md
    backup-format.md
    testing-plan.md
    privacy-security.md
    threat-model.md
    release-checklist.md
  .github/workflows/android-ci.yml
```

## 19.2. Build ve inceleme çıktıları

| Aşama | Çıktı dosyaları / kanıt |
|---|---|
| Faz 0 | Karar kayıtları (ADR), doğrulanan sürüm katalogu, legacy ZIP checksum |
| Faz 1 | Prototip debug APK, session/renderer test raporu, görüntü kayıtları **kişisel veri olmadan** |
| Faz 2 | Room schema JSON, migration testleri, PK/diff birim testleri |
| Faz 3 | Canlı capability raporu ve mümkün/unsupported ayrımı; ham çerez/token yok |
| Faz 4 | Compose UI testleri, 360/390/Tablet görsel ekran görüntüleri, erişilebilirlik |
| Faz 5 | v1/v2/v3 import fixture'ları, `.atlasbackup` restore drill ve SHA raporu |
| Faz 6 | Kullanıcı onay ve `VERIFICATION_PENDING` akışının mock testleri |
| Faz 7 | İmzalı APK/AAB, SBOM, bağımlılık taraması, release checklist, test sonuçları |

## 19.3. CI kapısı

- Pull request: Kotlin compile, lint, formatting, unit tests, Room schema migration tests, dependency scanning, static security tests.
- Release candidate: physical Android browser tests, login ekranı elle doğrulama, birden fazla Android/WebView sürümü, backup-restore drill ve kullanıcı verisi temizleme testi.
- Gizli veri: CI'ya gerçek IG login bilgisi, ham HTML oturum dökümü, gerçek HAR tokenları, APK içinde secret eklenmez; fixture'lar sentetik.
- Bir test başarısızsa CI red; `Flaky` sadece ölçümlü sınıflandırma ile, hiçbir kritik test otomatik geçiş almaz.
- Varsayılan release: canlı bağlantı testleri başarısızsa **offline/import-first sürüm** ve açık etiket; eksik özellik gizlenmez.

## 19.4. Lisans, dağıtım, üçüncü taraf sorumluluğu

Android System WebView OS sağlayıcısının bileşenidir; uygulamaya Chromium'un tamamını paketlemeyiz. Kütüphanelerin lisanslarını, sürümlerini, SBOM ve güvenlik açıklarını takip ederiz. Instagram/Meta markaları ve uygulama mağazası değerlendirmesi ayrı hukuki/ürün kontrolüdür; bu teknik rapor hiçbir resmi Meta ortaklığı veya API izni iddia etmez.

---

# 20. Kanıtlanmamış varsayımlar, açık kararlar ve varsayılan çözüm

Bu bölüm **raporun kendisini doğrudan çalışabilir uygulama sanma** riskini engeller. Geliştiriciye belirsiz bir sorumluluk bırakmak yerine her belirsizliğin kabul kapısını belirtir.

| Açık konu | Varsayılan mühendislik kararı | Kapanma kanıtı |
|---|---|---|
| Gömülü WebView'ın IG login uyumu | Kullanıcının kendi login ekranı, ısrarlı session reuse | Gerçek Android cihazda kullanıcı onaylı manuel oturum testi |
| IG takip listesi sayfalama | Capability `UNSUPPORTED` başlangıç | Meşru/izinli veri kaynağı + gerçek cihazda bütünlük testi |
| Tam kişi listelerine resmi API erişimi | **Yok varsayılır**, belge iddia etmez | Meta API kapsamı ve yazılı doküman/uyum kanıtı |
| WebView'da görünmezken JS düzenliliği | **Garanti değil**; native scheduler | İki Android sürümünde kesintisiz foreground test |
| WebView JS messaging feature | Feature gate + fail-closed fallback | `WebViewFeature` runtime testi |
| WebView'a erişim olmadan import | Tam destekli offline ürün | Portatif yedekle uçtan uca demo |
| Android min/target SDK | min API 29; target release gününe göre | Google Play güncel politika/SDK kontrolü |
| Room bağımlılık sürümü | 2.8.5 sabit + sürüm katalogu | Derleme, migration suite, güvenlik taraması |
| Kullanıcıya görünen varsayılan tema | Grafit/lacivert/mavi, açık/koyu | UX onayı ve ekran testleri |
| Ürün logosu, marka alanı, menü ikonları | Mevcut UI'da tekrar öğe yok | 390px/1440px UX gözden geçirme |
| İmza anahtarı yönetimi | Güvenli build key vault / lokal release süreçleri | Signed release ve restore rehearsal |
| Cloud sync | Kapsam dışı | Ayrı ürün kararı alınmadan eklenmez |
| Kullanıcıya ait özel veriler | Yerel cihaz / kullanıcı seçtiği dış dosya | Permission & storage audit |
| Silme / retention süresi | Kullanıcı kontrolünde; loglar sınırlı | Privacy test / QA |

**Teknik doğruluk ilkesi:** Belgede bir bağlantı `UNSUPPORTED` veya `[D]` ise implementasyon onu bir "çalışan entegrasyon" olarak pazarlamaz. Uygulama yine de offline arşiv, import/export ve fark analizi ile kullanılabilir.

---

# 21. Resmî teknik kaynaklar, referans GitHub depoları ve uygulama gerekçesi

Bu bağlantılar **7 Aralık 2026 itibarıyla araştırma için** referanstır; kaynak koddan bağımsız güncel platform dokümanlarıdır. Bağımlılıkların son kararlı sürümü gerçek build tarihinde ayrıca doğrulanır.

| Konu | Birincil kaynak | Raporla ilişkisi |
|---|---|---|
| Android WebView temel | https://developer.android.com/develop/ui/views/layout/webapps/webview | Gömülü Chromium motoru ve UI |
| WebView lifecycle | https://developer.android.com/develop/ui/views/layout/webapps/managing-webview | Yaşam döngüsü, oturum |
| WebView renderer ölümü | https://developer.android.com/develop/ui/views/layout/webapps/handle-termination | `onRenderProcessGone` kurtarma |
| WebViewCompat | https://developer.android.com/reference/androidx/webkit/WebViewCompat | Origin kontrol, document-start JS, message listener |
| WebView feature gate | https://developer.android.com/reference/androidx/webkit/WebViewFeature | Cihaz özelliği çalışma zamanı doğrulaması |
| CookieManager | https://developer.android.com/reference/android/webkit/CookieManager | Yerel web oturumu yönetimi |
| WebView API | https://developer.android.com/reference/android/webkit/WebView | Temel API, lifecycle, renderer |
| WebView bridge güvenliği | https://developer.android.com/privacy-and-security/risks/insecure-webview-native-bridges | JS–Native köprüsünün tehdit modeli |
| WebView local file güvenliği | https://developer.android.com/privacy-and-security/risks/webview-unsafe-file-inclusion | File URL kontrolü |
| Room temel | https://developer.android.com/training/data-storage/room | SQLite veri katmanı |
| Room migration | https://developer.android.com/training/data-storage/room/migrating-db-versions | DB versiyon geçişi |
| Room sürümleri | https://developer.android.com/jetpack/androidx/releases/room | Kararlı sürüm denetimi |
| AndroidX WebKit sürümleri | https://developer.android.com/jetpack/androidx/releases/webkit | Kararlı sürüm / feature desteği |
| Storage Access Framework | https://developer.android.com/training/data-storage/shared/documents-files | Kullanıcı kontrollü import/export |
| Meta Instagram API | https://developers.facebook.com/docs/instagram-platform | Resmî veri yetkileri |
| Meta Graph API hız sınırları | https://developers.facebook.com/docs/graph-api/overview/rate-limiting/ | API erişimi sunulursa kaynak politikası |
| AndroidX WebKit kodu | https://github.com/androidx/androidx/tree/androidx-main/webkit | Runtime referans implementation |
| GeckoView alternatif | https://github.com/mozilla-firefox/firefox/tree/main/mobile/android/geckoview | Gerektiğinde alternatif motor |

**Kaynak türü ayrımı:** GitHub/Android linkleri yalnızca yazılım mühendisliği ve tarayıcı API'si içindir. `TakipAtlasHost/atlas_host.py` ve uzantı modülleri, kullanıcı tarafından verilmiş **mevcut ürünün iç sözleşmeleri** için temel alınmıştır. Hiçbir dış bağlantı Instagram'ın her hesabın tam takipçi listesini gömülü tarayıcıdan sürekli erişilebilir kılacağını vaat etmez.

---

# 22. Geliştirici için tek sayfalık başlangıç sırası ve nihai son kontrol

1. V0.7.16 ZIP SHA'sını doğrula; kod ve testleri read-only `legacy-reference/` altında sakla; hiçbir kişisel HAR/cookie dosyasını depoya ekleme.
2. Android Studio'da Kotlin/Compose çok-modüllü projeyi oluştur; package ID ve imza politikasını başta sabitle.
3. Domain `InstagramUser`, `Pk`, `SourceMeta`, `ScanSnapshot` ve `AtlasError` tiplerini yaz; PK testi olmadan data layer'a geçme.
4. Room SQLite v1 fiziksel şemasını kur; migration test export ve SQL transaction testlerini geçir.
5. `AndroidWebViewRuntime` prototipi yap; tek oturum, görünür giriş, uygulama içi gizli çalışma, origin-gated mesajlaşma ve renderer recovery testlerini geçir.
6. `InstagramAdapter` yalnızca doğrulanmış `Capability` değerlerini sunsun; canlı istekler `UNSUPPORTED` ile başlayan opt-in gate arkasında olsun.
7. Scanner'ı **fake sayfalarla** geliştir; iki ayrı progress, cursor, yeniden başlatma, PK tekilleştirme ve atomik sayfa commit testlerini geçir.
8. Sekiz Compose ekranını ve profil/temayı uygula; canlı adaptör yokken bile SQLite ve fake veriyle çalışsın.
9. Legacy import v1/v2/v3 JSON, `.atlasbackup` v1 ve SQLite şema 2'yi korumacı (preview/merge) testlerden geçir.
10. `.atlasmobile` v1 dışa aktarım, checksum/encryption ve geri yükleme drill'ini çalıştır.
11. İzinli gerçek cihazda hesabı kullanıcı tarafından aç; oturum, navigasyon, veri erişimi ve eksik tarama fail-closed davranışını kaydet.
12. Gösterilen özelliklerin hepsi ilgili test/izin kapısını geçince imzalı release üret; geçmeyen live-feature'ları varsayılan kapalı tut.

**Nihai ürün tanımı:** Bu rapordaki şema, sözleşmeler ve kabul kriterleriyle **kendi başına açılan bağımsız bir Android uygulaması** yapılır. Gömülü tarayıcı yazılımın kontrolündedir ve yalnızca uygulama ön plandayken aktif iş yürütür. Kullanıcı yalnızca izin verdiği giriş/doğrulama ve işlem ekranlarını görür. Hesap verileri Room/SQLite ile yerel, izlenebilir ve kurtarılabilir şekilde saklanır. Tarayıcı üzerinde mümkün olmayan/desteklenmeyen Instagram erişimleri **yanlış başarı iddiası olmadan** kapalı tutulur.

---

# Ek A. Kaynakta kullanılan güvenilir kimlik ve alan sözlüğü [K]

Bu ek, v0.7.16 `modules/instagram-user.js` dosyasındaki **gerçek SAFE_FIELDS allowlist** ve kaynak sıralamasını tekrar üretir. Bu alanları ``InstagramUser`` modeline kabul ederken bile yalnızca erişilebilen ve gözlemlenmiş alanlar yazılır; mevcut bir alanın bulunmaması sıfır/false varsayılmaz. Alan adı olarak listelenmesi, bu alanı Instagram'dan almanın her koşulda mümkün olduğu anlamına gelmez.

## Ek A.1. Alan allowlist — kaynak koddan birebir adlar

```text
  account_badges | account_type | address_street | ai_agent_type | ai_agent_owner_username
  aigm_account_label_info | allowed_commenter_type | bio_links | biography | biography_with_entities
  category | category_name | city_name | external_lynx_url | external_url
  fbid_v2 | follower_count | following_count | friendship_status | full_name
  gating | has_chaining | has_longform_media | has_profile_pic | has_restyle_presets
  has_story_archive | has_visible_media_notes | has_anonymous_profile_picture | has_onboarded_to_text_post_app | hd_profile_pic_url_info
  hd_profile_pic_versions | hide_creator_marketplace_badge | id | interop_messaging_user_fbid | is_business
  is_business_account | is_cannes | is_coppa_enforced | is_embeds_disabled | is_favorite
  is_memorialized | is_private | is_professional_account | is_regulated_c18 | is_ring_creator
  is_unpublished | is_verified | latest_besties_reel_media | latest_reel_media | linked_fb_info
  live_broadcast_id | live_broadcast_visibility | media_count | meta_verified_benefits_info | mutual_followers_count
  pk | pk_id | profile_context_facepile_users | profile_context_links_with_user_ids | profile_pic_genai_tool_info
  profile_pic_id | profile_pic_url | profile_pic_url_hd | pronouns | reel_auto_archive
  reel_media_seen_timestamp | regulated_news_in_locations | remove_message_entrypoint | ring_creator_metadata | search_social_context
  search_social_context_snippet_type | short_drama_creator | should_show_category | shouldRemoveMessageButtonRiskyInteraction | show_account_transparency_details
  show_ring_award | show_text_post_app_badge | strong_id__ | supervision_info | text_post_app_badge_label
  third_party_downloads_enabled | total_clips_count | transparency_label | transparency_product | unseen_count
  username | zip
```

**Toplam allowlist alanı:** 87. `SAFE_FIELDS` dışındaki isimleri keyfi olarak kullanıcı profiline ekleme. Bilinmeyen alanlar saldırgan verisi gibi ele alınır; loglama yok. Kimlik `pk` sayısal 1–30 haneli string, alias `id` aynı değerde kalır.

**v0.7.16 kullanıcı veri kaynak sıralaması:** `legacy:0,search:1,followers:2,following:2,mutual_followers:2,viewer:3,web_profile:4,hover:4,profile:5`. Bu rütbe yeni kaynak geldiğinde tek başına yeterli değildir: `observedAt` + `source` + null/boşluk kuralları birlikte karşılaştırılır.

## Ek A.2. Alan filtreleme ve sınırlar [K] → [T]

- Geçerli kullanıcı adı regex: `^[a-zA-Z0-9._]{1,30}$`; sayıların `Number` türüne dönüşmesi zorunlu değildir; PK hiçbir zaman `Double`/`Long`a zorla yuvarlanmaz.
- `follower_count`, `following_count`, `media_count` gibi sayılar güvenli ve negatif olmayan tamsayı olmalı.
- Profil/avatar URL'si HTTPS olmalı; embedded kullanıcı adı/parola veya kontrolsüz şema geçmez.
- Uzantıda `clean()` fonksiyonu nested veriyi derinlik 6, string başına 3500 karakter, array 100, object 90 anahtar ile sınırlar. Mobil parser limits en az aynı korumacılıkta olmalı.
- `cookie`, `authorization`, `access_token`, `sessionid`, `csrftoken`, `csrf`, `password`, `secret` gibi hassas alanları **import edilmiş ham objeden bile** at ve loglama.
- Avatar medyası önbellekte tutulursa, URL'nin süresi dolabilir; cache refresh bir kullanıcı eylemi/izinli veri kaynağı gerektirir.

---

# Ek B. Windows v0.7.16 SQLite şema 2 referansı [K]

Aşağıdaki SQL **mevcut `TakipAtlasHost/atlas_host.py` dosyasındaki `SCHEMA` metnidir**. Android'in yeni Room şeması **bu değildir**; sadece import ve tarihsel uyumluluk doğrulaması için verilir. Orijinal veritabanı açılırken host ayrıca `PRAGMA journal_mode=WAL`, `PRAGMA synchronous=FULL`, `PRAGMA busy_timeout=10000`, `schema_version=2`, `instance_id` ayarlarını yönetir.

```sql
PRAGMA foreign_keys=ON;
CREATE TABLE IF NOT EXISTS metadata (key TEXT PRIMARY KEY, value TEXT NOT NULL);
CREATE TABLE IF NOT EXISTS kv_state (
  storage_key TEXT PRIMARY KEY, value_json TEXT NOT NULL, sha256 TEXT NOT NULL, updated_at TEXT NOT NULL);
CREATE TABLE IF NOT EXISTS committed_operations (
  op_id TEXT PRIMARY KEY, storage_key TEXT NOT NULL, sha256 TEXT NOT NULL, committed_at TEXT NOT NULL);
CREATE TABLE IF NOT EXISTS staging (
  op_id TEXT PRIMARY KEY, storage_key TEXT NOT NULL, op TEXT NOT NULL,
  sha256 TEXT NOT NULL, byte_length INTEGER NOT NULL, chunk_count INTEGER NOT NULL,
  created_at TEXT NOT NULL);
CREATE TABLE IF NOT EXISTS staging_chunks (
  op_id TEXT NOT NULL REFERENCES staging(op_id) ON DELETE CASCADE,
  seq INTEGER NOT NULL, data BLOB NOT NULL, PRIMARY KEY (op_id,seq));
CREATE TABLE IF NOT EXISTS accounts (viewer_id TEXT PRIMARY KEY, first_seen TEXT NOT NULL, updated_at TEXT NOT NULL);
CREATE TABLE IF NOT EXISTS users (
  pk TEXT PRIMARY KEY, username TEXT, full_name TEXT,
  data_json TEXT NOT NULL, first_seen TEXT NOT NULL, updated_at TEXT NOT NULL);
CREATE TABLE IF NOT EXISTS account_users (
  viewer_id TEXT NOT NULL REFERENCES accounts(viewer_id), pk TEXT NOT NULL REFERENCES users(pk),
  source_json TEXT NOT NULL, PRIMARY KEY (viewer_id,pk));
CREATE TABLE IF NOT EXISTS user_fields (
  pk TEXT NOT NULL REFERENCES users(pk), field TEXT NOT NULL, value_json TEXT NOT NULL,
  source TEXT, source_rank INTEGER, observed_at INTEGER, PRIMARY KEY(pk,field));
CREATE TABLE IF NOT EXISTS username_history (
  pk TEXT NOT NULL REFERENCES users(pk), username TEXT NOT NULL, first_seen TEXT NOT NULL,
  last_seen TEXT NOT NULL, PRIMARY KEY(pk,username));
CREATE TABLE IF NOT EXISTS snapshots (
  snapshot_id TEXT PRIMARY KEY, viewer_id TEXT NOT NULL REFERENCES accounts(viewer_id),
  storage_key TEXT NOT NULL, complete INTEGER NOT NULL, scanned_at INTEGER,
  source_json TEXT NOT NULL);
CREATE TABLE IF NOT EXISTS snapshot_members (
  snapshot_id TEXT NOT NULL REFERENCES snapshots(snapshot_id) ON DELETE CASCADE,
  list_kind TEXT NOT NULL, position INTEGER NOT NULL, pk TEXT NOT NULL,
  PRIMARY KEY(snapshot_id,list_kind,pk));
CREATE INDEX IF NOT EXISTS idx_snapshot_members_pk ON snapshot_members(pk);
CREATE TABLE IF NOT EXISTS relationships (
  viewer_id TEXT NOT NULL REFERENCES accounts(viewer_id), pk TEXT NOT NULL,
  following INTEGER, follower INTEGER, observed_at INTEGER,
  PRIMARY KEY(viewer_id,pk));
CREATE TABLE IF NOT EXISTS scan_sessions (
  viewer_id TEXT NOT NULL REFERENCES accounts(viewer_id), job_id TEXT NOT NULL,
  stage TEXT, status TEXT, cursor TEXT, pages INTEGER, updated_at INTEGER,
  source_json TEXT NOT NULL, PRIMARY KEY(viewer_id,job_id));
CREATE TABLE IF NOT EXISTS scan_pages (
  viewer_id TEXT NOT NULL, job_id TEXT NOT NULL, stage TEXT NOT NULL,
  page_number INTEGER NOT NULL, cursor TEXT, PRIMARY KEY(viewer_id,job_id,stage,page_number));
CREATE TABLE IF NOT EXISTS tasks (
  viewer_id TEXT NOT NULL REFERENCES accounts(viewer_id), task_key TEXT NOT NULL,
  state TEXT NOT NULL, source_json TEXT NOT NULL, PRIMARY KEY(viewer_id,task_key));
CREATE TABLE IF NOT EXISTS events (
  viewer_id TEXT NOT NULL REFERENCES accounts(viewer_id), event_id TEXT NOT NULL,
  event_type TEXT, created_at INTEGER, source_json TEXT NOT NULL,
  PRIMARY KEY(viewer_id,event_id));
CREATE TABLE IF NOT EXISTS media_assets (
  digest TEXT PRIMARY KEY, pk TEXT, mime_type TEXT NOT NULL,
  relative_path TEXT NOT NULL, byte_length INTEGER NOT NULL, stored_at TEXT NOT NULL);
-- Older database files are upgraded without recreating or deleting any table.
CREATE TRIGGER IF NOT EXISTS atlas_snapshot_pk_insert BEFORE INSERT ON snapshot_members
BEGIN
  SELECT CASE WHEN NEW.pk NOT GLOB '[0-9]*' OR length(NEW.pk)>30 OR
    NEW.pk='' OR NEW.pk GLOB '*[^0-9]*' OR
    NOT EXISTS (SELECT 1 FROM users WHERE pk=NEW.pk)
    THEN RAISE(ABORT,'MISSING_SNAPSHOT_USER_PK') END;
END;
CREATE TRIGGER IF NOT EXISTS atlas_relationship_pk_insert BEFORE INSERT ON relationships
BEGIN
  SELECT CASE WHEN NEW.pk NOT GLOB '[0-9]*' OR length(NEW.pk)>30 OR
    NEW.pk='' OR NEW.pk GLOB '*[^0-9]*' OR
    NOT EXISTS (SELECT 1 FROM users WHERE pk=NEW.pk)
    THEN RAISE(ABORT,'MISSING_RELATION_USER_PK') END;
END;
CREATE TRIGGER IF NOT EXISTS atlas_scan_page_parent BEFORE INSERT ON scan_pages
BEGIN
  SELECT CASE WHEN NOT EXISTS (SELECT 1 FROM scan_sessions
    WHERE viewer_id=NEW.viewer_id AND job_id=NEW.job_id)
    THEN RAISE(ABORT,'MISSING_SCAN_SESSION') END;
END;
```

## Ek B.1. Legacy Native Messaging protokol zarfı

**Çerçeveleme [K]:** Windows Chrome Native Messaging mesajı **4 byte little-endian unsigned JSON byte length + UTF-8 JSON** şeklindedir. Girdi üst sınırı `MAX_MESSAGE=256 KiB`, yazma staging öğe üst sınırı `MAX_ITEM=96 MiB`, tek chunk üst sınırı `CHUNK_LIMIT=48 KiB`, chunk sayısı üst sınırı `MAX_CHUNKS=3000` ve `op_id` regex `^[a-f0-9-]{16,64}$`. Yanıt içinde `request_id` aynen geri döner. **Bunlar yalnızca eski hostun protokolüdür; Android içinde Native Messaging çalıştırılmayacak.**

**Örnek bilgi amaçlı giriş/çıkışlar:**

```json
{ "action": "ping", "request_id": "demo-request-01" }
```

Beklenen JSON nesnesi: `{ "ok": true, "version": "0.7.8", "schema": 2, "instance_id": "...", "data_dir": "...", "backup_dir": "...", "request_id": "demo-request-01" }`. Dizindeki gerçek yollar kişisel bilgi olabileceğinden kullanıcı ekranında gereksiz gösterilmez.

```json
{ "action": "export_begin", "request_id": "demo-export-01" }
```

Beklenen çıktı: `{ "ok": true, "keys": ["ta:account:1234567890:snapshot"], "count": 1, "request_id": "demo-export-01" }`; ardından her izinli `key` için `export_key` ve artan `chunk_index` çağrıları yapılıp Base64 veri uzunluğu ve SHA-256 doğrulanır. Bu örnek response'daki key listesi örnektir, gerçek/veri sayısı değişebilir.

**Yazma protokolü (bilgi amaçlı):** `begin(op_id,key,op,byte_length,chunk_count,sha256)` → `chunk(op_id,seq,data_base64)` → `commit(op_id)`. Yeniden gönderilen aynı tamamlanmış `op_id`, tutarlı key/hash ise `already_committed` döner. `get_all` çağrısı `USE_EXPORT_PAGING` ile reddedilir. Mobil migration için **Windows hostu yazma yoluyla kullanılmaz; `.atlasbackup` içindeki doğrulanmış SQLite salt okunur açılır.**

---

# Ek C. Kaynak modülleri için denetim listesi ve imza özeti [K]

Bunlar v0.7.16 **kaynak ZIP'ten çıkarılmış modül dosyalarıdır**, listelenmesi yeni Android APK içine aynen kopyalanacakları anlamına gelmez. Kısa SHA ön ekleri, geliştiricinin aradığı referansın farklı sürüm olup olmadığını hızla kontrol etmesi içindir.

| Kaynak modül dosyası | Byte | SHA-256 ilk 12 hex |
|---|---:|---|
| `modules/archive-core.js` | 5576 | `a8995e45cc56` |
| `modules/backup-core.js` | 2496 | `d18621035d45` |
| `modules/batch-core.js` | 1115 | `5db0a950669c` |
| `modules/change-diff.js` | 1254 | `39f225cd08e3` |
| `modules/durable-sync.js` | 16305 | `52d729dbe853` |
| `modules/external-view-core.js` | 3571 | `9b901bc1c803` |
| `modules/follow-list-archive.js` | 5811 | `b9a3e32d7855` |
| `modules/headless-scan.js` | 2557 | `83c00ad504d6` |
| `modules/headless-session.js` | 7256 | `c238ed2be3a5` |
| `modules/instagram-user.d.ts` | 1455 | `8e31c93ecab1` |
| `modules/instagram-user.js` | 11094 | `6c77690f74ae` |
| `modules/log-core.js` | 3441 | `2374ca0e6072` |
| `modules/native-diagnostics.js` | 3284 | `b5f74e38460b` |
| `modules/network-trace.js` | 5364 | `cc4d1b7cde3b` |
| `modules/pending-verification.js` | 1317 | `38ec3d0a4a6b` |
| `modules/profile-core.js` | 1889 | `6a00686aa5d4` |
| `modules/profile-enrichment.d.ts` | 793 | `d1bc4683ea57` |
| `modules/profile-enrichment.js` | 3916 | `52ec193cb488` |
| `modules/profile-lookup.js` | 6772 | `c68dc63a4b3b` |
| `modules/profile-view.js` | 3731 | `331c7f72bbb7` |
| `modules/relationship-overrides.js` | 1569 | `388f4e0e1dea` |
| `modules/restore-core.js` | 9034 | `b14201aa8b95` |
| `modules/scan-checkpoint.js` | 6342 | `0b58d016dd53` |
| `modules/scan-progress-ui.js` | 1417 | `18f16f7f2825` |
| `modules/search-core.js` | 3167 | `ca1ca0241e70` |
| `modules/search-transport.js` | 8183 | `4a9ec0d0ba38` |
| `modules/self-identity.js` | 14590 | `daf3f67a155b` |
| `modules/tab-connection.js` | 8024 | `8286ee7c37b6` |
| `modules/unfollow-request.js` | 2228 | `37c32f8bcc7a` |
| `modules/user-card-policy.js` | 1378 | `f1e8753189d0` |
| `modules/view-selectors.js` | 2630 | `91f6d3395c85` |

---

# Ek D. Uygulama ekibinin dolduracağı doğrulama kayıt şablonları

**BROWSER-CAPABILITY-001**

```yaml
testId: BROWSER-CAPABILITY-001
date: YYYY-MM-DD
androidDevice: TEST_DEVICE_ALIAS
androidVersion: UNKNOWN
webViewProvider: UNKNOWN
webViewVersion: UNKNOWN
accountAlias: REDACTED
userConsent: true
permissionsReviewed: false
sessionLogin: NOT_TESTED
accountIdentityVerified: NOT_TESTED
webViewHiddenSessionStable: NOT_TESTED
readableCapabilities: []
blockedCapabilities: []
verificationOrRateLimitObserved: NOT_TESTED
sensitiveDataLeakDetected: false
conclusion: NOT_TESTED
evidenceFiles: []
```

**SCAN-TRIAL-001**

```yaml
testId: SCAN-TRIAL-001
accountAlias: REDACTED
listKind: following
expectedCount: null
observedUniquePk: 0
serverReportedHasMore: null
pageCountCommitted: 0
checkpointRestored: false
complete: false
blockedCode: null
missingPages: []
invalidUsers: 0
duplicateUsers: 0
sqliteIntegrityCheck: NOT_TESTED
```

**IMPORT-TRIAL-001**

```yaml
testId: IMPORT-TRIAL-001
fileFormat: TakipAtlasSQLiteBackup/v1
fileSha256: PLACEHOLDER
fileLengthBytes: 0
sourceSchemaVersion: 2
validation: NOT_TESTED
accountsFound: 0
usersFound: 0
snapshotsFound: 0
conflictsFound: 0
importedRows: 0
sourceReopenIntegrity: NOT_TESTED
destinationIntegrityCheck: NOT_TESTED
rollbackTest: NOT_TESTED
```

Bu YAML biçimleri **raporla birlikte tanımlanan yeni test kanıt şablonlarıdır**; herhangi bir gerçek cihaz testinin yapılmış olduğunu söylemez.

---

## Son kontrol — uygulamayı başka bir geliştiriciye devretme

1. Bu şartnameyi ve **doğrulanmış v0.7.16 kaynak ZIP** dosyasını birlikte ver. Mevcut kaynak davranışının güvenilir ground truth'u ZIP'tir.
2. Android proje iskeletini, `README`, özellik gate'lerini ve fixture'ları şartnamenin numaralarıyla eşleştir.
3. Tarayıcı bağlantısını `D` işaretli olduğu sürece canlı veri erişimi garanti diye etiketleme.
4. Başka geliştirici yalnızca bu raporu kullanarak **Android uygulamasının veri katmanını, ekranlarını, tarayıcı runtime'ını, testlerini ve import/export'ını** kurabilir. Canlı Instagram endpoint erişimini tamamlamak için ayrıca **mevcut platformun izinli gerçek cihaz doğrulaması** zorunludur.
5. Üretime alınan her özellik için AK kimliği, test sonucu, cihaz/WebView sürümü ve varsa politika kanıtı belgelenmiş olmalı.

**BELGE SONU — Takip Atlas Mobile Tam Uygulama Şartnamesi v1.0 / 7 Aralık 2026**