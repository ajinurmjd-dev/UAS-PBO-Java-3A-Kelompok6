# EcoPoint-DBS : Konteks Lengkap Presentasi & Live Coding UAS PBO

> **Instruksi untuk AI (Gemini):**
> Kamu adalah asisten persiapan presentasi UAS Pemrograman Berorientasi Objek (PBO) untuk aplikasi **EcoPoint - Sistem Bank Sampah Digital & Daur Ulang**.
> Setiap kali saya bertanya, jawab dengan **SINGKAT, TO-THE-POINT, dan SIAP DIUCAPKAN** (maksimal 3-5 poin), lengkap dengan **nama file dan nomor baris** jika berkaitan dengan kode atau ubah tampilan.

---

## 1. Identitas & Ringkasan Project

- **Nama Aplikasi:** EcoPoint - Sistem Bank Sampah Digital & Daur Ulang
- **Mata Kuliah:** Pemrograman Berorientasi Objek (PBO) - Fakultas Ilmu Komputer, Universitas Singaperbangsa Karawang (UNSIKA)
- **Tim Pengembang:**
  1. Muhammad Aji Nur Majid (`2510631250037`)
  2. Savina Hayati Ramadhani (`2510631250046`)
  3. Line Budiarti (`2510631250007`)
- **Repositori GitHub:** `https://github.com/ajinurmjd-dev/EcoPoint-DBS` (branch `main`)
- **Tech Stack:**
  - Bahasa & GUI: **Java JDK 25**, **Java Swing Custom UI** (Java2D custom tanpa FlatLaf)
  - Database: **PostgreSQL 18** + JDBC Driver (`lib/postgresql-42.7.14.jar`)
  - Konfigurasi & Keamanan: `.env` (`EnvLoader`), `PBKDF2WithHmacSHA256` + Salt (`PasswordUtil`)
- **Cara Compile & Jalankan Cepat:** Buka terminal di `d:\EcoPoint-DBS`, lalu jalankan:
  ```bat
  .\run.bat
  ```

---

## 2. Alur Perjalanan Data di 25 File Java (Front-End -> Back-End -> Database)

Semua file berada di bawah `src/com/ecopoint/dbs/`:

1. **Front-End / `ui` (9 File):**
   `LoginFrame`, `MainFrame`, `MembersPanel`, `DepositPanel`, `WithdrawPanel`, `HistoryPanel`, `DeleteMemberDialog`, `AboutPanel`, `UiFactory`.
   *Tugas:* Menampilkan layar interaktif, menerima input admin, memvalidasi input awal, dan memanggil DAO/Model. File UI tidak menulis query SQL langsung.
2. **Model / `model` (8 File):**
   `Sampah` (abstract), `SampahKertas`, `SampahPlastik`, `SampahLogam`, `Customer`, `Admin`, `Transaksi`, `AuditLog`.
   *Tugas:* Membungkus data entitas (enkapsulasi) dan menghitung konversi poin sampah + bonus secara OOP.
3. **Back-End / `dao` (3 File):**
   `AdminDAO` (login), `CustomerDAO` (CRUD member), `TransaksiDAO` (setor sampah & tarik poin + riwayat/audit).
   *Tugas:* Menjadi kurir query SQL yang aman ke PostgreSQL memakai `PreparedStatement`.
4. **Konfigurasi & Utilitas / `util` + Entry Point (4 + 1 File):**
   `EnvLoader` (baca `.env`), `DatabaseConfig` (buka koneksi JDBC), `PasswordUtil` (hash & verifikasi PBKDF2), `ThemeManager` (warna Light/Dark & font), plus `EcoPointApp.java` (`main` entry point).
5. **Database PostgreSQL 18 (4 Tabel):**
   `admin`, `customer`, `transaksi`, `audit_log` (`sql/schema.sql`, `sql/ecopoint_dump.sql`, `sql/seed_dummy.sql`).

---

## 3. Implementasi 4 Pilar PBO (A-I-P-E)

1. **Abstraction (`model/Sampah.java`):**
   - `public abstract class Sampah` (kerangka umum kategori sampah, tidak bisa dibuat objek langsung dengan `new Sampah()`).
   - Kontrak method abstrak: `public abstract int hitungPoin(double beratKg);` (baris 75) dan `public abstract double getPersentaseBonus();` (baris 80).
   - Helper induk yang dipakai semua turunan: `BATAS_BERAT_BONUS_KG = 5.0` (baris 12), `normalisasiBerat(double beratKg)` (baris 40), `hitungPoinDenganBonus(double beratKg, double persentaseBonus)` (baris 62).
