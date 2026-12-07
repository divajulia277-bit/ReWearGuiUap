package com.rewear.reweargui;

import com.rewear.reweargui.controller.*;
import com.rewear.reweargui.model.*;
import com.rewear.reweargui.model.penyimpanan.PasswordUtil;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pengujian logika controller tanpa akses file data. */
class ControllerTest {
    private final BarangController controller = new BarangController();
    private BarangItem barang(String status, String nomor) {
        return new BarangItem(1, 2, "Hoodie", "Pakaian", 75000, "Baik", "M", "Uniqlo", status, "Rina", null, nomor);
    }
    @Test void pencarianNamaTidakPekaKapital() {
        List<BarangItem> katalog = List.of(barang("TERSEDIA", "081234567890"));
        assertEquals(1, controller.cariBarang(katalog, "HOODIE").size());
    }
    @Test void pencarianTidakDitemukan() {
        assertTrue(controller.cariBarang(List.of(barang("TERSEDIA", "081234567890")), "sepatu").isEmpty());
    }
    @Test void pencarianKosongMenampilkanSemua() {
        List<BarangItem> katalog = List.of(barang("TERSEDIA", "081234567890"));
        assertEquals(katalog, controller.cariBarang(katalog, " "));
    }
    @Test void statusBergantiDuaArah() {
        assertEquals("TERJUAL", controller.statusBerikutnya("TERSEDIA"));
        assertEquals("TERSEDIA", controller.statusBerikutnya("TERJUAL"));
    }
    @Test void statusTidakValidDitolak() {
        assertThrows(IllegalArgumentException.class, () -> controller.statusBerikutnya("HILANG"));
    }
    @Test void urlWhatsappNormal() {
        String url = controller.urlWhatsApp(barang("TERSEDIA", "081234567890"));
        assertTrue(url.startsWith("https://wa.me/6281234567890?text="));
        assertTrue(url.contains("Hoodie"));
    }
    @Test void barangTerjualTidakDapatDihubungi() {
        assertThrows(IllegalArgumentException.class, () -> controller.urlWhatsApp(barang("TERJUAL", "081234567890")));
    }
    @Test void nomorKosongDitolak() {
        assertThrows(IllegalArgumentException.class, () -> controller.urlWhatsApp(barang("TERSEDIA", null)));
    }
    @Test void loginKosongDitolakSebelumPenyimpanan() {
        assertThrows(IllegalArgumentException.class, () -> new AuthController().login("", ""));
    }
    @Test void nonAdminDitolak() {
        User user = new User(1, "Rina", "rina", null, "081234567890", "USER");
        assertThrows(IllegalArgumentException.class, () -> new AdminController(user));
    }
    @Test void adminDiterima() {
        User user = new User(1, "Admin", "admin", null, "081234567890", "ADMIN");
        assertDoesNotThrow(() -> new AdminController(user));
    }
    @Test void hashPasswordDapatDiverifikasi() {
        String hash = PasswordUtil.hashPassword("12345678");
        assertTrue(PasswordUtil.verifyPassword("12345678", hash));
        assertFalse(PasswordUtil.verifyPassword("87654321", hash));
    }
}
