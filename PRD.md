# Product Requirements Document (PRD)
## LiquidOS Launcher — iOS-Style Liquid Glass Launcher untuk Android

| Metadata Dokumen | Detail |
| :--- | :--- |
| **Nama Produk** | LiquidOS Launcher (iOS Liquid Glass Edition) |
| **Versi Dokumen** | 1.0 (Final Blueprint dari Prototipe HTML 100%) |
| **Status** | Siap Implementasi Android Native (Kotlin) |
| **Target Platform** | Android 12+ (API 31+) — dioptimalkan untuk layar 60Hz–120Hz |
| **Target Performa** | RAM Idle < 85 MB, Beban CPU Background ~0%, Animasi 60/120 FPS |
| **Referensi Prototipe** | `launcher.html` (Interactive Web Prototype) |

---

## 1. Ringkasan Eksekutif & Visi Produk

**LiquidOS Launcher** adalah aplikasi *home screen replacement* (launcher) berbasis Android native (Kotlin) yang menghadirkan estetika **Liquid Glass** (kaca cair dengan efek bias cahaya, kilau tepi responsif sensor, dan lapisan buram berlapis) serta mikro-interaksi khas iOS ke perangkat Android, tanpa mengorbankan efisiensi RAM maupun daya tahan baterai.

Seluruh alur interaksi, tata letak visual, dan 21 detail mikro-interaksi telah divalidasi melalui prototipe interaktif (`launcher.html`) dan menjadi acuan tunggal (*single source of truth*) dalam dokumen spesifikasi ini.

### Tujuan Utama
1. **Fidelitas Visual & Fisika Tinggi:** Menghadirkan material *Liquid Glass*, animasi *spring*, *rubber-banding*, *zoom-from-icon*, dan *Dynamic Island* yang responsif terhadap sentuhan serta kemiringan perangkat.
2. **Arsitektur Ultra-Ringan (Battery & RAM Friendly):** Menggunakan pendekatan *event-driven* (hanya memproses sensor dan animasi saat launcher aktif di layar depan) sehingga tidak membebani perangkat kelas menengah.
3. **Produktivitas & Privasi Terintegrasi:** Menyediakan *Smart Spotlight* (kalkulator & konverter instan), *Focus Modes* yang menyembunyikan halaman aplikasi tertentu secara otomatis, *Biometric App Lock*, serta *Inline Notification Reply*.

---

## 2. Arsitektur Sistem & Stack Teknologi Android (Kotlin)

Untuk memastikan performa maksimal dan penggunaan memori minimal di Android:

* **Bahasa & UI Framework:** Kotlin + Jetpack Compose (dengan `AndroidView` / `RenderNode` untuk efek blur hardware-accelerated).
* **Rendering Liquid Glass:** `RenderEffect.createBlurEffect()` (API 31+) yang dipadukan dengan *custom shader* / gradasi tepi *specular highlight* dinamis.
* **Manajemen State & Penyimpanan Lokal:** Jetpack DataStore (Preferences & Proto) untuk menyimpan susunan grid ikon, folder, status kunci aplikasi, tema ikon, dan ukuran tile Control Center.
* **Integrasi Sistem Android:**
  * `LauncherApps` & `PackageManager`: Mengambil daftar aplikasi terpasang, ikon adaptif, dan kategori otomatis.
  * `NotificationListenerService`: Mengambil data notifikasi secara pasif untuk *Notification Center*, *Notification Badges* (angka merah), *Scheduled Summary*, dan *Inline Reply* (`RemoteInput`).
  * `MediaSessionManager`: Sinkronisasi judul lagu, artis, status *play/pause*, dan kontrol media pada *Dynamic Island*, *Control Center*, serta *Smart Stack*.
  * `BiometricPrompt` (AndroidX Biometric): Autentikasi sidik jari/wajah untuk membuka aplikasi terkunci dan *Hidden Folder*.
  * `SensorManager` (`TYPE_GAME_ROTATION_VECTOR`): Menggerakkan efek paralaks *wallpaper* 3D dan pantulan cahaya tepi *Liquid Glass* (dibatasi maksimal 30–60Hz dan otomatis dijeda saat `onPause()`).
  * `DevicePolicyManager` / `AccessibilityService`: Mendukung fitur *Double-Tap to Sleep* dan pintasan *Screenshot* pada *AssistiveTouch*.

