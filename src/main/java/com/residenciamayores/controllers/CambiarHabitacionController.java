package com.residenciamayores.controllers;

import com.residenciamayores.model.Habitacion;
import com.residenciamayores.model.Residente;
import com.residenciamayores.service.HabitacionService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.List;

public class CambiarHabitacionController {

    @FXML private Label lblResidente;
    @FXML private Label lblActual;
    @FXML private ComboBox<Habitacion> cmbHabitacion;
    @FXML private TextArea txtMotivo;

    private final HabitacionService service = new HabitacionService();

    private Residente residente;

    public void setResidente(Long residenteId) {

        residente = service.obtenerResidentePorId(residenteId);

        lblResidente.setText(
                residente.getNombre() + " " + residente.getApellidos()
        );

        lblActual.setText(
                residente.getHabitacionActual() != null
                        ? "Hab. " + residente.getHabitacionActual().getNumero()
                        : "-"
        );

        List<Habitacion> disponibles =
                service.obtenerHabitacionesDisponiblesParaCambio(
                        residente.getHabitacionActual() != null
                                ? residente.getHabitacionActual().getId()
                                : null
                );

        cmbHabitacion.getItems().setAll(disponibles);

        cmbHabitacion.setCellFactory(cb -> new ListCell<>() {
            @Override
            protected void updateItem(Habitacion h, boolean empty) {
                super.updateItem(h, empty);
                setText(empty || h == null
                        ? null
                        : "Hab. " + h.getNumero() +
                        " · Planta " + h.getPlanta());
            }
        });

        cmbHabitacion.setButtonCell(cmbHabitacion.getCellFactory().call(null));
    }

    @FXML
    private void onCambiar() {

        Habitacion nueva = cmbHabitacion.getValue();

        if (nueva == null) {
            mostrarError("Debes seleccionar una habitación.");
            return;
        }

        service.cambiarResidenteDeHabitacion(
                residente.getId(),
                nueva.getId(),
                txtMotivo.getText()
        );

        cerrar();
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        Stage stage = (Stage) lblResidente.getScene().getWindow();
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
