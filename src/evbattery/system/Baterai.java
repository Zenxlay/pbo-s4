package evbattery.system;

import java.util.ArrayList;
import java.util.List;

/**
 * Sesuai class diagram: abstract Baterai
 * -String idBaterai
 * -double kapasitasDesain
 * -double kapasitasSekarang
 * -String jenisKimia
 * +cekStatus() : void  (abstract)
 * +dayaBaterai(double) : void
 */
public abstract class Baterai {
    private int    dbId;             // PK dari tabel baterai
    private String idBaterai;
    private double kapasitasDesain;
    private double kapasitasSekarang;
    private String jenisKimia;
    private double health            = 100.0;
    private String statusSertifikasi = "Belum Dicek";

    private List<ElektronikRumah> daftarElektronik = new ArrayList<>();

    protected Baterai(String idBaterai, double kapasitasDesain,
                      String jenisKimia, double kapasitasSekarang) {
        this.idBaterai        = idBaterai;
        this.kapasitasDesain  = kapasitasDesain;
        this.jenisKimia       = jenisKimia;
        this.kapasitasSekarang = kapasitasSekarang;
    }

    // ── Abstract ─────────────────────────────────────────────────────────────
    public abstract void cekStatus();

    // ── Operasi ──────────────────────────────────────────────────────────────
    public void dayaBaterai(double kwh) {
        this.kapasitasSekarang = Math.max(0, this.kapasitasSekarang - kwh);
    }

    public void tambahElektronik(ElektronikRumah barang) {
        this.daftarElektronik.add(barang);
    }

    public String simulasiKeString(int durasiJam) {
        StringBuilder sb = new StringBuilder();
        double total = 0;
        sb.append("> Analisis Baterai: ").append(idBaterai).append("\n");
        if (daftarElektronik.isEmpty()) {
            sb.append("  (Tidak ada perangkat terhubung)\n");
            return sb.toString();
        }
        for (ElektronikRumah e : daftarElektronik) {
            double kwh = e.konsumsiKwh(durasiJam);
            total += kwh;
            sb.append("  - ").append(e.getNama())
              .append(": ").append(String.format("%.2f", kwh)).append(" kWh\n");
        }
        if (kapasitasSekarang >= total) {
            dayaBaterai(total);
            sb.append("  Status: BERHASIL. Sisa: ")
              .append(String.format("%.2f", kapasitasSekarang)).append(" kWh\n");
        } else {
            sb.append("  Status: GAGAL! Kurang daya (Butuh: ")
              .append(String.format("%.2f", total)).append(" kWh)\n");
        }
        return sb.toString();
    }

    // ── Getters & Setters ────────────────────────────────────────────────────
    public int    getDbId()                         { return dbId; }
    public void   setDbId(int id)                   { this.dbId = id; }
    public String getIdBaterai()                    { return idBaterai; }
    public void   setIdBaterai(String id)           { this.idBaterai = id; }
    public double getKapasitasDesain()              { return kapasitasDesain; }
    public void   setKapasitasDesain(double v)      { this.kapasitasDesain = v; }
    public double getKapasitasSekarang()            { return kapasitasSekarang; }
    public void   setKapasitasSekarang(double v)    { this.kapasitasSekarang = v; }
    public String getJenisKimia()                   { return jenisKimia; }
    public void   setJenisKimia(String v)           { this.jenisKimia = v; }
    public double getHealth()                       { return health; }
    public void   setHealth(double v)               { this.health = v; }
    public String getStatusSertifikasi()            { return statusSertifikasi; }
    public void   setStatusSertifikasi(String v)    { this.statusSertifikasi = v; }
    public List<ElektronikRumah> getDaftarElektronik() { return daftarElektronik; }
}
