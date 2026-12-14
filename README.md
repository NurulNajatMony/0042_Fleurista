# Fleurista : Aplikasi Katalog & Pre-Order Buket dan Gift Box UMKM

- **Nama Mahasiswa:** Nurul Najat Mony
- **NIM:** `20240140042`
- **Dosen Pengampu:** Haris Setyawan, S.T., M.Eng.
- **Instruktur Dosen:** Pascal.p.p
- **Asisten Dosen:** Gibran Fathoni Belva
- **Tema:** UMKM
- **Dokumen Acuan:** `SRS-FLEURISTA-v1.2` (`Fleurista_SRS_0042`)

## Deskripsi Aplikasi
**Fleurista** adalah aplikasi mobile Android berbasis **Kotlin** dan **Jetpack Compose (Material Design 3)** dengan arsitektur **MVVM (`ViewModel` + `StateFlow`)** dan navigasi **Navigation Compose** untuk membantu UMKM bunga dan hadiah dalam mengelola katalog buket, *gift box*, serta pemesanan *pre-order*.

Kode sumber proyek dipisahkan menjadi **dua repositori terpisah**:
1. **Repositori Backend (`0042_Fleurista_Backend`)**: REST API Express.js di atas runtime Node.js, autentikasi JWT (`bcryptjs`), basis data relasional MySQL (`fleurista_db`, 6 tabel), dan `firebase-admin` untuk notifikasi push real-time.
2. **Repositori Android / Frontend (`0042_Fleurista`)**: Aplikasi Kotlin + Jetpack Compose yang berkomunikasi melalui Retrofit2 + OkHttp3 + Gson, menyimpan token sesi pada DataStore Preferences (tanpa Room Database), menyimpan & membaca nota lokal `.txt`, serta menerima notifikasi real-time melalui Firebase Cloud Messaging (`firebase-messaging`).

---

## Konfigurasi Endpoint Backend & Akun Demo

- **Base URL Default (Emulator Android):** `http://10.0.2.2:3000/api/` (diatur pada `BuildConfig.BASE_URL` di `app/build.gradle.kts`; sesuaikan ke IP Wi-Fi laptop jika menggunakan perangkat fisik).
- **Akun Demo Admin Toko:** `admin@fleurista.id` / `123456`
- **Akun Demo Pelanggan:** `pelanggan@fleurista.id` / `123456`

