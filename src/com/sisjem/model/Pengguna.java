package com.sisjem.model;

public abstract class Pengguna {
    private int idPengguna;
    private String username;
    private String role;
    private Integer idRayon;

    public Pengguna(int idPengguna, String username, String role, Integer idRayon) {
        this.idPengguna = idPengguna;
        this.username = username;
        this.role = role;
        this.idRayon = idRayon;
    }
    public abstract String getHakAkses();
    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public Integer getIdRayon() { return idRayon; }
    public void setIdRayon(Integer idRayon) { this.idRayon = idRayon; }
}
