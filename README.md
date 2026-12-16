# Aplikasi Pemesanan Makanan Restoran (Pelayan) — Android REST API

Aplikasi Android berbasis **Kotlin** dan **Jetpack Compose** untuk membantu pelayan restoran melihat daftar menu aktif, mencatat pesanan meja secara idempoten, memantau riwayat serta rincian pesanan, memperbarui status pesanan, dan menampilkan statistik pesanan harian berdasarkan tanggal pilihan (zona waktu WIB / `Asia/Jakarta`) melalui integrasi **REST API Restoran**.

---

## Daftar Isi
1. [Fitur Utama](#1-fitur-utama)
2. [Perangkat & Teknologi Pengembangan](#2-perangkat--teknologi-pengembangan)
3. [Struktur Proyek](#3-struktur-proyek)
4. [Langkah Menjalankan Aplikasi](#4-langkah-menjalankan-aplikasi)
5. [Cara Memasukkan Akun Uji & Konfigurasi Alamat API](#5-cara-memasukkan-akun-uji--konfigurasi-alamat-api)
6. [Kontrak REST API & Penanganan Respons Gagal](#6-kontrak-rest-api--penanganan-respons-gagal)
7. [Mekanisme Penentuan Tanggal & Perhitungan Statistik Harian](#7-mekanisme-penentuan-tanggal--perhitungan-statistik-harian)
8. [Skenario Pengujian](#8-skenario-pengujian)

---

## 1. Fitur Utama

Aplikasi mencakup seluruh layar dan alur wajib sesuai panduan tugas akhir:

| Layar / Tab | Fungsi & Implementasi |
| :--- | :--- |
| **Login (`Restoran — Pelayan`)** | Memasukkan username dan kata sandi **Basic Auth** saat aplikasi berjalan untuk mengakses alamat API dosen (`http://203.194.114.244/api_restoran/`), lalu memverifikasi kredensial melalui `GET menu.php`. |
| **Menu** | Menampilkan kode, nama, dan harga makanan aktif dalam format Rupiah (`Rp...`), tombol tambah/kurangi porsi langsung ke keranjang pesanan, tombol **Muat Ulang**, serta mempertahankan tampilan data menu terakhir jika pemuatan ulang gagal. |
| **Pesanan Baru** | Memilih menu (`1–50` jenis makanan), menggabungkan porsi dengan `kode_makanan` yang sama secara otomatis, memvalidasi nomor meja (`1–999`) dan total porsi per item (`1–999`), serta mengirim `POST pesanan.php` dengan `Idempotency-Key` (UUID). Menyediakan pencegah klik ganda, pemulihan aman saat koneksi terputus, dan tombol **Ulangi POST Kunci Sama (Uji Idempotensi 200)**. |
| **Riwayat & Detail** | Menampilkan hingga 50 pesanan terbaru (`GET pesanan.php`), pemuatan halaman berikutnya dengan kursor `sebelum_berikutnya` tanpa duplikasi ID, serta rincian pesanan (`GET pesanan.php?id=...`) berisi daftar item, harga satuan, subtotal, total, waktu pembuatan (WIB), dan aksi perubahan status. |
| **Update Status** | Mencari pesanan berdasarkan ID bilangan bulat positif dan memperbarui status melalui `PATCH pesanan.php?id=...` sesuai aturan transisi (`baru` → `diproses` / `dibatalkan`, `diproses` → `selesai`). |
| **Statistik Harian** | Memilih tanggal laporan melalui pemilih tanggal (*Date Picker*) dan menampilkan total pesanan, rincian jumlah per status (`baru`, `diproses`, `selesai`, `dibatalkan`), serta total nilai Rupiah dari pesanan berstatus `selesai`. |

---

## 2. Perangkat & Teknologi Pengembangan

- **IDE**: Android Studio (mendukung Android Gradle Plugin `9.5.3`)
- **Bahasa**: Kotlin `2.2.10` (kompatibilitas Java `11`)
- **SDK Android**: `minSdk = 26` (Android 8.0 Oreo), `targetSdk = 37`, `compileSdk = 37`
- **Antarmuka Pengguna (UI)**: Jetpack Compose + Material 3 (`Compose BOM 2026.02.01`)
- **Arsitektur**: Single-Activity (`MainActivity`) + MVVM (`RestoranViewModel` dengan `StateFlow<RestoranUiState>`) & Kotlin Coroutines (`suspend` functions)
- **Klien HTTP & Serialisasi**:
  - `Retrofit 2.11.0` + `GsonConverterFactory`
  - `OkHttp 4.12.0` (Interceptor header `Authorization: Basic ...` dan `Accept: application/json`)
- **Pengujian**: JUnit 4 (`ExampleUnitTest`)

---

## 3. Struktur Proyek

```text
app/src/
├── main/
│   ├── AndroidManifest.xml                  # Izin INTERNET & usesCleartextTraffic="false"
│   └── java/com/kuliah/app/
│       ├── MainActivity.kt                  # Entry point Activity (Jetpack Compose)
│       ├── data/
│       │   ├── ApiConfig.kt                 # Konfigurasi terpusat BASE_URL & AuthSession (in-memory)
│       │   ├── ApiModels.kt                 # DTO request & response JSON REST API
│       │   ├── ErrorMapper.kt               # Pemetaan pesan galat HTTP (400..599) & masalah jaringan
│       │   └── RestoranApi.kt               # Interface Retrofit (GET, POST, PATCH) & OkHttp Basic Auth
│       └── ui/
│           ├── RestoranViewModel.kt         # ViewModel, UI State, validasi pesanan, & agregasi statistik WIB
│           ├── RestoranScreens.kt           # Layar Login, Menu, Pesanan Baru, Riwayat/Detail, Update Status, Statistik
│           └── theme/                       # Konfigurasi tema Material 3
├── debug/
│   ├── AndroidManifest.xml                  # Mengaktifkan networkSecurityConfig khusus build debug
│   └── res/xml/network_security_config.xml  # Pengecualian HTTP cleartext untuk 203.194.114.244 & localhost
└── test/java/com/kuliah/app/
    └── ExampleUnitTest.kt                   # Unit test konfigurasi URL, validasi, format Rupiah, & statistik WIB
```

---

## 4. Langkah Menjalankan Aplikasi

### Prasyarat
1. **Android Studio** terbaru yang mendukung **AGP 9.5.3** dan **Android SDK 37**.
2. **JDK 11** atau lebih baru.
3. **Emulator Android** atau **Perangkat Android fisik** (minimal Android 8.0 / API 26) yang terhubung ke internet agar dapat mengakses server API praktikum (`http://203.194.114.244/api_restoran/`).

### Menjalankan melalui Android Studio
1. Buka **Android Studio**, pilih **Open**, lalu arahkan ke direktori proyek ini.
2. Tunggu proses **Gradle Sync** hingga selesai.
3. Pastikan **Build Variant** yang aktif adalah **`debug`**:
   - Buka menu **Build > Select Build Variant...**, lalu pastikan modul `:app` berada pada varian **`debug`**.
   - *Catatan Keamanan Jaringan*: Sesuai panduan, komunikasi HTTP *cleartext* ke `203.194.114.244` hanya diizinkan pada varian **`debug`** melalui `app/src/debug/res/xml/network_security_config.xml`. Pada varian **`release`**, *cleartext traffic* dinonaktifkan sehingga hanya menerima `https://`.
4. Pilih perangkat tujuan (Emulator atau Perangkat Android), lalu klik tombol **Run 'app'** (`Shift + F10`).

### Membangun APK Debug melalui Terminal (Opsional)
Jalankan perintah berikut dari direktori akar proyek:

- **Windows (PowerShell / CMD)**:
  ```powershell
  .\gradlew.bat assembleDebug
  ```
- **Linux / macOS**:
  ```bash
  ./gradlew assembleDebug
  ```
Berkas APK akan dihasilkan di `app/build/outputs/apk/debug/app-debug.apk`.

---

## 5. Cara Memasukkan Akun Uji & Konfigurasi Alamat API

1. Saat aplikasi pertama kali dijalankan, layar **Login (`Restoran — Pelayan`)** akan ditampilkan.
2. **Konfigurasi Alamat API Terpusat**:
   - Alamat dasar API dosen (`http://203.194.114.244/api_restoran/`) sudah ditetapkan (*hardcoded*) secara terpusat pada konstanta `ApiConfig.BASE_URL` di `app/src/main/java/com/kuliah/app/data/ApiConfig.kt`, sehingga pengguna tidak perlu mengetikkan alamat server di layar masuk.
   - Jika suatu saat alamat server berubah, cukup ubah satu konstanta `BASE_URL` tersebut di `ApiConfig.kt`.
3. Masukkan **Username Basic Auth** dan **Kata Sandi** menggunakan akun uji yang diberikan oleh dosen.
4. Tekan tombol **Masuk**:
   - Aplikasi akan mengirim permintaan `GET menu.php` menggunakan header `Authorization: Basic ...`.
   - Jika kredensial valid (`HTTP 200`), aplikasi langsung masuk ke layar utama (**Menu**).
   - Jika kredensial salah (`HTTP 401`) atau koneksi terputus, pesan galat yang jelas beserta tombol **Coba Lagi** akan ditampilkan.
5. **Keamanan Kredensial**:
   - Kata sandi **tidak pernah** disimpan di dalam kode sumber, repositori, penyimpanan permanen (*SharedPreferences*/berkas), APK, maupun Logcat.
   - Kredensial hanya disimpan di memori (RAM) selama sesi aktif (`AuthSession`), input kata sandi di UI segera dikosongkan setelah login berhasil, dan `AuthSession.toString()` menyensor kata sandi menjadi `***`.
   - Tekan tombol **Keluar** di bilah atas kapan saja untuk menghapus sesi beserta kredensial dari memori.

---

## 6. Kontrak REST API & Penanganan Respons Gagal

### Endpoint yang Digunakan
Seluruh jalur pada `RestoranApi` didefinisikan secara relatif tanpa `/` di awal agar subdirektori `api_restoran/` pada alamat dasar tetap dipertahankan oleh Retrofit:

| Metode | Jalur Relatif | Header / Parameter Khusus | Fungsi |
| :--- | :--- | :--- | :--- |
| `GET` | `menu.php` | Basic Auth | Mengambil daftar menu makanan aktif (`200`). |
| `POST` | `pesanan.php` | Basic Auth, `Content-Type: application/json`, `Idempotency-Key: <UUID>` | Membuat pesanan baru (`201`) atau pengulangan idempoten (`200`). |
| `GET` | `pesanan.php` | Basic Auth, query opsional `sebelum=<kursor>` | Mengambil hingga 50 pesanan terbaru & kursor `sebelum_berikutnya` (`200`). |
| `GET` | `pesanan.php?id={id}` | Basic Auth | Mengambil rincian item, subtotal, total, dan status pesanan (`200`). |
| `PATCH` | `pesanan.php?id={id}` | Basic Auth, `Content-Type: application/json` | Memperbarui status pesanan (`{"status":"..."}`) (`200`). |

### Pemetaan Respons Gagal (`ErrorMapper`)
- **`400`**: Menampilkan peringatan format permintaan tidak valid (disertai `pesan` server bila ada).
- **`401`**: Menampilkan pesan kegagalan autentikasi agar memeriksa username dan kata sandi akun uji.
- **`404`**: Menampilkan pesan data/jalur API tidak ditemukan agar memeriksa ID pesanan atau alamat API.
- **`409`**: Menampilkan pesan konflik transisi status pesanan atau konflik `Idempotency-Key`.
- **`415`**: Menampilkan peringatan ketidakcocokan `Content-Type` (`application/json`).
- **`422`**: Menampilkan pesan validasi langsung dari field `pesan` milik server jika tersedia.
- **`500..599`**: Menampilkan pesan gangguan server kepada pengguna dan mencatat waktu (`Instant`) serta nama endpoint ke `Log.e("RestoranApi", ...)` **tanpa** menyertakan kredensial atau header `Authorization`.
- **Gangguan Jaringan (`IOException`)**: Menampilkan informasi koneksi terputus dengan tombol **Coba Lagi**.

---

## 7. Mekanisme Penentuan Tanggal & Perhitungan Statistik Harian

Fitur pada tab **Statistik** diimplementasikan di `RestoranViewModel.loadDailyStats()` dan `RestoranLogic.aggregateDailyStats()` dengan alur berikut:

1. **Zona Waktu Pengelompokan**: Menggunakan **WIB (`Asia/Jakarta`)**. Setiap timestamp `dibuat_pada` dari server (format ISO-8601 UTC, contoh `2026-12-14T18:30:00Z`) dikonversi terlebih dahulu ke zona `Asia/Jakarta` (`2026-12-15 01:30:00 WIB`) sebelum diambil tanggal lokalnya (`LocalDate`).
2. **Pengambilan Seluruh Halaman**: Aplikasi memanggil `GET pesanan.php` secara berulang mengikuti kursor `sebelum_berikutnya` hingga bernilai `null`/kosong (disertai deteksi kursor berulang).
3. **Pencegahan Data Parsial**: Apabila salah satu pemanggilan halaman daftar atau pengambilan detail gagal, perhitungan dibatalkan dan pesan galat beserta tombol **Coba Lagi** ditampilkan agar hasil parsial tidak dianggap lengkap.
4. **Deduplikasi ID**: Seluruh pesanan disaring unik berdasarkan `id` sehingga setiap ID pesanan dihitung tepat satu kali.
5. **Perhitungan Rincian & Nilai Selesai**:
   - Pesanan unik yang tanggal pembuatannya (dalam WIB) cocok dengan tanggal pilihan dikelompokkan berdasarkan status: `baru`, `diproses`, `selesai`, dan `dibatalkan`.
   - Khusus untuk pesanan pada tanggal terpilih yang berstatus **`selesai`**, aplikasi mengambil `GET pesanan.php?id={id}` untuk memperoleh dan menjumlahkan `total_rupiah` sebagai **Nilai Pesanan Selesai**.
   - Jika semua halaman berhasil dimuat tetapi tanggal pilihan tidak memiliki pesanan, aplikasi menampilkan jumlah **`0`** dan nilai **`Rp0`**.

---

## 8. Skenario Pengujian

### Menjalankan Unit Test Otomatis
Untuk memverifikasi konfigurasi alamat dasar API, penyensoran sesi, penggabungan & batas validasi pesanan (`1–999` meja/porsi, `1–50` jenis item), aturan transisi status, pemetaan kode galat HTTP, format Rupiah, dan perhitungan statistik harian lintas zona waktu UTC → WIB:

```powershell
.\gradlew.bat testDebugUnitTest
```

### Daftar Periksa Skenario Uji Aplikasi (Manual / Emulator)
1. **Memuat Menu**: Login dengan akun uji, pastikan daftar menu aktif tampil beserta harga dalam format Rupiah (`Rp...`).
2. **Membuat Pesanan**: Tambahkan item menu di tab **Menu** atau **Pesanan Baru**, isi nomor meja (`1–999`), lalu tekan **Kirim Pesanan** → respons menampilkan `HTTP 201`, ID pesanan, status `baru`, dan total Rupiah.
3. **Mengulang POST (Idempotensi)**: Setelah pesanan berhasil dibuat, tekan tombol **Ulangi POST Kunci Sama (Uji Idempotensi 200)** pada kartu respons → server mengembalikan `HTTP 200` dengan ID pesanan yang sama tanpa menggandakan transaksi.
4. **Riwayat & Detail**: Buka tab **Riwayat**, ketuk salah satu pesanan untuk memastikan rincian sesuai ID, dan tekan **Muat Halaman Berikutnya** (jika tersedia) untuk memastikan daftar bertambah tanpa ID ganda.
5. **Mengubah Status**: Pada dua pesanan uji berbeda (melalui detail riwayat atau tab **Update Status**), uji alur `baru` → `diproses` → `selesai` serta `baru` → `dibatalkan`.
6. **Validasi Masukan**: Coba kirim pesanan dengan nomor meja `0` atau `1000`, atau total porsi di luar `1–999` → aplikasi menolak pengiriman sebelum request dikirim ke server.
7. **Penanganan Kegagalan**: Uji login dengan kata sandi salah (tampil pesan autentikasi `401`) dan matikan jaringan perangkat sementara (tampil pesan koneksi terputus beserta opsi **Coba Lagi**).
8. **Statistik Harian**: Pada tab **Statistik**, uji pada satu tanggal yang memiliki transaksi dan satu tanggal kosong (`0` pesanan, `Rp0`), lalu cocokkan rincian status dan nilai pesanan selesai.