2. **Inheritance (`model/SampahKertas.java`, `SampahPlastik.java`, `SampahLogam.java`):**
   - Ketiganya menggunakan `extends Sampah` (baris 7), memanggil `super(...)`, dan mengisi tarif spesifik masing-masing:
     - `SampahKertas`: **150 poin/kg**, bonus **+10%** jika berat >= 5 kg (baris 9-10).
     - `SampahPlastik`: **300 poin/kg**, bonus **+15%** jika berat >= 5 kg (baris 9-10).
     - `SampahLogam`: **600 poin/kg**, bonus **+5%** jika berat >= 5 kg (baris 9-10).
   - Contoh hitung setoran 5 kg: Kertas = `825` pts, Plastik = `1.725` pts, Logam = `3.150` pts.
3. **Polymorphism (`ui/DepositPanel.java` & `dao/TransaksiDAO.java`):**
   - Di `DepositPanel.java` baris 55, pilihan sampah disimpan dalam array bertipe induk `Sampah[]`: `{ new SampahKertas(), new SampahPlastik(), new SampahLogam() }`.
   - Saat menghitung atau menyimpan setoran, program memanggil `s.hitungPoin(berat)` secara polimorfik tanpa `if-else` panjang per kategori.
4. **Encapsulation (`model/Customer.java`):**
   - Atribut penting (`kodeMember`, `nama`, `noHp`, `saldoPoin`, `statusAktif`, dll.) semuanya `private`.
   - Saldo poin tidak bisa diubah bebas dari luar, hanya bisa lewat method terkontrol `tambahPoin()` dan `tarikPoin()` yang memvalidasi agar saldo tidak negatif.
   - Konstanta konversi rupiah: `NILAI_RUPIAH_PER_POIN = 10` (baris 14, artinya `1 poin = Rp 10`).

---

## 4. Koneksi JDBC, CRUD, & Pengamanan Data

