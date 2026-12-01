# Design System — LiquidOS Launcher

Dokumen ini menetapkan standar visual, token warna, tipografi, ukuran spasial, dan parameter fisika animasi dari prototipe `launcher.html` agar konsisten saat diterjemahkan ke **Jetpack Compose**.

---

## 1. Token Material Liquid Glass

Setiap komponen berlapis kaca (Dock, Widget, Folder, Control Center, Notification Center, Haptic Menu, AssistiveTouch) dibangun dari 4 lapisan komposisi:

| Lapisan | Properti Visual | Nilai Spesifikasi |
| :--- | :--- | :--- |
| **1. Backdrop Blur** | Radius Blur & Saturasi | Blur `32.dp`, Saturasi `1.95f`, Kecerahan `1.08f` |
| **2. Glass Body Fill** | Linear Gradient `135°` | `White.copy(alpha = 0.28f)` -> `0.08f` -> `0.18f` |
| **3. Gyro Specular Glow** | Radial Gradient Dinamis | Pusat `(lightX, lightY)`, `White.copy(alpha = 0.42f)` ke `Transparent` |
| **4. Bevel Border** | Stroke `1.dp` | Atas `White 68%`, Kiri `White 45%`, Kanan `White 22%`, Bawah `White 15%` |

---

## 2. Palet Warna & Tema Ikon

### 2.1. Warna Aksen Sistem
* **Connectivity Blue:** `#0A84FF` (Wi-Fi, Bluetooth, tombol kirim balasan)
* **Active / Battery Green:** `#30D158` (Data seluler, equalizer musik, centang tugas, multi-drag badge)
* **Timer / Airplane Orange:** `#FF9F0A` (Timer Dynamic Island, Mode Pesawat)
* **Notification Badge Red:** `#FF3B30` (Lencana angka notifikasi & mode malam merah StandBy)
* **Overlay Backdrop Scrim:** `#0C101C` dengan opasitas `44%`–`55%`

### 2.2. Tiga Tema Ikon (`IconThemeMode`)
1. **Terang (Default):** Latar ikon penuh warna asli dengan kilau elips putih (`alpha = 0.38f`) di bagian atas ikon.
2. **Gelap (Dark Mode):** Latar squircle menggunakan gradasi gelap `LinearGradient(#26272B, #121215)` dengan glyph tetap berwarna cerah.
3. **Tinted Glass:** Latar squircle kaca transparan dengan warna monokrom berbasis sudut **Hue (`0°–360°`)** yang dapat digeser pengguna secara *real-time* di panel *Tema*.

### 2.3. StandBy Red Night Mode
* Latar belakang hitam murni (`#000000` — hemat daya pada layar AMOLED) dengan seluruh teks jam dan widget menggunakan warna merah redup `#FF3B30` (`alpha = 0.85f`).

---

## 3. Skala Tipografi

Menggunakan keluarga font sistem bersih (`FontFamily.SansSerif` / variabel SF-style) dengan *tabular figures* (`fontFeatureSettings = "tnum"`) untuk seluruh angka jam dan timer agar lebar karakter tidak bergeser tiap detik:

| Peran Teks | Ukuran (`sp`) | Ketebalan (`FontWeight`) | Letter Spacing | Catatan |
| :--- | :--- | :--- | :--- | :--- |
| **StandBy Bedside Clock** | `112.sp` | `Bold (700)` | `-4.0.sp` | Orientasi landscape |
| **Lock Screen Depth Clock** | `86.sp` | `Bold (700)` | `-2.5.sp` | Gradasi putih ke `68%` |
| **Notification Center Clock** | `70.sp` | `SemiBold (600)` | `-1.5.sp` | Bagian atas NC |
| **Status Bar Time** | `14.sp` | `SemiBold (600)` | `0.sp` | Dengan shadow halus |
| **Card / Notification Title** | `13.5.sp` | `SemiBold (600)` | `0.sp` | Maksimal 1 baris |
| **Notification Body** | `12.5.sp` | `Normal (400)` | `0.sp` | Maksimal 2 baris |
| **Home App Label** | `11.5.sp` | `Medium (500)` | `0.sp` | Shadow `0 1dp 4dp Black 65%` |
| **Notification Badge** | `11.sp` | `Bold (700)` | `0.sp` | Teks putih di lingkaran merah |

