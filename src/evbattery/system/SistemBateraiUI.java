package evbattery.system;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SistemBateraiUI extends JFrame {
    private List<User> daftarPengguna;
    private JTable tabelUser, tabelDetail;
    private DefaultTableModel modelUser, modelDetail;
    private JTextArea logArea;
    private JLabel lblDetailStatus;
    private User userTerpilih = null;
    private Baterai bateraiTerpilih = null;
    private User currentUser;

    public SistemBateraiUI(User loggedInUser) {
    	this.currentUser = loggedInUser;
        this.daftarPengguna = DataManager.muatData();
        if (daftarPengguna == null) daftarPengguna = new ArrayList<>();

        setTitle("Eissentam - Advanced Battery Management System");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Header
        JPanel panelJudul = new JPanel();
        panelJudul.setBackground(new Color(44, 62, 80));
        JLabel lblTitle = new JLabel("EVBATTERY MONITORING", JLabel.CENTER);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        panelJudul.add(lblTitle);
        add(panelJudul, BorderLayout.NORTH);

        // Tabel User
        modelUser = new DefaultTableModel(new String[]{"Nama User", "Status/Pekerjaan", "Alamat", "Baterai"}, 0);
        tabelUser = new JTable(modelUser);
        tabelUser.getSelectionModel().addListSelectionListener(e -> {
            int row = tabelUser.getSelectedRow();
            if (row != -1 && !e.getValueIsAdjusting()) {
                userTerpilih = daftarPengguna.get(row);
                tampilkanBateraiUser(userTerpilih);
            }
        });

        // Panel Detail Baterai
        JPanel panelBawah = new JPanel(new BorderLayout(5, 5));
        lblDetailStatus = new JLabel("Pilih User untuk melihat detail baterai...", JLabel.LEFT);
        modelDetail = new DefaultTableModel(new String[]{"ID Baterai", "Kapasitas", "Health", "Sertifikasi", "Perangkat"}, 0);
        tabelDetail = new JTable(modelDetail);
        tabelDetail.getSelectionModel().addListSelectionListener(e -> {
            int row = tabelDetail.getSelectedRow();
            if (row != -1 && userTerpilih != null && !e.getValueIsAdjusting()) {
                bateraiTerpilih = userTerpilih.getDaftarBaterai().get(row);
            }
        });
        panelBawah.add(new JScrollPane(tabelDetail), BorderLayout.CENTER);

        logArea = new JTextArea(10, 30);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setBackground(new Color(236, 240, 241));
        
        JSplitPane splitBawah = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelBawah, new JScrollPane(logArea));
        splitBawah.setDividerLocation(700);
        JSplitPane splitUtama = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tabelUser), splitBawah);
        splitUtama.setDividerLocation(250);
        add(splitUtama, BorderLayout.CENTER);

        // Panel Tombol
        JPanel panelTombol = new JPanel(new GridLayout(2, 1, 5, 5));
        JPanel b1 = new JPanel(new FlowLayout()); JPanel b2 = new JPanel(new FlowLayout());
        
        JButton btnAddU = new JButton("Tambah User"); JButton btnDelU = new JButton("Hapus User");
        JButton btnAddB = new JButton("Tambah Baterai"); JButton btnSert = new JButton("Uji Sertifikasi");
        JButton btnAddE = new JButton("Tambah Elektronik"); JButton btnSim = new JButton("Mulai Simulasi");
        JButton btnSave = new JButton("Simpan Data"); JButton btnExit = new JButton("Keluar");

        JButton[] btns = {btnAddU, btnDelU, btnAddB, btnSert, btnAddE, btnSim, btnSave, btnExit};
        for (JButton b : btns) {
            b.setPreferredSize(new Dimension(160, 35));
            b.setForeground(Color.BLACK); 
            b.setFont(new Font("SansSerif", Font.BOLD, 12));
        }
        btnDelU.setBackground(new Color(231, 76, 60)); 
        btnSert.setBackground(new Color(155, 89, 182));
        btnSim.setBackground(new Color(46, 204, 113));

        b1.add(btnAddU); b1.add(btnDelU); b1.add(btnAddB); b1.add(btnSert);
        b2.add(btnAddE); b2.add(btnSim); b2.add(btnSave); b2.add(btnExit);
        panelTombol.add(b1); panelTombol.add(b2);
        add(panelTombol, BorderLayout.SOUTH);

     // Handlers
        btnAddU.addActionListener(e -> {
            JTextField n = new JTextField(); 
            JPasswordField pass = new JPasswordField(); // Input untuk password
            JTextField a = new JTextField(); 
            JTextField p = new JTextField("Pemilik");
            
            Object[] pesan = {
                "Nama:", n, 
                "Password:", pass, 
                "Alamat:", a, 
                "Status/Pekerjaan:", p
            };
            
            if (JOptionPane.showConfirmDialog(this, pesan, "Tambah User Baru", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                // Masukkan teks password baru ke dalam constructor
                daftarPengguna.add(new User(n.getText(), new String(pass.getPassword()), a.getText(), p.getText(), false)); 
                updateUserTable();
            }
        });
        
        btnDelU.addActionListener(e -> {
            if (userTerpilih != null) { daftarPengguna.remove(userTerpilih); updateUserTable(); }
        });
        
        btnAddB.addActionListener(e -> {
            if (userTerpilih != null) {
                String id = "BAT-" + (userTerpilih.getDaftarBaterai().size() + 1);
                SecondLifeBattery slb = new SecondLifeBattery(id, 100, "Li-Ion", "CERT-NEW", "Garasi");
                userTerpilih.tambahBaterai(slb); tampilkanBateraiUser(userTerpilih);
            }
        });
        
        btnSert.addActionListener(e -> {
            if (bateraiTerpilih != null) {
                bateraiTerpilih.setStatusSertifikasi(bateraiTerpilih.getHealth() >= 80 ? "Layak" : "Tidak Layak");
                tampilkanBateraiUser(userTerpilih);
            }
        });
        
        btnAddE.addActionListener(e -> {
            if (bateraiTerpilih != null) {
                String[] list = {"TV (150W)", "AC (750W)", "Lampu (20W)", "Mesin Cuci (200W)", "Kulkas (55W)"}; 
                double[] watts = {150, 750, 20, 200, 55};
                JComboBox<String> cb = new JComboBox<>(list);
                if (JOptionPane.showConfirmDialog(this, cb, "Pilih Alat", 2) == 0) {
                    bateraiTerpilih.tambahBarangElektronik(new BarangElektronik(list[cb.getSelectedIndex()], watts[cb.getSelectedIndex()], 101));
                    tampilkanBateraiUser(userTerpilih);
                }
            }
        });
        
        // --- LOGIKA SIMULASI YANG DIPERBAIKI ---
        btnSim.addActionListener(e -> {
            if (bateraiTerpilih == null) {
                JOptionPane.showMessageDialog(this, 
                    "Silakan pilih baterai pada tabel detail terlebih dahulu!", 
                    "Peringatan", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            String jamStr = JOptionPane.showInputDialog(this, 
                "Durasi (Jam) simulasi untuk " + bateraiTerpilih.getIdBaterai() + ":", "1");
            
            if (jamStr != null) {
                try {
                    int jam = Integer.parseInt(jamStr);
                    logArea.append("\n=== SIMULASI " + jam + " JAM (" + bateraiTerpilih.getIdBaterai() + ") ===\n");
                    
                    logArea.append(bateraiTerpilih.simulasiKeString(jam));
                    
                    tampilkanBateraiUser(userTerpilih);
                    
                } catch (NumberFormatException ex) { 
                    JOptionPane.showMessageDialog(this, 
                        "Input harus berupa angka bulat!", 
                        "Error Input", 
                        JOptionPane.ERROR_MESSAGE); 
                }
            }
        });
        
        if (!currentUser.isAdmin()) {
            btnAddU.setVisible(false);
            btnDelU.setVisible(false);
            btnSave.setVisible(false); // User biasa tidak boleh mengubah database global
            lblTitle.setText("EVBATTERY - USER DASHBOARD (" + currentUser.getNama() + ")");
        } else {
            lblTitle.setText("EVBATTERY - ADMIN PANEL");
        }

        btnSave.addActionListener(e -> { 
            DataManager.simpanData(daftarPengguna); 
            JOptionPane.showMessageDialog(this, "Tersimpan!"); 
        });
        
        btnExit.addActionListener(e -> System.exit(0));

        updateUserTable();
        setVisible(true);
    }

    private void updateUserTable() {
        modelUser.setRowCount(0);
        
        if (currentUser.isAdmin()) {
            // Admin melihat SEMUA orang
            for (User u : daftarPengguna) {
                modelUser.addRow(new Object[]{u.getNama(), u.getPeran(), u.getAlamat(), u.getDaftarBaterai().size()});
            }
        } else {
            // User biasa HANYA melihat dirinya sendiri
            modelUser.addRow(new Object[]{
                currentUser.getNama(), 
                currentUser.getPeran(), 
                currentUser.getAlamat(), 
                currentUser.getDaftarBaterai().size()
            });
            // Auto-select baris pertama agar langsung muncul detail baterainya
            SwingUtilities.invokeLater(() -> {
                tabelUser.setRowSelectionInterval(0, 0);
            });
        }
    }

    private void tampilkanBateraiUser(User user) {
        modelDetail.setRowCount(0);
        for (Baterai b : user.getDaftarBaterai()) {
            StringBuilder dev = new StringBuilder();
            for (BarangElektronik be : b.getDaftarElektronik()) dev.append(be.getNama()).append(", ");
            modelDetail.addRow(new Object[]{
                b.getIdBaterai(), 
                String.format("%.1f", b.getKapasitasSekarang()), 
                b.getHealth() + "%", 
                b.getStatusSertifikasi(), 
                dev.toString()
            });
        }
    }

    public static void main(String[] args) {
        try { 
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); 
        } catch (Exception e) {
            e.printStackTrace();
        }
        User dummyAdmin = new User("TestAdmin", "123", "Sistem", "Admin", true);
        SwingUtilities.invokeLater(() -> new SistemBateraiUI(dummyAdmin));
    }
}