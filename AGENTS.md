# AI Coding Assistant Guidelines (`AGENTS.md`)

Dokumen ini berisi aturan teknis wajib bagi asisten pengkodean AI (Cline, Continue, Antigravity, Cursor) saat menulis atau memodifikasi kode dalam repositori **LiquidOS Launcher**.

---

## 1. Sumber Kebenaran Proyek (Source of Truth)
Sebelum membuat komponen atau fitur baru, selalu rujuk dokumen berikut di root repositori:
1. `PRD.md` — Spesifikasi fungsional seluruh 21 fitur dan mikro-interaksi.
2. `ARCHITECTURE.md` — Struktur paket, alur data MVVM/UDF, dan integrasi layanan Android.
3. `DESIGN_SYSTEM.md` — Token warna *Liquid Glass*, ukuran sudut squircle, tipografi, dan kurva animasi *spring*.
4. `PERMISSIONS.md` — Alur permintaan izin sistem Android dan penanganan penolakan izin.

---

## 2. Aturan Stack & Pola Kode
* **Bahasa & UI:** Gunakan **100% Kotlin** dan **Jetpack Compose**. Jangan membuat layout XML baru kecuali diwajibkan oleh sistem (seperti konfigurasi metadata `AccessibilityService` atau `NotificationListenerService`).
* **Manajemen State:** Gunakan `StateFlow` di ViewModel dan kumpulkan di UI menggunakan `collectAsStateWithLifecycle()`. Hindari penggunaan `LiveData` atau variabel mutable global tanpa pengamanan thread.
* **Penyimpanan Data:** Gunakan **Jetpack DataStore** (Proto/Preferences) untuk menyimpan tata letak grid, folder, status kunci aplikasi, dan preferensi tema. Jangan gunakan `SharedPreferences` lama atau SQLite manual yang berat.
* **Asinkronus:** Gunakan Kotlin Coroutines dengan `Dispatchers.IO` untuk operasi baca/tulis paket aplikasi dan penyimpanan, serta `Dispatchers.Default` untuk perhitungan *auto-reflow* grid dan parser kalkulator Spotlight.

---

## 3. Batasan Ketat Performa & Baterai (Strict Guardrails)
1. **Dilarang Polling / Sensor Aktif di Background:** Seluruh listener sensor (`SensorManager`), animasi tak terbatas (*infinite equalizer*), dan pembaruan jam detik **wajib dihentikan** saat `Lifecycle.Event.ON_PAUSE` atau ketika launcher tidak terlihat di layar depan.
2. **Dilarang Library Blur CPU Berat:** Jangan menambahkan dependensi pihak ketiga berbasis RenderScript atau pemrosesan bitmap CPU untuk efek kaca. Gunakan `RenderEffect.createBlurEffect()` bawaan Android 12+ (API 31+) dan gradasi *specular* Compose.
3. **Optimasi Memori Ikon (`< 85 MB RAM`):** Muat ikon aplikasi menggunakan `Coil` dengan pembatasan ukuran eksplisit (`size(128, 128)`) dan caching disk/memori terbatas. Jangan menyimpan objek `Drawable` atau `Bitmap` berukuran penuh di dalam state ViewModel.
4. **Animasi Fisika:** Gunakan `spring()` untuk seluruh transisi interaksi pengguna (*Dynamic Island*, *Zoom-From-Icon*, *Folder Modal*, *AssistiveTouch*). Hindari `tween()` linear yang terasa kaku.

---

## 4. Keamanan & Privasi
* **Offline-First & Zero Telemetry:** Jangan menambahkan SDK analitik, pelacakan iklan, atau izin `android.permission.INTERNET` jika tidak diperlukan. Seluruh data aplikasi tersembunyi, PIN/Biometrik, dan pencarian Spotlight diproses sepenuhnya secara lokal di perangkat.
* **Graceful Permission Handling:** Jangan pernah memanggil API sistem sensitif (`WRITE_SETTINGS`, `AccessibilityService`, `NotificationListenerService`) tanpa memeriksa status izin terlebih dahulu. Jika izin belum diberikan, arahkan pengguna secara halus ke halaman pengaturan sistem terkait atau tampilkan *toast* informatif.
