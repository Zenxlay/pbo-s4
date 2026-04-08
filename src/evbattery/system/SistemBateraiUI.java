package evbattery.system;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SistemBateraiUI extends JFrame {
    private List<User> daftarPengguna;
    private JTable tabelUser;
    private DefaultTableModel modelUser;
    private JTable tabelDetail;
    private DefaultTableModel modelDetail;
    private JTextArea logArea;
    private JLabel lblDetailStatus;

    private User userTerpilih = null;
    private Baterai bateraiTerpilih = null;

    public SistemBateraiUI() {
        daftarPengguna = DataManager.muatData();
        if (daftarPengguna == null) daftarPengguna = new ArrayList<>();

        setTitle("Proto EV Battery management");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- Header ---
        JPanel panelJudul = new JPanel();
        panelJudul.setBackground(new Color(44, 62, 80));
        JLabel lblTitle = new JLabel("Kata Huda nanti dulu judulnya", JLabel.CENTER);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        panelJudul.add(lblTitle);
        add(panelJudul, BorderLayout.NORTH);

        // --- Panel Tengah (Tabel) ---
        String[] colUser = {"Nama User", "Peran", "Alamat", "Jumlah Baterai"};
        modelUser = new DefaultTableModel(colUser, 0);
        tabelUser = new JTable(modelUser);
        
        tabelUser.getSelectionModel().addListSelectionListener(e -> {
            int row = tabelUser.getSelectedRow();
            if (row != -1 && !e.getValueIsAdjusting()) {
                userTerpilih = daftarPengguna.get(row);
                tampilkanBateraiUser(userTerpilih);
            }
        });

        JPanel panelBawah = new JPanel(new BorderLayout(5, 5));
        lblDetailStatus = new JLabel("Pilih User untuk melihat detail baterai...", JLabel.LEFT);
        lblDetailStatus.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panelBawah.add(lblDetailStatus, BorderLayout.NORTH);

        String[] colDetail = {"ID Baterai", "Kapasitas (kWh)", "Status Daya", "Lokasi", "Perangkat Terhubung"};
        modelDetail = new DefaultTableModel(colDetail, 0);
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
        logArea.setBackground(new Color(236, 240, 241));
        
        JSplitPane splitBawah = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelBawah, new JScrollPane(logArea));
        splitBawah.setDividerLocation(700);

        JSplitPane splitUtama = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tabelUser), splitBawah);
        splitUtama.setDividerLocation(250);
        add(splitUtama, BorderLayout.CENTER);

        // --- Panel Tombol ---
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton btnAddUser = new JButton("Tambah User");
        JButton btnAddBat = new JButton("Tambah Baterai");
        JButton btnAddDev = new JButton("Tambah Elektronik"); // Fix Caption
        JButton btnSimulasi = new JButton("Mulai Simulasi");    // Fix Caption
        JButton btnSave = new JButton("Simpan Data");
        JButton btnExit = new JButton("Keluar");

        // Styling Tombol agar teks terlihat jelas
        btnAddDev.setPreferredSize(new Dimension(150, 30));
        btnSimulasi.setPreferredSize(new Dimension(150, 30));
        btnSimulasi.setBackground(new Color(46, 204, 113));
        btnSimulasi.setForeground(Color.BLACK);

        panelTombol.add(btnAddUser);
        panelTombol.add(btnAddBat);
        panelTombol.add(btnAddDev);
        panelTombol.add(btnSimulasi);
        panelTombol.add(btnSave);
        panelTombol.add(btnExit);
        add(panelTombol, BorderLayout.SOUTH);

        // --- Event Handlers ---
        btnAddUser.addActionListener(e -> tambahUserDialog());
        btnAddBat.addActionListener(e -> {
            if (userTerpilih != null) tambahBateraiDialog(userTerpilih);
            else JOptionPane.showMessageDialog(this, "Pilih User dulu!");
        });

        btnAddDev.addActionListener(e -> {
            if (bateraiTerpilih != null) pilihElektronikDialog(bateraiTerpilih);
            else JOptionPane.showMessageDialog(this, "Pilih Baterai di tabel bawah dulu!");
        });

        btnSimulasi.addActionListener(e -> jalankanSimulasi());

        btnSave.addActionListener(e -> {
            DataManager.simpanData(daftarPengguna);
            JOptionPane.showMessageDialog(this, "Data Berhasil Disimpan!");
        });

        btnExit.addActionListener(e -> System.exit(0));

        updateUserTable();
        setVisible(true);
    }

    private void updateUserTable() {
        modelUser.setRowCount(0);
        for (User u : daftarPengguna) {
            modelUser.addRow(new Object[]{u.getNama(), u.getPeran(), u.getAlamat(), u.getDaftarBaterai().size() + " Unit"});
        }
    }

    private void tampilkanBateraiUser(User user) {
        modelDetail.setRowCount(0);
        lblDetailStatus.setText("Daftar Baterai milik: " + user.getNama());
        for (Baterai b : user.getDaftarBaterai()) {
            StringBuilder devStr = new StringBuilder();
            for (BarangElektronik be : b.getDaftarElektronik()) {
                devStr.append(be.getNama()).append(", ");
            }
            modelDetail.addRow(new Object[]{
                b.getIdBaterai(), b.getKapasitasDesain(),
                String.format("%.2f / %.2f kWh", b.getKapasitasSekarang(), b.getKapasitasDesain()),
                (b instanceof SecondLifeBattery ? "Sistem SL" : "EV"),
                devStr.toString()
            });
        }
    }

    // DIALOG BARU: Memilih Elektronik (Bukan Input Manual)
    private void pilihElektronikDialog(Baterai baterai) {
        // Daftar barang elektronik yang tersedia di sistem
        String[] daftarNama = {"Smart TV (150W)", "Air Conditioner (750W)", "Kulkas (200W)", "Lampu LED (15W)", "Mesin Cuci (500W)", "Rice Cooker (350W)"};
        double[] daftarWatt = {150.0, 750.0, 200.0, 15.0, 500.0, 350.0};

        JComboBox<String> comboElektronik = new JComboBox<>(daftarNama);
        
        int result = JOptionPane.showConfirmDialog(this, comboElektronik, "Pilih Perangkat untuk " + baterai.getIdBaterai(), JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            int index = comboElektronik.getSelectedIndex();
            String namaMurni = daftarNama[index].split(" \\(")[0];
            double watt = daftarWatt[index];
            int idBarang = (int) (Math.random() * 1000); // ID random

            BarangElektronik baru = new BarangElektronik(namaMurni, watt, idBarang);
            baterai.tambahBarangElektronik(baru);
            
            tampilkanBateraiUser(userTerpilih);
            logArea.append("[SISTEM] " + namaMurni + " berhasil dihubungkan ke " + baterai.getIdBaterai() + "\n");
        }
    }

    private void tambahUserDialog() {
        JTextField fN = new JTextField(); JTextField fA = new JTextField(); JTextField fP = new JTextField("Pemilik Rumah");
        Object[] m = {"Nama:", fN, "Alamat:", fA, "Peran:", fP};
        if (JOptionPane.showConfirmDialog(this, m, "User Baru", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            daftarPengguna.add(new User(fN.getText(), fA.getText(), fP.getText()));
            updateUserTable();
        }
    }

    private void tambahBateraiDialog(User user) {
        JTextField fI = new JTextField("BAT-" + (user.getDaftarBaterai().size() + 1));
        if (JOptionPane.showConfirmDialog(this, fI, "ID Baterai Baru", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            SecondLifeBattery slb = new SecondLifeBattery(fI.getText(), 100.0, "Lithium", "CERT-NEW", "Garasi");
            user.tambahBaterai(slb);
            tampilkanBateraiUser(user);
        }
    }

    private void jalankanSimulasi() {
        String s = JOptionPane.showInputDialog(this, "Durasi (Jam):", "5");
        if (s != null) {
            int jam = Integer.parseInt(s);
            logArea.append("\n=== MENJALANKAN SIMULASI " + jam + " JAM ===\n");
            for (User u : daftarPengguna) {
                u.nyalakanSemuaBaterai(jam);
            }
            if (userTerpilih != null) tampilkanBateraiUser(userTerpilih);
            logArea.append("Simulasi selesai. Cek sisa daya di tabel.\n");
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        SwingUtilities.invokeLater(() -> new SistemBateraiUI());
    }
}