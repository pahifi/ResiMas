package com.residenciamayores.controllers;

import com.residenciamayores.model.CatalogoGasto;
import com.residenciamayores.service.CatalogoGastoService;
import com.residenciamayores.service.FacturaService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;

public class LineaFacturaFormController {

    @FXML private TextField txtConcepto;
    @FXML private TextField txtCantidad;
    @FXML private TextField txtPrecio;

    private Long facturaId;

    private final FacturaService facturaService = new FacturaService();
    private final CatalogoGastoService catalogoService = new CatalogoGastoService();

    @FXML
    public void initialize() {

    }

    public void setFacturaId(Long facturaId) {
        this.facturaId = facturaId;
    }

    @FXML
    private void onGuardar() {

        try {
            BigDecimal cantidad = new BigDecimal(txtCantidad.getText());
            BigDecimal precio = new BigDecimal(txtPrecio.getText());

            facturaService.añadirLinea(
                    facturaId,
                    null,
                    txtConcepto.getText(),
                    cantidad,
                    precio
            );

            cerrar();

        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        Stage stage = (Stage) txtCantidad.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
