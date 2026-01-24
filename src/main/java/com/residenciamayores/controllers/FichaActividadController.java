package com.residenciamayores.controllers;

import com.residenciamayores.model.ActividadInscripcion;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class FichaActividadController {

    @FXML private Label lblNombre;
    @FXML private Label lblMonitor;
    @FXML private Label lblInicio;
    @FXML private Label lblFin;
    @FXML private TextArea txtDescripcion;
    @FXML private TextArea txtNotas;

    public void setActividadInscripcion(ActividadInscripcion ai) {

        lblNombre.setText(ai.getActividad().getNombre());
        lblMonitor.setText(
                ai.getActividad().getMonitor() != null
                        ? ai.getActividad().getMonitor()
                        : "-"
        );

        lblInicio.setText(String.valueOf(ai.getFechaInscripcion()));

        lblFin.setText(
                ai.getFechaFin() != null
                        ? ai.getFechaFin().toString()
                        : "-"
        );

        txtDescripcion.setText(
                ai.getActividad().getDescripcion() != null
                        ? ai.getActividad().getDescripcion()
                        : "-"
        );

        txtNotas.setText(
                ai.getNotas() != null
                        ? ai.getNotas()
                        : "-"
        );
    }

    @FXML
    private void onCerrar() {
        Stage stage = (Stage) lblNombre.getScene().getWindow();
        stage.close();
    }
}
