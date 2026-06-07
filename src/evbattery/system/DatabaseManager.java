package evbattery.system;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) – semua operasi CRUD ke MySQL via JDBC.
 * Menggantikan DataManager (JSON) lama.
 */
public class DatabaseManager {

    // ════════════════════════════════════════════════════════════════════════
    //  AUTH
    // ════════════════════════════════════════════════════════════════════════

    /** Cek login: kembalikan User jika cocok, null jika gagal */
    public static User login(String nama, String password) {
        String sql = "SELECT * FROM users WHERE nama = ? AND password = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  USER CRUD
    // ════════════════════════════════════════════════════════════════════════

    public static List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY id";
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapUser(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public static User getUserById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapUser(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public static int insertUser(User u) {
        String sql = "INSERT INTO users (nama, password, alamat, peran, is_admin) VALUES (?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNama());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getAlamat());
            ps.setString(4, u.getPeran());
            ps.setInt   (5, u.isAdmin() ? 1 : 0);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) { int id = keys.getInt(1); u.setId(id); return id; }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public static boolean updateUser(User u) {
        String sql = "UPDATE users SET nama=?, password=?, alamat=?, peran=?, is_admin=? WHERE id=?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getNama());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getAlamat());
            ps.setString(4, u.getPeran());
            ps.setInt   (5, u.isAdmin() ? 1 : 0);
            ps.setInt   (6, u.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public static boolean deleteUser(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  BATERAI CRUD
    // ════════════════════════════════════════════════════════════════════════

    public static List<Baterai> getBateraiByUserId(int userId) {
        List<Baterai> list = new ArrayList<>();
        String sql = "SELECT * FROM baterai WHERE user_id = ? ORDER BY id";
        
        // Langkah 1: Ambil data baterai
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapBaterai(rs));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }

        // Langkah 2: Ambil data elektronik untuk masing-masing baterai
        for (Baterai b : list) {
            b.getDaftarElektronik().addAll(getElektronikByBateraiId(b.getDbId()));
        }

        return list;
    }

    public static int insertBaterai(Baterai b, int userId) {
        String sql = """
            INSERT INTO baterai
                (id_baterai, jenis, kapasitas_desain, kapasitas_sekarang,
                 jenis_kimia, health, status_sertifikasi, soh,
                 id_sertifikat, lokasi_instalasi, user_id)
            VALUES (?,?,?,?,?,?,?,?,?,?,?)
        """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, b.getIdBaterai());
            if (b instanceof EVBattery ev) {
                ps.setString(2, "EVBattery");
                ps.setDouble(8, ev.getSoH());
                ps.setNull  (9,  Types.VARCHAR);
                ps.setNull  (10, Types.VARCHAR);
            } else if (b instanceof SecondLifeBattery sl) {
                ps.setString(2, "SecondLifeBattery");
                ps.setNull  (8,  Types.DOUBLE);
                ps.setString(9,  sl.getIdSertifikat());
                ps.setString(10, sl.getLokasiInstalasi());
            }
            ps.setDouble(3, b.getKapasitasDesain());
            ps.setDouble(4, b.getKapasitasSekarang());
            ps.setString(5, b.getJenisKimia());
            ps.setDouble(6, b.getHealth());
            ps.setString(7, b.getStatusSertifikasi());
            ps.setInt   (11, userId);
            ps.executeUpdate();
            
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) { int id = keys.getInt(1); b.setDbId(id); return id; }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public static boolean updateBaterai(Baterai b) {
        String sql = """
            UPDATE baterai
               SET id_baterai=?, kapasitas_desain=?, kapasitas_sekarang=?,
                   jenis_kimia=?, health=?, status_sertifikasi=?,
                   soh=?, id_sertifikat=?, lokasi_instalasi=?
             WHERE id=?
        """;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getIdBaterai());
            ps.setDouble(2, b.getKapasitasDesain());
            ps.setDouble(3, b.getKapasitasSekarang());
            ps.setString(4, b.getJenisKimia());
            ps.setDouble(5, b.getHealth());
            ps.setString(6, b.getStatusSertifikasi());
            
            // Perbaikan: Selalu gunakan b.getHealth() agar nilai sinkron dengan perubahan pada UI
            if (b instanceof EVBattery) {
                ps.setDouble(7, b.getHealth()); 
                ps.setNull  (8, Types.VARCHAR);
                ps.setNull  (9, Types.VARCHAR);
            } else if (b instanceof SecondLifeBattery sl) {
                ps.setNull  (7, Types.DOUBLE);
                ps.setString(8, sl.getIdSertifikat());
                ps.setString(9, sl.getLokasiInstalasi());
            }
            ps.setInt(10, b.getDbId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public static boolean deleteBaterai(int dbId) {
        String sql = "DELETE FROM baterai WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, dbId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  ELEKTRONIK CRUD
    // ════════════════════════════════════════════════════════════════════════

    public static List<ElektronikRumah> getElektronikByBateraiId(int bateraiId) {
        List<ElektronikRumah> list = new ArrayList<>();
        String sql = "SELECT * FROM elektronik_rumah WHERE baterai_id = ? ORDER BY id";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, bateraiId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ElektronikRumah(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getDouble("konsumsi_watt")
                    ));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public static int insertElektronik(ElektronikRumah e, int bateraiId) {
        String sql = "INSERT INTO elektronik_rumah (nama, konsumsi_watt, baterai_id) VALUES (?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getNama());
            ps.setDouble(2, e.getKonsumsiWatt());
            ps.setInt   (3, bateraiId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) { int id = keys.getInt(1); e.setId(id); return id; }
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
        return -1;
    }

    public static boolean updateElektronik(ElektronikRumah e) {
        String sql = "UPDATE elektronik_rumah SET nama=?, konsumsi_watt=? WHERE id=?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, e.getNama());
            ps.setDouble(2, e.getKonsumsiWatt());
            ps.setInt   (3, e.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) { ex.printStackTrace(); return false; }
    }

    public static boolean deleteElektronik(int id) {
        String sql = "DELETE FROM elektronik_rumah WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  HELPER MAPPERS
    // ════════════════════════════════════════════════════════════════════════

    private static User mapUser(ResultSet rs) throws SQLException {
        return new User(
            rs.getInt("id"),
            rs.getString("nama"),
            rs.getString("password"),
            rs.getString("alamat"),
            rs.getString("peran"),
            rs.getInt("is_admin") == 1
        );
    }

    private static Baterai mapBaterai(ResultSet rs) throws SQLException {
        String jenis = rs.getString("jenis");
        Baterai b;
        if ("EVBattery".equals(jenis)) {
            EVBattery ev = new EVBattery(
                rs.getString("id_baterai"),
                rs.getDouble("kapasitas_desain"),
                rs.getString("jenis_kimia"),
                rs.getDouble("soh")
            );
            ev.setKapasitasSekarang(rs.getDouble("kapasitas_sekarang"));
            b = ev;
        } else {
            SecondLifeBattery sl = new SecondLifeBattery(
                rs.getString("id_baterai"),
                rs.getDouble("kapasitas_desain"),
                rs.getDouble("kapasitas_sekarang"),
                rs.getString("jenis_kimia"),
                rs.getString("id_sertifikat"),
                rs.getString("lokasi_instalasi")
            );
            b = sl;
        }
        b.setDbId(rs.getInt("id"));
        b.setHealth(rs.getDouble("health"));
        b.setStatusSertifikasi(rs.getString("status_sertifikasi"));
        return b;
    }
}