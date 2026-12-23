package com.sisjem;

import com.sisjem.config.DatabaseConnection;
import com.sisjem.dao.JemaatDAO;
import com.sisjem.dao.PenggunaDAO;
import com.sisjem.service.JemaatService;
import com.sisjem.ui.LoginView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        // Cek koneksi database lebih dulu. Hanya kegagalan koneksi yang dilaporkan
        // sebagai "Koneksi database gagal" (bukan error UI lain).
        try {
            DatabaseConnection.getConnection().close();
        } catch (Exception e) {
            LoginView.showError("Koneksi database gagal",
                "Pastikan MySQL aktif dan konfigurasi DatabaseConnection.java sudah benar.\n" + e.getMessage());
            Platform.exit();
            return;
        }

        LoginView login = new LoginView(stage, new PenggunaDAO(), new JemaatService(new JemaatDAO()));
        stage.setTitle("SISJEM - GMIT Paulus Kupang");
        stage.setScene(new Scene(login, 1100, 700));
        stage.show();
    }

    public static void main(String[] args) { launch(args); }
}
