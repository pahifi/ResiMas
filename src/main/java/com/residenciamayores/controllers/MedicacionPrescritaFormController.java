package com.residenciamayores.controllers;

import com.residenciamayores.model.Medicacion;
import com.residenciamayores.model.MedicacionPrescrita;
import com.residenciamayores.service.MedicacionService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;

public class MedicacionPrescritaFormController {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<Medicacion> cmbMedicacion;
    @FXML private TextField txtDosis;
    @FXML private TextField txtFrecuencia;
    @FXML private DatePicker dpInicio;
    @FXML private DatePicker dpFin;
    @FXML private CheckBox chkFacturable;
    @FXML private TextArea txtIndicaciones;
    @FXML private Button btnCancelar;
    @FXML private Button btnAceptar;

    private final MedicacionService medicacionService = new MedicacionService();

    private MedicacionPrescrita modelo;
    private MedicacionPrescrita resultado;

    @FXML
    public void initialize() {
        cmbMedicacion.getItems().setAll(medicacionService.obtenerTodas());

        cmbMedicacion.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Medicacion item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNombre());
            }
        });
        cmbMedicacion.setButtonCell(cmbMedicacion.getCellFactory().call(null));

        btnCancelar.setOnAction(e -> cerrar());
        btnAceptar.setOnAction(e -> aceptar());
    }

    public void setModelo(MedicacionPrescrita editar) {
        if (editar == null) {
            modelo = new MedicacionPrescrita();
            lblTitulo.setText("Añadir medicación prescrita");
        } else {
            modelo = editar;
            lblTitulo.setText("Editar medicación prescrita");
            cargarModelo();
        }
    }

    public MedicacionPrescrita getResultado() {
        return resultado;
    }

    private void cargarModelo() {
        cmbMedicacion.setValue(modelo.getMedicacion());
        txtDosis.setText(modelo.getDosis());
        txtFrecuencia.setText(modelo.getFrecuencia());
        dpInicio.setValue(modelo.getFechaInicio());
        dpFin.setValue(modelo.getFechaFin());
        chkFacturable.setSelected(modelo.isFacturable());
        txtIndicaciones.setText(modelo.getIndicaciones());
    }

    private void aceptar() {
        if (cmbMedicacion.getValue() == null || txtDosis.getText().isBlank() || txtFrecuencia.getText().isBlank()) {
            aviso("Medicamento, dosis y frecuencia son obligatorios.");
            return;
        }

        modelo.setMedicacion(cmbMedicacion.getValue());
        modelo.setDosis(txtDosis.getText().trim());
        modelo.setFrecuencia(txtFrecuencia.getText().trim());
        modelo.setFechaInicio(dpInicio.getValue());
        modelo.setFechaFin(dpFin.getValue());
        modelo.setFacturable(chkFacturable.isSelected());
        modelo.setIndicaciones(txtIndicaciones.getText());

        resultado = modelo;
        cerrar();
    }

    private void cerrar() {
        ((Stage) btnCancelar.getScene().getWindow()).close();
    }

    private void aviso(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }
}

