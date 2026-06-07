package evbattery.system;

import java.util.UUID;

/**
 * Sesuai class diagram: SecondLifeBattery extends Baterai
 * -String idSertifikat
 * -String lokasiInstalasi
 * +cekStatus() : void
 */
public class SecondLifeBattery extends Baterai {
    private String idSertifikat;
    private String lokasiInstalasi;

    public SecondLifeBattery(String idBaterai, double kapasitasDesain,
                             String jenisKimia, String idSertifikat,
                             String lokasiInstalasi) {
        super(idBaterai, kapasitasDesain, jenisKimia, kapasitasDesain);
        this.idSertifikat    = idSertifikat;
        this.lokasiInstalasi = lokasiInstalasi;
    }

    public SecondLifeBattery(String idBaterai, double kapasitasDesain,
                             double kapasitasSekarang, String jenisKimia,
                             String idSertifikat, String lokasiInstalasi) {
        super(idBaterai, kapasitasDesain, jenisKimia, kapasitasSekarang);
        this.idSertifikat    = idSertifikat;
        this.lokasiInstalasi = lokasiInstalasi;
    }

    @Override
    public void cekStatus() {
        System.out.println("=== Status Second Life Battery ===");
        System.out.println("ID Baterai      : " + getIdBaterai());
        System.out.println("ID Sertifikat   : " + idSertifikat);
        System.out.println("Lokasi Instalasi: " + lokasiInstalasi);
    }

    public static String generateSertifikatId() {
        return "CERT-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    // ── Getters & Setters ────────────────────────────────────────────────────
    public String getIdSertifikat()              { return idSertifikat; }
    public void   setIdSertifikat(String v)      { this.idSertifikat = v; }
    public String getLokasiInstalasi()           { return lokasiInstalasi; }
    public void   setLokasiInstalasi(String v)   { this.lokasiInstalasi = v; }
}
