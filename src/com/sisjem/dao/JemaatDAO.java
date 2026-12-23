package com.sisjem.dao;

import com.sisjem.config.DatabaseConnection;
import com.sisjem.model.Jemaat;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JemaatDAO implements CrudDAO<Jemaat, Integer> {
    private static final String SELECT_DASAR =
        "SELECT j.*, r.nama_rayon, k.no_kk, k.kepala_keluarga, k.alamat, "
        + "CASE WHEN j.nama_jemaat=k.kepala_keluarga THEN 'Kepala Keluarga' ELSE 'Anggota Keluarga' END AS status_dalam_keluarga "
        + "FROM jemaat j LEFT JOIN keluarga k ON j.id_keluarga=k.id_keluarga "
        + "LEFT JOIN rayon r ON k.id_rayon=r.id_rayon ";

    @Override public boolean tambah(Jemaat j) throws Exception {
        String sql = "INSERT INTO jemaat(nik,nama_jemaat,jenis_kelamin,tempat_lahir,tanggal_lahir,status_perkawinan,pendidikan,pekerjaan,no_hp,id_keluarga) VALUES(?,?,?,?,?,?,?,?,?,?)";
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            isiParameter(p,j); return p.executeUpdate()>0;
        }
    }
    @Override public boolean ubah(Jemaat j) throws Exception {
        String sql = "UPDATE jemaat SET nik=?,nama_jemaat=?,jenis_kelamin=?,tempat_lahir=?,tanggal_lahir=?,status_perkawinan=?,pendidikan=?,pekerjaan=?,no_hp=?,id_keluarga=? WHERE id_jemaat=?";
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            isiParameter(p,j); p.setInt(11,j.getIdJemaat()); return p.executeUpdate()>0;
        }
    }
    private void isiParameter(PreparedStatement p,Jemaat j) throws Exception {
        p.setString(1,kosongKeNull(j.getNik()));
        p.setString(2,j.getNamaJemaat().trim()); p.setString(3,j.getJenisKelamin());
        p.setString(4,kosongKeNull(j.getTempatLahir()));
        if(j.getTanggalLahir()==null) p.setNull(5,Types.DATE); else p.setDate(5,Date.valueOf(j.getTanggalLahir()));
        p.setString(6,kosongKeNull(j.getStatusPerkawinan()));
        p.setString(7,kosongKeNull(j.getPendidikan())); p.setString(8,kosongKeNull(j.getPekerjaan()));
        p.setString(9,kosongKeNull(j.getNoHp()));
        if(j.getIdKeluarga()==null) p.setNull(10,Types.INTEGER); else p.setInt(10,j.getIdKeluarga());
    }
    private String kosongKeNull(String s){return s==null||s.isBlank()?null:s.trim();}
    @Override public boolean hapus(Integer id) throws Exception {
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement("DELETE FROM jemaat WHERE id_jemaat=?")){
            p.setInt(1,id); return p.executeUpdate()>0;
        }
    }
    // Satu tempat untuk memetakan baris ResultSet -> Jemaat (dipakai semua() dan cari()).
    private Jemaat petakan(ResultSet rs) throws SQLException {
        Date tgl=rs.getDate("tanggal_lahir");
        int keluarga=rs.getInt("id_keluarga");
        Integer idKeluarga=rs.wasNull()?null:keluarga;   // wasNull() harus tepat setelah getInt
        Jemaat j=new Jemaat(rs.getInt("id_jemaat"),rs.getString("nik"),rs.getString("nama_jemaat"),
            rs.getString("jenis_kelamin"),rs.getString("tempat_lahir"),
            tgl==null?null:tgl.toLocalDate(),
            rs.getString("status_perkawinan"),rs.getString("pendidikan"),rs.getString("pekerjaan"),
            rs.getString("no_hp"),idKeluarga);
        j.setNamaRayon(rs.getString("nama_rayon"));
        j.setNoKK(rs.getString("no_kk")); j.setKepalaKeluarga(rs.getString("kepala_keluarga"));
        j.setAlamat(rs.getString("alamat")); j.setStatusDalamKeluarga(rs.getString("status_dalam_keluarga"));
        return j;
    }
    @Override public List<Jemaat> semua() throws Exception {
        List<Jemaat> list=new ArrayList<>();
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement(SELECT_DASAR+"ORDER BY j.nama_jemaat"); ResultSet rs=p.executeQuery()){
            while(rs.next()) list.add(petakan(rs));
        }
        return list;
    }
    public List<Jemaat> cari(String kata) throws Exception {
        List<Jemaat> hasil=new ArrayList<>();
        String sql=SELECT_DASAR+"WHERE j.nama_jemaat LIKE ? OR j.nik LIKE ? ORDER BY j.nama_jemaat";
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){
            p.setString(1,"%"+kata+"%");p.setString(2,"%"+kata+"%");
            try(ResultSet rs=p.executeQuery()){ while(rs.next()) hasil.add(petakan(rs)); }
        }
        return hasil;
    }
    public List<Jemaat> anggotaRayon(int idRayon) throws Exception {
        List<Jemaat> list=new ArrayList<>();
        String sql=SELECT_DASAR+"WHERE k.id_rayon=? ORDER BY k.id_keluarga, CASE WHEN j.nama_jemaat=k.kepala_keluarga THEN 0 ELSE 1 END, j.nama_jemaat";
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){
            p.setInt(1,idRayon); try(ResultSet rs=p.executeQuery()){while(rs.next())list.add(petakan(rs));}
        } return list;
    }
    public Jemaat detail(int id) throws Exception {
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(SELECT_DASAR+"WHERE j.id_jemaat=?")){
            p.setInt(1,id); try(ResultSet rs=p.executeQuery()){return rs.next()?petakan(rs):null;}
        }
    }
    private int hitung(String sql) throws Exception {
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql);ResultSet r=p.executeQuery()){
            r.next(); return r.getInt(1);
        }
    }
    public int hitungTotal() throws Exception { return hitung("SELECT COUNT(*) FROM jemaat"); }
    public int hitungKeluarga() throws Exception { return hitung("SELECT COUNT(*) FROM keluarga"); }
    public int hitungRayon() throws Exception { return hitung("SELECT COUNT(*) FROM rayon"); }
}
