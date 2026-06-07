# EVBattery Management System – with MySQL JDBC
**PBO S4 | OOP Java + Swing + MySQL**

---

## 📁 Struktur Proyek

```
pbo-s4-jdbc/
├── .classpath              ← Eclipse classpath (sudah dikonfigurasi)
├── .project                ← Eclipse project descriptor
├── lib/
│   └── mysql-connector-j.jar   ← ⚠ HARUS diunduh manual (lihat langkah 2)
└── src/
    └── evbattery/system/
        ├── Main.java               ← Entry point
        ├── LoginUI.java            ← Halaman Login (UI)
        ├── SistemBateraiUI.java    ← Dashboard utama (CRUD)
        ├── DatabaseConnection.java ← Konfigurasi koneksi MySQL
        ├── DatabaseSetup.java      ← Buat tabel + data dummy
        ├── DatabaseManager.java    ← DAO – semua operasi CRUD
        ├── User.java               ← Entity: User
        ├── Baterai.java            ← Abstract: Baterai
        ├── EVBattery.java          ← Entity: EVBattery extends Baterai
        ├── SecondLifeBattery.java  ← Entity: SecondLifeBattery extends Baterai
        ├── ElektronikRumah.java    ← Entity: ElektronikRumah
        └── CertificationCenter.java← Service: uji & rekondisi baterai
```

---

## 🚀 Cara Setup (Step-by-step)

### 1. Siapkan MySQL
- Pastikan MySQL Server berjalan (XAMPP / standalone).
- Buat database kosong bernama **`evbattery_db`**:

```sql
CREATE DATABASE evbattery_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

- Cek konfigurasi di `DatabaseConnection.java`:
```java
private static final String HOST     = "localhost";
private static final String PORT     = "3306";
private static final String DATABASE = "evbattery_db";
private static final String USER     = "root";
private static final String PASSWORD = "";   // ganti jika ada password
```

### 2. Unduh MySQL Connector/J
- Buka: https://dev.mysql.com/downloads/connector/j/
- Pilih "Platform Independent" → unduh ZIP.
- Ekstrak, lalu salin file `mysql-connector-j-x.x.x.jar` ke folder **`lib/`** proyek ini.
- **Rename** menjadi `mysql-connector-j.jar`
  *(atau sesuaikan nama di `.classpath`)*.

### 3. Import ke Eclipse
1. `File → Import → Existing Projects into Workspace`
2. Pilih folder `pbo-s4-jdbc`
3. Klik **Finish**
4. Klik kanan proyek → **Build Path → Configure Build Path**
5. Tab **Libraries** → pastikan `mysql-connector-j.jar` sudah terdeteksi
   *(jika ada tanda !, klik → Edit → cari file jar-nya)*

### 4. Jalankan
- Klik kanan `Main.java` → **Run As → Java Application**
- Database akan otomatis dibuat dengan tabel + data dummy saat pertama kali.

---

## 🔐 Akun Dummy

| Username | Password  | Role  |
|----------|-----------|-------|
| admin    | admin123  | Admin |
| budi     | budi123   | User  |
| sari     | sari123   | User  |

---

## 🗄️ Memeriksa Database di HeidiSQL / DBeaver

1. Buka HeidiSQL → New Session
2. Host: `localhost`, Port: `3306`, User: `root`, Password: (kosong/sesuai)
3. Klik **Open** → pilih database `evbattery_db`
4. Tiga tabel tersedia:
   - **`users`** – data pengguna & login
   - **`baterai`** – EV Battery & Second Life Battery
   - **`elektronik_rumah`** – perangkat elektronik per baterai

---

## ✨ Fitur Aplikasi

| Fitur | Keterangan |
|-------|-----------|
| Login via MySQL | Autentikasi langsung dari tabel `users` |
| Hak Akses | Admin melihat semua user; User biasa hanya melihat dirinya sendiri |
| CRUD User | Tambah, edit, hapus pengguna (Admin only) |
| CRUD Baterai | Tambah EV/SecondLife, edit semua field, hapus |
| CRUD Elektronik | Tambah perangkat dengan preset atau manual, edit, hapus |
| Simulasi | Hitung konsumsi daya & perbarui kapasitas ke database |
| Uji Sertifikasi | Update status + opsi rekondisi EVBattery → SecondLifeBattery |
| Log Panel | Tampilkan semua aktivitas secara real-time |

---

## 🏗️ Class Diagram (sesuai spesifikasi)

```
Main ──uses──> LoginUI ──uses──> SistemBateraiUI
                                       │
                              DatabaseManager (CRUD)
                                       │
                    ┌──────────────────┼──────────────────┐
                  User           Baterai (abstract)    ElektronikRumah
               -id               -idBaterai             -id
               -nama             -kapasitasDesain        -nama
               -password         -kapasitasSekarang      -konsumsiWatt
               -alamat           -jenisKimia             +konsumsiKwh()
               -peran            +cekStatus() abstract
               -isAdmin          +dayaBaterai()
               +tambahBaterai()       ▲
                                      │
                           ┌──────────┴──────────┐
                       EVBattery         SecondLifeBattery
                       -soH              -idSertifikat
                       +isEligibleForEV  -lokasiInstalasi
                       +cekStatus()      +cekStatus()
                                         
                  CertificationCenter
                  +ujiKesehatan(EVBattery): boolean
                  +rekondisi(EVBattery): SecondLifeBattery
```
