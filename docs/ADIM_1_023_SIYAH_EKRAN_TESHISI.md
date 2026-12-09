# Takip Atlas Mobile — v0.2.3 Siyah ekran kök neden incelemesi

## Raporlanan gerçek cihaz davranışı
- Kullanıcı Instagram logosunu görüyor; daha sonra WebView içeriği siyah/boş oluyor.
- v0.2.2 doğrudan `/accounts/login/` ve native “Giriş formunu aç” kontrolü **sorunu çözmedi**.
- v0.2.2 emülatör testi sentetik HTML'e tıklamayı doğruladı; Instagram'ın gerçek SPA giriş ekranını test etmedi. Bu testin başarılı olması kullanıcıdaki hatayı dışlamaz.

## Kaynak incelemesindeki kesin bulgular
1. Önceki WebChromeClient yalnızca ilerlemeyi ve dosya seçiciyi dinliyordu; **JavaScript konsol hata bilgileri kaydedilmiyordu**.
2. Önceki WebViewClient yalnızca ana çerçeve ağ/HTTP hatasını kullanıcıya gösteriyordu; diğer kaynak hataları sayılmıyordu.
3. `onPageFinished` sonrasında yüzde 100 gösteriliyordu; DOM'un hesaplanmış olması veya içeriğin ekrana çizilmesi teyit edilmiyordu. Android belgeleri bunun garanti olmadığını belirtiyor.
4. 2FA/giriş izleme yalnızca URL ve sessionid cookie ismine bağlı; web SPA başarısı ile ilgisi yok.
5. Native giriş düğmesi yalnızca `loadUrl` çağrısı yapıyor; web sayfasının JavaScript kodu çalışmıyorsa bu çağrı tek başına problemi çözemez.

## v0.2.3 teşhis kapsamı
- `WebView.getCurrentWebViewPackage()`: telefonun Android WebView sağlayıcısı + sürümü.
- Sayfa başlama / bitiş / görünür commit / visual state callback sayıları.
- Ana ve alt kaynak ağ/HTTP hata **sayıları**, son hata kodu.
- JavaScript konsol hatası **sayısı ve kategori** (CORS/CSP/TYPE_ERROR/...); hiçbir ham konsol metni, cookie, URL token'ı veya sayfa içeriği tutulmaz.
- Kullanıcı “Ölç” dediğinde pasif DOM durumları: readyState, visibility, body varlığı, eleman / görünür metin **uzunluğu**, input sayısı ve viewport ölçüsü.
- WebView'in view ağacında olup olmadığı, view boyutu, donanım hızlandırma, dokunma sayısı.
- **Aynı WebView içinde çevrimdışı motor testi:** beyaz arkaplan + büyük mavi dokunma düğmesi. Bu sayfa Instagram'a bir ağ isteği göndermiyor ve oturum şifresini okumuyor.
- Kopyalanabilir, kişisel içerik taşımayan tanı özeti.

## Telefonda test sırası
1. v0.2.3 APK'yı aç → Instagram tarayıcısı → siyah ekran gelmesini izle.
2. **Tanı → Ölç → Kopyala**. Bu ilk rapor Instagram durumunun sayısal kanıtıdır.
3. **Motor testi** düğmesine dokun. Tamamen yerel beyaz bir sayfa ve büyük bir mavi düğme açılmalı.
4. `DOKUNMAYI DENE` düğmesine bir kez bas; yazı `DOKUNMA BAŞARILI: 1` olmalı.
5. **Ölç → Kopyala**. İkinci rapor aynı WebView'in Instagram dışındaki motor/çizim/dokunma durumunu ölçer.
6. **Instagram** düğmesine dön; yalnızca test için kullanılmış oturum çerezleri **silinmez**.

## Yorumlama matrisi
| Bulgular | Ön hipotez | Sınır |
|---|---|---|
| Yerel test de siyah | Android/WebView render, boyut, donanım hızlandırma, karartma veya view overlay | Render kök nedenini izole et |
| Yerel test iyi, Instagram siyah | Instagram SPA JS, ağ kaynakları veya gömülü WebView uyumluluğu | Kısıt kanıtı değildir |
| JS hata artıyor, body boş / input 0 | JS ile sayfa kurulumu başarısız olabilir | Hata kategorisi + kaynak olaylarıyla doğrula |
| Sadece alt kaynak 4xx/5xx yüksek | Tarayıcı ana HTML'i alıyor ama bağlı kaynaklar yüklenemiyor | İstek gövdesi/credential kaydetme |
| View boyutu 0x0 / bağlı değil | Compose-WebView yaşam döngüsü / ölçülendirme sorunu | Kotlin UI tarafını incele |
| DOM dolu, çizim bildirimi var, görüntü siyah | Render/kontrast/sayfa CSS/örtü sorunları | Visual callback görünür piksel kanıtı değildir |
| Chrome çalışıyor ama WebView çalışmıyor | Motor/özellik veya site uyumluluğu ihtimali güçlenir | Otomatik “ban” kanıtı değildir |

## Gizlilik
Tanı aracı **parola, çerez değerleri, DOM metni, raw JS konsol mesajı, HTML veya hassas URL query** toplamaz. Telefon dışında otomatik rapor yüklemez. Rapor yalnızca kullanıcı Kopyala dediğinde Android panosuna aktarılır.

## Teknik referans
- https://developer.android.com/reference/android/webkit/WebViewClient — onPageFinished, onPageCommitVisible
- https://developer.android.com/reference/android/webkit/WebChromeClient — onConsoleMessage
- https://developer.android.com/reference/android/webkit/WebView — postVisualStateCallback
- https://developer.android.com/develop/ui/views/layout/webapps/dark-theme — WebView koyu tema etkileri
