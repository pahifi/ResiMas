package com.residenciamayores.controllers;

import com.residenciamayores.model.ApoyoResidente;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class FichaApoyoController {

    @FXML private Label lblNombre;
    @FXML private Label lblTipo;
    @FXML private Label lblInicio;
    @FXML private Label lblFin;
    @FXML private Label lblIntensidad;
    @FXML private TextArea txtObservaciones;

    public void setApoyoResidente(ApoyoResidente ar) {

        lblNombre.setText(ar.getApoyo().getNombre());
        lblTipo.setText(ar.getApoyo().getTipo().name());

        lblInicio.setText(String.valueOf(ar.getFechaInicio()));

        lblFin.setText(
                ar.getFechaFin() != null
                        ? ar.getFechaFin().toString()
                        : "-"
        );

        lblIntensidad.setText(
                ar.getIntensidad() != null
                        ? ar.getIntensidad()
                        : "-"
        );

        txtObservaciones.setText(
                ar.getObservaciones() != null
                        ? ar.getObservaciones()
                        : "-"
        );
    }

    @FXML
    private void onCerrar() {
        Stage stage = (Stage) lblNombre.getScene().getWindow();
        stage.close();
    }
}
