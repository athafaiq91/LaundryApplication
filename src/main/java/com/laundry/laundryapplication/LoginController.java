package com.laundry.laundryapplication;

import com.laundry.laundryapplication.utils.DatabaseConnection;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginController {

    @FXML
    private Button btnLogin;

    @FXML
    private PasswordField fieldPassword;

    @FXML
    private TextField fieldUsername;

    @FXML
    private Label labelError;

    @FXML
    void handleLogin(ActionEvent event) {
        String username = fieldUsername.getText();
        String password = fieldPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            labelError.setText("Username dan password harus diisi.");
            return;
        }

        if (validateLogin(username, password)) {
            Stage loginStage = (Stage) btnLogin.getScene().getWindow();
            loginStage.close();
            showMainApplication();
        } else {
            labelError.setText("Username atau password salah.");
        }
    }

    private boolean validateLogin(String username, String password) {
        String sql = "SELECT * FROM admin WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            assert conn != null;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, password);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            labelError.setText("Error database: " + e.getMessage());
            return false;
        }
    }

    private void showMainApplication() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("main-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            Stage mainStage = new Stage();
            mainStage.setTitle("Aplikasi Laundry");
            mainStage.setScene(scene);
            mainStage.setResizable(true);
            mainStage.setMinWidth(1000);
            mainStage.setMinHeight(700);
            mainStage.setMaximized(true);
            mainStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error Kritis");
            alert.setHeaderText("Gagal Memuat Aplikasi Utama");
            alert.setContentText("Aplikasi tidak dapat dimuat: " + e.getMessage());
            alert.showAndWait();
        }
    }

    private void tampilkanAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}