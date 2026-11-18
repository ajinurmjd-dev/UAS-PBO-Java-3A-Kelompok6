# EcoPoint DBS — Sistem Bank Sampah Digital & Daur Ulang

Aplikasi desktop berbasis **Java Swing (FlatLaf)** dan **PostgreSQL (JDBC)** untuk pengelolaan Bank Sampah Digital swasta berbasis *membership* (`DBS-xxxx`) dari sudut pandang **Admin / Operator**.

Proyek ini disusun untuk memenuhi Tugas Akhir Mata Kuliah **Pemrograman Berorientasi Objek (PBO)** — Fakultas Ilmu Komputer, Universitas Singaperbangsa Karawang.

---

## Tim Pengembang (Developer & Contributor)
- **Muhammad Aji Nur Majid** — NPM `2510631250037`
- **Savina Hayati Ramadhani** — NPM `2510631250046`
- **Line Budiarti** — NPM `2510631250007`

---

## Fitur Utama (POV Admin)
1. **Autentikasi Admin Aman:** Login admin dengan hashing password **PBKDF2WithHmacSHA256 + Salt**.
2. **Manajemen Data Member (`DBS-xxxx`):**
   - Pendaftaran member baru (Kode Member auto-generate `DBS-0001`, Nama, No. HP).
   - Pencarian & filter member (*Read*).
   - **Status Otomatis Berbasis Waktu:** Status member otomatis menjadi `NONAKTIF` apabila tidak melakukan setoran melebihi batas waktu tertentu (misalnya > 90 hari sejak `terakhir_setor`), dan kembali `AKTIF` saat menyetor.
   - *Update* terkunci anti-abuse (`kode_member`, `nama`, dan `saldo_poin` dikunci; hanya `no_hp` dan `status_aktif` yang dapat diperbarui dan tercatat di Audit Log).
   - *Delete* member dengan **Verifikasi 2 Langkah (Simulasi OTP 6-digit Member)** + pencatatan sisa poin hangus & alasan secara permanen di Audit Log (tanpa syarat saldo harus 0).
3. **Setor Sampah (Konversi Poin Polimorfik):**
   - `SampahKertas`: **150 poin/kg** (bonus **+10%** jika berat $\ge 5$ kg)
   - `SampahPlastik`: **300 poin/kg** (bonus **+15%** jika berat $\ge 5$ kg)
   - `SampahLogam`: **600 poin/kg** (bonus **+5%** jika berat $\ge 5$ kg)
4. **Tarik Poin:**
   - Nilai tukar: **1 poin = Rp 10** (minimum penarikan **1.000 poin** / Rp 10.000).
   - Metode penukaran: **Tunai** atau **E-Wallet**.
5. **Riwayat Transaksi & Audit Log:**
   - 2 tab dalam satu halaman: **Riwayat Transaksi (Immutable Ledger)** dan **Log Aktivitas Admin (Audit Trail)**.
6. **Developer & Contributor + Tema Adaptif:**
   - Tab khusus profil tim pengembang (*Developer & Contributor*) beserta logo resmi di `assets/logo.jpg`.
   - Tema netral **Abu Fasilkom & Gradasi Soft Maroon UNSIKA** dengan **Auto Light/Dark Mode** mengikuti jam lokal sistem (serta tombol toggle manual).

---

## Penerapan 4 Pilar PBO
- **Abstraction:** `abstract class Sampah` mendefinisikan kerangka umum kategori sampah dan kontrak abstract method `hitungPoin(double beratKg)`.
- **Inheritance:** `SampahKertas`, `SampahPlastik`, dan `SampahLogam` mewarisi (`extends`) class `Sampah`.
- **Polymorphism:** Setiap subclass meng-*override* method `hitungPoin(double beratKg)` dengan tarif dasar dan aturan bonus berbeda. Layer DAO cukup memproses referensi bertipe `Sampah`.
- **Encapsulation:** Atribut model (`Customer`, `Admin`, `Sampah`, `Transaksi`, `AuditLog`) menggunakan modifier `private` dengan validasi bisnis pada setter/method (misal menolak berat $\le 0$, menolak penarikan melebihi saldo atau di bawah 1.000 poin).

---

## Keamanan (Security Highlights)
- **No Hardcoded Credentials:** Kredensial database disimpan di file `.env` (dikecualikan oleh `.gitignore`).
- **Anti SQL Injection:** Seluruh query CRUD JDBC menggunakan `PreparedStatement`.
- **Password Hashing:** Password admin di-hash dengan `PBKDF2WithHmacSHA256` dan random salt.
- **Database-Level Guards:** Constraint `CHECK (saldo_poin >= 0)`, `CHECK (berat_kg > 0)`, `CHECK (poin > 0)`, serta transaksi atomik (`commit` / `rollback`).
- **Audit Trail & Immutable Ledger:** Riwayat transaksi tidak dapat dihapus admin dan setiap aksi sensitif (daftar/update/hapus member) tercatat pada `audit_log`.

---

## Struktur Direktori
```text
EcoPoint-DBS/
├── assets/         # Logo resmi aplikasi (logo.jpg)
├── docs/           # Dokumentasi arsitektur, ERD, UML Class Diagram
├── lib/            # Library eksternal (.jar): FlatLaf & PostgreSQL JDBC
├── sql/            # Skrip SQL skema PostgreSQL & dump database
├── src/            # Source code Java (model, util, dao, ui)
├── .env.example    # Template konfigurasi database
└── README.md
```

---

## Panduan Kolaborasi Tim (Git)
1. Clone repository:
   ```bash
   git clone https://github.com/ajinurmjd-dev/EcoPoint-DBS.git
   ```
2. Salin `.env.example` menjadi `.env` dan isi password PostgreSQL lokal Anda.
3. Selalu jalankan `git pull origin main` sebelum mulai bekerja atau menambah file dokumentasi/laporan.
