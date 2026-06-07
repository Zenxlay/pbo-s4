package evbattery.system;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AlurSistemIntegrationTest {

    // Variabel untuk menyimpan ID agar bisa dihapus di akhir tes
    private int testUserId = -1;

    @BeforeEach
    public void setup() throws java.sql.SQLException {
        System.out.println("\n>>> MEMULAI PENGUJIAN BARU <<<");
        assertNotNull(DatabaseConnection.getConnection(), "Database MySQL harus menyala untuk tes ini!");
    }

    @Test
    public void testSkenarioLengkapAdmin() {
        // ====================================================================
        // 1. LOGIN SEBAGAI ADMIN
        // ====================================================================
        System.out.println("[Step 1] Mencoba login sebagai admin...");
        User admin = DatabaseManager.login("admin", "admin123");
        
        if (admin == null) System.err.println("  -> [ERROR] Login gagal! Objek user null.");
        assertNotNull(admin, "Login gagal! Pastikan akun admin/admin123 ada di database.");
        assertTrue(admin.isAdmin(), "Akun yang login harus memiliki role Admin.");
        System.out.println("  -> [SUKSES] Login berhasil!");


        // ====================================================================
        // 2. TAMBAH USER BARU 
        // ====================================================================
        System.out.println("[Step 2] Mencoba insert user baru ke database...");
        User userBaru = new User("Tester Junit", "pass123", "Jl. Testing No 1", "Pengguna Baru", false);
        testUserId = DatabaseManager.insertUser(userBaru); 
        
        if (testUserId <= 0) System.err.println("  -> [ERROR] Gagal insert user!");
        assertTrue(testUserId > 0, "Gagal menambahkan user baru ke database.");
        System.out.println("  -> [SUKSES] User baru tersimpan dengan ID: " + testUserId);


        // ====================================================================
        // 3. EDIT USER TERSEBUT
        // ====================================================================
        System.out.println("[Step 3] Mencoba update alamat user...");
        userBaru.setAlamat("Jl. Testing Diubah No 99");
        boolean isUserUpdated = DatabaseManager.updateUser(userBaru);
        
        if (!isUserUpdated) System.err.println("  -> [ERROR] Gagal update user!");
        assertTrue(isUserUpdated, "Gagal mengupdate data user.");
        System.out.println("  -> [SUKSES] Data user berhasil diupdate!");


        // ====================================================================
        // 4. TAMBAH BATERAI PADA USER TERSEBUT
        // ====================================================================
        System.out.println("[Step 4] Mencoba menambahkan EV Battery...");
        EVBattery bateraiUji = new EVBattery("BAT-JUNIT-99", 200.0, "Lithium", 85.0);
        int testBateraiId = DatabaseManager.insertBaterai(bateraiUji, testUserId);
        
        if (testBateraiId <= 0) System.err.println("  -> [ERROR] Gagal insert baterai!");
        assertTrue(testBateraiId > 0, "Gagal menambahkan baterai ke database.");
        bateraiUji.setDbId(testBateraiId); 
        System.out.println("  -> [SUKSES] Baterai tersimpan dengan ID: " + testBateraiId);


        // ====================================================================
        // 5. LAKUKAN SERTIFIKASI
        // ====================================================================
        System.out.println("[Step 5] Melakukan proses sertifikasi baterai...");
        String statusSertifikasi = bateraiUji.getHealth() >= 80.0 ? "Layak \u2705" : "Tidak Layak \u274C";
        bateraiUji.setStatusSertifikasi(statusSertifikasi);
        boolean isBateraiUpdated = DatabaseManager.updateBaterai(bateraiUji);
        
        if (!isBateraiUpdated) System.err.println("  -> [ERROR] Gagal update status sertifikasi!");
        assertTrue(isBateraiUpdated, "Gagal mengupdate status sertifikasi baterai.");
        assertEquals("Layak \u2705", bateraiUji.getStatusSertifikasi(), "Baterai SoH 85% seharusnya Layak.");
        System.out.println("  -> [SUKSES] Sertifikasi selesai dengan status: " + statusSertifikasi);


        // ====================================================================
        // 6. TAMBAH ELEKTRONIK 
        // ====================================================================
        System.out.println("[Step 6] Menambahkan perangkat elektronik (TV OLED)...");
        ElektronikRumah tv = new ElektronikRumah("TV OLED Test", 150.0); 
        int testElektronikId = DatabaseManager.insertElektronik(tv, testBateraiId);
        
        if (testElektronikId <= 0) System.err.println("  -> [ERROR] Gagal insert elektronik!");
        assertTrue(testElektronikId > 0, "Gagal menambahkan elektronik.");
        bateraiUji.tambahElektronik(tv); 
        System.out.println("  -> [SUKSES] Elektronik tersimpan di database.");


        // ====================================================================
        // 7. LAKUKAN SIMULASI
        // ====================================================================
        System.out.println("[Step 7] Menjalankan simulasi pemakaian daya 2 Jam...");
        String hasilSimulasi = bateraiUji.simulasiKeString(2);
        
        System.out.println("\n--- HASIL SIMULASI ---");
        System.out.println(hasilSimulasi); 
        
        assertTrue(hasilSimulasi.contains("BERHASIL"), "Simulasi seharusnya berhasil.");
        assertEquals(199.7, bateraiUji.getKapasitasSekarang(), 0.01, "Kapasitas invalid");
        System.out.println("  -> [SUKSES] Perhitungan simulasi akurat.");
    }

    @AfterEach
    public void cleanup() {
        // ====================================================================
        // 8. TEARDOWN: BERSIHKAN DATABASE
        // ====================================================================
        System.out.println("\n[Cleanup] Menjalankan pembersihan database...");
        if (testUserId > 0) {
            boolean isDeleted = DatabaseManager.deleteUser(testUserId);
            System.out.println("  -> Proses hapus User ID " + testUserId + ": " + (isDeleted ? "SUKSES" : "GAGAL"));
        } else {
            System.out.println("  -> Tidak ada user dummy yang perlu dihapus (tes gagal di awal).");
        }
        System.out.println(">>> PENGUJIAN SELESAI <<<\n");
    }
}