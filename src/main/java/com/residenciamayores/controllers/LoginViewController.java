package com.residenciamayores.controllers;

import com.residenciamayores.model.Usuario;
import com.residenciamayores.service.AuthService;
import com.residenciamayores.session.UserSession;
import com.residenciamayores.util.WindowManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginViewController {

    @FXML
    private TextField username;

    @FXML
    private PasswordField password;

    private final AuthService authService = new AuthService();

    @FXML
    private void onLogin(ActionEvent event) {
        String user = username.getText();
        String pass = password.getText();

        if (user.isBlank() || pass.isBlank()) {
            showError("Debe introducir usuario y contraseña.");
            return;
        }

        Usuario u = authService.login(user, pass);

        if (u == null) {
            showError("Credenciales incorrectas.");
            return;
        }


        UserSession.setUsuario(u);

        WindowManager.openDashboard();

        Stage currentStage = (Stage) username.getScene().getWindow();
        currentStage.close();


        System.out.println("Login correcto. Usuario: " + u.getUsername() + " | Rol: " + u.getRol());
    }

    @FXML
    private void onCancel(ActionEvent event) {
        username.clear();
        password.clear();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(null);
        alert.setTitle("Error");
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
