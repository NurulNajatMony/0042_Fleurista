# Fleurista : Aplikasi Katalog & Pre-Order Buket dan Gift Box UMKM

- **Nama Mahasiswa:** Nurul Najat Mony
- **NIM:** `20240140042`
- **Dosen Pengampu:** Haris Setyawan, S.T., M.Eng.
- **Instruktur Dosen:** Pascal.p.p
- **Asisten Dosen:** Gibran Fathoni Belva
- **Tema:** UMKM
- **Dokumen Acuan:** `SRS-FLEURISTA-v1.2` (`Fleurista_SRS_0042`)

## 1. Deskripsi Aplikasi & Tautan Repositori
**Fleurista** adalah aplikasi mobile Android berbasis **Kotlin** dan **Jetpack Compose (Material Design 3)** dengan arsitektur **MVVM (`ViewModel` + `StateFlow`)** dan navigasi **Navigation Compose** untuk membantu UMKM bunga dan hadiah dalam mengelola katalog buket, *gift box*, serta pemesanan *pre-order*.

Kode sumber proyek dipisahkan menjadi **dua repositori GitHub** sesuai ketentuan proyek akhir:
- **Mobile Repository (`0042_Fleurista`):** https://github.com/NurulNajatMony/0042_Fleurista.git — Aplikasi Android Kotlin + Jetpack Compose (Material 3), Navigation Compose, MVVM, Retrofit2 + OkHttp3 + Gson, DataStore Preferences (tanpa Room Database), penyimpanan nota lokal `.txt`, Coil, dan `firebase-messaging`.
- **API Repository (`0042_API_Fleurista`):** https://github.com/NurulNajatMony/0042_API_Fleurista.git — REST API Express.js (Node.js), autentikasi JWT (`bcryptjs`), basis data relasional MySQL (`fleurista_db`, 6 tabel), dan `firebase-admin` untuk notifikasi push real-time.

---

## 2. Konfigurasi Endpoint Backend & Akun Demo

- **Base URL Default (Emulator Android):** `http://10.0.2.2:3000/api/` (diatur pada `BuildConfig.BASE_URL` di `app/build.gradle.kts`; sesuaikan ke IP Wi-Fi laptop jika menggunakan perangkat fisik).
- **Akun Demo Admin Toko:** `admin@fleurista.id` / `123456`
- **Akun Demo Pelanggan:** `pelanggan@fleurista.id` / `123456`

### Struktur Proyek MVVM (`NFR-07`)
```text
app/src/main/java/com/example/a0042_fleurista/
├── domain/model/          # Model 6 entitas utama & nota lokal
├── data/
│   ├── remote/            # Retrofit API, DTO, JWT Interceptor & Authenticator
│   ├── local/             # SessionManager (DataStore) & ReceiptFileManager (.txt)
│   └── repository/        # Auth, Catalog, Order, Profile, Review Repository
├── service/               # NotificationHelper, FcmTokenSync & FCM Service
├── ui/
│   ├── components/        # Komponen reusable (Search, StatusBadge, StarRating, Dialog)
│   ├── theme/             # Palet warna floral Material 3 Fleurista
│   ├── viewmodel/         # 5 ViewModel MVVM berbasis StateFlow
│   └── screens/           # auth, catalog, order, review, profile (11 layar Compose)
└── navigation/            # NavRoutes & FleuristaNavGraph (Bottom Bar + deep-link FCM)
```

