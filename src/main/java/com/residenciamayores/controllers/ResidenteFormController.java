package com.residenciamayores.controllers;

import com.residenciamayores.model.EstadoResidente;
import com.residenciamayores.model.Residente;
import com.residenciamayores.service.ResidenteFormService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class ResidenteFormController {

    @FXML private Label lblTitulo;

    @FXML private TextField txtNombre;
    @FXML private TextField txtApellidos;
    @FXML private TextField txtDni;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtDireccion;
    @FXML private TextField txtPersonaContacto;
    @FXML private TextField txtTelefonoContacto;
    @FXML private TextField txtDependencia;
    @FXML private TextArea txtObservaciones;

    @FXML private DatePicker dpNacimiento;
    @FXML private DatePicker dpIngreso;

    @FXML private ComboBox<EstadoResidente> cmbEstado;

    private final ResidenteFormService service = new ResidenteFormService();

    private Residente residente; // null = nuevo | no null = edición

    @FXML
    public void initialize() {
        cmbEstado.getItems().setAll(EstadoResidente.values());
        cmbEstado.setValue(EstadoResidente.ACTIVO);
    }

    // ===== MODO EDICIÓN =====
    public void setModoEdicion(Long residenteId) {

        residente = service.obtenerPorId(residenteId);

        lblTitulo.setText("Editar residente");

        txtNombre.setText(residente.getNombre());
        txtApellidos.setText(residente.getApellidos());
        txtDni.setText(residente.getDni());
        txtTelefono.setText(residente.getTelefono());
        txtDireccion.setText(residente.getDireccion());
        txtPersonaContacto.setText(residente.getPersonaContacto());
        txtTelefonoContacto.setText(residente.getTelefonoContacto());
        txtDependencia.setText(residente.getGradoDependencia());
        txtObservaciones.setText(residente.getObservaciones());

        dpNacimiento.setValue(residente.getFechaNacimiento());
        dpIngreso.setValue(residente.getFechaIngreso());

        cmbEstado.setValue(residente.getEstado());

    }

    @FXML
    private void onGuardar() {

        if (txtNombre.getText().isBlank() || txtApellidos.getText().isBlank() || txtDni.getText().isBlank()) {
            mostrarError("Nombre, apellidos y DNI son obligatorios.");
            return;
        }

        if (residente == null) {
            residente = new Residente();
        }

        residente.setNombre(txtNombre.getText());
        residente.setApellidos(txtApellidos.getText());
        residente.setDni(txtDni.getText());
        residente.setTelefono(txtTelefono.getText());
        residente.setDireccion(txtDireccion.getText());
        residente.setPersonaContacto(txtPersonaContacto.getText());
        residente.setTelefonoContacto(txtTelefonoContacto.getText());
        residente.setFechaNacimiento(dpNacimiento.getValue());
        residente.setFechaIngreso(dpIngreso.getValue());
        residente.setEstado(cmbEstado.getValue());
        residente.setGradoDependencia(txtDependencia.getText());
        residente.setObservaciones(txtObservaciones.getText());

        try {
            service.guardar(residente);
            cerrar();
        } catch (IllegalStateException e) {
            mostrarError(e.getMessage());
        }
    }


    @FXML
    private void onCancelar() {
        cerrar();
    }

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

    public void setModoNuevo() {
        residente = null;
        lblTitulo.setText("Nuevo residente");
        txtDni.setDisable(false);
        cmbEstado.setValue(EstadoResidente.ACTIVO);
    }

}
