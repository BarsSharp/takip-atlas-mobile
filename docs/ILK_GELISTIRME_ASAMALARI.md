# Takip Atlas Mobile — İlk geliştirme fazları

## F0 — Proje ve otomatik APK hattı
- [x] Kotlin/Compose Android projesi
- [x] GitHub Actions test + debug APK artifact iş akışı
- [x] AndroidX WebKit bağımlılığı, görünen giriş oturumu prototipi
- [x] Room ilk PK tablosu
- [x] Saf tarama ilerleme formülü ve birim testleri
- [x] GitHub'da yeni `BarsSharp/takip-atlas-mobile` deposunu aç ve dosyaları yükle
- [ ] Actions sonucunu doğrula, varsa derleme hatalarını düzelt
- [ ] Gerçek cihazda Debug APK'yı aç ve oturum ekranını test et

## F1 — Browser Runtime
- [ ] BrowserRuntime durum makinesi (`EMPTY`, `LOGIN_REQUIRED`, `READY`, `CHALLENGE`, `ERROR`)
- [ ] Foreground-only yaşam döngüsü, renderer kurtarma
- [ ] Köken denetimli WebView mesajlaşması ve boyut sınırları
- [ ] Üç cihazda görünür/gizli oturum davranışının ölçümü
- [ ] Doğrulama çıktığında otomatik komutları durdurma

## F2 — Verinin kalıcı modeli
- [ ] Kullanıcı, snapshot, ilişki ve job tabloları
- [ ] Transaction ve migration testleri
- [ ] Eski v0.7.16 kayıtlarının kontrollü içe aktarımı
- [ ] Bütünlük denetimli yedekleme ve geri yükleme

## F3 — Tarama ve uygulama ekranları
- [ ] İzin verilen Instagram veri erişim yolunu gerçek cihazda doğrulama
- [ ] Sayfalama, checkpoint, hata ve iki ayrı ilerleme yüzdesi
- [ ] 8 ekranın veriyle bütünleşmesi
- [ ] Hesap güvenliği, uzun tarama, limit ve oturum kurtarma testleri

Tam teknik şartname: `TEKNIK_SARTNAME_V1.md`.
