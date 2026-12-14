# Fleurista : Aplikasi Katalog & Pre-Order Buket dan Gift Box UMKM

- **Nama Mahasiswa:** Nurul Najat Mony
- **NIM:** `20240140042`
- **Dosen Pengampu:** Haris Setyawan, S.T., M.Eng.
- **Asisten Dosen:** Gibran Fathoni Belva
- **Tema:** UMKM
- **Dokumen Acuan:** `SRS-FLEURISTA-v1.2` (`Fleurista_SRS_0042`)

## Deskripsi Aplikasi
**Fleurista** adalah aplikasi mobile Android berbasis **Kotlin** dan **Jetpack Compose (Material Design 3)** dengan arsitektur **MVVM (`ViewModel` + `StateFlow`)** dan navigasi **Navigation Compose** untuk membantu UMKM bunga dan hadiah dalam mengelola katalog buket, *gift box*, serta pemesanan *pre-order*.

Kode sumber proyek dipisahkan menjadi **dua repositori terpisah**:
1. **Repositori Backend (`0042_Fleurista`)**: REST API Express.js di atas runtime Node.js, autentikasi JWT (`bcryptjs`), basis data relasional MySQL (`fleurista_db`, 6 tabel), dan `firebase-admin` untuk notifikasi push real-time.
2. **Repositori Android / Frontend (repositori ini)**: Aplikasi Kotlin + Jetpack Compose yang berkomunikasi melalui Retrofit2 + OkHttp3 + Gson, menyimpan token sesi pada DataStore Preferences (tanpa Room Database), menyimpan & membaca nota lokal `.txt`, serta menerima notifikasi real-time melalui Firebase Cloud Messaging (`firebase-messaging`).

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
| 9 | **Notifikasi Real-Time** | Firebase Cloud Messaging (`firebase-messaging` & `firebase-admin`) dengan deep-link ke Detail Pesanan | Selesai |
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

| Minggu | Pertemuan | Pembaruan Progres | Status |
| :---: | :---: | :--- | :---: |
| **Minggu 1** | **Pertemuan 9** | Penyusunan SRS final (`SRS-FLEURISTA-v1.2`), perancangan 6 entitas MySQL, 5 modul CRUDS, dan pemisahan repositori backend & Android | Selesai |
| **Minggu 2** | **Pertemuan 10** | Inisialisasi proyek Android Jetpack Compose, tema Material 3 floral, model domain 6 entitas, dan konfigurasi dependensi Retrofit/DataStore/Navigation/Coil/FCM | Selesai |
| **Minggu 3** | **Pertemuan 11** | Implementasi DataStore `SessionManager`, JWT Interceptor & Auto-Refresh `TokenAuthenticator`, layanan FCM, serta layar & ViewModel Login/Register | Selesai |
| **Minggu 4** | **Pertemuan 12** | Implementasi CRUDS 1 (Kategori Produk) dan CRUDS 2 (Katalog Buket, Detail Produk, pencarian, dan filter kategori) | Selesai |
| **Minggu 5** | **Pertemuan 13** | Implementasi CRUDS 4 (Profil & Buku Alamat Pengiriman) dan CRUDS 3 (Transaksi Pre-Order, kontrol stok, dan pembaruan status) | Selesai |
| **Minggu 6** | **Pertemuan 14** | Implementasi CRUDS 5 (Ulasan & Rating Produk pasca-pesanan) serta fitur Simpan & Baca Nota Pesanan Lokal (`.txt`) secara offline | Selesai |
| **Minggu 7** | **Pertemuan 15** | Integrasi Navigation Compose, 4 menu Bottom Bar, deep-link notifikasi FCM ke Detail Pesanan, dialog konfirmasi, dan pengujian unit | Selesai |
| **Minggu 8** | **Pertemuan 16** | Finalisasi dokumentasi `README.md`, verifikasi keselarasan 100% aplikasi terhadap `SRS-FLEURISTA-v1.2`, dan verifikasi build APK | Selesai |
