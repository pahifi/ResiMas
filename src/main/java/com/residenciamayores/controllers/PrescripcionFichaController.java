package com.residenciamayores.controllers;

import com.residenciamayores.model.MedicacionPrescrita;
import com.residenciamayores.model.PrescripcionMedica;
import com.residenciamayores.service.PrescripcionMedicaService;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;

public class PrescripcionFichaController {

    @FXML private Button btnEditar;
    @FXML private Button btnCancelar;


    @FXML private Label lblFecha;
    @FXML private Label lblMedico;
    @FXML private Label lblActiva;
    @FXML private Label lblDiagnostico;
    @FXML private Label lblObservaciones;


    @FXML private TableView<MedicacionPrescrita> tablaMedicaciones;
    @FXML private TableColumn<MedicacionPrescrita, String> colMedicamento;
    @FXML private TableColumn<MedicacionPrescrita, String> colDosis;
    @FXML private TableColumn<MedicacionPrescrita, String> colFrecuencia;
    @FXML private TableColumn<MedicacionPrescrita, String> colInicio;
    @FXML private TableColumn<MedicacionPrescrita, String> colFin;
    @FXML private TableColumn<MedicacionPrescrita, String> colFacturable;

    private final PrescripcionMedicaService service = new PrescripcionMedicaService();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private PrescripcionMedica prescripcion;

    @FXML
    public void initialize() {
        tablaMedicaciones.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        colMedicamento.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getMedicacion() != null
                        ? cell.getValue().getMedicacion().getNombre()
                        : "-")
        );
        colDosis.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getDosis() != null ? cell.getValue().getDosis() : "-"
        ));
        colFrecuencia.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getFrecuencia() != null ? cell.getValue().getFrecuencia() : "-"
        ));
        colInicio.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getFechaInicio() != null ? cell.getValue().getFechaInicio().format(formatter) : "-"
        ));
        colFin.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getFechaFin() != null ? cell.getValue().getFechaFin().format(formatter) : "-"
        ));
        colFacturable.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().isFacturable() ? "Sí" : "No"
        ));

        btnEditar.setOnAction(e -> abrirEdicion());
        btnCancelar.setOnAction(e -> cerrar());

    }

    public void cargarPrescripcion(Long prescripcionId) {
        prescripcion = service.obtenerPorIdConMedicaciones(prescripcionId);

        lblFecha.setText(prescripcion.getFecha() != null ? prescripcion.getFecha().format(formatter) : "-");
        lblMedico.setText(prescripcion.getMedico() != null ? prescripcion.getMedico() : "-");
        lblActiva.setText(prescripcion.isActiva() ? "Sí" : "No");
        lblDiagnostico.setText(
                prescripcion.getDiagnostico() != null && !prescripcion.getDiagnostico().isBlank()
                        ? prescripcion.getDiagnostico()
                        : "—"
        );
        lblObservaciones.setText(
                prescripcion.getObservaciones() != null && !prescripcion.getObservaciones().isBlank()
                        ? prescripcion.getObservaciones()
                        : "—"
        );

        tablaMedicaciones.getItems().setAll(prescripcion.getMedicaciones());
    }

    private void abrirEdicion() {
        if (prescripcion == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/PrescripcionFormView.fxml"));
            Parent root = loader.load();

            PrescripcionFormController controller = loader.getController();
            controller.init(prescripcion.getResidente().getId(), prescripcion.getId());

            Stage stage = new Stage();
            stage.setTitle("Editar prescripción");
            stage.setScene(new Scene(root, 980, 700));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(btnEditar.getScene().getWindow());
            stage.showAndWait();

            // Recargar tras editar
            cargarPrescripcion(prescripcion.getId());

        } catch (IOException ex) {
            ex.printStackTrace();
            Alert a = new Alert(Alert.AlertType.ERROR, "No se pudo abrir la edición.");
            a.showAndWait();
        }
    }

    private void cerrar() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

}
