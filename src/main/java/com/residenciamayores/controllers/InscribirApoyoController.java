package com.residenciamayores.controllers;

import com.residenciamayores.model.Apoyo;
import com.residenciamayores.repository.ApoyoRepository;
import com.residenciamayores.service.ResidenteFichaService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class InscribirApoyoController {

    @FXML private ComboBox<Apoyo> cmbApoyo;
    @FXML private TextField txtIntensidad;
    @FXML private TextArea txtObservaciones;

    private Long residenteId;

    private final ResidenteFichaService service = new ResidenteFichaService();
    private final ApoyoRepository apoyoRepository = new ApoyoRepository();

    @FXML
    public void initialize() {
        cmbApoyo.getItems().setAll(apoyoRepository.findAll());

        cmbApoyo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Apoyo a, boolean empty) {
                super.updateItem(a, empty);
                setText(empty || a == null ? null : a.getNombre());
            }
        });

        cmbApoyo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Apoyo a, boolean empty) {
                super.updateItem(a, empty);
                setText(empty || a == null ? null : a.getNombre());
            }
        });
    }

    public void setResidenteId(Long id) {
        this.residenteId = id;
    }

    @FXML
    private void onGuardar() {
        if (cmbApoyo.getValue() == null) {
            mostrarError("Selecciona un apoyo");
            return;
        }

        service.inscribirApoyo(
                residenteId,
                cmbApoyo.getValue(),
                txtIntensidad.getText(),
                txtObservaciones.getText()
        );

        cerrar();
    }

    @FXML
    private void onCerrar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) cmbApoyo.getScene().getWindow()).close();
    }

    private void mostrarError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
