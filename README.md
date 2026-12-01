# EcoPoint - Sistem Bank Sampah Digital & Daur Ulang (3A - Kelompok 6)

Aplikasi desktop berbasis **Java Swing (Custom UI)** dan **PostgreSQL 18 (JDBC)** untuk pengelolaan Bank Sampah Digital swasta berbasis *membership* (`ECO-xxxx`) dari sudut pandang **Admin / Operator**.

Proyek ini disusun untuk memenuhi Tugas Akhir Mata Kuliah **Pemrograman Berorientasi Objek (PBO)** - Fakultas Ilmu Komputer, Universitas Singaperbangsa Karawang.

---

## Tim Pengembang (Developer & Contributor)
- **Muhammad Aji Nur Majid** - NPM `2510631250037`
- **Savina Hayati Ramadhani** - NPM `2510631250046`
- **Line Budiarti** - NPM `2510631250007`

---

## Fitur Utama
1. **Autentikasi Admin Aman:** Login admin dengan hashing password **PBKDF2WithHmacSHA256 + Salt**.
2. **Manajemen Data Member (`ECO-xxxx`):**
   - Pendaftaran member baru (Kode Member auto-generate dari sequence PostgreSQL `ECO-xxxx`, Nama, No. HP).
   - Pencarian & filter member (*Read*).
   - **Status Otomatis Berbasis Waktu:** Status member otomatis menjadi `NONAKTIF` apabila tidak melakukan setoran melebihi batas waktu 90 hari sejak `terakhir_setor`, dan kembali `AKTIF` saat menyetor.
   - *Update* terkunci anti-abuse (`kode_member`, `nama`, dan `saldo_poin` dikunci; hanya `no_hp` dan `status_aktif` yang dapat diperbarui serta tercatat di Audit Log, dengan penolakan aktivasi manual bagi member pasif > 90 hari).
   - *Delete* member dengan **Verifikasi 2 Langkah (Alasan + Simulasi OTP 6-digit Member)**, pencatatan sisa poin hangus di Audit Log, dan menjaga snapshot histori transaksi (`ON DELETE SET NULL`).
3. **Setor Sampah (Konversi Poin Polimorfik):**
   - `SampahKertas`: **150 poin/kg** (bonus **+10%** jika berat >= 5 kg)
   - `SampahPlastik`: **300 poin/kg** (bonus **+15%** jika berat >= 5 kg)
   - `SampahLogam`: **600 poin/kg** (bonus **+5%** jika berat >= 5 kg)
   - Perhitungan bobot dan poin memakai `BigDecimal` skala `NUMERIC(10, 2)` agar konsisten dengan database.
4. **Tarik Poin:**
   - Nilai tukar: **1 poin = Rp 10** (minimum penarikan **1.000 poin** / Rp 10.000).
   - Metode penukaran: **Tunai** atau **E-Wallet** (khusus member berstatus `AKTIF`).
5. **Riwayat Transaksi & Audit Log:**
   - 2 tab dalam satu halaman: **Riwayat Transaksi (Immutable Ledger)** dan **Log Aktivitas Admin (Audit Trail)** lengkap dengan filter dan ekspor CSV.
6. **Developer & Contributor + Tema Adaptif:**
   - Tab khusus profil tim pengembang (*Developer & Contributor*) beserta logo resmi aplikasi dan Fasilkom UNSIKA.
   - Halaman Login mengikuti **Auto Light/Dark Mode** berdasarkan jam lokal sistem, sedangkan Portal Admin memiliki tombol toggle manual (`Auto | Light | Dark`).

---

## Penerapan 4 Pilar PBO
- **Abstraction:** `abstract class Sampah` mendefinisikan kerangka umum kategori sampah, validasi/normalisasi berat, dan kontrak abstract method `hitungPoin(double beratKg)`.
- **Inheritance:** `SampahKertas`, `SampahPlastik`, dan `SampahLogam` mewarisi (`extends`) class `Sampah`.
- **Polymorphism:** Setiap subclass meng-*override* method `hitungPoin(double beratKg)` dengan tarif dasar dan aturan bonus berbeda. Layer UI dan `TransaksiDAO` cukup memproses referensi bertipe `Sampah`.
- **Encapsulation:** Atribut model (`Customer`, `Admin`, `Sampah`, `Transaksi`, `AuditLog`) menggunakan modifier `private` dengan validasi bisnis pada constructor/setter/method.

