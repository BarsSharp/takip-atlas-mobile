# Kalıcı Android imzası — bir kez kurulur

**Kullanıcının gereksinimi:** Takip Atlas APK'ları her sürümde aynı Android imza sertifikasıyla imzalanmalı. Rastgele GitHub runner debug anahtarı **kullanıcıya dağıtılmamalı**.

## İmza
Kalıcı geliştirici imza sertifikası SHA-256:
`ba3e8f46a7af934f81c6fcfbb5887568ad6b03937d7bb4dc225d0911a1f8d9c6`

Bu sertifika **v0.2.4 ve sonrası** için kullanılacak. Daha önceki CI debug APK'larının özel anahtarlarını GitHub runner'ı saklamadığından eski sertifikayı geri elde edemeyiz; eskisini cihazda kullandıysan **bir defalık yeniden kurulum** gerekebilir. Sonraki APK'larda aynı kalıcı sertifika kullanılır.

## Kurulum (repo sahibi tarafından tek seferlik)
1. Özel olarak sana verilen `ATLAS_KEYSTORE_B64.txt` ve `ATLAS_SIGN_PASSWORD.txt` dosyalarını güvenli yerde sakla. Bunları repository'ye **asla commit etme**, kimseyle paylaşma. `.p12` aslını da çevrimdışı yedekle.
2. GitHub reposu → Settings → Secrets and variables → Actions → New repository secret:
   - **ATLAS_KEYSTORE_B64** = `ATLAS_KEYSTORE_B64.txt` dosyasının **tek satırlık** içeriği.
   - **ATLAS_SIGN_PASSWORD** = `ATLAS_SIGN_PASSWORD.txt` dosyasındaki parola.
3. Actions → Android — Debug APK → Run workflow.
4. Başarılı job'da **Verify permanent APK signing fingerprint** adımı yukarıdaki SHA-256'ı doğrular; uyuşmuyorsa ZIP yayımlanmaz.
5. Artifacts bölümündeki `takip-atlas-mobile-debug-apk` artık kalıcı anahtarla imzalanmış olur.

## Güvenlik ve süreklilik
- Actions secrets bağlantısı bu sohbetten değiştirilemiyor; repo sahibinin GitHub UI üzerinden kurması gerekir.
- Secret kurulmadan testler ve derleme çalışır **ama APK artifact yayımlanmaz**.
- GitHub Actions runner'a anahtar yalnızca build sırasında verilir; checkout/repo içinde bulunmaz.
- `applicationId=com.takipatlas.mobile` sabittir; `versionCode` her yeni sürümde artar.
- Yedek: kaybolan .p12 dosyası gelecekteki **aynı imzalı güncellemeleri imkânsız hale getirir**.