---

## 3. Spesifikasi Fitur Lengkap

### 3.1. Sistem Visual & Material Liquid Glass
* **FR-1.1 Multi-Layered Frosted Glass:** Setiap kontainer kaca (Dock, Widget, Folder, Control Center, Notification Center, Haptic Menu, dan AssistiveTouch) menggunakan latar transparan bergradasi, *blur* latar belakang, serta garis tepi terang di sisi atas dan kiri (`1dp` *specular border*) untuk menciptakan ilusi ketebalan kaca.
* **FR-1.2 Efek Paralaks 3D & Kilau Giroskop:** Saat ponsel dimiringkan, posisi *wallpaper* bergeser berlawanan arah secara halus (`±14dp`) sementara titik pusat kilau cahaya putih pada permukaan *Liquid Glass* ikut bergeser mengikuti sudut kemiringan perangkat.
* **FR-1.3 Progressive Top Blur:** Area tepat di bawah *Status Bar* (tinggi `62dp`) memiliki masker gradasi *blur* bertahap sehingga ikon atau kartu notifikasi yang digulir ke atas memudar halus di belakang jam dan indikator sinyal.
* **FR-1.4 Kustomisasi Tema Ikon:** Melalui panel **Tema** di *Jiggle Mode*, pengguna dapat mengganti tampilan seluruh ikon secara instan menjadi:
  1. **Terang (Default):** Ikon penuh warna asli dengan kilau kaca di bagian atas.
  2. **Gelap (Dark Mode):** Latar belakang *squircle* gelap elegan (`#121215` – `#26272B`).
  3. **Tinted Glass:** Kaca transparan monokrom dengan *slider* pengatur warna (*Hue* `0°–360°`).
* **FR-1.5 Haptic Feedback Mikro:** Menggunakan `VibrationEffect` untuk memberikan getaran pendek dan presisi saat:
  * Menahan ikon untuk memunculkan menu *Haptic Touch*.
  * Menggeser *slider* kecerahan/volume hingga mentok batas bawah (5%) atau atas (100%).
  * Menekan tombol konektivitas di *Control Center* atau mencentang daftar tugas di *Interactive Widget*.

---

### 3.2. Lock Screen & StandBy Mode
* **FR-2.1 Lock Screen dengan Depth Effect:** Menampilkan tanggal, jam digital ukuran besar dengan efek lapisan kedalaman (*foreground silhouette* menutupi sebagian sisi bawah angka jam), mini widget cuaca & baterai, pratinjau notifikasi interaktif, tombol pintasan Senter & Kamera, serta tombol pemindai sidik jari.
* **FR-2.2 Double-Tap to Sleep:** Ketuk dua kali pada area kosong di halaman *Home Screen* untuk langsung mengunci layar perangkat.
* **FR-2.3 StandBy Mode (Smart Bedside Display):**
  * Aktif otomatis ketika perangkat sedang diisi daya (*charging*) dalam orientasi lanskap (*horizontal*), atau dapat dipicu secara manual melalui *Control Center* maupun *AssistiveTouch*.
  * Menampilkan jam meja berukuran ekstra besar, tanggal, status persentase pengisian daya, dan kartu informasi cuaca.
  * Dilengkapi tombol **Mode Malam Merah (Red Night Mode)** yang mengubah seluruh tampilan menjadi merah redup agar tidak menyilaukan mata di ruangan gelap.

---

### 3.3. Dynamic Island & Live Activities
* **FR-3.1 Tiga Mode Transisi Pil:**
  1. **Compact Pill (`118×32dp`):** Menampilkan sampul mini dan animasi batang equalizer hijau yang bergerak mengikuti status pemutaran musik.
  2. **Expanded Card (`374×162dp`):** Ketuk pil untuk memperluas kartu dengan animasi *spring*, menampilkan judul lagu, artis, persentase baterai aktif, kontrol *Previous / Play-Pause / Next*, serta tombol pemicu **Timer**.
  3. **Toast Pill Mode:** Otomatis melebar sementara (`1.8 detik`) untuk menampilkan umpan balik sistem (seperti *Senter Aktif*, *Screenshot Tersimpan*, *Sidik Jari Terverifikasi*, atau *Perubahan Mode Fokus*).
