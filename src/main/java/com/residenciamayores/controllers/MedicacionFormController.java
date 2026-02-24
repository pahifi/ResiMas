package com.residenciamayores.controllers;

import com.residenciamayores.model.Medicacion;
import com.residenciamayores.model.ViaAdministracion;
import com.residenciamayores.service.MedicacionService;
import com.residenciamayores.util.ValidationUtils;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;

public class MedicacionFormController {

    @FXML private Label lblTitulo;

    @FXML private TextField txtNombre;
    @FXML private TextArea txtDescripcion;
    @FXML private ComboBox<ViaAdministracion> cmbVia;
    @FXML private TextField txtPrecio;
    @FXML private CheckBox chkReceta;

    private final MedicacionService service = new MedicacionService();

    private Medicacion medicacion; // null = nuevo | no null = edición

    @FXML
    public void initialize() {
        txtPrecio.setTextFormatter(
                ValidationUtils.numericDecimal()
        );
        cmbVia.getItems().setAll(ViaAdministracion.values());
    }

    /* ===================== MODOS ===================== */

    public void setModoNuevo() {
        medicacion = null;
        lblTitulo.setText("Nueva medicación");
        chkReceta.setSelected(false);
    }

    public void setModoEdicion(Long medicacionId) {
        medicacion = service.obtenerPorId(medicacionId);

        if (medicacion == null) {
            mostrarError("No se pudo cargar la medicación.");
            cerrar();
            return;
        }

        lblTitulo.setText("Editar medicación");

        txtNombre.setText(medicacion.getNombre());
        txtDescripcion.setText(medicacion.getDescripcion());
        cmbVia.setValue(medicacion.getVia());
        chkReceta.setSelected(medicacion.isRequiereReceta());

        if (medicacion.getPrecioUnidad() != null) {
            txtPrecio.setText(medicacion.getPrecioUnidad().toString());
        }
    }

    /* ===================== ACCIONES ===================== */

    @FXML
    private void onGuardar() {

        // Validaciones básicas (claras y suficientes)
        if (txtNombre.getText().isBlank()) {
            mostrarError("El nombre es obligatorio.");
            return;
        }

        if (cmbVia.getValue() == null) {
            mostrarError("Debes seleccionar una vía de administración.");
            return;
        }

        BigDecimal precio = null;
        if (!txtPrecio.getText().isBlank()) {
            try {
                precio = new BigDecimal(txtPrecio.getText().trim());
            } catch (NumberFormatException e) {
                mostrarError("El precio debe ser un número válido.");
                return;
            }
        }

        if (medicacion == null) {
            medicacion = new Medicacion();
        }

        medicacion.setNombre(txtNombre.getText().trim());
        medicacion.setDescripcion(txtDescripcion.getText().trim());
        medicacion.setVia(cmbVia.getValue());
        medicacion.setPrecioUnidad(precio);
        medicacion.setRequiereReceta(chkReceta.isSelected());

        try {
            service.guardar(medicacion);
            cerrar();
        } catch (IllegalStateException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    /* ===================== UTIL ===================== */

    private void cerrar() {
        Stage stage = (Stage) txtNombre.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
