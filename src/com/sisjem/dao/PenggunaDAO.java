package com.sisjem.dao;

import com.sisjem.config.DatabaseConnection;
import com.sisjem.model.*;
import java.sql.*;

public class PenggunaDAO {
    public Pengguna login(String username, String password) throws Exception {
        String sql="SELECT id_pengguna,username,role,id_rayon FROM pengguna WHERE username=? AND password_hash=SHA2(?,256)";
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){
            p.setString(1,username);p.setString(2,password);
            try(ResultSet r=p.executeQuery()){
                if(!r.next()) return null;
                int id=r.getInt("id_pengguna");String user=r.getString("username");
                String role=r.getString("role");int rayon=r.getInt("id_rayon");
                Integer idRayon=r.wasNull()?null:rayon;
                if("ADMIN_UTAMA".equals(role)) return new AdminUtama(id,user,role,idRayon);
                return new AdminRayon(id,user,role,idRayon);
            }
        }
    }
}
