package evbattery.system;

import java.util.ArrayList;
import java.util.List;

public abstract class Baterai {
    private String idBaterai;
    private double kapasitasDesain;
    private double kapasitasSekarang;
    private String jenisKimia;
    private List<BarangElektronik> daftarElektronik;
    
    // --- Atribut tambahan untuk fitur UI ---
    private double health = 100.0; 
    private String statusSertifikasi = "Belum Dicek";

    public Baterai(String idBaterai, double kapasitasDesain, String jenisKimia, double kapasitasSekarang) {
        this.idBaterai = idBaterai;
        this.kapasitasDesain = kapasitasDesain;
        this.kapasitasSekarang = kapasitasSekarang; 
        this.daftarElektronik = new ArrayList<>();
    }

    public abstract void cekStatus();
    
    public void dayaBaterai(double kwh) {
        this.kapasitasSekarang = Math.max(0, this.kapasitasSekarang - kwh);
    }

    public void tambahBarangElektronik(BarangElektronik barang) {
        this.daftarElektronik.add(barang);
    }

    // 1. Method INI dipanggil oleh SistemBateraiUI.java untuk menampilkan hasil ke kotak Log
    public String simulasiKeString(int durasiJam) {
        StringBuilder sb = new StringBuilder();
        double totalKwhDibutuhkan = 0;
        
        sb.append("> Analisis Baterai: ").append(idBaterai).append("\n");
        if (daftarElektronik.isEmpty()) {
            sb.append("  (Tidak ada perangkat terhubung)\n");
            return sb.toString();
        }

        for (BarangElektronik barang : daftarElektronik) {
            double kwhPerangkat = barang.konsumsiKwh(durasiJam);
            totalKwhDibutuhkan += kwhPerangkat;
            sb.append("  - ").append(barang.getNama()).append(": ").append(String.format("%.2f", kwhPerangkat)).append(" kWh\n");
        }

        if (this.kapasitasSekarang >= totalKwhDibutuhkan) {
            dayaBaterai(totalKwhDibutuhkan);
            sb.append("  Status: BERHASIL. Sisa: ").append(String.format("%.2f", getKapasitasSekarang())).append(" kWh\n");
        } else {
            sb.append("  Status: GAGAL! Kurang daya (Butuh: ").append(String.format("%.2f", totalKwhDibutuhkan)).append(" kWh)\n");
        }
        return sb.toString();
    }

    // 2. Method INI dipanggil oleh User.java agar tidak terjadi error "undefined method"
    public void nyalakanSemuaPerangkat(int durasiJam) {
        // Method ini menggunakan hasil dari simulasiKeString lalu mencetaknya ke konsol bawah
        System.out.println(simulasiKeString(durasiJam));
    }

    // ==========================================
    // GETTERS & SETTERS LENGKAP
    // ==========================================
    
    public String getIdBaterai() { return idBaterai; }
    public double getKapasitasDesain() { return kapasitasDesain; }
    public double getKapasitasSekarang() { return kapasitasSekarang; } 
    public String getJenisKimia() { return jenisKimia; }
    public List<BarangElektronik> getDaftarElektronik() { return daftarElektronik; }
    
    // Getters & Setters untuk UI (Health & Sertifikasi)
    public double getHealth() { return health; }
    public void setHealth(double health) { this.health = health; }
    public String getStatusSertifikasi() { return statusSertifikasi; }
    public void setStatusSertifikasi(String status) { this.statusSertifikasi = status; }
}