* **FR-3.2 Live Activities & Dual-Activity Split:**
  * Mendukung tampilan aktivitas waktu nyata seperti hitung mundur *timer* dan status pengisian daya.
  * **Dual-Activity Split:** Ketika dua aktivitas berjalan bersamaan (contoh: musik sedang diputar dan *timer* `05:00` diaktifkan), *Dynamic Island* membelah diri secara animatif menjadi pil utama di kiri dan kapsul gelembung kedua (`44dp`) di sisi kanan untuk menampilkan sisa waktu *timer*.

---

### 3.4. Layar Utama (Home Screen), Grid Fisika & Widget
* **FR-4.1 Navigasi Pager Horizontal 4 Halaman:**
  * **Halaman 0 (Today View):** Bilah pemicu *Spotlight*, widget *Battery Rings* multi-perangkat (HP, TWS, Smartwatch), dan kartu *Agenda Hari Ini*.
  * **Halaman 1 & 2 (Home Screen Grid):** Tata letak grid 4 kolom dengan *Dock* kaca mengambang di bagian bawah yang menampung hingga 4 aplikasi utama.
  * **Halaman 3 (App Library):** Pengelompokan aplikasi otomatis ke dalam folder kategori (Sosial, Game, Produktivitas, Utilitas, Hiburan) + folder **Tersembunyi** terkunci.
* **FR-4.2 App Library Daftar A–Z & Fast Scrubbing:** Pengguna dapat beralih dari tampilan **Folder** ke tampilan **A–Z** untuk melihat seluruh aplikasi terurut abjad lengkap dengan bilah indeks huruf vertikal di sisi kanan layar untuk gulir cepat (*quick scrub*).
* **FR-4.3 Fisika Animasi & Gestur Real-Time:**
  * **Rubber-Banding:** Efek tarikan elastis membal saat halaman digeser melewati batas paling kiri (*Today View*) atau paling kanan (*App Library*).
  * **Gesture-Driven Scale:** Saat layar ditarik ke bawah, skala seluruh halaman *Home Screen* mengecil secara proporsional (`1.0 → 0.93`) mengikuti jarak tarikan jari sebelum membuka panel terkait.
  * **Zoom-From-Icon Launch:** Saat ikon aplikasi diketuk, jendela aplikasi membesar langsung dari koordinat kotak ikon tersebut menuju layar penuh, dan menyusut kembali ke titik ikon asal saat ditutup.
* **FR-4.4 Jiggle Mode, Auto-Reflow, Folder & Multi-Select Drag:**
  * **Jiggle Mode:** Diaktifkan melalui menu *Haptic Touch* (*Edit Layar Utama*); seluruh ikon bergoyang halus dengan lencana hapus (`−`) dan muncul tombol **+ Widget**, **Tema**, serta **Selesai** di bilah atas.
  * **Auto-Reflow:** Menyeret satu ikon ke posisi baru secara otomatis menggeser urutan ikon-ikon di sekitarnya agar tetap rapi tanpa celah kosong.
  * **Drag-to-Merge Folder:** Menjatuhkan satu ikon tepat ke bagian tengah ikon lain akan menggabungkan keduanya menjadi folder *Liquid Glass* baru (dengan pratinjau grid mini 2×2 dan judul folder yang dapat diubah langsung).
  * **Multi-Select Drag:** Saat menyeret satu ikon di *Jiggle Mode*, mengetuk ikon-ikon lain akan menumpuknya ke dalam satu bundel *drag* (ditandai lencana angka hijau jumlah ikon) untuk dipindahkan sekaligus.
* **FR-4.5 Galeri Widget & Interactive Smart Stack:**
  * **Galeri Widget (`+ Widget`):** Mendukung penambahan widget dalam ukuran beragam: **`2×1`** (Kapsul Baterai Mini), **`2×2`** (Smart Stack), dan **`4×2`** (Agenda Lebar 1 Baris Penuh).
  * **Interactive Smart Stack (`2×2`):** Widget bertumpuk yang dapat digulir secara vertikal antar-slide:
    1. *Cuaca Lokal* (suhu, kondisi, suhu tertinggi/terendah).
    2. *Interactive Todo List* (daftar tugas dengan kotak centang yang bisa diklik langsung di *Home Screen* tanpa membuka aplikasi).
    3. *Interactive Mini Music Player* (tombol kontrol musik langsung di widget).
