package com.residenciamayores.controllers;

import com.residenciamayores.service.ActividadService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class CrearActividadController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtMonitor;
    @FXML private TextArea txtDescripcion;

    private final ActividadService service = new ActividadService();

    @FXML
    private void onGuardar() {

        try {
            service.crearActividad(
                    txtNombre.getText(),
                    txtMonitor.getText(),
                    txtDescripcion.getText()
            );

            cerrar();

        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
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
