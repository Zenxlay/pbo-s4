package evbattery.system;

import javax.swing.SwingUtilities;

/**
 * Entry point aplikasi EVBattery Management System.
 *
 * Alur:
 *  1. DatabaseSetup.initializeDatabase() – buat tabel + insert dummy data (jika belum ada)
 *  2. LoginUI – autentikasi via MySQL
 *  3. SistemBateraiUI – dashboard CRUD utama
 *
 * Akun dummy default:
 *   admin  / admin123  (Admin)
 *   budi   / budi123   (User biasa)
 *   sari   / sari123   (User biasa)
 */
public class Main {
    public static void main(String[] args) {
        // Pastikan tabel & data awal sudah ada
        DatabaseSetup.initializeDatabase();

        // Buka jendela login di thread EDT
        SwingUtilities.invokeLater(() -> {
            try {
                javax.swing.UIManager.setLookAndFeel(
                    javax.swing.UIManager.getSystemLookAndFeelClassName()
                );
            } catch (Exception ignored) {}
            new LoginUI();
        });
    }
}
