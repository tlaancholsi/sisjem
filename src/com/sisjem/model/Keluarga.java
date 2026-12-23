package com.sisjem.model;

public class Keluarga {
    private int idKeluarga;
    private String noKK, kepalaKeluarga, alamat, namaRayon;
    private int idRayon;

    public Keluarga() {}
    public Keluarga(int idKeluarga, String noKK, String kepalaKeluarga,
                    String alamat, int idRayon, String namaRayon) {
        this.idKeluarga=idKeluarga; this.noKK=noKK; this.kepalaKeluarga=kepalaKeluarga;
        this.alamat=alamat; this.idRayon=idRayon; this.namaRayon=namaRayon;

        
    }
    public int getIdKeluarga(){return idKeluarga;}
    public void setIdKeluarga(int v){idKeluarga=v;}
    public String getNoKK(){return noKK;}
    public void setNoKK(String v){noKK=v;}
    public String getKepalaKeluarga(){return kepalaKeluarga;}
    public void setKepalaKeluarga(String v){kepalaKeluarga=v;}
    public String getAlamat(){return alamat;}
    public void setAlamat(String v){alamat=v;}
    public int getIdRayon(){return idRayon;}
    public void setIdRayon(int v){idRayon=v;}
    public String getNamaRayon(){return namaRayon;}
    public void setNamaRayon(String v){namaRayon=v;}

     @Override
    public String toString() {
        return kepalaKeluarga + " (KK " + noKK + ") - " + namaRayon;
    }
}
