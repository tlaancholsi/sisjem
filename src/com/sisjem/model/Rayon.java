package com.sisjem.model;

public class Rayon {
    private int idRayon;
    private String namaRayon, keterangan;
    private Integer idKoordinator, idSekretaris, idBendahara;
    private String namaKoordinator, namaSekretaris, namaBendahara;
    public Rayon() {}
    public Rayon(int idRayon, String namaRayon, String keterangan) { this.idRayon=idRayon; this.namaRayon=namaRayon; this.keterangan=keterangan; }
    public int getIdRayon(){return idRayon;} public void setIdRayon(int v){idRayon=v;}
    public String getNamaRayon(){return namaRayon;} public void setNamaRayon(String v){namaRayon=v;}
    public String getKeterangan(){return keterangan;} public void setKeterangan(String v){keterangan=v;}
    public Integer getIdKoordinator(){return idKoordinator;} public void setIdKoordinator(Integer v){idKoordinator=v;}
    public Integer getIdSekretaris(){return idSekretaris;} public void setIdSekretaris(Integer v){idSekretaris=v;}
    public Integer getIdBendahara(){return idBendahara;} public void setIdBendahara(Integer v){idBendahara=v;}
    public String getNamaKoordinator(){return namaKoordinator;} public void setNamaKoordinator(String v){namaKoordinator=v;}
    public String getNamaSekretaris(){return namaSekretaris;} public void setNamaSekretaris(String v){namaSekretaris=v;}
    public String getNamaBendahara(){return namaBendahara;} public void setNamaBendahara(String v){namaBendahara=v;}
    @Override public String toString(){return namaRayon;}
}
