package com.sisjem.model;

public class AdminRayon extends Pengguna {
    public AdminRayon(int id, String username, String role, Integer idRayon) {
        super(id, username, role, idRayon);
    }
    @Override public String getHakAkses() { return "Mengelola rayon sendiri"; }
}
