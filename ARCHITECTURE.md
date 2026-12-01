# System Architecture — LiquidOS Launcher

Dokumen ini menjelaskan arsitektur perangkat lunak, struktur modul proyek Android Studio (Kotlin + Jetpack Compose), strategi rendering *Liquid Glass*, serta manajemen siklus hidup sensor agar aplikasi berjalan ringan di bawah **85 MB RAM** dengan beban CPU latar belakang mendekati **0%**.

---

## 1. Pola Arsitektur (Clean Architecture + MVVM + UDF)

LiquidOS Launcher menerapkan pola **Unidirectional Data Flow (UDF)** berbasis **MVVM (Model–View–ViewModel)** agar perubahan status pada ikon, notifikasi, media, dan sensor selalu konsisten dan mudah diuji.

```text
+-----------------------------------------------------------------------+
|                        UI LAYER (Jetpack Compose)                     |
|  HomeScreenPager | DynamicIsland | ControlCenter | NotificationCenter |
|  SpotlightOverlay | LockScreen | StandByScreen | AssistiveTouchOrb    |
+-----------------------------------+-----------------------------------+
                                    | StateFlow<LauncherUiState>
                                    v
+-----------------------------------------------------------------------+
|                       PRESENTATION LAYER (ViewModels)                 |
|  HomeViewModel | SystemOverlayViewModel | SpotlightViewModel          |
+-----------------------------------+-----------------------------------+
                                    | UseCases / Flow
                                    v
+-----------------------------------------------------------------------+
|                        DOMAIN & REPOSITORY LAYER                      |
|  AppRepository | NotificationRepository | MediaRepository             |
|  LayoutRepository | FocusModeManager | BiometricAuthHelper            |
+------------------+----------------------------------+-----------------+
                   |                                  |
                   v                                  v
+----------------------------------+  +---------------------------------+
|      ANDROID SYSTEM SERVICES     |  |    LOCAL PERSISTENCE (Offline)  |
| - LauncherApps / PackageManager  |  | - Jetpack Proto DataStore       |
| - NotificationListenerService    |  |   (Grid, Folder, Widgets, Lock) |
| - MediaSessionManager            |  | - Preferences DataStore         |
| - SensorManager (Gyroscope)      |  |   (Icon Theme, Hue, Focus Mode) |
| - AccessibilityService           |  +---------------------------------+
+----------------------------------+
```

---

## 2. Struktur Paket Proyek (`com.liquidos.launcher`)

```text
app/src/main/java/com/liquidos/launcher/
├── MainActivity.kt                  # Entry point tunggal (single-activity)
├── LiquidApplication.kt             # Inisialisasi DI & coil image loader
│
├── data/
│   ├── datastore/
│   │   ├── LauncherPreferences.kt   # Tema ikon, hue, mode fokus aktif
│   │   └── GridLayoutStore.kt       # Penyimpanan posisi ikon, folder & widget
│   └── repository/
│       ├── AppRepositoryImpl.kt     # Sinkronisasi LauncherApps & kategori otomatis
│       ├── NotificationRepoImpl.kt  # StateFlow notifikasi aktif, badge & summary
│       └── MediaRepoImpl.kt         # StateFlow lagu aktif & kontrol playback
│
├── domain/
│   ├── model/
│   │   ├── AppItem.kt               # Sealed class: SingleApp, AppFolder
│   │   ├── WidgetItem.kt            # Ukuran 2x1, 2x2 SmartStack, 4x2 Agenda
│   │   ├── NotificationGroup.kt     # Model kartu notifikasi & RemoteInput reply
│   │   └── FocusProfile.kt          # Normal, Magang/Kerja, Gaming
│   └── usecase/
│       ├── SmartSpotlightUseCase.kt # Parser kalkulator, konverter satuan & toggle
│       └── GridReflowUseCase.kt     # Logika auto-reflow, merge folder & multi-drag
│
├── service/
│   ├── LiquidNotificationService.kt # NotificationListenerService + Inline Reply
│   ├── LiquidAccessibilityService.kt# Lock screen & screenshot global action
│   └── ChargingStateReceiver.kt     # Pemicu otomatis StandBy Mode saat landscape
│
├── sensor/
│   └── GyroParallaxController.kt    # Listener rotasi perangkat hemat baterai
│
└── ui/
    ├── theme/
    │   ├── Color.kt                 # Token warna Light, Dark, Tinted & Red Night
    │   └── Type.kt                  # Skala tipografi SF-style
    ├── components/
    │   ├── LiquidGlassSurface.kt    # Komponen inti kaca cair + specular border
    │   ├── AppIconView.kt           # Ikon squircle + badge merah + jiggle physics
    │   └── ZoomLaunchContainer.kt   # Animasi transisi membuka app dari koordinat ikon
    ├── home/
    │   ├── HomeScreen.kt            # HorizontalPager 4 halaman + Floating Dock
    │   ├── TodayViewPage.kt         # Halaman 0: Battery rings & Agenda
    │   ├── AppLibraryPage.kt        # Halaman 3: Kategori Folder & Daftar A-Z
    │   └── WidgetGallerySheet.kt    # Sheet penambah widget & kustomisasi tema
    ├── island/
    │   └── DynamicIslandView.kt     # Compact, Expanded, Toast & Dual-Activity Split
    ├── overlay/
    │   ├── NotificationCenter.kt    # Pull-down kiri + Inline Reply + Summary
    │   ├── ControlCenter.kt         # Pull-down kanan + Multi-page + Resizable tiles
    │   ├── SpotlightOverlay.kt      # Pencarian pintar + jawaban instan
    │   ├── LockScreenOverlay.kt     # Depth effect clock + Biometric unlock
    │   ├── StandByScreen.kt         # Jam meja landscape + Red Night Mode
    │   └── AssistiveTouchOrb.kt     # Bola kaca melayang + menu radial 3x3
    └── viewmodel/
        └── LauncherViewModel.kt     # Pusat pengelolaan state UI reaktif
```

