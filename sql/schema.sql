-- =============================================================================
-- EcoPoint - Skema Database PostgreSQL
-- Sistem Bank Sampah Digital & Daur Ulang (Membership Swasta / POV Admin)
-- =============================================================================

CREATE SEQUENCE IF NOT EXISTS seq_kode_member START WITH 1001 INCREMENT BY 1;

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

-- Hapus index duplikat / kurang selektif jika ada dari instalasi sebelumnya
DROP INDEX IF EXISTS idx_customer_kode;
DROP INDEX IF EXISTS idx_customer_nama;
DROP INDEX IF EXISTS idx_customer_terakhir_setor;
DROP INDEX IF EXISTS idx_transaksi_tanggal;
DROP INDEX IF EXISTS idx_transaksi_jenis;
DROP INDEX IF EXISTS idx_audit_waktu;

-- Constraint unik tambahan & index teroptimasi untuk query JDBC
CREATE UNIQUE INDEX IF NOT EXISTS uq_admin_username_lower ON admin (LOWER(username));
CREATE UNIQUE INDEX IF NOT EXISTS uq_customer_no_hp_digits
    ON customer ((regexp_replace(no_hp, '[^0-9]', '', 'g')));
CREATE INDEX IF NOT EXISTS idx_customer_active_terakhir_setor
    ON customer (terakhir_setor) WHERE status_aktif = 'AKTIF';

CREATE INDEX IF NOT EXISTS idx_transaksi_id_customer
    ON transaksi (id_customer) WHERE id_customer IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_transaksi_id_admin ON transaksi (id_admin);
CREATE INDEX IF NOT EXISTS idx_transaksi_tanggal_id
    ON transaksi (tanggal DESC, id_transaksi DESC);
CREATE INDEX IF NOT EXISTS idx_transaksi_jenis_tanggal_id
    ON transaksi (jenis_transaksi, tanggal DESC, id_transaksi DESC);

CREATE INDEX IF NOT EXISTS idx_audit_log_id_admin ON audit_log (id_admin);
CREATE INDEX IF NOT EXISTS idx_audit_waktu_id ON audit_log (waktu DESC, id_log DESC);

-- Proteksi immutability tingkat database pada ledger transaksi dan audit_log
CREATE OR REPLACE FUNCTION fn_prevent_audit_log_mutation()
RETURNS TRIGGER AS $$
BEGIN
    RAISE EXCEPTION 'audit_log bersifat immutable dan tidak dapat diubah atau dihapus.';
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_audit_log_immutable ON audit_log;
CREATE TRIGGER trg_audit_log_immutable
BEFORE UPDATE OR DELETE ON audit_log
FOR EACH ROW EXECUTE FUNCTION fn_prevent_audit_log_mutation();

CREATE OR REPLACE FUNCTION fn_prevent_transaksi_delete()
RETURNS TRIGGER AS $$
BEGIN
    RAISE EXCEPTION 'transaksi bersifat immutable dan tidak dapat dihapus.';
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_transaksi_no_delete ON transaksi;
CREATE TRIGGER trg_transaksi_no_delete
BEFORE DELETE ON transaksi
FOR EACH ROW EXECUTE FUNCTION fn_prevent_transaksi_delete();

CREATE OR REPLACE FUNCTION fn_prevent_transaksi_update()
RETURNS TRIGGER AS $$
BEGIN
    -- Izinkan hanya FK CASCADE ON DELETE SET NULL saat member dihapus permanen
    IF OLD.id_customer IS NOT NULL
       AND NEW.id_customer IS NULL
       AND NEW.id_transaksi = OLD.id_transaksi
       AND NEW.kode_member_snapshot IS NOT DISTINCT FROM OLD.kode_member_snapshot
       AND NEW.nama_member_snapshot IS NOT DISTINCT FROM OLD.nama_member_snapshot
       AND NEW.id_admin = OLD.id_admin
       AND NEW.jenis_transaksi IS NOT DISTINCT FROM OLD.jenis_transaksi
       AND NEW.kategori_sampah IS NOT DISTINCT FROM OLD.kategori_sampah
       AND NEW.berat_kg IS NOT DISTINCT FROM OLD.berat_kg
       AND NEW.metode_tarik IS NOT DISTINCT FROM OLD.metode_tarik
       AND NEW.poin = OLD.poin
       AND NEW.nilai_rupiah = OLD.nilai_rupiah
       AND NEW.keterangan IS NOT DISTINCT FROM OLD.keterangan
       AND NEW.tanggal IS NOT DISTINCT FROM OLD.tanggal THEN
        RETURN NEW;
    END IF;
    RAISE EXCEPTION 'transaksi bersifat immutable dan tidak dapat diubah.';
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_transaksi_no_update ON transaksi;
CREATE TRIGGER trg_transaksi_no_update
BEFORE UPDATE ON transaksi
FOR EACH ROW EXECUTE FUNCTION fn_prevent_transaksi_update();

-- Catatan: Akun admin awal (admin.ecopoint, admin1, admin2, admin3) di-seed aman
-- menggunakan PasswordUtil (PBKDF2WithHmacSHA256 + random salt) melalui AdminDAO.
