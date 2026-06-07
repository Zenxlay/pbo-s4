package evbattery.system;

/**
 * Sesuai class diagram: ElektronikRumah
 * -String nama
 * -double konsumsiWatt
 * +konsumsiKwh(int) : double
 */
public class ElektronikRumah {
    private int    id;          // PK dari database
    private String nama;
    private double konsumsiWatt;

    public ElektronikRumah(String nama, double konsumsiWatt) {
        this.nama        = nama;
        this.konsumsiWatt = konsumsiWatt;
    }

    public ElektronikRumah(int id, String nama, double konsumsiWatt) {
        this.id          = id;
        this.nama        = nama;
        this.konsumsiWatt = konsumsiWatt;
    }
    
    private boolean dipilih = false;
    
    public double konsumsiKwh(int durasiJam) {
        return (konsumsiWatt * durasiJam) / 1000.0;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────
    public int    getId()           { return id; }
    public void   setId(int id)     { this.id = id; }
    public String getNama()         { return nama; }
    public void   setNama(String n) { this.nama = n; }
    public double getKonsumsiWatt() { return konsumsiWatt; }
    public void   setKonsumsiWatt(double w) { this.konsumsiWatt = w; }
    public boolean isDipilih() { return dipilih; }
    public void setDipilih(boolean dipilih) { this.dipilih = dipilih; }

    @Override
    public String toString() {
        return nama + " (" + konsumsiWatt + "W)";
    }
}
