package com.rewear.reweargui;

import com.rewear.reweargui.controller.*;
import com.rewear.reweargui.model.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/** Pengujian penyimpanan lokal melalui controller tanpa mengubah data pengguna. */
class PenyimpananTest {
    @TempDir Path folder;

    private User buatAkun() throws IOException {
        AuthController auth = new AuthController(folder);
        auth.daftar("Rina", "rina", "contoh123", "contoh123", "081234567890");
        return auth.login("rina", "contoh123");
    }

    private DataBarang data(String nama, String harga) {
        return new DataBarang(nama, "Pakaian", harga, "Baik", "M", "Lokal");
    }

    private BarangController barang() {
        return new BarangController(folder, folder.resolve("foto_barang"));
    }

    private BarangItem buatBarang(User pemilik) throws Exception {
        Path foto = Files.writeString(folder.resolve("contoh.png"), "data uji salinan foto");
        BarangController controller = barang();
        controller.tambahBarang(pemilik.getIdUser(), data("Hoodie", "75000"), foto.toFile());
        return controller.getBarangMilikUser(pemilik.getIdUser()).getFirst();
    }

    @Test void adminDemoTersedia() throws IOException {
        User admin = new AuthController(folder).login("admin", "admin123");
        assertTrue(admin.isAdmin());
        assertTrue(Files.exists(folder.resolve("users.txt")));
    }

    @Test void akunTetapAdaSetelahControllerDibuatUlang() throws IOException {
        User awal = buatAkun();
        User hasil = new AuthController(folder).login("rina", "contoh123");
        assertEquals(awal.getIdUser(), hasil.getIdUser());
        assertFalse(Files.readString(folder.resolve("users.txt")).contains("contoh123"));
        assertFalse(hasil.isAdmin());
    }

    @Test void usernameGandaDitolak() throws IOException {
        buatAkun();
        AuthController auth = new AuthController(folder);
        assertThrows(IllegalArgumentException.class, () ->
            auth.daftar("Nama lain", "RINA", "contoh123", "contoh123", "081234567891"));
    }

    @Test void kataSandiSalahDitolak() throws IOException {
        buatAkun();
        assertThrows(IllegalArgumentException.class, () -> new AuthController(folder).login("rina", "salah"));
    }

    @Test void katalogAwalKosong() throws Exception {
        assertTrue(barang().getSemuaBarang().isEmpty());
        assertTrue(Files.exists(folder.resolve("barang.txt")));
    }

    @Test void barangDanFotoTetapTersimpan() throws Exception {
        User user = buatAkun();
        BarangItem awal = buatBarang(user);
        BarangItem hasil = barang().getSemuaBarang().getFirst();
        assertEquals(awal.getIdBarang(), hasil.getIdBarang());
        assertEquals("Rina", hasil.getNamaPenjual());
        assertEquals("081234567890", hasil.getWhatsappPenjual());
        assertEquals("data uji salinan foto", Files.readString(Path.of(hasil.getFoto())));
    }

    @Test void perubahanBarangDanStatusTersimpan() throws Exception {
        User user = buatAkun();
        BarangItem awal = buatBarang(user);
        BarangController controller = barang();
        controller.updateBarang(awal.getIdBarang(), user.getIdUser(), data("Hoodie 50%\tDiskon", "50000"), awal.getFoto());
        controller.ubahStatusBarang(awal.getIdBarang(), user.getIdUser(), "TERJUAL");
        BarangItem hasil = barang().getSemuaBarang().getFirst();
        assertEquals("Hoodie 50%\tDiskon", hasil.getNama());
        assertEquals(50000, hasil.getHarga(), 0.001);
        assertEquals("TERJUAL", hasil.getStatus());
        assertEquals(1, barang().hitungBarang("TERJUAL"));
    }

    @Test void barangTidakBisaDihapusPenggunaLain() throws Exception {
        User user = buatAkun();
        BarangItem awal = buatBarang(user);
        assertThrows(IllegalStateException.class, () -> barang().hapusBarang(awal.getIdBarang(), 999));
        assertEquals(1, barang().getSemuaBarang().size());
    }

    @Test void penghapusanOlehPemilikTersimpan() throws Exception {
        User user = buatAkun();
        BarangItem awal = buatBarang(user);
        barang().hapusBarang(awal.getIdBarang(), user.getIdUser());
        assertTrue(barang().getSemuaBarang().isEmpty());
    }

    @Test void adminDapatMenghitungDanMenghapusBarang() throws Exception {
        BarangItem awal = buatBarang(buatAkun());
        User admin = new AuthController(folder).login("admin", "admin123");
        AdminController controller = new AdminController(admin, folder);
        assertEquals(2, controller.hitungPengguna());
        assertEquals(1, controller.hitungBarang(null));
        controller.hapusBarang(awal.getIdBarang());
        assertTrue(barang().getSemuaBarang().isEmpty());
    }

    @Test void fileRusakTidakDitimpa() throws IOException {
        Path file = Files.writeString(folder.resolve("users.txt"), "FORMAT SALAH");
        assertThrows(IOException.class, () -> new AuthController(folder).login("admin", "admin123"));
        assertEquals("FORMAT SALAH", Files.readString(file));
    }
}
