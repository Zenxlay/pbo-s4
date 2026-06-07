package evbattery.system;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Jalankan sekali untuk membuat semua tabel dan data awal di MySQL.
 * Tabel dapat dilihat di HeidiSQL / DBeaver / phpMyAdmin.
 */
public class DatabaseSetup {

    public static void initializeDatabase() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // ── 1. Tabel users ───────────────────────────────────────────────
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users (
                    id           INT AUTO_INCREMENT PRIMARY KEY,
                    nama         VARCHAR(100) NOT NULL UNIQUE,
                    password     VARCHAR(255) NOT NULL,
                    alamat       VARCHAR(255),
                    peran        VARCHAR(100),
                    is_admin     TINYINT(1) DEFAULT 0,
                    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
            """);

            // ── 2. Tabel baterai ─────────────────────────────────────────────
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS baterai (
                    id                   INT AUTO_INCREMENT PRIMARY KEY,
                    id_baterai           VARCHAR(50)  NOT NULL UNIQUE,
                    jenis                VARCHAR(20)  NOT NULL COMMENT 'EVBattery / SecondLifeBattery',
                    kapasitas_desain     DOUBLE       NOT NULL,
                    kapasitas_sekarang   DOUBLE       NOT NULL,
                    jenis_kimia          VARCHAR(50),
                    health               DOUBLE       DEFAULT 100.0,
                    status_sertifikasi   VARCHAR(50)  DEFAULT 'Belum Dicek',
                    -- Kolom khusus EVBattery
                    soh                  DOUBLE       DEFAULT NULL,
                    -- Kolom khusus SecondLifeBattery
                    id_sertifikat        VARCHAR(50)  DEFAULT NULL,
                    lokasi_instalasi     VARCHAR(100) DEFAULT NULL,
                    -- Foreign key ke users
                    user_id              INT          NOT NULL,
                    created_at           TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_baterai_user FOREIGN KEY (user_id) REFERENCES users(id)
                        ON DELETE CASCADE ON UPDATE CASCADE
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
            """);

            // ── 3. Tabel elektronik_rumah ────────────────────────────────────
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS elektronik_rumah (
                    id              INT AUTO_INCREMENT PRIMARY KEY,
                    nama            VARCHAR(100) NOT NULL,
                    konsumsi_watt   DOUBLE       NOT NULL,
                    baterai_id      INT          NOT NULL,
                    created_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_elektronik_baterai FOREIGN KEY (baterai_id) REFERENCES baterai(id)
                        ON DELETE CASCADE ON UPDATE CASCADE
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
            """);

            // ── 4. Data dummy ─────────────────────────────────────────────────
            // Admin account: username=admin, password=admin123
            stmt.executeUpdate("""
                INSERT IGNORE INTO users (nama, password, alamat, peran, is_admin)
                VALUES
                    ('admin',  'admin123', 'Kantor Pusat',     'Super Admin',       1),
                    ('budi',   'budi123',  'Jl. Merdeka No.1', 'Pemilik Rumah',     0),
                    ('sari',   'sari123',  'Jl. Sudirman No.5','Teknisi Baterai',   0);
            """);

            // Baterai milik budi (id=2)
            stmt.executeUpdate("""
                INSERT IGNORE INTO baterai
                    (id_baterai, jenis, kapasitas_desain, kapasitas_sekarang,
                     jenis_kimia, health, status_sertifikasi, soh, id_sertifikat, lokasi_instalasi, user_id)
                VALUES
                    ('BAT-EV-001', 'EVBattery', 100.0, 92.0,
                     'Lithium-Ion', 92.0, 'Layak', 92.0, NULL, NULL, 2),
                    ('BAT-SL-001', 'SecondLifeBattery', 75.0, 68.5,
                     'Lithium-Ion', 85.0, 'Layak', NULL, 'CERT-A1B2C3', 'Garasi', 2);
            """);

            // Baterai milik sari (id=3)
            stmt.executeUpdate("""
                INSERT IGNORE INTO baterai
                    (id_baterai, jenis, kapasitas_desain, kapasitas_sekarang,
                     jenis_kimia, health, status_sertifikasi, soh, id_sertifikat, lokasi_instalasi, user_id)
                VALUES
                    ('BAT-SL-002', 'SecondLifeBattery', 50.0, 40.0,
                     'LiFePO4', 65.0, 'Tidak Layak', NULL, 'CERT-X9Y8Z7', 'Rooftop', 3);
            """);

            // Elektronik milik baterai BAT-SL-001 (id=2)
            stmt.executeUpdate("""
                INSERT IGNORE INTO elektronik_rumah (nama, konsumsi_watt, baterai_id)
                VALUES
                    ('TV (150W)',        150.0, 2),
                    ('Lampu LED (20W)',   20.0, 2),
                    ('Kulkas (55W)',      55.0, 2);
            """);

            System.out.println("✅ Database berhasil di-inisialisasi. Semua tabel siap.");

        } catch (SQLException e) {
            System.err.println("❌ Gagal inisialisasi database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        initializeDatabase();
    }
}
