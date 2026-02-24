package com.residenciamayores.controllers;

import com.residenciamayores.model.CatalogoGasto;
import com.residenciamayores.service.CatalogoGastoService;
import com.residenciamayores.service.FacturaService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import com.residenciamayores.util.ValidationUtils;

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

        txtCantidad.setTextFormatter(ValidationUtils.numericInteger());
        txtPrecio.setTextFormatter(ValidationUtils.numericDecimal());

    }

    public void setFacturaId(Long facturaId) {
        this.facturaId = facturaId;
    }

    @FXML
    private void onGuardar() {

        try {

            if (txtCantidad.getText().isBlank()) {
                mostrarError("La cantidad es obligatoria.");
                return;
            }

            if (txtPrecio.getText().isBlank()) {
                mostrarError("El precio unitario es obligatorio.");
                return;
            }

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

        } catch (NumberFormatException e) {
            mostrarError("Formato numérico incorrecto.");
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
