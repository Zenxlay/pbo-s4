package evbattery.system;

import java.util.ArrayList;
import java.util.List;

/**
 * Sesuai class diagram: User
 * -String nama
 * +List<Baterai> daftarBaterai
 * +tambahBaterai(Baterai) : void
 */
public class User {
    private int    id;          // PK dari database
    private String nama;
    private String password;
    private String alamat;
    private String peran;
    private boolean isAdmin;
    private List<Baterai> daftarBaterai = new ArrayList<>();

    public User(String nama, String password, String alamat,
                String peran, boolean isAdmin) {
        this.nama     = nama;
        this.password = password;
        this.alamat   = alamat;
        this.peran    = peran;
        this.isAdmin  = isAdmin;
    }

    public User(int id, String nama, String password, String alamat,
                String peran, boolean isAdmin) {
        this(nama, password, alamat, peran, isAdmin);
        this.id = id;
    }

    public void tambahBaterai(Baterai baterai) {
        this.daftarBaterai.add(baterai);
    }

    public void nyalakanSemuaBaterai(int durasiJam) {
        for (Baterai b : daftarBaterai) {
            System.out.println(b.simulasiKeString(durasiJam));
        }
    }

    // ── Getters & Setters ────────────────────────────────────────────────────
    public int     getId()                        { return id; }
    public void    setId(int id)                  { this.id = id; }
    public String  getNama()                      { return nama; }
    public void    setNama(String v)              { this.nama = v; }
    public String  getPassword()                  { return password; }
    public void    setPassword(String v)          { this.password = v; }
    public String  getAlamat()                    { return alamat; }
    public void    setAlamat(String v)            { this.alamat = v; }
    public String  getPeran()                     { return peran; }
    public void    setPeran(String v)             { this.peran = v; }
    public boolean isAdmin()                      { return isAdmin; }
    public void    setAdmin(boolean v)            { this.isAdmin = v; }
    public List<Baterai> getDaftarBaterai()       { return daftarBaterai; }
    public void    setDaftarBaterai(List<Baterai> list) { this.daftarBaterai = list; }
}
