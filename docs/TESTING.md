# Laporan Pengujian QA (Black-Box Testing) - EcoPoint

**Informasi Pengujian**
- **Nama Aplikasi:** EcoPoint - Sistem Bank Sampah Digital & Daur Ulang
- **Versi / Stack:** Java Swing (Custom UI) + PostgreSQL 18 (JDBC)
- **Penguji (QA):** [Nama Lengkap & NIM]
- **Tanggal Uji:** [DD/MM/YYYY]
- **Lingkungan Uji:** [OS, Resolusi/Scaling Layar, Versi JDK]

**Akun Uji yang Digunakan**
- Super Admin: `admin.ecopoint` / `ecopoint123`
- Operator: `admin1` / `admin123` (atau `admin2` / `admin3`)

---

## 1. Pengujian Autentikasi, Tema & Tampilan UI (GUI)

| Kode | Skenario Uji | Langkah Pengujian | Hasil yang Diharapkan | Hasil Aktual | Status (PASS/FAIL) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| QA-01 | Login dengan akun valid | Masukkan `admin.ecopoint` & `ecopoint123`, klik **Masuk ke Portal** | Berhasil masuk ke Portal Admin, tampil nama/role admin dan badge `PostgreSQL: Connected` | [Isi hasil] | [PASS / FAIL] |
| QA-02 | Login dengan password salah | Masukkan username benar & password salah, klik **Masuk ke Portal** | Muncul pesan error merah, tidak masuk ke Portal Admin | [Isi hasil] | [PASS / FAIL] |
| QA-03 | Tema otomatis di halaman Login | Buka aplikasi pada siang (06:00-17:59) atau malam (18:00-05:59) | Tema Login otomatis Light (siang) / Dark (malam) tanpa tombol toggle manual | [Isi hasil] | [PASS / FAIL] |
| QA-04 | Toggle tema di Portal Admin | Klik tombol `Auto`, `Light`, `Dark` di kanan atas topbar | Seluruh panel, tabel, dropdown (`JComboBox`), dan teks berubah rapi tanpa putih/tidak terbaca | [Isi hasil] | [PASS / FAIL] |
| QA-05 | Responsivitas & Layout (HiDPI) | Buka semua tab (Data Member, Setor, Tarik, Riwayat, Developer), resize window | Avatar bulat rata, chevron dropdown vector muncul jelas, scroll hanya di tabel, tidak ada komponen terpotong | [Isi hasil] | [PASS / FAIL] |

---

## 2. Pengujian CRUD Data Member (Wajib: Read, Update, Delete)

| Kode | Kategori CRUD | Skenario Uji | Langkah Pengujian | Hasil yang Diharapkan | Hasil Aktual | Status (PASS/FAIL) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| QA-06 | **Read** | Menampilkan daftar member & search/filter | Buka tab **Data Member**, cari `"Nadia"` atau `"ECO-1024"` di kolom pencarian | Tabel menampilkan data member dan memfilter baris sesuai kata kunci | [Isi hasil] | [PASS / FAIL] |
| QA-07 | **Create** | Tambah member baru valid | Klik **+ Member Baru**, isi Nama baru & No HP valid (9-15 digit), simpan | Member baru muncul di tabel dengan kode `ECO-xxxx`, saldo `0`, status `AKTIF`, tercatat di Audit Log | [Isi hasil] | [PASS / FAIL] |
| QA-08 | **Create (Negatif)** | Tambah member dengan No HP duplikat / tidak valid | Masukkan No HP milik `ECO-1024` (`0812 8840 1294`) atau No HP < 9 digit | Sistem menolak input dan menampilkan pesan validasi | [Isi hasil] | [PASS / FAIL] |
| QA-09 | **Update** | Ubah No HP member aktif | Pilih member aktif, ubah No HP ke nomor unik baru, klik **Update** | No HP ter-update di tabel dan tercatat di Audit Log (`UPDATE_MEMBER`) | [Isi hasil] | [PASS / FAIL] |
| QA-10 | **Update (Negatif)** | Aktifkan manual member pasif > 90 hari | Pilih `ECO-1021` (Fajar Ramadhan, `NONAKTIF`), coba ubah status jadi `AKTIF` | Sistem menolak perubahan status dan meminta transaksi Setor Sampah | [Isi hasil] | [PASS / FAIL] |
| QA-11 | **Delete (Negatif)** | Hapus member tanpa alasan atau dengan OTP salah | Klik **Hapus Member**, kosongkan alasan atau masukkan 6-digit OTP yang salah | Tombol konfirmasi tetap nonaktif sehingga penghapusan diblokir | [Isi hasil] | [PASS / FAIL] |
| QA-12 | **Delete (2-Step OTP)** | Hapus member dengan alasan + OTP 6-digit benar | Pilih member uji, klik **Hapus Member**, isi alasan, ketik OTP 6-digit yang tampil, konfirmasi | Member terhapus dari tabel `customer`, sisa poin hangus dicatat di Audit Log (`DELETE_MEMBER`), dan histori transaksi snapshot (`id_customer = NULL`) tetap utuh | [Isi hasil] | [PASS / FAIL] |

