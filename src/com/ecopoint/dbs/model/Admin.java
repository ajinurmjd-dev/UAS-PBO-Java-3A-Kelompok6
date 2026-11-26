package com.ecopoint.dbs.model;

/**
 * Model data Admin / Operator yang terautentikasi pada EcoPoint.
 */
public class Admin {

    // encapsulasi private untuk mencegah manipulasi langsung di luar proses autentikasi dan manajemen admin.
    private final int idAdmin;
    private final String username;
    private final String namaAdmin;
    private final String role;

    public Admin(int idAdmin, String username, String namaAdmin, String role) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username admin tidak boleh kosong.");
        }
        if (namaAdmin == null || namaAdmin.isBlank()) {
            throw new IllegalArgumentException("Nama admin tidak boleh kosong.");
        }
        this.idAdmin = idAdmin;
        this.username = username.trim();
        this.namaAdmin = namaAdmin.trim();
        this.role = (role == null || role.isBlank()) ? "OPERATOR" : role.trim().toUpperCase();
    }

    public int getIdAdmin() {
        return idAdmin;
    }

    public String getUsername() {
        return username;
    }

    public String getNamaAdmin() {
        return namaAdmin;
    }

    public String getRole() {
        return role;
    }
}