---

## Keamanan (Security Highlights)
- **No Hardcoded Credentials:** Kredensial database disimpan di file `.env` (dikecualikan oleh `.gitignore`).
- **Anti SQL Injection:** Seluruh query CRUD JDBC menggunakan `PreparedStatement` dan `ESCAPE '!'` pada query `ILIKE`.
- **Password Hashing:** Password admin di-hash dengan `PBKDF2WithHmacSHA256` + random salt (disertai proteksi `PBEKeySpec.clearPassword()` dan verifikasi dummy anti-timing).
- **Database-Level Guards:** Sequence `seq_kode_member`, index unik `uq_admin_username_lower` dan `uq_customer_no_hp_digits`, constraint `CHECK (saldo_poin >= 0)`, `CHECK (berat_kg > 0)`, `CHECK (poin > 0)`, transaksi atomik (`FOR UPDATE`, `commit` / `rollback`), serta trigger immutability `trg_audit_log_immutable`, `trg_transaksi_no_delete`, dan `trg_transaksi_no_update`.

---

## Kebutuhan Sistem
- **Java Development Kit (JDK):** Java JDK 25 (kompatibel JDK 17+)
- **Database (DBMS):** PostgreSQL 18 (kompatibel PostgreSQL 14+)
- **Driver JDBC:** PostgreSQL JDBC Driver `42.7.14` (`lib/postgresql-42.7.14.jar` dan `release/lib/postgresql-42.7.14.jar`)

---

## Struktur Direktori
```text
UAS-PBO-Java-[Kelas]-Kelompok[Nomor]/ (EcoPoint-DBS)
├── assets/         # Logo aplikasi & institusi (ecopoint-logo.png, logo-fasilkom.png, logo.jpg)
├── database/       # Skrip SQL lengkap (ecopoint_database.sql = struktur tabel + dummy data), schema.sql, seed_dummy.sql
├── docs/           # Laporan Akhir (.pdf), gambar Class Diagram UML resolusi tinggi, & QA checklist (TESTING.md)
├── lib/            # Driver eksternal JDBC PostgreSQL (postgresql-42.7.14.jar)
├── release/        # Aplikasi siap jalan (EcoPoint.jar) + lib/postgresql-42.7.14.jar + .env.example
├── sql/            # Arsip skrip SQL & schema-only dump (ecopoint_dump.sql)
├── src/            # Source code Java lengkap (model, util, dao, ui)
├── .env.example    # Template konfigurasi database PostgreSQL
├── run.bat         # Skrip kompilasi & jalankan aplikasi dari source code
└── README.md
```

---

## Cara Menjalankan Aplikasi
1. Siapkan database PostgreSQL lokal (`ecopoint_db`) dengan mengimpor skrip di folder `database/`:
   - **Cara langsung (Struktur + Data Dummy):** jalankan `database/ecopoint_database.sql` lewat pgAdmin Query Tool atau terminal `psql -U postgres -d ecopoint_db -f database/ecopoint_database.sql`.
   - **Cara bertahap:** jalankan `database/schema.sql`, login pertama kali agar `AdminDAO` membuat akun admin awal, lalu jalankan `database/seed_dummy.sql` untuk mengisi data contoh member dan transaksi (`ECO-1024` s.d. `ECO-1015`).
2. Salin `.env.example` menjadi `.env` di root proyek (atau di dalam folder `release/`) lalu isi konfigurasi PostgreSQL lokal (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`).
3. Jalankan aplikasi dengan salah satu cara berikut:
   - **Via Runnable JAR (`/release`):**
     ```bash
     java -jar release/EcoPoint.jar
     ```
     *(Atau masuk ke folder `release` lalu jalankan `java -jar EcoPoint.jar`.)*
   - **Via Source Code:** jalankan `.\run.bat` di Windows PowerShell/CMD (atau buka proyek di VS Code dan tekan **Run / F5**).
4. Akun admin bawaan untuk pengujian:
   - Super Admin: `admin.ecopoint` / `ecopoint123`
   - Operator: `admin1` / `admin123`, `admin2` / `admin123`, `admin3` / `admin123`
