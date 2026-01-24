package com.residenciamayores.controllers;

import com.residenciamayores.model.Actividad;
import com.residenciamayores.repository.ActividadRepository;
import com.residenciamayores.service.ResidenteFichaService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class InscribirActividadController {

    @FXML private ComboBox<Actividad> cmbActividad;
    @FXML private TextArea txtNotas;

    private Long residenteId;

    private final ResidenteFichaService service = new ResidenteFichaService();
    private final ActividadRepository actividadRepository = new ActividadRepository();

    @FXML
    public void initialize() {

        cmbActividad.getItems().setAll(
                actividadRepository.findAll()
        );

        cmbActividad.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Actividad a, boolean empty) {
                super.updateItem(a, empty);
                setText(empty || a == null ? null : a.getNombre());
            }
        });

        cmbActividad.setButtonCell(
                new ListCell<>() {
                    @Override
                    protected void updateItem(Actividad a, boolean empty) {
                        super.updateItem(a, empty);
                        setText(empty || a == null ? null : a.getNombre());
                    }
                }
        );
    }

    public void setResidenteId(Long residenteId) {
        this.residenteId = residenteId;
    }

    @FXML
    private void onGuardar() {

        Actividad actividad = cmbActividad.getValue();
        if (actividad == null) {
            mostrarError("Selecciona una actividad");
            return;
        }

        service.inscribirActividad(
                residenteId,
                actividad,
                txtNotas.getText()
        );

        cerrar();
    }

    @FXML
    private void onCerrar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) cmbActividad.getScene().getWindow()).close();
    }

    private void mostrarError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
