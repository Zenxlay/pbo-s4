package evbattery.system;

/**
 * Sesuai class diagram: EVBattery extends Baterai
 * -double soH
 * +isEligibleForEV() : boolean
 * +cekStatus() : void
 */
public class EVBattery extends Baterai {
    private double soH;

    public EVBattery(String idBaterai, double kapasitasDesain,
                     String jenisKimia, double soH) {
        super(idBaterai, kapasitasDesain, jenisKimia, soH);
        this.soH = soH;
        setHealth(soH);
    }

    public boolean isEligibleForEV() {
        return soH >= 80.0;
    }

    @Override
    public void cekStatus() {
        System.out.println("=== Status EV Battery ===");
        System.out.println("ID   : " + getIdBaterai());
        System.out.println("SoH  : " + soH + "%");
        System.out.println("EV   : " + (isEligibleForEV() ? "Layak" : "Butuh Rekondisi"));
    }

    public double getSoH()           { return soH; }
    public void   setSoH(double soH) {
        this.soH = soH;
        setHealth(soH);
    }
}
