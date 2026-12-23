package com.sisjem.model;

import java.time.LocalDate;

public class Jemaat {
    private int idJemaat;
    private String nik, namaJemaat, jenisKelamin, tempatLahir;
    private LocalDate tanggalLahir;
    private String statusPerkawinan, pendidikan, pekerjaan, noHp;
    private Integer idKeluarga;
    private String namaRayon;
    private String noKK, kepalaKeluarga, alamat, statusDalamKeluarga;

    public Jemaat() {}
    public Jemaat(int idJemaat, String nik, String namaJemaat, String jenisKelamin,
                  String tempatLahir, LocalDate tanggalLahir, String statusPerkawinan,
                  String pendidikan, String pekerjaan, String noHp, Integer idKeluarga) {
        this.idJemaat=idJemaat; this.nik=nik; this.namaJemaat=namaJemaat;
        this.jenisKelamin=jenisKelamin; this.tempatLahir=tempatLahir;
        this.tanggalLahir=tanggalLahir; this.statusPerkawinan=statusPerkawinan;
        this.pendidikan=pendidikan; this.pekerjaan=pekerjaan; this.noHp=noHp;
        this.idKeluarga=idKeluarga;
    }
    public int getIdJemaat(){return idJemaat;} public void setIdJemaat(int v){idJemaat=v;}
    public String getNik(){return nik;} public void setNik(String v){nik=v;}
    public String getNamaJemaat(){return namaJemaat;} public void setNamaJemaat(String v){namaJemaat=v;}
    public String getJenisKelamin(){return jenisKelamin;} public void setJenisKelamin(String v){jenisKelamin=v;}
    public String getTempatLahir(){return tempatLahir;} public void setTempatLahir(String v){tempatLahir=v;}
    public LocalDate getTanggalLahir(){return tanggalLahir;} public void setTanggalLahir(LocalDate v){tanggalLahir=v;}
    public String getStatusPerkawinan(){return statusPerkawinan;} public void setStatusPerkawinan(String v){statusPerkawinan=v;}
    public String getPendidikan(){return pendidikan;} public void setPendidikan(String v){pendidikan=v;}
    public String getPekerjaan(){return pekerjaan;} public void setPekerjaan(String v){pekerjaan=v;}
    public String getNoHp(){return noHp;} public void setNoHp(String v){noHp=v;}
    public Integer getIdKeluarga(){return idKeluarga;} public void setIdKeluarga(Integer v){idKeluarga=v;}
    public String getNamaRayon(){return namaRayon;} public void setNamaRayon(String v){namaRayon=v;}
    public String getNoKK(){return noKK;} public void setNoKK(String v){noKK=v;}
    public String getKepalaKeluarga(){return kepalaKeluarga;} public void setKepalaKeluarga(String v){kepalaKeluarga=v;}
    public String getAlamat(){return alamat;} public void setAlamat(String v){alamat=v;}
    public String getStatusDalamKeluarga(){return statusDalamKeluarga;} public void setStatusDalamKeluarga(String v){statusDalamKeluarga=v;}
    @Override public String toString(){return namaJemaat==null?"Jemaat belum bernama":namaJemaat;}
}
