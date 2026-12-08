# Takip Atlas Mobile

Bağımsız Android uygulaması (Kotlin + Jetpack Compose + AndroidX WebKit/Chromium + Room/SQLite).

**Durum:** v0.1.0 geliştirme başlangıcı; henüz canlı Instagram tarama işlevi yoktur. Kullanıcı girişini standart Instagram sayfası üzerinden yapar; şifre veya oturum çerezi uygulama tarafından toplanmaz.

## Derleme

GitHub Actions üzerindeki **Android — Debug APK** iş akışı, `main` dalına her gönderimde birim testleri ve Debug APK üretimini dener. Başarılı koşulda APK, ilgili çalıştırmanın **Artifacts** bölümünden alınır.

## Geliştirme hedefleri

Tarayıcı yaşam döngüsü, oturum sağlığı, uygulama içindeki veri modeli, Room/SQLite arşivleri, kontrollü tarama, tutarlılık testleri ve sekiz ekranın gerçek uygulaması. Ayrıntılar `docs/` altındadır.

**Önemli:** Uygulama yalnızca ön plandayken tarama hedeflenir. Instagram doğrulama gerektiğinde otomatik işlem durur.
