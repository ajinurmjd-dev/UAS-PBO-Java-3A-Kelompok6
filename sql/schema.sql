-- =============================================================================
-- EcoPoint DBS — Skema Database PostgreSQL
-- Sistem Bank Sampah Digital & Daur Ulang (Membership Swasta / POV Admin)
-- =============================================================================

CREATE TABLE IF NOT EXISTS admin (
    id_admin      SERIAL PRIMARY KEY,
    username      VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nama_admin    VARCHAR(100) NOT NULL,
    role          VARCHAR(30) NOT NULL DEFAULT 'OPERATOR',
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS customer (
    id_customer    SERIAL PRIMARY KEY,
    kode_member    VARCHAR(20) NOT NULL UNIQUE,
    nama           VARCHAR(100) NOT NULL,
    no_hp          VARCHAR(20) NOT NULL UNIQUE,
    status_aktif   VARCHAR(15) NOT NULL DEFAULT 'AKTIF'
                   CHECK (status_aktif IN ('AKTIF', 'NONAKTIF')),
    saldo_poin     INTEGER NOT NULL DEFAULT 0
                   CHECK (saldo_poin >= 0),
    terakhir_setor TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tanggal_daftar TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS transaksi (
    id_transaksi         SERIAL PRIMARY KEY,
    id_customer          INTEGER REFERENCES customer(id_customer) ON DELETE SET NULL,
    kode_member_snapshot VARCHAR(20) NOT NULL,
    nama_member_snapshot VARCHAR(100) NOT NULL,
    id_admin             INTEGER NOT NULL REFERENCES admin(id_admin),
    jenis_transaksi      VARCHAR(10) NOT NULL
                         CHECK (jenis_transaksi IN ('SETOR', 'TARIK')),
    kategori_sampah      VARCHAR(20)
                         CHECK (kategori_sampah IS NULL OR kategori_sampah IN ('KERTAS', 'PLASTIK', 'LOGAM')),
    berat_kg             NUMERIC(10, 2)
                         CHECK (berat_kg IS NULL OR berat_kg > 0),
    metode_tarik         VARCHAR(20)
                         CHECK (metode_tarik IS NULL OR metode_tarik IN ('TUNAI', 'E-WALLET')),
    poin                 INTEGER NOT NULL CHECK (poin > 0),
    nilai_rupiah         INTEGER NOT NULL CHECK (nilai_rupiah > 0),
    keterangan           TEXT,
    tanggal              TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Validasi integritas berdasarkan jenis transaksi
    CONSTRAINT chk_setor_fields CHECK (
        (jenis_transaksi = 'SETOR' AND kategori_sampah IS NOT NULL AND berat_kg IS NOT NULL AND metode_tarik IS NULL)
        OR
        (jenis_transaksi = 'TARIK' AND metode_tarik IS NOT NULL AND kategori_sampah IS NULL AND berat_kg IS NULL)
    )
);

CREATE TABLE IF NOT EXISTS audit_log (
    id_log             SERIAL PRIMARY KEY,
    id_admin           INTEGER NOT NULL REFERENCES admin(id_admin),
    aksi               VARCHAR(40) NOT NULL,
    target_kode_member VARCHAR(20) NOT NULL,
    detail_aktivitas   TEXT NOT NULL,
    waktu              TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Index untuk mempercepat fitur Search & Filter di GUI
CREATE INDEX IF NOT EXISTS idx_customer_kode ON customer(kode_member);
CREATE INDEX IF NOT EXISTS idx_customer_nama ON customer(nama);
CREATE INDEX IF NOT EXISTS idx_customer_terakhir_setor ON customer(terakhir_setor);
CREATE INDEX IF NOT EXISTS idx_transaksi_tanggal ON transaksi(tanggal DESC);
CREATE INDEX IF NOT EXISTS idx_transaksi_jenis ON transaksi(jenis_transaksi);
CREATE INDEX IF NOT EXISTS idx_audit_waktu ON audit_log(waktu DESC);

-- Catatan: Akun admin awal (admin1, admin2, admin3) akan di-seed dengan aman
-- menggunakan PasswordUtil (PBKDF2WithHmacSHA256 + random salt) saat aplikasi dijalankan.
