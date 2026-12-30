# 0059_WyvernDex

Aplikasi Android Ensiklopedia Ekologi Monster, Perencana Loadout, dan Jurnal Rekor Berburu (**Monster Hunter**).

Proyek Tugas Akhir Mata Kuliah **Pengembangan Aplikasi Mobile (2026)** — Program Studi Teknologi Informasi, Universitas Muhammadiyah Yogyakarta (UMY).

- **Nama:** Rangga Alfarizzy
- **NIM:** 20240140059
- **Tema:** Gaming / Ensiklopedia & Companion App
- **Backend Repository:** [0059_API_WyvernDex](https://github.com/RanggaAlfarizzy/0059_API_WyvernDex)

---

## 1. Deskripsi Singkat

**0059_WyvernDex** adalah aplikasi mobile Android native berbasis **Kotlin** dan **100% Jetpack Compose (Material 3)** dengan arsitektur **MVVM**. Aplikasi ini berfungsi sebagai pendamping pemain *Monster Hunter* generasi baru (*World*, *Rise*, dan *Wilds*) untuk menjelajahi informasi ekologi monster, menyusun preset *loadout*, mencatat rekor waktu berburu (*speedrun log*), melampirkan foto bukti secara lokal, serta mengekspor rekap jurnal berburu ke format `.txt`.

---

## 2. Teknologi & Arsitektur

- **Bahasa & UI:** Kotlin, 100% Jetpack Compose (Material 3) — tanpa XML Layout
- **Arsitektur & Navigasi:** MVVM (`ViewModel` + `StateFlow`), Navigation Compose
- **Networking & Autentikasi:** Retrofit2, OkHttp3 (`AuthInterceptor` & `TokenAuthenticator`), Gson, JWT (Access Token & Refresh Token)
- **Penyimpanan Lokal:** Jetpack DataStore Preferences (sesi & token), Internal Storage `context.filesDir` (foto bukti & laporan `.txt`) — tanpa Room/SQLite
- **Media:** Coil (`AsyncImage`) untuk menampilkan gambar monster dan foto bukti lokal

---

## 3. Fitur Utama & Pembagian Peran (RBAC)

### **Peran `HUNTER` (Pemain)**
Navigasi Bottom Bar (4 Tab): **Monster**, **Loadout**, **Jurnal**, **Profil**.
- **Ensiklopedia Monster:** Melihat katalog, filter *chip* berdasarkan seri game, pencarian (*debounce* 350 ms), dan halaman detail monster.
- **Perencana Loadout (`CRUDS`):** Mengelola preset perlengkapan pribadi (senjata, *item pouch*, *canteen food buff*).
- **Jurnal Rekor Berburu (`CRUDS`):** Mencatat riwayat berburu dengan validasi input `clear_time` khusus angka, *auto-format* `MM:SS` (maks. `50:00`), status `SLAYED`/`CAPTURED`, dan catatan strategi.
- **Penyimpanan File Lokal:** Melampirkan foto bukti buruan dari galeri ke `context.filesDir/hunt_proofs/` serta mengekspor & membaca kembali file rekap `wyverndex_hunt_report.txt`.
- **Profil:** Melihat dan memperbarui `username` serta senjata favorit (`WeaponDropdown` 14 senjata).

### **Peran `ADMIN` (Pengelola Data Guild)**
Navigasi Bottom Bar (4 Tab): **Monster**, **Seri**, **Pengguna**, **Profil**.
- **Manajemen Seri Game (`CRUDS`):** Menambah, mencari, mengubah, dan menghapus seri game dengan `DeleteConfirmDialog`.
- **Manajemen Monster (`CRUDS`):** Mengelola data monster dengan *dropdown* tipe spesies, *dependent dropdown* habitat (termasuk arena khusus seperti *Castle Schrade*), serta validasi `danger_level` (1–10).
- **Manajemen Pengguna (`CRUDS`):** Melihat, mencari, menambah (termasuk pemilihan role `ADMIN`/`HUNTER`), mengubah, dan menghapus akun pengguna.
- **Pantau Jurnal Berburu (`Read & Search`):** Diakses melalui tombol **Pantau Jurnal Berburu** di halaman **Profil** dalam mode *read-only* (tanpa aksi tambah/edit/hapus).

---

## 4. Cara Menjalankan Aplikasi Secara Lokal

1. Pastikan server backend **`0059_API_WyvernDex`** dan database MySQL (`wyverndex_db`) sudah aktif di `http://localhost:3000`.
2. Clone repositori ini:
   ```bash
   git clone https://github.com/RanggaAlfarizzy/0059_WyvernDex.git
   ```
3. Buka folder `0059_WyvernDex` menggunakan **Android Studio**.
4. Tunggu proses **Gradle Sync** selesai.
5. Pastikan konfigurasi `BASE_URL` pada klien Retrofit sudah mengarah ke server lokal:
   - Emulator Android: `[http://10.0.2.2:3000/api/](http://10.0.2.2:3000/api/)`
   - Perangkat fisik (via USB): jalankan `adb reverse tcp:3000 tcp:3000`, lalu gunakan `http://localhost:3000/api/`
6. Jalankan aplikasi (**Run `app`**) pada emulator atau perangkat Android (minimal Android 8.0 / API 26).

---

## 5. Kredensial Akun Uji Coba

Akun awal dibuat melalui skrip `database/seed.sql` pada repositori backend `0059_API_WyvernDex`.

| Role | Email | Keterangan |
| :--- | :--- | :--- |
| **ADMIN** | `admin@wyverndex.com` | Pengelola data master (Seri, Monster, Pengguna) & pantau jurnal |
| **HUNTER** | `hunter@wyverndex.com` | Pemain (Loadout, Jurnal, Foto Bukti, Ekspor `.txt`) |

*(Password menyesuaikan konfigurasi di `database/seed.sql` pada repositori backend).*

---

## 6. Progres Pengembangan

- [x] Setup proyek Jetpack Compose Material 3, tema WyvernDex (Dark Slate, Gold, Crimson), dan struktur MVVM
- [x] Integrasi autentikasi JWT (`Login`, `Register`, `Logout`, `DataStore`, `AuthInterceptor`, & `TokenAuthenticator`)
- [x] Implementasi CRUDS Seri Game & Ensiklopedia Monster (termasuk *dependent dropdown* Habitat & Spesies)
- [x] Implementasi CRUDS Perencana Loadout & Jurnal Berburu (validasi `clear_time` `MM:SS` maks. `50:00`)
- [x] Implementasi Local File Storage (foto bukti lokal dengan Coil & ekspor/baca `wyverndex_hunt_report.txt`)
- [x] Implementasi CRUDS Pengguna, Profil, dan akses Pantau Jurnal Berburu *read-only* untuk `ADMIN`
- [x] Pengujian akhir (UAT) seluruh modul sesuai dokumen SRS v0.2
