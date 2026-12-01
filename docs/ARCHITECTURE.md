# Arsitektur Sistem - EcoPoint

Dokumen ini menjadi acuan tunggal tim untuk **Progress Report (Minggu 14)** dan **Laporan Akhir (Minggu 16)**.

---

## 1. Entity Relationship Diagram (ERD - PostgreSQL)

```mermaid
erDiagram
    ADMIN ||--o{ TRANSAKSI : "memproses"
    ADMIN ||--o{ AUDIT_LOG : "melakukan"
    CUSTOMER |o--o{ TRANSAKSI : "melakukan (ON DELETE SET NULL)"

    ADMIN {
        serial id_admin PK "SERIAL PRIMARY KEY"
        varchar username UK "VARCHAR(50) NOT NULL, UNIQUE (uq_admin_username_lower)"
        varchar password_hash "VARCHAR(255) NOT NULL (PBKDF2WithHmacSHA256 + Salt)"
        varchar nama_admin "VARCHAR(100) NOT NULL"
        varchar role "VARCHAR(30) NOT NULL DEFAULT 'OPERATOR'"
        timestamp created_at "TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP"
    }

    CUSTOMER {
        serial id_customer PK "SERIAL PRIMARY KEY"
        varchar kode_member UK "VARCHAR(20) NOT NULL, UNIQUE (ECO-xxxx via seq_kode_member)"
        varchar nama "VARCHAR(100) NOT NULL"
        varchar no_hp UK "VARCHAR(20) NOT NULL, UNIQUE (uq_customer_no_hp_digits)"
        varchar status_aktif "VARCHAR(15) NOT NULL DEFAULT 'AKTIF', CHECK ('AKTIF','NONAKTIF')"
        integer saldo_poin "INTEGER NOT NULL DEFAULT 0, CHECK (saldo_poin >= 0)"
        timestamp terakhir_setor "TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP (>90 hari -> NONAKTIF)"
        timestamp tanggal_daftar "TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP"
    }

    TRANSAKSI {
        serial id_transaksi PK "SERIAL PRIMARY KEY"
        integer id_customer FK "INTEGER NULLABLE, REFERENCES customer(id_customer) ON DELETE SET NULL"
        varchar kode_member_snapshot "VARCHAR(20) NOT NULL"
        varchar nama_member_snapshot "VARCHAR(100) NOT NULL"
        integer id_admin FK "INTEGER NOT NULL, REFERENCES admin(id_admin)"
        varchar jenis_transaksi "VARCHAR(10) NOT NULL, CHECK ('SETOR','TARIK')"
        varchar kategori_sampah "VARCHAR(20) NULLABLE, CHECK ('KERTAS','PLASTIK','LOGAM')"
        numeric berat_kg "NUMERIC(10, 2) NULLABLE, CHECK (berat_kg > 0)"
        varchar metode_tarik "VARCHAR(20) NULLABLE, CHECK ('TUNAI','E-WALLET')"
        integer poin "INTEGER NOT NULL, CHECK (poin > 0)"
        integer nilai_rupiah "INTEGER NOT NULL, CHECK (nilai_rupiah > 0)"
        text keterangan "TEXT (Catatan / No. E-Wallet)"
        timestamp tanggal "TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP"
    }

    AUDIT_LOG {
        serial id_log PK "SERIAL PRIMARY KEY"
        integer id_admin FK "INTEGER NOT NULL, REFERENCES admin(id_admin)"
        varchar aksi "VARCHAR(40) NOT NULL (LOGIN_ADMIN/REGISTER/UPDATE_MEMBER/DELETE_MEMBER/SETOR_SAMPAH/TARIK_POIN)"
        varchar target_kode_member "VARCHAR(20) NOT NULL"
        text detail_aktivitas "TEXT NOT NULL (alasan & sisa poin hangus)"
        timestamp waktu "TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP"
    }
```

### Guard & Objek Pendukung PostgreSQL (`database/schema.sql` & `database/ecopoint_database.sql`)
- **`seq_kode_member`**: Sequence PostgreSQL (mulai `1001`) untuk generate kode member `ECO-xxxx` secara atomik tanpa bentrok atau penggunaan ulang kode terhapus.
- **Check Constraints**: `chk_setor_fields` (wajib `kategori_sampah` + `berat_kg` saat `SETOR`, wajib `metode_tarik` saat `TARIK`), `CHECK (saldo_poin >= 0)`, `CHECK (berat_kg > 0)`, `CHECK (poin > 0)`, dan `CHECK (nilai_rupiah > 0)`.
- **Functional Unique Indexes**: `uq_admin_username_lower` (`LOWER(username)`) dan `uq_customer_no_hp_digits` (`regexp_replace(no_hp, '[^0-9]', '', 'g')`).
- **Foreign Key & Sort Indexes**: `idx_transaksi_id_customer`, `idx_transaksi_id_admin`, `idx_audit_log_id_admin`, `idx_customer_active_terakhir_setor`, `idx_transaksi_tanggal_id`, `idx_transaksi_jenis_tanggal_id`, dan `idx_audit_waktu_id`.
- **Trigger Immutability**: `trg_audit_log_immutable`, `trg_transaksi_no_delete`, dan `trg_transaksi_no_update` (hanya mengizinkan perubahan `id_customer -> NULL` dari `ON DELETE SET NULL`).

