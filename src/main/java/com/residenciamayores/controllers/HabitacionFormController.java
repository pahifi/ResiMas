package com.residenciamayores.controllers;

import com.residenciamayores.model.EstadoHabitacion;
import com.residenciamayores.model.Habitacion;
import com.residenciamayores.model.TipoHabitacion;
import com.residenciamayores.service.HabitacionFormService;
import com.residenciamayores.util.ValidationUtils;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class HabitacionFormController {

    @FXML private Label lblTitulo;

    @FXML private TextField txtNumero;
    @FXML private TextField txtPlanta;
    @FXML private TextField txtCapacidad;
    @FXML private TextArea txtObservaciones;

    @FXML private ComboBox<TipoHabitacion> cmbTipo;
    @FXML private ComboBox<EstadoHabitacion> cmbEstado;

    private final HabitacionFormService service = new HabitacionFormService();

    private Habitacion habitacion; // null = nueva | no null = edición

    @FXML
    public void initialize() {
        txtNumero.setTextFormatter(
                ValidationUtils.numericInteger()
        );
        txtPlanta.setTextFormatter(
                ValidationUtils.numericInteger()
        );
        txtCapacidad.setTextFormatter(
                ValidationUtils.numericInteger()
        );
        cmbTipo.getItems().setAll(TipoHabitacion.values());
        cmbEstado.getItems().setAll(EstadoHabitacion.values());
        cmbEstado.setValue(EstadoHabitacion.DISPONIBLE);
    }

    // ===== MODO NUEVO =====
    public void setModoNuevo() {
        habitacion = null;
        lblTitulo.setText("Nueva habitación");
        cmbEstado.setValue(EstadoHabitacion.DISPONIBLE);
    }

    // ===== MODO EDICIÓN =====
    public void setModoEdicion(Long habitacionId) {

        habitacion = service.obtenerPorId(habitacionId);

        lblTitulo.setText("Editar habitación");

        txtNumero.setText(String.valueOf(habitacion.getNumero()));
        txtPlanta.setText(String.valueOf(habitacion.getPlanta()));
        txtCapacidad.setText(String.valueOf(habitacion.getCapacidadTotal()));
        txtObservaciones.setText(habitacion.getObservaciones());

        cmbTipo.setValue(habitacion.getTipo());
        cmbEstado.setValue(habitacion.getEstado());
    }

    @FXML
    private void onGuardar() {

        if (txtNumero.getText().isBlank()
                || txtPlanta.getText().isBlank()
                || txtCapacidad.getText().isBlank()
                || cmbTipo.getValue() == null) {

            mostrarError("Número, planta, capacidad y tipo son obligatorios.");
            return;
        }

        try {
            int numero = Integer.parseInt(txtNumero.getText());
            int planta = Integer.parseInt(txtPlanta.getText());
            int capacidad = Integer.parseInt(txtCapacidad.getText());

            if (capacidad <= 0) {
                mostrarError("La capacidad debe ser mayor que 0.");
                return;
            }

            if (habitacion == null) {
                habitacion = new Habitacion();
            }

            habitacion.setNumero(numero);
            habitacion.setPlanta(planta);
            habitacion.setCapacidadTotal(capacidad);
            habitacion.setTipo(cmbTipo.getValue());
            habitacion.setEstado(cmbEstado.getValue());
            habitacion.setObservaciones(txtObservaciones.getText());

            service.guardar(habitacion);
            cerrar();

        } catch (NumberFormatException e) {
            mostrarError("Número, planta y capacidad deben ser valores numéricos.");
        } catch (IllegalStateException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        Stage stage = (Stage) txtNumero.getScene().getWindow();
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
