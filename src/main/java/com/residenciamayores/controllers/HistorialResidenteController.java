package com.residenciamayores.controllers;

import com.residenciamayores.model.PrescripcionMedica;
import com.residenciamayores.model.Residente;
import com.residenciamayores.repository.ResidenteRepository;
import com.residenciamayores.service.PrescripcionMedicaService;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;

public class HistorialResidenteController {

    @FXML private Label lblNombre;
    @FXML private Label lblDni;
    @FXML private Label lblHabitacion;
    @FXML private Label lblEstado;

    @FXML private Button btnNuevaPrescripcion;

    @FXML private TableView<PrescripcionMedica> tablaPrescripciones;
    @FXML private TableColumn<PrescripcionMedica, String> colFecha;
    @FXML private TableColumn<PrescripcionMedica, String> colMedico;
    @FXML private TableColumn<PrescripcionMedica, String> colDiagnostico;
    @FXML private TableColumn<PrescripcionMedica, String> colActiva;
    @FXML private TableColumn<PrescripcionMedica, Number> colNumMedicaciones;

    @FXML private Button btnAbrirPrescripcion;
    @FXML private Button btnEditarPrescripcion;
    @FXML private Button btnToggleActiva;
    @FXML private Button btnCerrar;

    private final ResidenteRepository residenteRepo = new ResidenteRepository();
    private final PrescripcionMedicaService prescripcionService = new PrescripcionMedicaService();

    private final ObservableList<PrescripcionMedica> prescripciones = FXCollections.observableArrayList();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Residente residenteActual;

    @FXML
    public void initialize() {
        configurarTabla();
        configurarSeleccion();
        configurarAcciones();
    }

    public void cargarResidente(Long residenteId) {
        residenteActual = residenteRepo.findById(residenteId);

        lblNombre.setText(residenteActual.getNombre() + " " + residenteActual.getApellidos());
        lblDni.setText("DNI: " + (residenteActual.getDni() != null ? residenteActual.getDni() : "-"));
        lblHabitacion.setText("Habitación: " + (residenteActual.getHabitacionActual() != null
                ? residenteActual.getHabitacionActual().getNumero()
                : "-"));
        lblEstado.setText("Estado: " + (residenteActual.getEstado() != null ? residenteActual.getEstado().name() : "-"));

        refrescarPrescripciones();
    }

    private void configurarTabla() {
        tablaPrescripciones.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        colFecha.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getFecha() != null ? cell.getValue().getFecha().format(formatter) : "-"
        ));

        colMedico.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getMedico() != null ? cell.getValue().getMedico() : "-"
        ));

        colDiagnostico.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getDiagnostico() != null ? cell.getValue().getDiagnostico() : "-"
        ));

        colActiva.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().isActiva() ? "Sí" : "No"
        ));

        colNumMedicaciones.setCellValueFactory(cell -> new SimpleLongProperty(
                cell.getValue().getMedicaciones() != null ? cell.getValue().getMedicaciones().size() : 0
        ));

        tablaPrescripciones.setItems(prescripciones);
    }

    private void configurarSeleccion() {
        tablaPrescripciones.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            boolean hay = sel != null;
            btnAbrirPrescripcion.setDisable(!hay);
            btnEditarPrescripcion.setDisable(!hay);
            btnToggleActiva.setDisable(!hay);

        });

        tablaPrescripciones.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && tablaPrescripciones.getSelectionModel().getSelectedItem() != null) {
                abrirPrescripcion();
            }
        });
    }

    private void configurarAcciones() {
        btnNuevaPrescripcion.setOnAction(e -> nuevaPrescripcion());
        btnAbrirPrescripcion.setOnAction(e -> abrirPrescripcion());
        btnEditarPrescripcion.setOnAction(e -> editarPrescripcion());
        btnToggleActiva.setOnAction(e -> toggleActiva());
    }

    public void nuevaPrescripcion() {
        if (residenteActual == null) return;
        abrirFormularioPrescripcion(null);
    }

    private void editarPrescripcion() {
        PrescripcionMedica sel = tablaPrescripciones.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        abrirFormularioPrescripcion(sel.getId());
    }

    private void abrirPrescripcion() {
        PrescripcionMedica sel = tablaPrescripciones.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/PrescripcionFichaView.fxml"));
            Parent root = loader.load();

            PrescripcionFichaController controller = loader.getController();
            controller.cargarPrescripcion(sel.getId());

            Stage stage = new Stage();
            stage.setTitle("Prescripción médica");
            stage.setScene(new Scene(root, 980, 640));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaPrescripciones.getScene().getWindow());
            stage.showAndWait();

            refrescarPrescripciones();
        } catch (IOException ex) {
            ex.printStackTrace();
            mostrarError("No se pudo abrir la prescripción.");
        }
    }

    private void toggleActiva() {
        PrescripcionMedica sel = tablaPrescripciones.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        // Cargar completo (por si no venían medicaciones en la lista)
        PrescripcionMedica completa = prescripcionService.obtenerPorIdConMedicaciones(sel.getId());
        completa.setActiva(!completa.isActiva());
        prescripcionService.guardar(completa);

        refrescarPrescripciones();
    }

    private void abrirFormularioPrescripcion(Long prescripcionId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/PrescripcionFormView.fxml"));
            Parent root = loader.load();

            PrescripcionFormController controller = loader.getController();
            controller.init(residenteActual.getId(), prescripcionId);

            Stage stage = new Stage();
            stage.setTitle(prescripcionId == null ? "Nueva prescripción" : "Editar prescripción");
            stage.setScene(new Scene(root, 980, 700));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaPrescripciones.getScene().getWindow());
            stage.showAndWait();

            refrescarPrescripciones();
        } catch (IOException ex) {
            ex.printStackTrace();
            mostrarError("No se pudo abrir el formulario de prescripción.");
        }
    }

    private void refrescarPrescripciones() {
        prescripciones.setAll(prescripcionService.obtenerPorResidente(residenteActual.getId()));
        tablaPrescripciones.refresh();
        tablaPrescripciones.getSelectionModel().clearSelection();
    }

    private void mostrarError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    @FXML
    private void onCerrar() {
        Stage stage = (Stage) tablaPrescripciones.getScene().getWindow();
        stage.close();
    }
}
