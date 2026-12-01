# Android System Permissions & Privacy Guide

**LiquidOS Launcher** dirancang dengan prinsip **Privasi Lokal (100% Offline)**—tidak ada data penggunaan, daftar aplikasi, maupun isi notifikasi yang dikirim keluar perangkat. Dokumen ini merinci seluruh izin sistem Android yang dibutuhkan, alasan teknisnya, serta alur *graceful degradation* jika izin ditolak pengguna.

---

## 1. Daftar Izin Sistem (`AndroidManifest.xml`)

| Izin / Layanan Sistem | Jenis Izin | Fungsi di LiquidOS Launcher | Sifat |
| :--- | :--- | :--- | :--- |
| `QUERY_ALL_PACKAGES` | Normal (Play Policy Declared) | Membaca seluruh aplikasi terpasang untuk ditampilkan pada *Home Grid*, *App Library (Kategori & A–Z)*, dan *Smart Spotlight*. | **Wajib** |
| `BIND_NOTIFICATION_LISTENER_SERVICE` | Special App Access | Mengambil notifikasi masuk untuk *Notification Center*, angka merah *Notification Badges*, *Scheduled Summary*, dan balas cepat *Inline Reply* (`RemoteInput`). | Opsional (Direkomendasikan) |
| `BIND_ACCESSIBILITY_SERVICE` | Special App Access | Mendukung fitur *Double-Tap to Sleep* (kunci layar cepat dari area kosong) serta tombol *Kunci Layar* dan *Screenshot* pada *AssistiveTouch*. | Opsional |
| `USE_BIOMETRIC` | Normal | Autentikasi sidik jari atau pengenalan wajah untuk membuka aplikasi terkunci (`🔒`) dan folder *Tersembunyi* di *App Library*. | Opsional |
| `WRITE_SETTINGS` | Special App Access | Mengubah tingkat kecerahan layar sistem secara langsung saat pengguna menggeser *Brightness Slider* di *Control Center*. | Opsional |
| `MODIFY_AUDIO_SETTINGS` | Normal | Mengatur volume media dan dering melalui *Volume Slider* di *Control Center*. | **Wajib** |
| `CAMERA` (via `CameraManager`) | Runtime | Menyalakan/mematikan lampu flash LED (*Senter*) dari *Lock Screen*, *Notification Center*, *Control Center*, dan *Spotlight*. | Opsional |
| `ACCESS_WIFI_STATE` & `BLUETOOTH_CONNECT` | Normal / Runtime (API 31+) | Menampilkan status jaringan Wi-Fi dan nama perangkat Bluetooth aktif pada halaman kedua *Control Center*. | Opsional |
| `VIBRATE` | Normal | Memberikan umpan balik getaran mikro (*Haptic Feedback*) saat menahan ikon, mencentang widget, dan menggeser slider. | **Wajib** |

---

## 2. Alur Permintaan Izin Bertahap (Just-in-Time Onboarding)

Untuk menghindari kesan memaksa saat pertama kali aplikasi dibuka, izin khusus hanya diminta tepat ketika pengguna mencoba fitur terkait:

1. **Saat Pertama Kali Dipilih sebagai Home App:**
   * Aplikasi langsung menampilkan layar utama tanpa dialog izin yang mengganggu.
   * Menampilkan kartu sambutan ringkas di *Today View* dengan dua tombol pintasan opsional: **Aktifkan Akses Notifikasi** dan **Aktifkan Gestur Kunci Layar**.
2. **Saat Pengguna Menggeser Brightness Slider di Control Center:**
   * Aplikasi memeriksa `Settings.System.canWrite(context)`.
   * Jika `false`, munculkan dialog penjelasan singkat lalu buka `Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)`.
   * Jika pengguna menolak, slider tetap berfungsi sebagai *screen dimmer overlay* di dalam launcher tanpa menyebabkan crash.
3. **Saat Pengguna Melakukan Double-Tap to Sleep atau Menekan Tombol Kunci/Screenshot di AssistiveTouch:**
   * Aplikasi memeriksa apakah `LiquidAccessibilityService` aktif.
   * Jika belum aktif, tampilkan panduan visual langkah demi langkah sebelum membuka `Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)`.
4. **Saat Pengguna Mengaktifkan "Kunci Sidik Jari" pada Ikon:**
   * Aplikasi memeriksa `BiometricManager.from(context).canAuthenticate(BIOMETRIC_STRONG or DEVICE_CREDENTIAL)`.
   * Jika perangkat tidak memiliki sensor biometrik, sistem otomatis menggunakan PIN/Pola kunci layar bawaan perangkat sebagai cadangan.