* **FR-4.6 Notification Badges:** Lencana lingkaran merah di pojok kanan atas ikon yang menampilkan jumlah notifikasi belum terbaca (serta total gabungan angka notifikasi untuk ikon berbentuk folder), dan otomatis hilang saat aplikasi dibuka.

---

### 3.5. Haptic Touch Menu & Keamanan Biometrik
* **FR-5.1 Menu Konteks Haptic Touch:** Menahan ikon aplikasi selama `460ms` akan memburamkan latar belakang dan menampilkan menu kaca melayang dengan 4 opsi:
  1. *Edit Layar Utama* (masuk ke *Jiggle Mode*).
  2. *Kunci Sidik Jari* (menambahkan/melepas proteksi biometrik pada aplikasi).
  3. *Sembunyikan App* (memindahkan aplikasi dari *Home Screen* ke folder *Tersembunyi* di *App Library* dan otomatis menguncinya).
  4. *Hapus dari Layar* (menghapus pintasan dari *Home Screen* tanpa menghapus instalasi aplikasi).
* **FR-5.2 Biometric Auth Modal:** Setiap kali pengguna mengetuk aplikasi berstatus terkunci (`🔒`) atau membuka folder *Tersembunyi*, sistem menampilkan dialog pemindaian sidik jari sebelum membuka konten.

---

### 3.6. Notification Center & Control Center
* **FR-6.1 Notification Center (Tarik Turun Sisi Kiri Atas):**
  * Menampilkan jam besar di bagian atas, tombol hapus semua notifikasi (`✕`), serta daftar kartu notifikasi *Liquid Glass*.
  * **Expandable Notification & Inline Reply:** Mengetuk kartu notifikasi pesan (misalnya WhatsApp) akan memperluas kartu dan menampilkan kolom input teks + tombol **Kirim** untuk membalas chat langsung dari *Notification Center*.
  * **Scheduled Notification Summary:** Kartu ringkasan terjadwal yang mengelompokkan beberapa notifikasi non-mendesak menjadi satu kartu rapi dan dapat diketuk untuk melihat rincian tiap aplikasi.
* **FR-6.2 Control Center Multi-Halaman & Resizable Tiles (Tarik Turun Sisi Kanan Atas):**
  * **Multi-Page Swipe:** Terdiri dari halaman vertikal/horizontal yang dapat digeser:
    * *Halaman 1 (Favorit):* Modul Konektivitas 2×2 (Mode Pesawat, Data Seluler, Wi-Fi, Bluetooth), Kartu Pemutar Media, *Slider* Vertikal Kecerahan Layar (mengatur *dimmer* layar secara *real-time*) & Volume, 4 *Quick Tiles* (Kunci Rotasi, Senter, Mode Gelap, Hemat Baterai), tombol **Focus Mode**, dan tombol **StandBy Mode**.
    * *Halaman 2 (Konektivitas Detail):* Daftar kartu status lengkap untuk nama jaringan Wi-Fi terhubung, perangkat Bluetooth aktif, dan jaringan seluler 5G.
  * **Edit & Ubah Ukuran Tile (`+ Ubah Ukuran`):** Pengguna dapat masuk ke mode edit di dalam *Control Center* untuk mengubah ukuran tombol cepat dari `1×1` menjadi `2×1` (lebar) atau sebaliknya.

---

### 3.7. Smart Spotlight, Focus Modes & AssistiveTouch
* **FR-7.1 Smart Spotlight Search (Tarik Turun Area Tengah Layar):**
  * Pencarian aplikasi instan berdasarkan nama.
  * **Kalkulator Instan:** Mengetik ekspresi matematika (contoh: `45000*3`) langsung menampilkan kartu hasil perhitungan di baris teratas.
  * **Konverter Satuan:** Mendukung konversi cepat langsung dari bilah pencarian (contoh: `156 cm to ft`, `kg to lbs`, `c to f`).
  * **Pintasan Pengaturan Cepat:** Mengetik kata kunci sistem seperti `wifi`, `senter`, atau `standby` memunculkan kartu aksi cepat untuk mengaktifkannya dalam satu ketukan.
