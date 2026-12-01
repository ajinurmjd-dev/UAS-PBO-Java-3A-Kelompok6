-- =============================================================================
-- EcoPoint - Seed Data Dummy Awal (Idempotent & Rekonsiliasi Ledger)
-- Jalankan setelah schema.sql dan setelah tabel admin terisi (via login/AdminDAO)
-- =============================================================================

INSERT INTO customer (kode_member, nama, no_hp, status_aktif, saldo_poin, terakhir_setor, tanggal_daftar)
VALUES
    ('ECO-1024', 'Nadia Putri', '0812 8840 1294', 'AKTIF', 2430,
        CURRENT_TIMESTAMP - INTERVAL '2 days', CURRENT_TIMESTAMP - INTERVAL '10 months'),
    ('ECO-1023', 'Rizky Pratama', '0857 1192 0831', 'AKTIF', 1850,
        CURRENT_TIMESTAMP - INTERVAL '10 days', CURRENT_TIMESTAMP - INTERVAL '9 months'),
    ('ECO-1021', 'Fajar Ramadhan', '0813 9931 4022', 'NONAKTIF', 450,
        CURRENT_TIMESTAMP - INTERVAL '121 days', CURRENT_TIMESTAMP - INTERVAL '14 months'),
    ('ECO-1018', 'Siti Nurhaliza', '0896 2201 8845', 'AKTIF', 3210,
        CURRENT_TIMESTAMP - INTERVAL '3 days', CURRENT_TIMESTAMP - INTERVAL '11 months'),
    ('ECO-1015', 'Dimas Saputra', '0821 6204 3381', 'AKTIF', 980,
        CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '8 months')
ON CONFLICT DO NOTHING;

DO $$
DECLARE
    v_admin_id INTEGER;
BEGIN
    SELECT id_admin INTO v_admin_id
    FROM admin
    WHERE LOWER(username) = 'admin.ecopoint'
    LIMIT 1;

    IF v_admin_id IS NULL THEN
        RAISE NOTICE 'Tabel admin belum terisi; transaksi dummy dilewati sampai AdminDAO.ensureSeedAdmins() berjalan.';
        RETURN;
    END IF;

    INSERT INTO transaksi (
        id_customer, kode_member_snapshot, nama_member_snapshot, id_admin,
        jenis_transaksi, kategori_sampah, berat_kg, metode_tarik,
        poin, nilai_rupiah, keterangan, tanggal
    )
    SELECT
        c.id_customer, c.kode_member, c.nama, v_admin_id,
        v.jenis_transaksi, v.kategori_sampah, v.berat_kg, v.metode_tarik,
        v.poin, v.nilai_rupiah, v.keterangan, v.tanggal
    FROM (
        VALUES
            ('ECO-1024', 'SETOR', 'PLASTIK', 0.35::NUMERIC(10,2), NULL, 105, 1050,
                'Seed saldo awal plastik terpilah', CURRENT_TIMESTAMP - INTERVAL '10 days'),
            ('ECO-1024', 'SETOR', 'LOGAM', 2.50::NUMERIC(10,2), NULL, 1500, 15000,
                'Seed kaleng aluminium & tembaga', CURRENT_TIMESTAMP - INTERVAL '5 days'),
            ('ECO-1024', 'SETOR', 'KERTAS', 5.00::NUMERIC(10,2), NULL, 825, 8250,
                'Kardus dan kertas arsip (+10% bonus >=5kg)', CURRENT_TIMESTAMP - INTERVAL '2 days'),
            ('ECO-1023', 'SETOR', 'LOGAM', 4.75::NUMERIC(10,2), NULL, 2850, 28500,
                'Seed besi & kaleng bekas', CURRENT_TIMESTAMP - INTERVAL '10 days'),
            ('ECO-1023', 'TARIK', NULL, NULL::NUMERIC(10,2), 'E-WALLET', 1000, 10000,
                'DANA 0857 1192 0831', CURRENT_TIMESTAMP - INTERVAL '2 days'),
            ('ECO-1021', 'SETOR', 'KERTAS', 3.00::NUMERIC(10,2), NULL, 450, 4500,
                'Seed setoran kertas arsip lama', CURRENT_TIMESTAMP - INTERVAL '121 days'),
            ('ECO-1018', 'SETOR', 'LOGAM', 3.25::NUMERIC(10,2), NULL, 1950, 19500,
                'Seed logam campuran bersih', CURRENT_TIMESTAMP - INTERVAL '19 days'),
            ('ECO-1018', 'SETOR', 'PLASTIK', 4.20::NUMERIC(10,2), NULL, 1260, 12600,
                'Botol PET bersih terpilah', CURRENT_TIMESTAMP - INTERVAL '3 days'),
            ('ECO-1015', 'SETOR', 'KERTAS', 0.53::NUMERIC(10,2), NULL, 80, 800,
                'Seed kertas HVS bekas', CURRENT_TIMESTAMP - INTERVAL '27 days'),
            ('ECO-1015', 'SETOR', 'LOGAM', 1.50::NUMERIC(10,2), NULL, 900, 9000,
                'Kaleng aluminium dan besi', CURRENT_TIMESTAMP - INTERVAL '5 days')
    ) AS v(kode_member, jenis_transaksi, kategori_sampah, berat_kg, metode_tarik, poin, nilai_rupiah, keterangan, tanggal)
    JOIN customer c ON c.kode_member = v.kode_member
    WHERE NOT EXISTS (
        SELECT 1
        FROM transaksi t
        WHERE t.kode_member_snapshot = v.kode_member
          AND t.keterangan = v.keterangan
    );
END $$;

SELECT setval(
    'seq_kode_member',
    GREATEST(
        1000,
        COALESCE((SELECT MAX(CAST(SUBSTRING(kode_member FROM '^ECO-([0-9]+)$') AS BIGINT)) FROM customer), 1000),
        COALESCE((SELECT MAX(CAST(SUBSTRING(kode_member_snapshot FROM '^ECO-([0-9]+)$') AS BIGINT)) FROM transaksi), 1000),
        COALESCE((SELECT MAX(CAST(SUBSTRING(target_kode_member FROM '^ECO-([0-9]+)$') AS BIGINT)) FROM audit_log), 1000)
    ),
    true
);
