package com.rewear.reweargui;

import com.rewear.reweargui.model.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pengujian aturan input formulir ReWear. */
class ValidasiTest {
    @Test void hargaNormal() {
        String input = "75000";
        double hasil = Validasi.harga(input);
        assertEquals(75000.0, hasil, 0.001);
    }
    @Test void hargaPositifKecil() { assertEquals(0.01, Validasi.harga("0.01"), 0.0001); }
    @Test void hargaNolDitolak() { assertThrows(IllegalArgumentException.class, () -> Validasi.harga("0")); }
    @Test void hargaNegatifDitolak() { assertThrows(IllegalArgumentException.class, () -> Validasi.harga("-100")); }
    @Test void hargaBukanAngkaDitolak() { assertThrows(IllegalArgumentException.class, () -> Validasi.harga("abc")); }
    @Test void hargaTakTerbatasDitolak() {
        assertThrows(IllegalArgumentException.class, () -> Validasi.harga("NaN"));
        assertThrows(IllegalArgumentException.class, () -> Validasi.harga("Infinity"));
    }
    @Test void registrasiBatasMinimumValid() {
        assertDoesNotThrow(() -> Validasi.registrasi("Rina", "rina", "12345678", "12345678", "0812345678"));
    }
    @Test void usernameTerlaluPendek() {
        assertThrows(IllegalArgumentException.class, () -> Validasi.registrasi("Rina", "rin", "12345678", "12345678", "0812345678"));
    }
    @Test void passwordTidakCocok() {
        assertThrows(IllegalArgumentException.class, () -> Validasi.registrasi("Rina", "rina", "12345678", "87654321", "0812345678"));
    }
    @Test void whatsappTidakValid() {
        assertThrows(IllegalArgumentException.class, () -> Validasi.registrasi("Rina", "rina", "12345678", "12345678", "0812abc"));
    }
    @Test void dataBarangNormal() {
        DataBarang data = new DataBarang(" Hoodie ", "Pakaian", "75000", "Baik", "M", "Uniqlo");
        assertEquals("Hoodie", data.getNama());
        assertEquals(75000.0, data.getHarga(), 0.001);
    }
    @Test void kategoriKosongDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new DataBarang("Hoodie", null, "75000", "Baik", "M", "Uniqlo"));
    }
}
