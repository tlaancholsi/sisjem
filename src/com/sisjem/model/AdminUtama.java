package com.sisjem.model;

public class AdminUtama extends Pengguna {
    public AdminUtama(int id, String username, String role, Integer idRayon) {
        super(id, username, role, idRayon);
    }
    @Override public String getHakAkses() { return "Mengelola seluruh rayon"; }
}
