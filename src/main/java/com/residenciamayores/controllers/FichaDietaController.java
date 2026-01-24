package com.residenciamayores.controllers;

import com.residenciamayores.model.DietaHistorial;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class FichaDietaController {

    @FXML private Label lblTipo;
    @FXML private Label lblInicio;
    @FXML private Label lblFin;
    @FXML private TextArea txtObservaciones;

    public void setDieta(DietaHistorial dieta) {

        lblTipo.setText(dieta.getTipo().name());
        lblInicio.setText(String.valueOf(dieta.getFechaInicio()));

        lblFin.setText(
                dieta.getFechaFin() != null
                        ? dieta.getFechaFin().toString()
                        : "-"
        );

        txtObservaciones.setText(
                dieta.getObservaciones() != null
                        ? dieta.getObservaciones()
                        : "-"
        );
    }

    @FXML
    private void onCerrar() {
        Stage stage = (Stage) lblTipo.getScene().getWindow();
        stage.close();
    }
}
