# LiquidOS Launcher — iOS-Style Liquid Glass Launcher untuk Android

**LiquidOS Launcher** adalah aplikasi *home screen replacement* (launcher) berbasis **Android Native (Kotlin + Jetpack Compose)** yang memadukan estetika material **Liquid Glass** (kaca cair dengan bias cahaya, kilau tepi responsif sensor giroskop, dan lapisan buram berlapis) dengan efisiensi memori dan baterai tinggi.

---

## Fitur Utama

* **Material Liquid Glass & Paralaks Giroskop:** Lapisan kaca berlapis GPU (`RenderEffect`) dengan kilau tepi yang bergeser dinamis mengikuti kemiringan ponsel, dilengkapi 3 tema ikon (**Terang**, **Gelap**, dan **Tinted Glass** dengan slider warna *Hue*).
* **Live Dynamic Island & Dual-Activity Split:** Pil interaktif di bagian atas layar untuk kontrol pemutar musik real-time, notifikasi *toast* sistem, serta pembelahan kapsul otomatis saat *timer* berjalan bersamaan dengan musik.
* **Layar Utama 4 Halaman & Fisika Grid:**
  * *Today View* dengan cincin baterai multi-perangkat dan agenda harian.
  * *Home Grid* 4 kolom dengan *Jiggle Mode*, *Auto-Reflow*, penggabungan *Folder* kaca, dan *Multi-Select Drag* (memindahkan banyak ikon sekaligus).
  * *App Library* dengan pengelompokan kategori otomatis, folder *Tersembunyi* terkunci, serta mode daftar abjad **A–Z** dengan indeks gulir cepat.
* **Interactive Smart Stack & Galeri Widget:** Widget bertumpuk yang dapat digulir vertikal berisi informasi cuaca, daftar tugas interaktif yang dapat dicentang langsung dari layar utama, pemutar musik mini, serta tambahan widget ukuran `2×1` dan `4×2`.
* **Notification Center & Control Center Multi-Halaman:**
  * *Notification Center* dengan lencana angka merah (*Notification Badges*), *Scheduled Summary*, serta fitur balas chat langsung (*Inline Reply*).
  * *Control Center* geser multi-halaman dengan slider vertikal kecerahan/volume sistem dan tombol cepat yang dapat diubah ukurannya (`1×1` atau `2×1`).
* **Smart Spotlight:** Bilah pencarian cepat dengan kalkulator instan (`45000*3`), konverter satuan (`156 cm to ft`), dan pintasan pengaturan sistem (`wifi`, `senter`, `standby`).
* **Keamanan Biometrik, Focus Modes, StandBy & AssistiveTouch:** Kunci aplikasi individual dengan sidik jari, penyembunyian halaman game otomatis saat *Focus Mode Magang* aktif, *StandBy Mode* jam meja lanskap saat pengisian daya (lengkap dengan *Mode Malam Merah*), serta bola pintasan melayang *AssistiveTouch*.

---

## Dokumentasi Proyek

Seluruh cetak biru desain, arsitektur, dan rencana pengembangan tersedia di repositori ini:

* [`PRD.md`](./PRD.md) — Product Requirements Document & spesifikasi lengkap 21 fitur.
* [`ARCHITECTURE.md`](./ARCHITECTURE.md) — Arsitektur MVVM/UDF, struktur paket Kotlin, dan strategi hemat baterai.
* [`DESIGN_SYSTEM.md`](./DESIGN_SYSTEM.md) — Token material *Liquid Glass*, palet warna, tipografi, dan parameter fisika *spring*.
* [`TASKS.md`](./TASKS.md) — Daftar tugas bertahap 5 minggu dari inisialisasi proyek hingga build APK rilis.
* [`PERMISSIONS.md`](./PERMISSIONS.md) — Rincian izin sistem Android dan mekanisme privasi lokal.
* [`AGENTS.md`](./AGENTS.md) — Panduan aturan teknis untuk asisten AI saat mengembangkan kode.

---

## Cara Menjalankan & Build di Android Studio

1. **Prasyarat:**
   * Android Studio Ladybug (2024.2.1) atau versi lebih baru.
   * JDK 17+ dan Android SDK API 35.
   * Perangkat uji dengan **Android 12 (API 31)** atau lebih tinggi untuk dukungan penuh `RenderEffect` blur hardware.
2. **Clone & Buka Proyek:**
   ```bash
   git clone https://github.com/username/liquidos-launcher.git
   cd liquidos-launcher
   ```
   Buka folder proyek di Android Studio dan tunggu proses sinkronisasi Gradle selesai.
3. **Compile Debug APK:**
   ```bash
   ./gradlew assembleDebug
   ```
   File APK hasil build akan tersedia di `app/build/outputs/apk/debug/app-debug.apk`.
4. **Mengatur sebagai Launcher Utama:**
   * Pasang APK di perangkat Android, tekan tombol **Home**, lalu pilih **LiquidOS Launcher** -> **Selalu (Always)**.
   * *(Opsional)* Berikan izin **Akses Notifikasi** dan **Aksesibilitas** melalui menu pengaturan perangkat untuk mengaktifkan fitur *Notification Badges*, *Inline Reply*, dan *Double-Tap to Sleep*.
