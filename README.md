# ReWear GUI

ReWear adalah aplikasi desktop JavaFX untuk menawarkan barang preloved. Pengguna dapat membuat akun, melihat katalog, mencari barang, menghubungi penjual melalui WhatsApp, menjual barang, mengedit data, menghapus barang sendiri, dan mengubah status barang. Admin dapat melihat statistik, data pengguna, dan menghapus barang dari katalog.

## Persyaratan

- JDK 21
- NetBeans dengan dukungan Maven (atau Maven di terminal)
- Internet untuk mengunduh dependensi Maven pada build pertama

Tidak membutuhkan server database, MySQL, XAMPP, Laragon, maupun import SQL.

## Menjalankan aplikasi

1. Ekstrak ZIP, lalu buka NetBeans.
2. Pilih File > Open Project dan pilih folder yang memuat `pom.xml`.
3. Pastikan menggunakan JDK 21. Klik kanan project > Clean and Build.
4. Klik Run Project. Alternatif terminal dari folder project: `mvn javafx:run`.
5. Daftar akun pengguna baru melalui halaman registrasi, lalu login.

Akun admin demo otomatis tersedia ketika `data/users.txt` belum ada:

- Username: `admin`
- Password: `admin123`

Akun ini hanya untuk demonstrasi tugas lokal, bukan untuk penggunaan produksi. Jangan gunakan password pribadi pada aplikasi demo ini.

## Penyimpanan lokal

Folder `data` dibuat otomatis ketika dibutuhkan. `users.txt` menyimpan akun beserta hash password, sementara `barang.txt` menyimpan data barang dan ID pemilik. Keduanya berupa teks UTF-8 dengan header versi dan pemisah tab. Karakter tab, baris baru, dan persen di dalam nilai disandikan agar format tetap konsisten. Foto yang diunggah disalin ke folder `foto_barang`.

Jalankan aplikasi dari folder project yang sama agar data dan foto ditemukan. Data tetap ada setelah aplikasi ditutup. Jangan menghapus folder `data` dan `foto_barang` bila ingin mempertahankan data. Gunakan satu instance aplikasi pada satu waktu; penyimpanan ini dibuat untuk aplikasi desktop lokal, bukan akses bersama melalui jaringan.

Data MySQL lama tidak ikut dimigrasikan karena arsip project tidak berisi data akun atau katalog dari database lama. Katalog awal kosong sampai pengguna menambahkan barang. Foto asli yang sudah ada pada arsip tetap disertakan. Folder data runtime diabaikan Git agar data akun pribadi tidak ikut terunggah; aplikasi baru tetap bisa membuat file sendiri.

## Struktur MVC

```
src/main/java/com/rewear/reweargui/
    ReWearGUI.java           # Entry point JavaFX
    model/                  # User, BarangItem, DataBarang, Validasi
        penyimpanan/        # FileData, UserDAO, BarangDAO, PasswordUtil
    view/                   # Halaman JavaFX
    controller/             # AuthController, BarangController, AdminController
src/test/java/com/rewear/reweargui/
    ValidasiTest.java
    ControllerTest.java
    PenyimpananTest.java
```

Model menangani data, validasi, penyimpanan dan hash password. View menangani komponen JavaFX dan menampilkan hasil. Controller menghubungkan event pengguna dengan Model.

Contoh alur: form registrasi → AuthController → Validasi dan UserDAO → users.txt → View menampilkan hasil. Penambahan barang mengikuti alur FormBarangView → BarangController → DataBarang dan BarangDAO → barang.txt.

## Pengujian JUnit 5

Klik kanan project > Test di NetBeans, atau jalankan `mvn clean test`.

Terdapat 35 method pengujian: 12 pada ValidasiTest, 12 pada ControllerTest, dan 11 pada PenyimpananTest. Pengujian meliputi skenario normal, batas, exception, data yang bertahan setelah controller dibuat ulang, akses admin, dan file rusak. Pengujian penyimpanan menggunakan folder sementara (@TempDir), sehingga tidak mengubah data aplikasi.

Target: 35 tests, 0 failures, 0 errors. Hasil asli dapat dilihat di IDE atau `target/surefire-reports/` setelah pengujian dijalankan.

## Catatan UAP

Lihat `CATATAN_UAP.md` untuk catatan code review, refactoring, langkah debugging, dan screenshot pengumpulan. Model dan Controller berhasil dikompilasi dengan Java 21, dan 22 pemeriksaan logika langsung berhasil. Build JavaFX dan eksekusi JUnit belum diverifikasi karena Maven/JavaFX/JUnit tidak tersedia pada lingkungan pemeriksaan.
