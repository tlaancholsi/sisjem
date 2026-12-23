package com.sisjem.ui;

import com.sisjem.dao.PenggunaDAO;
import com.sisjem.model.Pengguna;
import com.sisjem.service.JemaatService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

// Dibuat sebagai StackPane (turunan Parent) supaya bisa langsung dipakai di new Scene(...),
// sama seperti DashboardView yang extends BorderPane.
public class LoginView extends StackPane {
    public LoginView(Stage stage, PenggunaDAO penggunaDAO, JemaatService service) {
        Label title=new Label("SISJEM");
        title.setStyle("-fx-font-size:30px;-fx-font-weight:bold;-fx-text-fill:#173b70;");
        Label subtitle=new Label("Sistem Informasi Pendataan Jemaat\nGMIT Paulus Kupang");
        subtitle.setStyle("-fx-font-size:14px;-fx-text-fill:#52627a;");
        TextField username=new TextField();username.setPromptText("Username");
        PasswordField password=new PasswordField();password.setPromptText("Password");
        Button masuk=new Button("Masuk");masuk.setMaxWidth(Double.MAX_VALUE);
        masuk.setStyle("-fx-background-color:#2459a6;-fx-text-fill:white;-fx-font-weight:bold;-fx-padding:10;");
        Label info=new Label("Akun demo: admin / admin123");
        info.setStyle("-fx-text-fill:#68778b;-fx-font-size:11px;");
        VBox card=new VBox(13,title,subtitle,new Separator(),username,password,masuk,info);
        card.setPadding(new Insets(30));card.setMaxWidth(370);card.setStyle("-fx-background-color:white;-fx-background-radius:14;-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.12),18,0,0,4);");

        setStyle("-fx-background-color:#edf2f8;");
        getChildren().add(card);
        StackPane.setAlignment(card,Pos.CENTER);

        masuk.setOnAction(e->{
            try{
                Pengguna user=penggunaDAO.login(username.getText().trim(),password.getText());
                if(user==null){showError("Login gagal","Username atau password salah.");return;}
                stage.setScene(new Scene(new DashboardView(stage,user,service),1100,700));
            }catch(Exception ex){showError("Kesalahan login",ex.getMessage());}
        });
    }
    public static void showError(String title,String message){
        Alert a=new Alert(Alert.AlertType.ERROR);a.setTitle(title);a.setHeaderText(title);a.setContentText(message);a.showAndWait();
    }
    public static void showInfo(String title,String message){
        Alert a=new Alert(Alert.AlertType.INFORMATION);a.setTitle(title);a.setHeaderText(null);a.setContentText(message);a.showAndWait();
    }
}
