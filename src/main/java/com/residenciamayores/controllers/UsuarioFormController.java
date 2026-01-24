package com.residenciamayores.controllers;

import com.residenciamayores.model.RolUsuario;
import com.residenciamayores.model.Usuario;
import com.residenciamayores.service.UsuarioFormService;
import com.residenciamayores.util.PasswordUtil;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class UsuarioFormController {

    @FXML private Label lblTitulo;
    @FXML private TextField txtUsername;
    @FXML private ComboBox<RolUsuario> cmbRol;
    @FXML private PasswordField txtPassword;
    @FXML private PasswordField txtPassword2;

    private Usuario usuario;

    private final UsuarioFormService service = new UsuarioFormService();

    @FXML
    public void initialize() {
        cmbRol.getItems().setAll(RolUsuario.values());
    }

    public void setModoNuevo() {
        usuario = null;
        lblTitulo.setText("Nuevo usuario");
    }

    public void setModoEdicion(String username) {
        usuario = service.obtenerPorUsername(username);

        lblTitulo.setText("Editar usuario");
        txtUsername.setText(usuario.getUsername());
        txtUsername.setDisable(true);
        cmbRol.setValue(usuario.getRol());
    }

    @FXML
    private void onGuardar() {

        if (txtUsername.getText().isBlank()) {
            error("El usuario es obligatorio.");
            return;
        }

        if (usuario == null) {
            usuario = new Usuario();
        }

        usuario.setUsername(txtUsername.getText());
        usuario.setRol(cmbRol.getValue());

        if (!txtPassword.getText().isBlank()) {

            if (!txtPassword.getText().equals(txtPassword2.getText())) {
                error("Las contraseñas no coinciden.");
                return;
            }

            usuario.setPasswordCodificada(
                    PasswordUtil.codificarPassword(txtPassword.getText()));
        }

        try {
            service.guardar(usuario);
            cerrar();
        } catch (IllegalStateException e) {
            error(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        Stage s = (Stage) txtUsername.getScene().getWindow();
        s.close();
    }

    private void error(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
