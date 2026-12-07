# Catatan UAP PBO Pertemuan 15

## Code Review dan Refactoring

| Temuan | Perubahan |
| --- | --- |
| GUI awal mencampur tampilan, validasi, dan penyimpanan | Pisahkan View, Model dan Controller |
| Penyimpanan bergantung pada server dan koneksi JDBC | Gunakan file TXT lokal melalui UserDAO, BarangDAO, dan FileData |
| Logika pembacaan/penulisan berulang | Extract Method pada FileData dan helper DAO |
| Angka jumlah kolom dan status tersebar | Gunakan konstanta bernama |
| Risiko kehilangan file saat penyimpanan gagal | Tulis ke file sementara sebelum mengganti file utama |
| Input harga dan registrasi perlu diperiksa | Validasi pada Model; Controller menangani hasil dan exception |
| Password tidak boleh ditulis sebagai teks asli | Simpan hash PBKDF2 dengan salt |
| Pengubahan dan penghapusan barang harus sesuai pemilik | Periksa ID barang dan ID pemilik, operasi admin melalui AdminController |
| Koneksi SQL tidak lagi digunakan | Hapus dependency JDBC, kelas koneksi dan file SQL |

Refactoring pada versi ini disertai perubahan media penyimpanan sesuai permintaan. Perubahan media penyimpanan bukan refactoring murni; perilaku fitur utama dipertahankan. Beberapa method pembentukan layout JavaFX masih panjang karena mempertahankan tampilan sebelumnya. Code review di sini merupakan pemeriksaan internal kode, bukan review formal oleh anggota tim.

## Debugging di NetBeans

1. Buka AuthController.java, pasang breakpoint pada baris pemanggilan `dao.registerUser(...)` atau `dao.loginUser(...)`.
2. Jalankan Debug Project, lakukan registrasi atau login, lalu periksa Variables. Gunakan Step Into (F7) untuk masuk ke DAO dan Step Over (F8) untuk melanjutkan. Jangan menampilkan password pribadi pada screenshot.
3. Buka BarangController.java dan pasang breakpoint pada `dao.tambahBarang(...)`. Masukkan data barang valid. Periksa idUser, data, dan tujuan foto. Gunakan Step Into untuk melihat proses penyimpanan.
4. Buka Validasi.java, pasang breakpoint pada method harga. Coba harga negatif atau nol dan amati exception yang ditangani aplikasi.
5. Uji edit, status terjual, hapus barang, logout, lalu buka lagi aplikasi untuk memeriksa data tersimpan. Uji admin melalui akun demo.

Langkah di atas merupakan panduan untuk melakukan debugging IDE secara nyata; sesi debugger GUI belum dijalankan pada lingkungan pemeriksaan.

## Pengujian

- Model, DAO, dan Controller berhasil dikompilasi menggunakan javac 21.
- 22 pemeriksaan Java langsung berhasil: admin demo, registrasi dan persistensi akun, hash password, username ganda, password salah, katalog awal, barang dan pemilik, salinan foto, WhatsApp, pencarian, perubahan data dengan karakter khusus, status, pembatasan edit/hapus, statistik admin, hak akses admin, hapus admin/pemilik, harga nol/NaN, dan file rusak.
- 35 method JUnit 5 disertakan, tetapi runner JUnit dan JavaFX belum tersedia pada lingkungan pemeriksaan. Jalankan `mvn clean test` dan `mvn javafx:run` sebelum mengumpulkan. Tidak ada klaim bahwa hasil JUnit sudah Passed.

## Screenshot pengumpulan

1. Tampilan login dan registrasi.
2. Marketplace setelah menambahkan barang.
3. Form jual barang dan halaman Barang Saya.
4. Alert validasi, edit barang dan status terjual.
5. Dashboard admin dan data barang/pengguna.
6. Hasil Test pada IDE yang menunjukkan seluruh pengujian Passed.
7. Opsional sebagai bukti tambahan: folder MVC dan file TXT (hindari menampilkan hash/password), serta breakpoint dan panel Variables.

Push source code, folder test, dan README.md ke repository GitHub public. Jangan ikut mengunggah data akun nyata. Sesuai modul Pertemuan 15, lampirkan link repo, screenshot aplikasi, dan hasil pengujian melalui GForm.
