package com.residenciamayores.controllers;

import com.residenciamayores.model.TipoDieta;
import com.residenciamayores.service.ResidenteFichaService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class NuevaDietaController {

    @FXML private ComboBox<TipoDieta> cmbTipoDieta;
    @FXML private TextArea txtObservaciones;

    private Long residenteId;

    private final ResidenteFichaService service = new ResidenteFichaService();

    @FXML
    public void initialize() {
        cmbTipoDieta.getItems().setAll(TipoDieta.values());
    }

    public void setResidenteId(Long residenteId) {
        this.residenteId = residenteId;
    }

    @FXML
    private void onGuardar() {

        if (cmbTipoDieta.getValue() == null) {
            mostrarError("Selecciona un tipo de dieta");
            return;
        }

        service.asignarNuevaDieta(
                residenteId,
                cmbTipoDieta.getValue(),
                txtObservaciones.getText()
        );

        cerrar();
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        Stage stage = (Stage) cmbTipoDieta.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
