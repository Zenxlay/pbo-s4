package evbattery.system;

import java.util.ArrayList;
import java.util.List;

public class User {
	private String nama;
    private String password;
    private String alamat;
    private String peran;
    private boolean isAdmin;
    private List<Baterai> daftarBaterai;

    public User(String nama, String password, String alamat, String peran, boolean isAdmin) {
        this.nama = nama;
        this.password = password; 
        this.alamat = alamat;
        this.peran = peran;
        this.isAdmin = isAdmin; // Inisialisasi role
        this.daftarBaterai = new ArrayList<>();
    }

    // --- TAMBAHKAN KODE DI BAWAH INI ---
    
    public String getNama() {
        return this.nama;
    }
    
    public String getPassword() {
        return this.password;
    }

    public String getAlamat() { // Tambahkan ini
        return this.alamat;
    }
    
    public boolean isAdmin() { return isAdmin; }

    public String getPeran() { // Tambahkan ini
        return this.peran;
    }
    
    // ----------------------------------

    public List<Baterai> getDaftarBaterai() {
        return this.daftarBaterai;
    }
    
    public void tambahBaterai(Baterai baterai) {
        this.daftarBaterai.add(baterai);
        System.out.println("Baterai " + baterai.getIdBaterai() + " ditambahkan ke user " + this.nama);
    }
    
    public void nyalakanSemuaBaterai(int durasiJam) {
        for (Baterai b : daftarBaterai) {
            b.nyalakanSemuaPerangkat(durasiJam);
        }
    }
    
    public void displayInfoLengkap() {
        System.out.println("\n========= INFO USER =========");
        System.out.println("Nama   : " + nama);
        System.out.println("Peran  : " + peran);
        System.out.println("Daftar Baterai Milik User:");
        for (Baterai b : daftarBaterai) {
            b.cekStatus();
            System.out.println("Sisa Energi Saat Ini       : " + String.format("%.2f", b.getKapasitasSekarang()) + " kWh");
            System.out.println("Jumlah Perangkat Terhubung : " + b.getDaftarElektronik().size());
            System.out.println("-----------------------------");
        }
    }
}