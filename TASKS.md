# Development Roadmap & Task Checklist — LiquidOS Launcher

Dokumen ini memecah pengembangan **LiquidOS Launcher** ke dalam 5 fase terstruktur (5 minggu) berdasarkan spesifikasi di `PRD.md` dan `ARCHITECTURE.md`.

---

## Fase 1: Fondasi Launcher & App Drawer (Minggu 1)
- [x] **1.1 Setup Proyek Android Studio:** Buat proyek Kotlin dengan Jetpack Compose (Min SDK 31 / Android 12, Target SDK 35) dan konfigurasi Jetpack DataStore.
- [x] **1.2 Deklarasi Home Launcher:** Tambahkan `android.intent.category.HOME` dan `DEFAULT` pada `MainActivity` di `AndroidManifest.xml` agar sistem mengenali aplikasi sebagai launcher default.
- [x] **1.3 Integrasi `LauncherApps`:** Buat `AppRepository` untuk memuat seluruh aplikasi terpasang, ikon adaptif, dan pengelompokan kategori otomatis (*Sosial, Game, Produktivitas, Utilitas, Hiburan*).
- [x] **1.4 Pager Horizontal 4 Halaman & Floating Dock:** Implementasikan `HorizontalPager` (Halaman 0: Today View, Halaman 1–2: Home Grid 4 kolom, Halaman 3: App Library) beserta Dock kaca tetap di bagian bawah.
- [x] **1.5 App Library Folder & Daftar A–Z:** Bangun tampilan folder kategori 2×2 dan tombol pengalih mode **A–Z** lengkap dengan indeks huruf vertikal di sisi kanan untuk *fast scrubbing*.

---

## Fase 2: Mesin Visual Liquid Glass & Fisika Grid (Minggu 2)
- [x] **2.1 Komponen `LiquidGlassSurface`:** Implementasikan latar belakang blur GPU (`RenderEffect`) + gradasi kaca + garis tepi *specular*.
- [x] **2.2 Paralaks 3D & Kilau Giroskop:** Hubungkan `GyroParallaxController` (`TYPE_GAME_ROTATION_VECTOR` dengan `SENSOR_DELAY_UI`) untuk menggeser *wallpaper* (`±14dp`) dan titik kilau cahaya kaca, serta pastikan sensor berhenti otomatis di `ON_PAUSE`.
- [x] **2.3 Kustomisasi Tema Ikon:** Tambahkan pilihan tema **Terang**, **Gelap**, dan **Tinted Glass** (dengan slider *Hue* `0°–360°`).
- [x] **2.4 Zoom-From-Icon Launch & Rubber-Banding:** Implementasikan animasi membuka/menutup aplikasi dari koordinat ikon asal serta efek membal elastis di ujung halaman.
- [x] **2.5 Jiggle Mode, Auto-Reflow, Folder & Multi-Select Drag:**
  - [x] Mode goyang ikon dengan lencana hapus (`−`).
  - [x] Logika *auto-reflow* saat ikon digeser di tengah grid.
  - [x] Penggabungan dua ikon menjadi folder *Liquid Glass* yang namanya bisa diedit.
  - [x] Fitur mengetuk ikon lain saat menyeret satu ikon untuk memindahkan banyak ikon sekaligus (*Multi-Select Drag*).

---

## Fase 3: Integrasi Sistem — Notification & Control Center (Minggu 3)
- [x] **3.1 `LiquidNotificationService`:** Implementasikan `NotificationListenerService` untuk menangkap notifikasi aktif secara real-time.
- [x] **3.2 Notification Badges:** Tampilkan lingkaran angka merah di pojok kanan atas ikon (dan total gabungan angka pada ikon folder), lalu reset saat aplikasi dibuka.
- [x] **3.3 Notification Center & Inline Reply:** Bangun panel tarik turun sisi kiri atas dengan fitur perluas kartu notifikasi dan balas pesan langsung (`RemoteInput`) tanpa membuka aplikasi.
- [x] **3.4 Scheduled Notification Summary:** Kelompokkan notifikasi non-mendesak ke dalam satu kartu ringkasan yang dapat diperluas saat diketuk.
- [x] **3.5 Control Center Multi-Halaman & Resizable Tiles:**
  - [x] Panel tarik turun sisi kanan atas dengan halaman geser (Halaman Favorit & Halaman Konektivitas Detail).
  - [x] Slider vertikal kecerahan layar (`WRITE_SETTINGS`) dan volume audio (`AudioManager`) dengan haptic mentok batas.
  - [x] Mode **+ Ubah Ukuran** untuk mengubah tombol cepat antara ukuran `1×1` dan `2×1`.

---

## Fase 4: Dynamic Island, Smart Widgets & Spotlight (Minggu 4)
- [x] **4.1 Dynamic Island 3 Mode:** Implementasikan pil kompak (`118×32dp`) dengan equalizer musik, mode diperluas (`374×162dp`) dengan kontrol lagu `MediaSessionManager`, dan mode *Toast Pill* untuk umpan balik sistem.
- [x] **4.2 Live Activities & Dual-Activity Split:** Tambahkan penghitung mundur *timer* yang membelah pil utama menjadi dua bagian (pil musik + kapsul timer di sisi kanan) saat aktif bersamaan.
- [x] **4.3 Interactive Smart Stack & Galeri Widget:**
  - [x] Widget bertumpuk `2×2` dengan gulir vertikal: Cuaca Lokal, Interactive Todo Checklist (bisa dicentang langsung), dan Mini Music Player.
  - [x] Galeri widget (`+ Widget`) untuk menambahkan ukuran `2×1` (Baterai Mini) dan `4×2` (Agenda Lebar).
- [x] **4.4 Smart Spotlight Search:** Implementasikan bilah pencarian tarik turun tengah dengan parser **Kalkulator Instan** (`45000*3`), **Konverter Satuan** (`156 cm to ft`, `kg to lbs`, `c to f`), dan pintasan cepat (`wifi`, `senter`, `standby`).

---

## Fase 5: Keamanan, StandBy Mode, AssistiveTouch & Optimasi APK (Minggu 5)
- [x] **5.1 Haptic Touch Menu & Biometric App Lock:** Hubungkan menu tahan lama (`460ms`) dengan `BiometricPrompt` untuk mengunci aplikasi individu maupun menyembunyikan aplikasi ke folder *Tersembunyi*.
- [x] **5.2 Lock Screen Depth Effect & Double-Tap to Sleep:** Bangun layar kunci dengan siluet kedalaman di depan jam besar serta gestur ketuk dua kali area kosong untuk mengunci layar.
- [x] **5.3 Focus Modes Terintegrasi:** Hubungkan tombol siklus fokus (*Normal, Magang, Gaming*) untuk menyembunyikan halaman aplikasi hiburan saat mode kerja/magang aktif.
- [x] **5.4 StandBy Mode (Smart Bedside Display):** Aktifkan tampilan jam meja lanskap otomatis saat ponsel diisi daya dalam posisi miring, lengkap dengan tombol **Mode Malam Merah**.
- [x] **5.5 AssistiveTouch Floating Orb:** Implementasikan bola kaca melayang yang menempel ke tepi layar dan membuka menu cepat 3×3 saat diketuk.
- [ ] **5.6 Profiling Memori, Baterai & Build APK Rilis:** Uji menggunakan Android Studio Profiler untuk memastikan RAM idle `< 85 MB`, nol kebocoran sensor saat latar belakang, dan kompilasi APK rilis dengan R8/ProGuard aktif.
