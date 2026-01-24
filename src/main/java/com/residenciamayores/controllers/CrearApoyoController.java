package com.residenciamayores.controllers;

import com.residenciamayores.model.Apoyo;
import com.residenciamayores.model.TipoApoyo;
import com.residenciamayores.repository.ApoyoRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class CrearApoyoController {

    @FXML private TextField txtNombre;
    @FXML private ComboBox<TipoApoyo> cmbTipo;
    @FXML
    private TextArea txtDescripcion;

    private final ApoyoRepository repository = new ApoyoRepository();

    @FXML
    public void initialize() {
        cmbTipo.getItems().setAll(TipoApoyo.values());
    }

    @FXML
    private void onGuardar() {

        if (txtNombre.getText() == null || txtNombre.getText().isBlank()) {
            mostrarError("El nombre es obligatorio");
            return;
        }

        Apoyo a = new Apoyo();
        a.setNombre(txtNombre.getText());
        a.setTipo(cmbTipo.getValue());
        a.setDescripcion(txtDescripcion.getText());

        repository.save(a);
        cerrar();
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtNombre.getScene().getWindow()).close();
    }

    private void mostrarError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}