---

## 3. Pengujian Fitur Transaksi, Riwayat, Audit Log & Database PostgreSQL

| Kode | Skenario Uji | Langkah Pengujian | Hasil yang Diharapkan | Hasil Aktual | Status (PASS/FAIL) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| QA-13 | Setor Sampah + Bonus >= 5 kg | Pilih member, pilih Kertas/Plastik/Logam, input berat `5` kg (Kertas=825, Plastik=1725, Logam=3150 poin), simpan | Saldo poin member bertambah sesuai rumus + bonus, transaksi masuk ke Riwayat | [Isi hasil] | [PASS / FAIL] |
| QA-14 | Setor Sampah berat tidak valid | Input berat `0`, `0.004`, negatif, atau > `100000` kg | Tombol submit nonaktif / sistem menolak transaksi dan saldo tidak berubah | [Isi hasil] | [PASS / FAIL] |
| QA-15 | Tarik Poin valid (Tunai / E-Wallet) | Pilih member `AKTIF` bersaldo >= `1000`, tarik `1000` poin via `TUNAI` atau `E-WALLET` | Saldo berkurang, nilai rupiah (`1 poin = Rp 10`) sesuai, masuk Riwayat | [Isi hasil] | [PASS / FAIL] |
| QA-16 | Tarik Poin gagal (< 1000 / saldo kurang / member NONAKTIF) | Coba tarik `500` poin, tarik melebihi saldo, atau pilih member `NONAKTIF` (`ECO-1021`) | Sistem menolak penarikan dan tombol/pesan validasi muncul jelas | [Isi hasil] | [PASS / FAIL] |
| QA-17 | Filter Riwayat, Audit Log & Export CSV | Buka tab **Riwayat**, filter tipe `SETOR` / `TARIK`, cari keyword, klik **Ekspor CSV** | Data terfilter akurat dan file `.csv` berhasil tersimpan | [Isi hasil] | [PASS / FAIL] |
| QA-18 | Persistensi PostgreSQL lintas sesi | Lakukan tambah member atau setor sampah, tutup aplikasi, lalu jalankan ulang `.\run.bat` | Perubahan data tetap tersimpan dan tampil kembali dari database `ecopoint_db` | [Isi hasil] | [PASS / FAIL] |
| QA-19 | Proteksi Immutability Database | Coba ubah baris `transaksi` atau hapus baris `audit_log` langsung lewat SQL / pgAdmin | PostgreSQL menolak dengan error trigger `immutable` | [Isi hasil] | [PASS / FAIL] |

---

## 4. Temuan Bug / Catatan Perbaikan (Jika Ada)

| No | Kode Uji | Deskripsi Bug / Masalah Tampilan | Screenshot | Tingkat Keparahan (Tinggi/Sedang/Rendah) |
| :--- | :--- | :--- | :--- | :--- |
| 1 | [Contoh: QA-04] | [Contoh: Dropdown di Dark Mode masih putih / tulisan terpotong] | `docs/screenshots/bug-01.png` | [Sedang] |

---

## 5. Lampiran Screenshot Bukti Uji
Taruh gambar screenshot di folder `docs/screenshots/` dan cantumkan di sini:
- `docs/screenshots/01-login.png` - Halaman Login Admin
- `docs/screenshots/02-data-member.png` - Tab Data Member (Light & Dark Mode)
- `docs/screenshots/03-setor-sampah.png` - Transaksi Setor Sampah
- `docs/screenshots/04-tarik-poin.png` - Transaksi Tarik Poin
- `docs/screenshots/05-hapus-otp.png` - Verifikasi 2 Langkah (OTP) Hapus Member
- `docs/screenshots/06-riwayat-audit.png` - Tabel Riwayat Transaksi & Audit Log