---

## 3. Mesin Rendering `LiquidGlassSurface`

Agar ilusi kaca cair tetap berjalan pada **60/120 FPS** tanpa membebani CPU:

1. **Hardware-Accelerated Backdrop Blur (API 31+):**
   * Aktivitas utama mengatur `WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER` dan mengaktifkan `window.setBackgroundBlurRadius(...)` untuk latar belakang sistem.
   * Pada lapisan kartu kaca di dalam Compose (`LiquidGlassSurface`), gunakan `Modifier.graphicsLayer { renderEffect = RenderEffect.createBlurEffect(32f, 32f, Shader.TileMode.CLAMP).asComposeRenderEffect() }` yang dieksekusi langsung oleh GPU.
2. **Dynamic Specular Border & Highlight:**
   * Setiap kontainer kaca menggambar lapisan *linear gradient* semi-transparan di atas lapisan blur, disertai garis tepi (`1.dp`) dengan gradasi terang di sudut kiri-atas menuju redup di kanan-bawah.
   * Titik pusat pantulan cahaya (`specularOffset`) menerima koordinat `Offset(x, y)` dari `GyroParallaxController` sehingga kilau kaca bergeser realistis saat ponsel dimiringkan.
3. **Progressive Top Blur:**
   * Menggunakan `Brush.verticalGradient` dengan `BlendMode.DstIn` pada bagian atas viewport (`height = 62.dp`) agar daftar aplikasi dan kartu notifikasi memudar lembut saat melewati area di bawah *Status Bar*.

---

## 4. Manajemen Sensor Giroskop Hemat Baterai (`GyroParallaxController`)

Sensor orientasi merupakan salah satu penyebab utama boros baterai jika tidak dibatasi. Implementasi wajib mengikuti aturan berikut:

* **Jenis Sensor:** Menggunakan `Sensor.TYPE_GAME_ROTATION_VECTOR` (tidak memakai magnetometer sehingga bebas gangguan medan magnet dan lebih hemat daya).
* **Sampling Rate:** Dibatasi menggunakan `SensorManager.SENSOR_DELAY_UI` (~16–30ms).
* **Low-Pass Filter:** Menerapkan penghalusan eksponensial ($lpha = 0.15$) agar perubahan sudut tidak memicu *recomposition* berlebihan pada Compose:
  ```kotlin
  filteredX += 0.15f * (rawX - filteredX)
  filteredY += 0.15f * (rawY - filteredY)
  ```
* **Lifecycle-Aware Binding:** Menggunakan `DisposableEffect(lifecycleOwner)` sehingga sensor **otomatis dilepas (`unregisterListener`)** saat `ON_PAUSE` (ketika pengguna membuka aplikasi lain atau layar terkunci) dan baru aktif kembali saat `ON_RESUME`.

---

## 5. Integrasi Layanan Sistem & Alur Data

### 5.1. `LiquidNotificationService` (`NotificationListenerService`)
* Berjalan secara pasif (*event-driven*) hanya ketika sistem Android mengirim callback `onNotificationPosted` atau `onNotificationRemoved`.
* Mengekstrak informasi ringan saja: `packageName`, `title`, `text`, `timestamp`, `groupKey`, serta objek `Notification.Action` yang memiliki `RemoteInput` (untuk fitur **Inline Reply** langsung dari kartu notifikasi).
* Menghitung jumlah notifikasi aktif per paket untuk ditampilkan sebagai **Notification Badge** merah di pojok kanan atas ikon (serta menjumlahkan total badge jika ikon berada di dalam folder).

### 5.2. `MediaSessionManager`
* Memantau `ActiveSessionsChangedListener` untuk mendeteksi pemutar musik aktif (Spotify, YouTube Music, pemutar lokal).
* Mengalirkan judul lagu, artis, status `PlaybackState`, dan perintah kontrol (`transportControls.play()`, `pause()`, `skipToNext()`, `skipToPrevious()`) secara bersamaan ke **Dynamic Island**, **Control Center**, dan **Smart Stack Widget**.

### 5.3. Keamanan Biometrik & Hidden Vault
* Status `isLocked` dan `isHidden` disimpan di Jetpack DataStore dalam bentuk daftar `packageName`.
* Aplikasi berstatus `isHidden = true` disaring keluar dari daftar `HomeScreen` dan hanya dirender di dalam kategori **Tersembunyi** pada halaman *App Library*, yang hanya dapat diakses setelah `BiometricPrompt.AuthenticationCallback.onAuthenticationSucceeded` terpanggil.
