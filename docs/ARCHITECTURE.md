# Arsitektur Sistem — EcoPoint

Dokumen ini menjadi acuan tunggal tim untuk **Progress Report (Minggu 14)** dan **Laporan Akhir (Minggu 16)**.

---

## 1. Entity Relationship Diagram (ERD — PostgreSQL)

```mermaid
erDiagram
    ADMIN ||--o{ TRANSAKSI : "memproses"
    ADMIN ||--o{ AUDIT_LOG : "melakukan"
    CUSTOMER ||--o{ TRANSAKSI : "melakukan (ON DELETE SET NULL)"

    ADMIN {
        int id_admin PK "SERIAL"
        varchar username "UNIQUE, NOT NULL"
        varchar password_hash "NOT NULL (PBKDF2 + Salt)"
        varchar nama_admin "NOT NULL"
        varchar role "DEFAULT 'OPERATOR'"
        timestamp created_at "DEFAULT CURRENT_TIMESTAMP"
    }

    CUSTOMER {
        int id_customer PK "SERIAL"
        varchar kode_member "UNIQUE, NOT NULL (ECO-0001)"
        varchar nama "NOT NULL"
        varchar no_hp "UNIQUE, NOT NULL"
        varchar status_aktif "DEFAULT 'AKTIF' CHECK IN ('AKTIF','NONAKTIF')"
        int saldo_poin "DEFAULT 0, CHECK (>= 0)"
        timestamp terakhir_setor "DEFAULT CURRENT_TIMESTAMP (>90 hari -> NONAKTIF)"
        timestamp tanggal_daftar "DEFAULT CURRENT_TIMESTAMP"
    }

    TRANSAKSI {
        int id_transaksi PK "SERIAL"
        int id_customer FK "NULLABLE, ON DELETE SET NULL"
        varchar kode_member_snapshot "NOT NULL"
        varchar nama_member_snapshot "NOT NULL"
        int id_admin FK "REFERENCES admin(id_admin)"
        varchar jenis_transaksi "CHECK IN ('SETOR', 'TARIK')"
        varchar kategori_sampah "NULLABLE (KERTAS/PLASTIK/LOGAM)"
        numeric berat_kg "NULLABLE, CHECK (> 0)"
        varchar metode_tarik "NULLABLE (TUNAI/E-WALLET)"
        int poin "NOT NULL, CHECK (> 0)"
        int nilai_rupiah "NOT NULL, CHECK (> 0)"
        text keterangan "Catatan / no e-wallet"
        timestamp tanggal "DEFAULT CURRENT_TIMESTAMP"
    }

    AUDIT_LOG {
        int id_log PK "SERIAL"
        int id_admin FK "REFERENCES admin(id_admin)"
        varchar aksi "NOT NULL (REGISTER/UPDATE_MEMBER/DELETE_MEMBER)"
        varchar target_kode_member "NOT NULL"
        text detail_aktivitas "NOT NULL (alasan & sisa poin hangus)"
        timestamp waktu "DEFAULT CURRENT_TIMESTAMP"
    }
```

---

## 2. UML Class Diagram

