# Galaxy Update Guard

[![GitHub stars](https://img.shields.io/github/stars/OneUI-Mods/galaxy-update-guard?style=flat-square&color=e0a500)](https://github.com/OneUI-Mods/galaxy-update-guard/stargazers)
[![GitHub release downloads](https://img.shields.io/github/downloads/OneUI-Mods/galaxy-update-guard/total?style=flat-square&color=007ec6)](https://github.com/OneUI-Mods/galaxy-update-guard/releases)
[![GitHub release](https://img.shields.io/github/v/release/OneUI-Mods/galaxy-update-guard?style=flat-square&color=2da44e)](https://github.com/OneUI-Mods/galaxy-update-guard/releases/latest)

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [**Türkçe**](README.tr.md) · [Español](README.es.md)

Galaxy Update Guard, Samsung Galaxy cihazlarda OS güncelleme hizmetlerini root erişimiyle duraklatıp önceki durumlarına geri yüklemenizi sağlayan bir uygulamadır. Google Play sistem güncellemeleri ve uygulama güncellemeleri etkilenmez.

[OneUI Mods](https://github.com/OneUI-Mods) projesinin bir parçasıdır ve resmi bir Samsung uygulaması değildir.

## Gereksinimler

- Kurulum için Android 17 (API 37) veya üzeri gerekir (`minSdk 37` / `targetSdk 37`).
- Güncelleme hizmetlerini duraklatma yalnızca Android 17 (API 37) çalıştıran ve her iki Samsung OS güncelleme hizmetinin de sistem uygulaması olarak yüklü olduğu Samsung Galaxy cihazlarda desteklenir.
- Cihazın ana kullanıcı hesabında kullanın. Hizmetleri duraklatmak ve geri yüklemek için **root erişimi** gerekir; Xposed veya Vector gerekmez.

## Kurulum ve kullanım

1. İmzalı sürüm APK dosyasını [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) veya [Releases](https://github.com/OneUI-Mods/galaxy-update-guard/releases) üzerinden yükleyin.
2. **OS güncellemeleri** sekmesinde **OS güncellemelerini engelle** seçeneğini açın ve root yöneticinizde izin verin. Uygulama hizmetleri durdurmadan önce mevcut durumlarını kaydeder.
3. **Durumu yenile** seçeneğine dokunarak her iki hizmetin de **Devre dışı** göründüğünü doğrulayın.
4. Engeli kaldırmak için **OS güncellemelerini engelle** seçeneğini kapatın. Kaydedilmiş önceki durumlar geri yüklenir; başka bir yöntemle zaten devre dışı bırakılmış hizmetler devre dışı kalır.

## Geri yükleme ve sınırlamalar

> **Uygulamayı kaldırmadan veya verilerini temizlemeden önce mutlaka önceki hizmet durumlarını geri yükleyin.** Geçici root erişimi sona erse bile engelleme devam eder ve kaldırmak için yeniden root erişimi gerekir.

- Daha eski bir sürüm yalnızca bir hizmeti duraklattıysa **Önceki duruma geri yükle** seçeneğine dokunarak kayıtlı hizmeti geri yükleyebilirsiniz.
- “Geri yükleme tamamlanmadı” uyarısı görürseniz root erişimi verip **OS güncellemeleri** sekmesindeki **Önceki duruma geri yükle** düğmesiyle yeniden deneyin.
- Kurulumu zaten başlamış olan bir güncelleme durdurulamaz.
- Farklı güncelleme hizmetleri kullanan operatör modelleri, yönetilen cihazlar ile USB veya kurtarma modu üzerinden yapılan güncellemeler kapsam dışıdır.

## Arayüz ve ayarlar

Uygulama genelinde Material 3 kullanılır ve ana ekran iki sekmeden oluşur:

- **OS güncellemeleri** — her güncelleme hizmetinin durumunu ve sürümünü gösterir, yenileme ve geri yükleme rehberliği sunar; ekrana geri dönüldüğünde yapılan otomatik yenilemelerde bile son işlem hatası korunur.
- **Bilgi** — **Sistem varsayılanı** veya desteklenen 10 dilden birini seçebileceğiniz uygulama içi dil seçiciyi içerir.
  - **Material You (Dynamic Color)** açıldığında desteklenen cihazlarda tema renkleri duvar kağıdına uyarlanır; kapalıyken veya desteklenmiyorsa standart mavi tema kullanılır.
  - **Açık kaynak lisansları** ekranından uygulama ve kütüphanelerinin lisanslarını tam ekranda arayabilir, okuyabilir ve kopyalayabilirsiniz.

## Desteklenen diller

Uygulama aşağıdaki 10 dilin tamamını destekler:

- 日本語 / English / 한국어 / 简体中文 / 繁體中文 / Русский / Português (Brasil) / Bahasa Indonesia / Türkçe / Español

Dili **Bilgi** sekmesindeki **uygulama içi dil seçici (tüm 10 dil + Sistem varsayılanı)** üzerinden veya Android 13 ve üzeri cihazlarda **Ayarlar → Uygulamalar → Uygulama dilleri** altından değiştirebilirsiniz (`android:localeConfig` desteği).

## Gizlilik ve güvenlik

- İnternete bağlanmaz, analiz verisi göndermez ve arka planda sürekli çalışan bir hizmet ya da periyodik sorgulama kullanmaz.
- Yalnızca iki hedef güncelleme hizmetinin etkin/devre dışı durumunu değiştirir; işletim sistemine, güncelleme dosyalarına veya ağ ayarlarına dokunmaz.

## Geliştirme, hata bildirimi ve lisans

Sürüm APK boyutunu küçük tutmak için R8 kod küçültme ve kullanılmayan kaynak temizliği uygulanır; yalnızca desteklenen 10 dilin çevirileri dahil edilir. Uygulama Kotlin ve AndroidX ile geliştirilmiştir ve yerel kütüphane (`.so`) içermez.

- Derleme ve doğrulama adımları için [geliştirici kılavuzu (Japonca)](development.md) ve [derleme ortamı](build-environment.md) belgelerine bakın.
- Hataları cihaz modeli, OS, uygulama ve güncelleme hizmeti sürümleri ile yeniden oluşturma adımlarını ekleyerek [Issues](https://github.com/OneUI-Mods/galaxy-update-guard/issues) sayfasından bildirin.
- Uygulama [MIT Lisansı](../LICENSE) altında dağıtılır. Kütüphane lisansları ve atıfları uygulama içinde görüntülenebilir.

## Geliştirmeye destek olun

Bu projeyi yararlı bulduysanız çalışmalarıma [GitHub Sponsors](https://github.com/sponsors/ryuya0124) üzerinden destek olabilirsiniz.

[![Geliştirmeye destek olun](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
