# LaundryApplication (JURAGAN KUCEK)

LaundryApplication adalah aplikasi desktop manajemen laundry yang dibangun dengan Java 23, JavaFX 21, dan MySQL. Admin masuk melalui halaman login untuk mengelola data pelanggan, jenis layanan beserta harga per kilo dan estimasi hari, serta transaksi pesanan. Pada form pesanan baru, total harga dan estimasi selesai dihitung otomatis dari berat cucian dan layanan yang dipilih, lalu disimpan ke database `db_laundry`. Aplikasi ini juga memfilter status pesanan, mencetak nota pembayaran serta laporan pendapatan per rentang tanggal dengan JasperReports, dan mendukung ekspor atau impor data CSV.

## Fitur Utama

* Login admin untuk mengakses dashboard manajemen.
* CRUD data pelanggan dan jenis layanan (harga per kilo dan estimasi hari).
* Form transaksi pesanan baru dengan perhitungan total harga dan estimasi selesai otomatis.
* Filter status pesanan (`Antrian`, `Sedang Diproses`, `Siap Diambil`, `Selesai`).
* Cetak nota pembayaran dan laporan pendapatan per rentang tanggal menggunakan JasperReports.
* Ekspor data transaksi dan impor data pelanggan dalam format CSV.

## Teknologi yang Digunakan

* Java 23
* JavaFX 21 dan FXML
* MySQL (JDBC)
* JasperReports 6.20.6
* Gradle (Kotlin DSL)
* Ikonli FontAwesome 5

## Struktur Proyek

```text
src/main/
├── java/com/laundry/laundryapplication/
│   ├── model/
│   │   ├── Layanan.java
│   │   ├── Pelanggan.java
│   │   └── Transaksi.java
│   ├── utils/
│   │   └── DatabaseConnection.java
│   ├── HelloApplication.java
│   ├── LaporanController.java
│   ├── Launcher.java
│   ├── LayananController.java
│   ├── LoginController.java
│   ├── MainController.java
│   ├── NewOrderController.java
│   └── PelangganController.java
└── resources/com/laundry/laundryapplication/
    ├── laporan-pendapatan.jrxml
    ├── laporan-view.fxml
    ├── layanan-view.fxml
    ├── login-view.fxml
    ├── main-view.fxml
    ├── new-order-view.fxml
    ├── nota-pembayaran.jrxml
    ├── pelanggan-view.fxml
    └── styles.css
```

## Cara Menjalankan di Lokal

1. Pastikan **JDK 23** dan **MySQL** sudah terpasang dan berjalan di komputer.
2. Buat database bernama `db_laundry` di MySQL lokal, lalu sesuaikan konfigurasi koneksi pada `src/main/java/com/laundry/laundryapplication/utils/DatabaseConnection.java`.
3. Clone repositori ini lalu masuk ke folder proyek:
   ```bash
   git clone https://github.com/athafaiq91/LaundryApplication.git
   cd LaundryApplication
   ```
4. Jalankan aplikasi melalui Gradle:
   ```bash
   ./gradlew run
   ```
   *(Di Windows PowerShell atau CMD, gunakan `.\gradlew.bat run`)*

## Lisensi

Proyek ini dibuat untuk keperluan pembelajaran dan portofolio.