```mermaid
classDiagram
    class Sampah {
        <<abstract>>
        +double BATAS_BERAT_BONUS_KG$
        -String namaKategori
        -int poinPerKg
        #Sampah(String namaKategori, int poinPerKg)
        +getNamaKategori() String
        +getPoinPerKg() int
        #validasiBerat(double beratKg) void
        +hitungPoin(double beratKg)* int
        +getPersentaseBonus()* double
    }

    class SampahKertas {
        +SampahKertas()
        +hitungPoin(double beratKg) int
        +getPersentaseBonus() double
    }

    class SampahPlastik {
        +SampahPlastik()
        +hitungPoin(double beratKg) int
        +getPersentaseBonus() double
    }

    class SampahLogam {
        +SampahLogam()
        +hitungPoin(double beratKg) int
        +getPersentaseBonus() double
    }

    class Customer {
        +int BATAS_HARI_PASIF$
        +int MINIMAL_TARIK_POIN$
        +int NILAI_RUPIAH_PER_POIN$
        -int idCustomer
        -String kodeMember
        -String nama
        -String noHp
        -String statusAktif
        -int saldoPoin
        -LocalDateTime terakhirSetor
        -LocalDateTime tanggalDaftar
        +getKodeMember() String
        +getNama() String
        +setNoHp(String noHp) void
        +setStatusAktif(String statusAktif) void
        +getSaldoPoin() int
        +getStatusOtomatis() String
        +tambahPoin(int poin) void
        +tarikPoin(int poin) void
    }

    class Admin {
        -int idAdmin
        -String username
        -String namaAdmin
        -String role
        +getIdAdmin() int
        +getUsername() String
        +getNamaAdmin() String
        +getRole() String
    }

    class Transaksi {
        -int idTransaksi
        -Integer idCustomer
        -String kodeMemberSnapshot
        -String namaMemberSnapshot
        -int idAdmin
        -String namaAdmin
        -String jenisTransaksi
        -String kategoriSampah
        -double beratKg
        -String metodeTarik
        -int poin
        -int nilaiRupiah
        -String keterangan
        -LocalDateTime tanggal
    }

    class AuditLog {
        -int idLog
        -int idAdmin
        -String namaAdmin
        -String aksi
        -String targetKodeMember
        -String detailAktivitas
        -LocalDateTime waktu
    }

    class EnvLoader {
        +load(String key)$ String
    }

    class PasswordUtil {
        +hashPassword(String plain)$ String
        +verifyPassword(String plain, String stored)$ boolean
    }

    class ThemeManager {
        +applyByLocalTime()$ boolean
        +setTheme(boolean isDark)$ void
        +isDarkMode()$ boolean
    }

    class DatabaseConfig {
        +getConnection()$ Connection
    }

    class AdminDAO {
        +login(String username, String password) Admin
    }

    class CustomerDAO {
        +findAll(String keyword) List~Customer~
        +syncInactiveMembers(int maxIdleDays) int
        +generateKodeMember() String
        +insert(Customer c, Admin a) void
        +updateNoHpAndStatus(Customer c, Admin a) void
        +deleteWithAudit(Customer c, Admin a, String alasan) void
    }

    class TransaksiDAO {
        +findAll(String filterJenis, String keyword) List~Transaksi~
        +findAllLogs(String keyword) List~AuditLog~
        +catatSetor(Customer c, Admin a, Sampah s, double berat, String ket) void
        +catatTarik(Customer c, Admin a, int poin, String metode, String ket) void
    }

    class LoginFrame {
        -AdminDAO adminDAO
        +LoginFrame()
        +handleLogin() void
    }

    class MainFrame {
        -Admin currentAdmin
        -CustomerDAO customerDAO
        -TransaksiDAO transaksiDAO
        +MainFrame(Admin currentAdmin)
        +getCurrentAdmin() Admin
        +showDeleteVerificationDialog(Customer c) void
        +showContributorTab() void
    }

    Sampah <|-- SampahKertas
    Sampah <|-- SampahPlastik
    Sampah <|-- SampahLogam
    DatabaseConfig ..> EnvLoader : reads .env
    AdminDAO ..> PasswordUtil : PBKDF2 verify
    AdminDAO ..> DatabaseConfig : uses
    CustomerDAO ..> DatabaseConfig : uses
    TransaksiDAO ..> DatabaseConfig : uses
    TransaksiDAO ..> Sampah : polymorphic call
    TransaksiDAO ..> AuditLog : reads logs
    CustomerDAO ..> Customer : manages
    CustomerDAO ..> AuditLog : records
    TransaksiDAO ..> Transaksi : records
    LoginFrame ..> ThemeManager : applies theme
    LoginFrame --> AdminDAO : authenticates
    LoginFrame ..> MainFrame : passes Admin session
    MainFrame ..> ThemeManager : toggles Light/Dark
    MainFrame --> CustomerDAO : calls
    MainFrame --> TransaksiDAO : calls
```
