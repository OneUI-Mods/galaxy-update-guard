# Galaxy Update Guard

[![GitHub stars](https://img.shields.io/github/stars/OneUI-Mods/galaxy-update-guard?style=flat-square&color=e0a500)](https://github.com/OneUI-Mods/galaxy-update-guard/stargazers)
[![GitHub release downloads](https://img.shields.io/github/downloads/OneUI-Mods/galaxy-update-guard/total?style=flat-square&color=007ec6)](https://github.com/OneUI-Mods/galaxy-update-guard/releases)
[![GitHub release](https://img.shields.io/github/v/release/OneUI-Mods/galaxy-update-guard?style=flat-square&color=2da44e)](https://github.com/OneUI-Mods/galaxy-update-guard/releases/latest)

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [**Bahasa Indonesia**](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

Galaxy Update Guard menggunakan akses root untuk menjeda layanan pembaruan OS Samsung Galaxy dan memulihkannya ke kondisi sebelumnya. Pembaruan sistem Google Play dan pembaruan aplikasi tidak terpengaruh.

Aplikasi ini adalah bagian dari [OneUI Mods](https://github.com/OneUI-Mods) dan bukan aplikasi resmi Samsung.

## Persyaratan

- Pemasangan memerlukan Android 17 (API 37) atau lebih baru (`minSdk 37` / `targetSdk 37`).
- Penjedaan layanan pembaruan hanya didukung pada perangkat Samsung Galaxy dengan Android 17 (API 37) yang memiliki kedua layanan pembaruan OS Samsung terpasang sebagai aplikasi sistem.
- Gunakan akun pengguna utama perangkat. **Akses root** diperlukan untuk menjeda dan memulihkan layanan; Xposed maupun Vector tidak diperlukan.

## Pemasangan dan penggunaan

1. Pasang APK rilis bertanda tangan dari [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) atau [Releases](https://github.com/OneUI-Mods/galaxy-update-guard/releases).
2. Di tab **Pembaruan OS**, aktifkan **Blokir pembaruan OS** lalu izinkan akses pada pengelola root Anda. Aplikasi menyimpan status setiap layanan sebelum menjedanya.
3. Ketuk **Periksa ulang status** dan pastikan kedua layanan menampilkan **Dinonaktifkan**.
4. Untuk mencabut pemblokiran, matikan **Blokir pembaruan OS**. Status yang tersimpan akan dipulihkan sehingga layanan yang sebelumnya sudah dinonaktifkan dengan cara lain tetap nonaktif.

## Pemulihan dan batasan

> **Selalu pulihkan status layanan sebelumnya sebelum mencopot pemasangan aplikasi atau menghapus datanya.** Pemblokiran tetap berlaku meski akses root sementara berakhir, dan akses root dibutuhkan lagi untuk mencabutnya.

- Jika versi lama hanya menjeda satu layanan, ketuk **Pulihkan status sebelumnya** untuk mengembalikan layanan yang tercatat.
- Jika muncul “Pemulihan belum selesai”, berikan akses root lalu ketuk **Pulihkan status sebelumnya** di tab **Pembaruan OS** untuk mencoba lagi.
- Pembaruan yang proses pemasangannya sudah berjalan tidak dapat dihentikan.
- Tidak mencakup varian operator yang memakai layanan pembaruan berbeda, perangkat terkelola, atau pembaruan melalui USB maupun mode pemulihan.

## Antarmuka dan pengaturan

Aplikasi menggunakan Material 3 secara menyeluruh dengan dua tab utama:

- **Pembaruan OS** — menampilkan status dan versi masing-masing layanan pembaruan serta panduan pemulihan; pesan kesalahan operasi terbaru tetap dipertahankan meski layar melakukan penyegaran otomatis saat kembali dibuka.
- **Informasi** — menyediakan pemilih bahasa dalam aplikasi untuk memilih **Bawaan sistem** atau salah satu dari 10 bahasa yang didukung.
  - Aktifkan **Material You (Dynamic Color)** untuk menyesuaikan warna tema dengan wallpaper pada perangkat yang mendukung; jika nonaktif atau tidak didukung, tema biru standar digunakan.
  - Buka **Lisensi sumber terbuka** untuk mencari, membaca, dan menyalin teks lisensi aplikasi beserta pustakanya dalam tampilan layar penuh.

## Bahasa yang didukung

Aplikasi ini mendukung semua 10 bahasa berikut:

- 日本語 / English / 한국어 / 简体中文 / 繁體中文 / Русский / Português (Brasil) / Bahasa Indonesia / Türkçe / Español

Anda dapat mengganti bahasa melalui **pemilih bahasa dalam aplikasi** di tab **Informasi** (semua 10 bahasa + Bawaan sistem) maupun melalui pengaturan Android 13+ di **Pengaturan → Aplikasi → Bahasa aplikasi** (`android:localeConfig`).

## Privasi dan keamanan

- Tidak mengakses internet maupun mengirim data analitik, serta tidak menjalankan layanan latar belakang permanen atau polling berkala.
- Hanya mengubah status aktif/nonaktif dua layanan pembaruan target tanpa menyentuh OS, berkas pembaruan, atau pengaturan jaringan.

## Pengembangan, laporan bug, dan lisensi

Untuk menjaga ukuran APK rilis tetap ringkas, build menerapkan penyusutan kode R8, penghapusan sumber daya tak terpakai, dan hanya menyertakan terjemahan untuk 10 lokal yang didukung. Aplikasi memakai Kotlin dan AndroidX tanpa pustaka asli (`.so`).

- Lihat [panduan pengembang (Jepang)](development.md) dan [lingkungan build](build-environment.md) untuk panduan kompilasi dan verifikasi.
- Laporkan bug melalui [Issues](https://github.com/OneUI-Mods/galaxy-update-guard/issues) dengan menyertakan model perangkat, versi OS, versi aplikasi dan layanan pembaruan, serta langkah reproduksi.
- Aplikasi didistribusikan di bawah [Lisensi MIT](../LICENSE). Lisensi dan atribusi pustaka tersedia di dalam aplikasi.

## Dukung pengembangan

Jika proyek ini bermanfaat bagi Anda, Anda bisa mendukung pengembangannya melalui [GitHub Sponsors](https://github.com/sponsors/ryuya0124).

[![Dukung pengembangan](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
