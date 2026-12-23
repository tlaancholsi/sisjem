package com.sisjem.dao;
import com.sisjem.config.DatabaseConnection;
import com.sisjem.model.Rayon;
import java.sql.*;
import java.util.*;

public class RayonDAO {
    private static final String SELECT = "SELECT r.id_rayon,r.nama_rayon,r.keterangan, "
        + "r.id_koordinator,jc.nama_jemaat AS nama_koordinator, r.id_sekretaris,js.nama_jemaat AS nama_sekretaris, "
        + "r.id_bendahara,jb.nama_jemaat AS nama_bendahara FROM rayon r "
        + "LEFT JOIN jemaat jc ON jc.id_jemaat=r.id_koordinator "
        + "LEFT JOIN jemaat js ON js.id_jemaat=r.id_sekretaris "
        + "LEFT JOIN jemaat jb ON jb.id_jemaat=r.id_bendahara ";
    public List<Rayon> semua() throws Exception {
        List<Rayon> list=new ArrayList<>();
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(SELECT+"ORDER BY r.id_rayon");ResultSet r=p.executeQuery()){
            while(r.next()) list.add(map(r));
        } return list;
    }
    public void simpan(Rayon x) throws Exception {
        String sql=x.getIdRayon()==0
            ?"INSERT INTO rayon(nama_rayon,keterangan,id_koordinator,id_sekretaris,id_bendahara) VALUES(?,?,?,?,?)"
            :"UPDATE rayon SET nama_rayon=?,keterangan=?,id_koordinator=?,id_sekretaris=?,id_bendahara=? WHERE id_rayon=?";
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){
            p.setString(1,x.getNamaRayon().trim()); p.setString(2,kosong(x.getKeterangan()));
            setId(p,3,x.getIdKoordinator()); setId(p,4,x.getIdSekretaris()); setId(p,5,x.getIdBendahara());
            if(x.getIdRayon()!=0)p.setInt(6,x.getIdRayon()); p.executeUpdate();
        }
    }
    private void setId(PreparedStatement p,int i,Integer id)throws SQLException{if(id==null)p.setNull(i,Types.INTEGER);else p.setInt(i,id);}
    public void hapus(int id) throws Exception {
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM rayon WHERE id_rayon=?")){p.setInt(1,id);p.executeUpdate();}
    }
    public int total() throws Exception {
        try(Connection c=DatabaseConnection.getConnection();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT COUNT(*) FROM rayon")){r.next();return r.getInt(1);}
    }
    private Rayon map(ResultSet r)throws SQLException{
        Rayon x=new Rayon(r.getInt("id_rayon"),r.getString("nama_rayon"),r.getString("keterangan"));
        int a=r.getInt("id_koordinator");x.setIdKoordinator(r.wasNull()?null:a);x.setNamaKoordinator(r.getString("nama_koordinator"));
        int b=r.getInt("id_sekretaris");x.setIdSekretaris(r.wasNull()?null:b);x.setNamaSekretaris(r.getString("nama_sekretaris"));
        int d=r.getInt("id_bendahara");x.setIdBendahara(r.wasNull()?null:d);x.setNamaBendahara(r.getString("nama_bendahara"));return x;
    }
    private String kosong(String s){return s==null||s.isBlank()?null:s.trim();}
}
