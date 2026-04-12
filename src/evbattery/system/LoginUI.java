package evbattery.system;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class LoginUI extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;

    public LoginUI() {
        setTitle("Login - Eissentam System");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Tampil di tengah layar
        setLayout(new BorderLayout());

        // Header
        JPanel panelJudul = new JPanel();
        panelJudul.setBackground(new Color(44, 62, 80));
        JLabel lblTitle = new JLabel("LOGIN SISTEM BATERAI", JLabel.CENTER);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panelJudul.add(lblTitle);
        add(panelJudul, BorderLayout.NORTH);

        // Form Login
        JPanel panelForm = new JPanel(new GridLayout(3, 2, 10, 20));
        panelForm.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        panelForm.add(new JLabel("Username (Nama):", JLabel.RIGHT));
        txtUsername = new JTextField();
        panelForm.add(txtUsername);

        panelForm.add(new JLabel("Password:", JLabel.RIGHT));
        txtPassword = new JPasswordField();
        panelForm.add(txtPassword);

        add(panelForm, BorderLayout.CENTER);

        // Tombol
        JPanel panelTombol = new JPanel();
        JButton btnLogin = new JButton("Login");
        JButton btnBatal = new JButton("Batal");
        
        btnLogin.setBackground(new Color(46, 204, 113));
        btnLogin.setForeground(Color.WHITE);

        panelTombol.add(btnLogin);
        panelTombol.add(btnBatal);
        add(panelTombol, BorderLayout.SOUTH);

        // --- Logika Tombol ---
        btnBatal.addActionListener(e -> System.exit(0));

        btnLogin.addActionListener(e -> prosesLogin());
        
        // Agar bisa tekan 'Enter' untuk login
        getRootPane().setDefaultButton(btnLogin); 

        setVisible(true);
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        // 1. Cek bypass khusus ADMIN (Buat jaga-jaga kalau data kosong)
        if (username.equals("admin") && password.equals("admin123")) {
            JOptionPane.showMessageDialog(this, "Selamat datang, Admin!");
            User adminUser = new User("Admin", "admin123", "Pusat", "Super Admin", true);
            new SistemBateraiUI(adminUser);
            this.dispose(); // Tutup jendela login
            return;
        }

        // 2. Cek ke data User di JSON
        List<User> daftarPengguna = DataManager.muatData();
        boolean loginBerhasil = false;

        for (User u : daftarPengguna) {
            // Pastikan password tidak null (untuk data lama) lalu cocokan
            if (u.getNama().equalsIgnoreCase(username) && 
                u.getPassword() != null && 
                u.getPassword().equals(password)) {
                
                loginBerhasil = true;
                break;
            }
        }

     // Di dalam method prosesLogin() pada LoginUI.java
        if (loginBerhasil) {
            User userLogged = null;
            for (User u : daftarPengguna) {
                if (u.getNama().equalsIgnoreCase(username)) {
                    userLogged = u;
                    break;
                }
            }
            JOptionPane.showMessageDialog(this, "Selamat datang, " + username);
            new SistemBateraiUI(userLogged); // 🌟 KIRIM: Objek user yang login
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Username atau Password salah!", "Login Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        SwingUtilities.invokeLater(() -> new LoginUI());
    }
}