### Aktivasi Notifikasi Real-time (Firebase Cloud Messaging)
1. Buat proyek di [Firebase Console](https://console.firebase.google.com/) dan tambahkan aplikasi Android dengan package name `com.example.a0042_fleurista`.
2. Unduh `google-services.json` lalu letakkan pada folder `app/google-services.json` (plugin Google Services akan otomatis aktif saat build).
3. Pada repositori Backend, unduh kredensial Service Account JSON dari **Project Settings > Service Accounts**, simpan sebagai `serviceAccountKey.json` di root backend (tidak diunggah ke GitHub sesuai `NFR-10`).

---

## Pemenuhan Persyaratan Fitur Aplikasi (SRS v1.2)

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
| 9 | **Notifikasi Real-Time** | Firebase Cloud Messaging (`firebase-messaging` & `firebase-admin`) dengan deep-link ke Detail Pesanan | Siap Uji (Menunggu Kredensial Firebase) |
| 10 | **UI / UX** | 100% Jetpack Compose Material 3 dengan palet warna floral Fleurista | Selesai |

---

## Rincian 5 Modul CRUDS Penuh

| No | Modul Fitur | Create | Read | Update | Delete | Search |
| :-: | :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | **Kategori Produk** | Tambah kategori (Admin) | Lihat daftar kategori | Ubah kategori (Admin) | Hapus + cek RESTRICT (Admin) | Cari nama/deskripsi |
| 2 | **Katalog Buket & Stok** | Tambah buket & stok (Admin) | Daftar & detail produk | Ubah info/harga/stok (Admin) | Hapus + cek RESTRICT (Admin) | Cari buket & filter kategori |
| 3 | **Transaksi Pre-Order** | Buat pre-order & potong stok | Daftar & detail pesanan | Ubah status (Admin) / jadwal & ucapan Pending (Pelanggan) | Batal/hapus & pulihkan stok | Cari kode nota/produk & filter status |
| 4 | **Profil & Alamat** | Tambah alamat pengiriman | Lihat profil & alamat | Edit profil & alamat | Hapus alamat + cek RESTRICT | Cari label/penerima alamat |
| 5 | **Ulasan & Rating** | Tulis rating 1–5 & komentar | Lihat semua ulasan | Edit ulasan sendiri | Hapus ulasan sendiri / moderasi Admin | Cari komentar/produk & filter bintang |

---

## Laporan Progres Mingguan (Pertemuan 9 – Pertemuan 16)

| Pertemuan | Tanggal | Pembaruan Progres (Aktual & Rencana) | Status |
| :--- | :--- | :--- | :--- |
| **Pertemuan 9** | 16 Nov 2026 | Penyusunan draft awal SRS (`v0.1`), penetapan ruang lingkup proyek UMKM Fleurista, perancangan 6 entitas MySQL, dan inisialisasi repositori awal. | Selesai |
| **Pertemuan 10** | 23–26 Nov 2026 | Penyusunan SRS `v1.0` (5 modul CRUDS & kamus data MySQL), pembuatan `schema.sql` & `seed.sql`, implementasi awal Backend Express.js + JWT Auth (`register`, `login`, `refresh`, `logout`), tema Material 3 floral, dan model 6 entitas di Android. | Selesai |
| **Pertemuan 11** | 28 Nov – 05 Des 2026 | Revisi SRS `v1.1` (28 Nov) hingga pengumpulan **SRS Final `v1.2` (05 Desember 2026)** sesuai masukan asisten dosen: pembaruan Daftar Isi statis, tech stack Bab 1.1, arsitektur + FCM, skenario error Sequence Diagram, ERD Chen + Crow's Foot (`fcm_token`), Use Case lurus, 7 Activity Diagram PlantUML (termasuk alur pasca-pesanan hingga ulasan), serta penetapan 2 repositori terpisah. | Selesai |
| **Pertemuan 12** | 06–14 Des 2026 | Pemisahan proyek menjadi 2 repositori (`0042_Fleurista_Backend` untuk VS Code & `0042_Fleurista` untuk Android Studio), penyelesaian seluruh Backend REST API (5 modul CRUDS penuh, `fcm_token`, `firebase-admin`, teruji 32/32 tes ke MySQL), serta implementasi aplikasi Android Kotlin + Jetpack Compose (Retrofit2 + JWT Auto-Refresh, DataStore, 5 modul CRUDS, Nota Lokal `.txt`, FCM service, unit test, build APK lulus). | Selesai |
| **Pertemuan 13** | 15 Des 2026 | Audit keselarasan kode terhadap `SRS-FLEURISTA-v1.2` & Pedoman Project Akhir, penyesuaian Role-Based UI halaman Profil (Buku Alamat khusus Pelanggan sesuai Use Case B.4), dan sinkronisasi repositori `0042_Fleurista_Backend` serta `0042_Fleurista`. | Selesai |
| **Pertemuan 14** | Rencana | Pemasangan file kredensial Firebase (`google-services.json` & `serviceAccountKey.json`) dan pengujian notifikasi push real-time FCM pada Emulator/perangkat Android. | Dalam Proses |
| **Pertemuan 15** | Rencana | Pengujian menyeluruh (*end-to-end*) seluruh skenario Admin & Pelanggan, pengujian skenario error & baca nota `.txt` offline, penyempurnaan UI/UX, serta penambahan screenshot demo pada `README.md`. | Direncanakan |
| **Pertemuan 16** | Rencana | Pengecekan akhir kesesuaian aplikasi dengan `SRS-FLEURISTA-v1.2`, finalisasi `README.md`, build APK final, dan persiapan presentasi serta wawancara teknis. | Direncanakan |