---

## 4. Dimensi Spasial & Geometri Squircle

* **Grid Home Screen:** `4 kolom`, padding horizontal layar `22.dp`, jarak antar-kolom `14.dp`, jarak antar-baris `18.dp`.
* **Ukuran Ikon Aplikasi:** `60.dp × 60.dp` (di Dock `58.dp × 58.dp`), radius sudut `16.dp` (kurva kontinu).
* **Floating Dock:** Margin bawah `16.dp`, margin samping `13.dp`, padding dalam `14.dp × 18.dp`, radius sudut `34.dp`.
* **Ukuran Widget:**
  * **Kapsul Mini (`2×1`):** Lebar 2 kolom, tinggi `72.dp`, radius sudut `22.dp`.
  * **Smart Stack (`2×2`):** Lebar 2 kolom, tinggi `158.dp`, radius sudut `26.dp`.
  * **Agenda Lebar (`4×2`):** Lebar 4 kolom penuh, tinggi `158.dp`, radius sudut `26.dp`.
* **Dynamic Island:**
  * **Compact Pill:** `118.dp × 32.dp`, radius `24.dp`.
  * **Expanded Card:** `374.dp × 162.dp`, radius `34.dp`.
  * **Secondary Timer Bubble (Split):** `44.dp × 32.dp`, radius `20.dp`, jarak dari pil utama `8.dp`.
* **AssistiveTouch Orb:** Diameter `48.dp`, titik inti dalam `28.dp`, menu radial terbuka `250.dp × 250.dp` (grid `3×3`, radius `44.dp`).

---

## 5. Fisika Animasi & Kurva Spring

Seluruh transisi antarmuka wajib menggunakan fisika *spring* (bukan *linear* atau *ease* kaku) agar terasa responsif:

| Interaksi | Jenis Animasi (`Compose AnimationSpec`) | Parameter Spesifik |
| :--- | :--- | :--- |
| **Dynamic Island Expand / Split** | `spring()` | `dampingRatio = 0.65f`, `stiffness = 380f` (sedikit membal) |
| **Zoom-From-Icon App Launch** | `spring()` | `dampingRatio = 0.82f`, `stiffness = 420f` |
| **Haptic Touch Menu Pop-in** | `spring()` | `dampingRatio = 0.68f`, `stiffness = 450f`, skala `0.85f -> 1.0f` |
| **AssistiveTouch Edge Snap** | `spring()` | `dampingRatio = 0.78f`, `stiffness = 350f` |
| **Rubber-Banding Over-scroll** | Rasio tarikan | `offset = dragDelta * 0.25f`, kembali dengan `spring(0.8f, 300f)` |
| **Jiggle Mode Icon Wobble** | `infiniteRepeatable` | Rotasi `-1.8°` ke `+1.8°`, durasi `130ms` per setengah siklus |

---

## 6. Standar Haptic Feedback Mikro

| Pemicu Interaksi | Efek Getaran Android (`VibrationEffect`) |
| :--- | :--- |
| **Membuka Haptic Touch Menu / Biometrik** | `EFFECT_HEAVY_CLICK` atau one-shot `20ms` (amplitudo tinggi) |
| **Menjatuhkan Ikon / Membuat Folder / Multi-Select** | `EFFECT_CLICK` atau one-shot `15ms` |
| **Mencentang Tugas di Widget / Toggle Control Center** | `EFFECT_TICK` atau one-shot `12ms` |
| **Slider Kecerahan / Volume Mentok (5% atau 100%)** | `EFFECT_TICK` sekali saat menyentuh batas |