---

## 2. UML Class Diagram

```mermaid
classDiagram
    class EcoPointApp {
        +main(String[] args)$ void
    }

    class Sampah {
        <<abstract>>
        +double BATAS_BERAT_BONUS_KG$
        +double MAKS_BERAT_KG$
        -String namaKategori
        -int poinPerKg
        #Sampah(String namaKategori, int poinPerKg)
        +getNamaKategori() String
        +getPoinPerKg() int
        +normalisasiBerat(double beratKg)$ BigDecimal
        #validasiBerat(double beratKg) void
        #hitungPoinDenganBonus(double beratKg, double persentaseBonus) int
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
        +verifyPassword(char[] plain, String stored)$ boolean
    }

    class ThemeManager {
        +applyByLocalTime()$ boolean
        +setMode(String mode)$ void
        +getMode()$ String
        +setTheme(boolean isDark)$ void
        +isDarkMode()$ boolean
    }

    class DatabaseConfig {
        +getConnection()$ Connection
        +testConnection()$ boolean
        +getDatabaseName()$ String
        +getConnectionSummary()$ String
    }

    class AdminDAO {
        +ensureSeedAdmins() void
        +login(String username, String password) Admin
        +login(String username, char[] password) Admin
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
        +countTransactions() int
        +countAuditLogs() int
        +findAll(String filterJenis, String keyword) List~Transaksi~
        +findAllLogs(String keyword) List~AuditLog~
        +catatSetor(Customer c, Admin a, Sampah s, double berat, String ket) void
        +catatTarik(Customer c, Admin a, int poin, String metode, String ket) void
    }

    class UiFactory {
        <<utility>>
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
        +updateDbBadge(boolean connected) void
        +handleDatabaseError(String context, RuntimeException ex) void
        +refreshAllData() void
        +showDeleteVerificationDialog(Customer c) void
        +showContributorTab() void
    }

    class MembersPanel {
        +refreshData() void
        +applyTheme() void
    }

    class DepositPanel {
        +refreshData() void
        +applyTheme() void
    }

    class WithdrawPanel {
        +refreshData() void
        +applyTheme() void
    }

    class HistoryPanel {
        +refreshData() void
        +applyTheme() void
    }

    class AboutPanel {
        +applyTheme() void
    }

    class DeleteMemberDialog {
        -Customer customer
        -Admin currentAdmin
        -CustomerDAO customerDAO
    }

    EcoPointApp ..> ThemeManager : initializes
    EcoPointApp ..> LoginFrame : launches
    Sampah <|-- SampahKertas
    Sampah <|-- SampahPlastik
    Sampah <|-- SampahLogam
    DatabaseConfig ..> EnvLoader : reads .env
    AdminDAO ..> PasswordUtil : PBKDF2 verify
    AdminDAO ..> DatabaseConfig : uses
    CustomerDAO ..> DatabaseConfig : uses
    TransaksiDAO ..> DatabaseConfig : uses
    TransaksiDAO ..> Sampah : polymorphic call
    TransaksiDAO ..> AuditLog : reads/writes logs
    CustomerDAO ..> Customer : manages
    CustomerDAO ..> TransaksiDAO : audit logging
    TransaksiDAO ..> Transaksi : records
    LoginFrame ..> ThemeManager : auto local time theme
    LoginFrame --> AdminDAO : authenticates
    LoginFrame ..> MainFrame : passes Admin session
    MainFrame ..> ThemeManager : toggles Auto/Light/Dark
    MainFrame ..> DatabaseConfig : live connection badge
    MainFrame --> CustomerDAO : calls
    MainFrame --> TransaksiDAO : calls
    MainFrame *-- MembersPanel
    MainFrame *-- DepositPanel
    MainFrame *-- WithdrawPanel
    MainFrame *-- HistoryPanel
    MainFrame *-- AboutPanel
    MembersPanel ..> DeleteMemberDialog : opens 2-step OTP
    MembersPanel ..> UiFactory : uses
    DepositPanel ..> UiFactory : uses
    WithdrawPanel ..> UiFactory : uses
    HistoryPanel ..> UiFactory : uses
    AboutPanel ..> UiFactory : uses
    DeleteMemberDialog --> CustomerDAO : deleteWithAudit
```
