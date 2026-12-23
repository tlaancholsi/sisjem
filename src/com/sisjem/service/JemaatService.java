package com.sisjem.service;

import com.sisjem.dao.JemaatDAO;
import com.sisjem.model.Jemaat;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

public class JemaatService {
    private final JemaatDAO dao;
    public JemaatService(JemaatDAO dao){this.dao=dao;}
    public void validasi(Jemaat j){
        if(j.getNamaJemaat()==null || j.getNamaJemaat().isBlank())
            throw new IllegalArgumentException("Nama jemaat wajib diisi.");
        if(j.getJenisKelamin()==null || j.getJenisKelamin().isBlank())
            throw new IllegalArgumentException("Jenis kelamin wajib dipilih.");
        if(j.getNik()!=null && !j.getNik().isBlank() && !j.getNik().trim().matches("\\d{16}"))
            throw new IllegalArgumentException("NIK harus terdiri dari 16 angka.");
    }
    public boolean tambah(Jemaat j) throws Exception {
        validasi(j);
        try { return dao.tambah(j); }
        catch (SQLIntegrityConstraintViolationException e) { throw nikGanda(e); }
    }
    public boolean ubah(Jemaat j) throws Exception {
        validasi(j);
        try { return dao.ubah(j); }
        catch (SQLIntegrityConstraintViolationException e) { throw nikGanda(e); }
    }
    // Pesan yang mudah dibaca, menggantikan pesan mentah "Duplicate entry ... for key ...".
    private IllegalArgumentException nikGanda(SQLIntegrityConstraintViolationException e){
        return new IllegalArgumentException("NIK sudah terdaftar pada jemaat lain.");
    }
    public boolean hapus(int id) throws Exception {return dao.hapus(id);}
    public List<Jemaat> semua() throws Exception {return dao.semua();}
    public List<Jemaat> cari(String kata) throws Exception {return dao.cari(kata);}
    public int total() throws Exception{return dao.hitungTotal();}
    public int keluarga() throws Exception{return dao.hitungKeluarga();}
    public int rayon() throws Exception{return dao.hitungRayon();}
}
