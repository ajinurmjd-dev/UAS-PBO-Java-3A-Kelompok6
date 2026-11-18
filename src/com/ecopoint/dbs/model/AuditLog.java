package com.ecopoint.dbs.model;

import java.time.LocalDateTime;

/**
 * Model catatan jejak aktivitas sensitif admin (Audit Trail).
 */
public class AuditLog {

    private final int idLog;
    private final int idAdmin;
    private final String namaAdmin;
    private final String aksi;
    private final String targetKodeMember;
    private final String detailAktivitas;
    private final LocalDateTime waktu;

    public AuditLog(
            int idLog,
            int idAdmin,
            String namaAdmin,
            String aksi,
            String targetKodeMember,
            String detailAktivitas,
            LocalDateTime waktu) {
        this.idLog = idLog;
        this.idAdmin = idAdmin;
        this.namaAdmin = namaAdmin;
        this.aksi = aksi;
        this.targetKodeMember = targetKodeMember;
        this.detailAktivitas = detailAktivitas;
        this.waktu = waktu;
    }

    public int getIdLog() {
        return idLog;
    }

    public int getIdAdmin() {
        return idAdmin;
    }

    public String getNamaAdmin() {
        return namaAdmin;
    }

    public String getAksi() {
        return aksi;
    }

    public String getTargetKodeMember() {
        return targetKodeMember;
    }

    public String getDetailAktivitas() {
        return detailAktivitas;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }
}