### Aktivasi Notifikasi Real-time (Firebase Cloud Messaging)
1. Buat proyek di [Firebase Console](https://console.firebase.google.com/) dan tambahkan aplikasi Android dengan package name `com.example.a0042_fleurista`.
2. Unduh `google-services.json` lalu letakkan pada folder `app/google-services.json` (plugin Google Services otomatis aktif saat build).
3. Pada repositori API (`0042_API_Fleurista`), unduh kredensial Service Account JSON dari **Project Settings > Service Accounts**, simpan sebagai `serviceAccountKey.json` di root backend (diabaikan `.gitignore` sesuai `NFR-10`).

---

## 3. Pemenuhan Persyaratan Fitur Aplikasi (SRS v1.2)

| No | Kategori | Persyaratan SRS v1.2 | Status |
| :-: | :--- | :--- | :---: |
| 1 | **Autentikasi** | Register, Login, Access Token (JWT), Auto Refresh Token, Logout | Selesai |
| 2 | **Otorisasi (RBAC)** | Role-Based UI (`Admin Toko` & `Pelanggan`) + verifikasi peran server | Selesai |
| 3 | **Navigasi & Routing** | Multi-halaman dengan **Navigation Compose** & 4 menu Bottom Bar | Selesai |
| 4 | **Manajemen State** | Arsitektur **MVVM** (`ViewModel` + `StateFlow`) | Selesai |
| 5 | **Entitas Basis Data** | **6 Tabel MySQL Berelasi** (`users`, `categories`, `products`, `addresses`, `orders`, `reviews`) tanpa Room Database | Selesai |
| 6 | **5 Modul CRUDS Penuh** | Create, Read, Update, Delete, Search pada 5 modul utama | Selesai |
| 7 | **Integrasi REST API** | Retrofit2 + OkHttp3 + Gson (JSON & Header Bearer JWT) | Selesai |
| 8 | **Penyimpanan Lokal** | DataStore Preferences (token sesi) & Simpan/Baca Nota Offline (`NOTA_<kode>.txt`) | Selesai |
| 9 | **Notifikasi Real-Time** | Firebase Cloud Messaging (`firebase-messaging` & `firebase-admin`) dengan deep-link ke Detail Pesanan | Selesai |
| 10 | **UI / UX** | 100% Jetpack Compose Material 3 dengan palet warna floral Fleurista | Selesai |

### Rincian 5 Modul CRUDS Penuh

| No | Modul Fitur | Create | Read | Update | Delete | Search |
| :-: | :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | **Kategori Produk** | Tambah kategori (Admin) | Lihat daftar kategori | Ubah kategori (Admin) | Hapus + cek RESTRICT (Admin) | Cari nama/deskripsi |
| 2 | **Katalog Buket & Stok** | Tambah buket & stok (Admin) | Daftar & detail produk | Ubah info/harga/stok (Admin) | Hapus + cek RESTRICT (Admin) | Cari buket & filter kategori |
| 3 | **Transaksi Pre-Order** | Buat pre-order & potong stok | Daftar & detail pesanan | Ubah status (Admin) / jadwal & ucapan Pending (Pelanggan) | Batal/hapus & pulihkan stok | Cari kode nota/produk & filter status |
| 4 | **Profil & Alamat** | Tambah alamat pengiriman | Lihat profil & alamat | Edit profil & alamat | Hapus alamat + cek RESTRICT | Cari label/penerima alamat |
| 5 | **Ulasan & Rating** | Tulis rating 1–5 & komentar | Lihat semua ulasan | Edit ulasan sendiri | Hapus ulasan sendiri / moderasi Admin | Cari komentar/produk & filter bintang |

---

## 4. Progress Mingguan (Weekly Progress — Pertemuan 9 s.d. Pertemuan 16)

Berikut adalah linimasa pengembangan proyek **Fleurista** yang disusun berdasarkan riwayat aktual *git commit* (API & Mobile) serta rencana penyelesaian hingga Pertemuan 16:

### Pertemuan 9 (16 – 22 November 2026) — Selesai
- **Perancangan Awal & Inisialisasi Repositori** (`c9c5a08`, `6bcbb77` pada repo API): Penyusunan draft awal dokumen SRS (`v0.1`), penetapan ruang lingkup proyek UMKM Fleurista, perancangan 6 entitas basis data MySQL (`users`, `categories`, `products`, `addresses`, `orders`, `reviews`), serta inisialisasi struktur repositori dan aturan `.gitignore`.

### Pertemuan 10 (23 – 27 November 2026) — Selesai
- **Skema Basis Data & Seeder MySQL** (`5f0e1ae`, `f2c9fd6`, `70fa17f` pada repo API): Penyusunan SRS `v1.0`, pembuatan skema 6 tabel MySQL berelasi (`schema.sql`) dengan aturan `ON DELETE RESTRICT`, serta data awal kategori, buket, pesanan, dan akun demo terenkripsi `bcryptjs` (`seed.sql`).
- **Setup Backend Express.js & Autentikasi JWT** (`5c192b4`, `ea41d13`, `24de36e`, `0bfed23` pada repo API): Konfigurasi koneksi `mysql2`, middleware verifikasi JWT + otorisasi RBAC (`admin` / `customer`), dan endpoint `register`, `login`, `refresh`, `logout`, serta `profile`.
- **Pondasi Tema & Model Android** (`821f5fb`, `9eb1ac4` pada repo awal): Perancangan palet warna floral Material 3 Fleurista (Rose Pink, Sage Green, Warm Cream) dan model domain 6 entitas utama.

### Pertemuan 11 (28 November – 5 Desember 2026) — Selesai
- **Revisi & Finalisasi SRS `v1.2` (Dikumpulkan 05 Desember 2026)**: Revisi dokumen SRS (`v1.1` → `v1.2` final) sesuai masukan asisten dosen — perbaikan Daftar Isi statis, spesifikasi tech stack Bab 1.1, diagram arsitektur panah bolak-balik + FCM, Sequence Diagram dengan skenario error (`alt`), ERD notasi Chen + Crow's Foot (`fcm_token`), Use Case garis lurus (`<<include>>`/`<<extend>>`), 7 Activity Diagram PlantUML (termasuk alur pasca-pesanan hingga ulasan), serta pemisahan 2 repositori terpisah (Mobile & API).

### Pertemuan 12 (6 – 14 Desember 2026) — Selesai
- **Pemisahan & Penyelesaian Penuh API Backend** (`46aba7a`, `3286f36` pada repo `0042_API_Fleurista`): Pemisahan repo API murni tanpa `README.md`, penambahan kolom `fcm_token` pada tabel `users`, implementasi penuh 5 modul CRUDS (`/categories`, `/products`, `/addresses`, `/orders`, `/reviews`), kontrol stok atomik, integrasi `firebase-admin` FCM, dan pengujian otomatis 32/32 skenario E2E terhadap MySQL.
- **Inisialisasi, Tema & Model Repositori Mobile** (`022e319`, `de139da`, `92549e7`, `a919d6e`, `4f71b23`, `a64e0a9`): Setup proyek Android Jetpack Compose `0042_Fleurista`, konfigurasi dependensi (Retrofit2, OkHttp3, DataStore, Navigation Compose, Coil, Firebase Messaging), izin jaringan & notifikasi AndroidManifest, tema floral Material 3, dan model domain.
- **Lapisan Jaringan, Sesi JWT, Nota Lokal & Layanan FCM** (`064e3d1`, `6a81644`, `b3d5f60`, `4297e73`, `c9866d3`, `9741ec6`, `19bbc70`, `c207620`): Implementasi DTO & kontrak Retrofit, `SessionManager` berbasis DataStore Preferences (tanpa Room), `TokenAuthenticator` auto-refresh JWT saat `401`, `ReceiptFileManager` simpan/baca `NOTA_<kode>.txt`, serta `FleuristaFirebaseMessagingService`.
- **Repository, ViewModel MVVM & Komponen Global** (`e15ea8e`, `6612e6b`, `f37485b`, `0163c1d`, `e995457`, `ff84fc5`, `aee05cb`, `610b0ce`, `cc5b959`, `f09eb01`, `dea680f`, `52587a2`): Implementasi 5 Repository, `AppContainer` + `FleuristaViewModelFactory`, 5 ViewModel berbasis `StateFlow`, dan komponen UI reusable (`SearchInputBar`, `StatusBadge`, `StarRatingRow`, `ConfirmActionDialog`, format Rupiah).
- **Layar Jetpack Compose, Navigasi & Unit Test** (`1cce569`, `672480f`, `aaa031f`, `b13aeca`, `11293fc`, `c18e164`, `b45a115`, `f6e5c4c`, `42ea6c3`): Implementasi seluruh 11 layar Compose (Login, Register, Katalog, Detail Produk, Kategori, Daftar Pesanan, Form Pre-Order, Detail Pesanan + Nota `.txt`, Nota Tersimpan Offline, Ulasan, Profil & Buku Alamat), Navigation Compose + Bottom Bar 4 menu + deep-link notifikasi FCM, unit test, serta verifikasi kompilasi APK (`assembleDebug` & `testDebugUnitTest`).

### Pertemuan 13 (15 Desember 2026) — Selesai
- **Audit Kesesuaian SRS v1.2 & Role-Based UI** (`2977c68`, `840fc6b`): Audit menyeluruh terhadap `SRS-FLEURISTA-v1.2` dan Pedoman Project Akhir, pembatasan pengelolaan Buku Alamat Pengiriman di `ProfileScreen` khusus peran Pelanggan sesuai Use Case B.4, serta pembaruan dokumentasi `README.md`.

### Pertemuan 14 (17 – 22 Desember 2026) — Selesai
- **Penyesuaian Standar Repositori & Penguatan RBAC**: Penyesuaian penamaan repositori mengikuti ketentuan tugas akhir (`0042_Fleurista` untuk Mobile dan `0042_API_Fleurista` untuk API), pembaruan format Weekly Progress berbasis riwayat commit pada `README.md`, serta penguatan validasi hak akses ganda (RBAC) pada endpoint alamat, kategori, produk, pesanan, dan ulasan.

### Pertemuan 15 (23 – 28 Desember 2026) — Selesai
- **Penyempurnaan UI/UX Floral Material 3 & Data Seeder**: Penyempurnaan desain antarmuka bertema floral Fleurista (*Rose Pink / Dusty Mauve*, *Sage Green*, *Warm Cream*) pada layar Login, Register, Katalog 2 kolom + hero banner, Detail Produk, Pesanan, Ulasan, dan Profil; pembaruan `seed.sql` (4 kategori termasuk buket artificial, 6 produk, 4 pesanan, 4 ulasan); serta optimasi pemuatan gambar Coil.

### Pertemuan 16 (29 – 30 Desember 2026) — Selesai
- **Integrasi Firebase FCM, Dokumentasi Kode & Finalisasi SRS v1.2**: Pemasangan konfigurasi Firebase Cloud Messaging (`google-services.json` pada modul Android dan `serviceAccountKey.json` pada Backend yang seluruhnya terlindungi `.gitignore` sesuai `NFR-10`), penambahan komentar kode detail per endpoint dan blok logika di seluruh file Android & Backend, dukungan koneksi otomatis Emulator/HP fisik, serta verifikasi akhir 100% sesuai `SRS-FLEURISTA-v1.2`.
