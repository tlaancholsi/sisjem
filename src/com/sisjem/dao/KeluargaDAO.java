package com.sisjem.dao;

import com.sisjem.config.DatabaseConnection;
import com.sisjem.model.Keluarga;
import java.sql.*;
import java.util.*;

public class KeluargaDAO {
    private static final String SELECT="SELECT k.id_keluarga,k.no_kk,k.kepala_keluarga,k.alamat,k.id_rayon,r.nama_rayon FROM keluarga k JOIN rayon r ON r.id_rayon=k.id_rayon ";
    public List<Keluarga> semua() throws Exception {
        List<Keluarga> list=new ArrayList<>();
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(SELECT+"ORDER BY k.kepala_keluarga");ResultSet r=p.executeQuery()){
            while(r.next())list.add(map(r));
        }return list;
    }
    public void simpan(Keluarga x) throws Exception {
        String sql=x.getIdKeluarga()==0
          ?"INSERT INTO keluarga(no_kk,kepala_keluarga,alamat,id_rayon) VALUES(?,?,?,?)"
          :"UPDATE keluarga SET no_kk=?,kepala_keluarga=?,alamat=?,id_rayon=? WHERE id_keluarga=?";
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){
            p.setString(1,kosong(x.getNoKK()));p.setString(2,x.getKepalaKeluarga().trim());
            p.setString(3,kosong(x.getAlamat()));p.setInt(4,x.getIdRayon());
            if(x.getIdKeluarga()!=0)p.setInt(5,x.getIdKeluarga());
            p.executeUpdate();
        }
    }
    public void hapus(int id) throws Exception {
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM keluarga WHERE id_keluarga=?")){
            p.setInt(1,id);p.executeUpdate();
        }
    }
    public int total() throws Exception {
        try(Connection c=DatabaseConnection.getConnection();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT COUNT(*) FROM keluarga")){r.next();return r.getInt(1);}
    }
    private Keluarga map(ResultSet r)throws SQLException{return new Keluarga(r.getInt("id_keluarga"),r.getString("no_kk"),r.getString("kepala_keluarga"),r.getString("alamat"),r.getInt("id_rayon"),r.getString("nama_rayon"));}
    private String kosong(String s){return s==null||s.isBlank()?null:s.trim();}
}
