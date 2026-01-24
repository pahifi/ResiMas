package com.residenciamayores.controllers;

import com.residenciamayores.model.Habitacion;
import com.residenciamayores.model.Residente;
import com.residenciamayores.service.HabitacionService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;

public class AsignarResidenteHabitacionController {

    @FXML private Label lblHabitacion;
    @FXML private ComboBox<Residente> cmbResidente;
    @FXML private DatePicker dpFechaEntrada;
    @FXML private TextArea txtMotivo;
    @FXML private Button btnAsignar;

    private final HabitacionService habitacionService = new HabitacionService();

    private Long habitacionId;

    // ====== inicialización desde fuera ======

    public void setHabitacion(Long habitacionId) {
        this.habitacionId = habitacionId;

        Habitacion h = habitacionService.obtenerPorIdConResidentes(habitacionId);
        lblHabitacion.setText(
                "Habitación " + h.getNumero() +
                        " · Planta " + h.getPlanta() +
                        " · Capacidad " + h.getCapacidadTotal()
        );

        cargarResidentesDisponibles();
        dpFechaEntrada.setValue(LocalDate.now());
    }

    @FXML
    private void initialize() {

        // botón asignar solo activo si hay residente
        cmbResidente.valueProperty().addListener((obs, old, nuevo) ->
                btnAsignar.setDisable(nuevo == null)
        );

        // render combo con nombre completo
        cmbResidente.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Residente r, boolean empty) {
                super.updateItem(r, empty);
                if (empty || r == null) {
                    setText(null);
                } else {
                    setText(r.getNombre() + " " + r.getApellidos() + " · " + r.getDni());
                }
            }
        });

        cmbResidente.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Residente r, boolean empty) {
                super.updateItem(r, empty);
                if (empty || r == null) {
                    setText(null);
                } else {
                    setText(r.getNombre() + " " + r.getApellidos() + " · " + r.getDni());
                }
            }
        });
    }

    private void cargarResidentesDisponibles() {
        List<Residente> disponibles = habitacionService.obtenerResidentesSinHabitacion();
        cmbResidente.setItems(FXCollections.observableArrayList(disponibles));
    }

    // ====== acciones ======

    @FXML
    private void onAsignar() {

        Residente r = cmbResidente.getValue();
        if (r == null) return;

        LocalDate fecha = dpFechaEntrada.getValue() != null
                ? dpFechaEntrada.getValue()
                : LocalDate.now();

        habitacionService.asignarResidenteAHabitacion(
                habitacionId,
                r.getId(),
                fecha,
                txtMotivo.getText()
        );

        cerrarVentana();
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) cmbResidente.getScene().getWindow();
        stage.close();
    }
}
