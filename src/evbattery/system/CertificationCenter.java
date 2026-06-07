package evbattery.system;

/**
 * Sesuai class diagram: CertificationCenter
 * +ujiKesehatan(EVBattery) : boolean
 * +rekondisi(EVBattery) : SecondLifeBattery
 */
public class CertificationCenter {

    /** True jika baterai layak direkondisi menjadi SecondLifeBattery (SoH 40-80%) */
    public boolean ujiKesehatan(EVBattery evBattery) {
        double soh = evBattery.getSoH();
        return soh >= 40.0 && soh < 80.0;
    }

    public SecondLifeBattery rekondisi(EVBattery evBattery) {
        if (!ujiKesehatan(evBattery)) {
            System.out.println("Baterai tidak memenuhi syarat rekondisi.");
            return null;
        }
        String certId = SecondLifeBattery.generateSertifikatId();
        return new SecondLifeBattery(
            evBattery.getIdBaterai() + "-SL",
            evBattery.getKapasitasDesain(),
            evBattery.getKapasitasSekarang(),
            evBattery.getJenisKimia(),
            certId,
            "Belum Diatur"
        );
    }
}