- **Alur Koneksi Database:**
  1. Kredensial DB (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`) disimpan di file `.env` (terpisah dari source code, `.env` di-ignore oleh Git).
  2. `util/EnvLoader.java` membaca isi `.env`.
  3. `util/DatabaseConfig.java` (baris 62-73) menyusun JDBC URL dan memanggil `DriverManager.getConnection(...)` dengan driver `postgresql-42.7.14.jar`.
  4. Semua class di `dao/` memanggil `DatabaseConfig.getConnection()` dan menggunakan **`PreparedStatement`** (parameter `?`) agar aman dari SQL Injection (pencarian `LIKE` memakai `ESCAPE '!'`).
- **Peta CRUD Lengkap (`dao/CustomerDAO.java`):**
  - **Create:** `insert()` + `generateKodeMember()` (kode otomatis `ECO-xxxx`, menolak No. HP duplikat).
  - **Read:** `findAll()` (tampilkan data member ke tabel Swing + filter pencarian kode/nama & status).
  - **Update:** `updateNoHpAndStatus()` (kode member, nama, dan saldo dikunci agar tidak disalahgunakan; perubahan No. HP & status dicatat ke `audit_log`; aktivasi manual member pasif > 90 hari ditolak).
  - **Delete:** `deleteWithAudit()` (verifikasi 2 langkah dengan OTP di `DeleteMemberDialog`; riwayat transaksi lama tetap aman lewat `ON DELETE SET NULL` + penyimpanan `kode_member_snapshot` & `nama_member_snapshot`).
- **Keamanan & Keandalan Transaksi:**
  - **Password Login:** `PasswordUtil` memakai `PBKDF2WithHmacSHA256` + salt (one-way hash; saat login input di-hash ulang dan dibandingkan).
  - **Presisi & Anti-Dobel:** Berat menggunakan `BigDecimal` skala `NUMERIC(10, 2)` (`RoundingMode.HALF_UP`). Di `TransaksiDAO.java`, setor dan tarik memakai transaksi atomik (`setAutoCommit(false)`, `SELECT ... FOR UPDATE` pessimistic row lock pada baris `customer`, `commit()`, atau `rollback()` jika gagal). Minimal tarik poin adalah `1.000` poin hanya untuk member `AKTIF`.
  - **Ledger Anti-Manipulasi:** 3 trigger PostgreSQL (`trg_audit_log_immutable`, `trg_transaksi_no_delete`, `trg_transaksi_no_update`) memblokir edit/hapus pada tabel `transaksi` dan `audit_log`.

---

## 5. Peta Cepat Live Coding (Edit Teks, Warna, Tarif, & Aturan)

> **Langkah eksekusi:** Buka file di VS Code (`Ctrl + Shift + F` jika perlu cari teks) -> edit -> `Ctrl + S` -> tutup jendela app lama -> jalankan `.\run.bat`.

### A. Pusat Warna Global -> `util/ThemeManager.java` (baris 79-145)
Format setiap method warna: `currentDarkMode ? new Color(WARNA_DARK) : new Color(WARNA_LIGHT);`
- Background utama: `bg()` (baris 79-81)
- Sidebar kiri: `sidebar()` (baris 83-85)
- Kartu / panel / input: `card()` (baris 87-89), `inputBg()` (baris 103-105)
- Teks utama & teks muted: `text()` (baris 99-101), `muted()` (baris 95-97)
- Aksen merah/rose: `rose()` (baris 111-113)
- Hijau (Member Aktif / Setor): `green()` (baris 119-121)
- Kuning/Emas (Poin / Nonaktif): `gold()` (baris 127-129)
- Merah bahaya / error: `danger()` (baris 135-137)

### B. Warna Gradasi Khusus (Banner & Tombol)
- Banner Dashboard (`RINGKASAN HARI INI`): `ui/MembersPanel.java` baris 129 (`new Color(0xDC2626), new Color(0x9A3412)`)
- Tombol `+ Member Baru`: `ui/MembersPanel.java` baris 428
- Tombol `Update`: `ui/MembersPanel.java` baris 377
- Menu Sidebar aktif: `ui/MainFrame.java` baris 523
- Tombol `Masuk ke Portal` (Login): `ui/LoginFrame.java` baris 175

### C. Ubah Teks GUI Dashboard & Frame
- **`ui/MainFrame.java`:**
  - Judul window: baris 90 (`"EcoPoint - Admin Portal"`)
  - Brand sidebar: baris 165 (`"EcoPoint"`)
  - Label menu sidebar: baris 184-187 (`"Data Member"`, `"Setor Sampah"`, `"Tarik Poin"`, `"Riwayat & Audit Log"`)
  - Judul topbar per halaman: baris 291 & 337-358
- **`ui/MembersPanel.java`:**
  - Eyebrow banner: baris 137 (`"RINGKASAN HARI INI"`)
  - Subjudul banner: baris 143 (`"Operasional bank sampah berjalan normal."`)
  - Sapaan waktu: baris 896-902 (`"Selamat pagi/siang/sore/malam, Admin"`)
  - Kartu KPI 1, 2, 3: baris 183 (`"Total Member"`), baris 187 (`"Member Aktif"`), baris 190 (`"Total Saldo Poin"` & `"1 poin = Rp 10"`)
  - Header tabel & tombol: baris 417 (`"DATABASE MEMBER"`), baris 420 (`"Daftar Member"`), baris 428 (`"+ Member Baru"`)

### D. Ubah Aturan Bisnis, Tarif, & Kategori Sampah
- Tarif & bonus per kg: `model/SampahKertas.java`, `SampahPlastik.java`, `SampahLogam.java` baris 9-10 (`POIN_PER_KG`, `PERSENTASE_BONUS`).
- Batas minimal berat bonus (`5.0` kg): `model/Sampah.java` baris 12 (`BATAS_BERAT_BONUS_KG`).
- Kurs rupiah per poin (`10`): `model/Customer.java` baris 14 (`NILAI_RUPIAH_PER_POIN`).
- Preset nominal tombol cepat Tarik Poin: `ui/WithdrawPanel.java` baris 239 (`{1000, 1500, 2000}`).
- Tambah jenis sampah baru (misal `SampahKaca`): copy `SampahKertas.java` -> ubah nama class & tarif -> daftarkan `new SampahKaca()` di array `ui/DepositPanel.java` baris 55. **Catatan penting:** di `sql/schema.sql` baris 39 ada constraint PostgreSQL `CHECK (kategori_sampah IS NULL OR kategori_sampah IN ('KERTAS', 'PLASTIK', 'LOGAM'))`, sehingga constraint DB harus di-update jika ingin menyimpan kategori baru ke database.

---

## 6. Jawaban Standar Jika Dosen Tanya Tentang Penggunaan AI

> "Iya Pak/Bu, kami menggunakan AI sebagai asisten (pair programming) untuk mencari konsep styling GUI custom Java Swing dan referensi keamanan query/hashing. Namun perancangan alur bisnis, 4 pilar OOP (`Sampah` dan turunannya), struktur 4 tabel PostgreSQL, penguncian update/delete, serta pengujian sistem kami rancang dan pahami sendiri bersama tim."