* **FR-7.2 Integrated Focus Modes:**
  * Mendukung siklus mode fokus: **Normal**, **Magang (Kerja)**, dan **Gaming**.
  * Saat **Mode Magang** diaktifkan, lencana indikator muncul di *Status Bar* dan halaman aplikasi hiburan/game (Halaman 2) otomatis disembunyikan dari navigasi *Home Screen*.
* **FR-7.3 AssistiveTouch Floating Orb:**
  * Tombol bola kaca melayang yang dapat diseret bebas di layar dan otomatis menempel (*snap*) ke tepi kiri atau kanan terdekat saat dilepas.
  * Ketuk bola kaca untuk membuka menu melayang 3×3 berisi pintasan cepat: *Notifikasi, Kunci Layar, Control Center, Screenshot, Utama (Home), StandBy, Spotlight, Timer,* dan *Tutup*.

---

## 4. Batasan Performa & Optimasi Baterai (Non-Functional Requirements)

| Parameter | Target Spesifikasi | Strategi Implementasi Teknis |
| :--- | :--- | :--- |
| **Konsumsi RAM Idle** | `< 85 MB` | Hindari *caching* bitmap beresolusi penuh; gunakan `Coil` dengan ukuran *thumbnail* ikon terkompresi. |
| **Beban CPU Background** | `~0%` saat layar mati / di dalam aplikasi lain | Hentikan seluruh listener sensor giroskop dan animasi *loop* di `Lifecycle.Event.ON_PAUSE`. |
| **Efisiensi Sensor Giroskop** | Maksimal `30–60 Hz` | Gunakan `SENSOR_DELAY_UI` (bukan `FASTEST`) dan terapkan *low-pass filter* ringan agar gerakan paralaks halus tanpa menguras baterai. |
| **Render Blur Kaca** | `60 / 120 FPS` stabil | Gunakan `RenderEffect` bawaan GPU Android 12+ alih-alih pemrosesan blur berbasis CPU. |
| **Kompatibilitas Privasi** | 100% Lokal (Offline-First) | Seluruh data susunan layar, status aplikasi terkunci, dan riwayat pencarian kalkulator diproses lokal di perangkat tanpa server eksternal. |

---

## 5. Peta Jalan Pengembangan Android Studio (Roadmap)

1. **Fase 1 — Fondasi Launcher & App Drawer (Minggu 1):**
   * Setup proyek Android Studio (Kotlin + Jetpack Compose), deklarasi `CATEGORY_HOME` di `AndroidManifest.xml`, integrasi `LauncherApps`, dan pembuatan *Horizontal Pager* 4 halaman dengan *Dock* kaca.
2. **Fase 2 — Mesin Visual Liquid Glass & Fisika Grid (Minggu 2):**
   * Implementasi komponen `LiquidGlassSurface`, *3D Parallax Gyroscope*, *Zoom-From-Icon Launch Animation*, *Jiggle Mode* dengan *Auto-Reflow*, penggabungan *Folder*, serta *Multi-Select Drag*.
3. **Fase 3 — Integrasi Sistem: Notification & Control Center (Minggu 3):**
   * Implementasi `NotificationListenerService` untuk *Notification Badges*, *Scheduled Summary*, dan *Inline Reply* (`RemoteInput`), serta pembangunan *Control Center* multi-halaman dengan *slider* kecerahan/volume sistem dan *resizable tiles*.
4. **Fase 4 — Dynamic Island, Smart Widgets & Spotlight (Minggu 4):**
   * Integrasi `MediaSessionManager` pada *Dynamic Island* + *Dual-Activity Split* untuk timer, *Interactive Smart Stack* (`2×1`, `2×2`, `4×2`), *Smart Spotlight* (parser kalkulator & konverter), serta *App Library A–Z*.
5. **Fase 5 — Keamanan, StandBy Mode, AssistiveTouch & Optimasi APK (Minggu 5):**
   * Integrasi `BiometricPrompt` untuk *App Lock* & *Hidden Vault*, *Focus Modes*, *StandBy Mode* saat pengisian daya lanskap, *AssistiveTouch* overlay, serta *profiling* memori & baterai sebelum build APK rilis.
