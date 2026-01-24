package com.residenciamayores.controllers;

import com.residenciamayores.model.EstadoResidente;
import com.residenciamayores.model.PrescripcionMedica;
import com.residenciamayores.model.Residente;
import com.residenciamayores.service.HistorialClinicoService;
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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class HistorialClinicoController {

    @FXML private TextField txtBuscar;
    @FXML private CheckBox chkSoloActivos;
    @FXML private Button btnLimpiar;

    @FXML private TableView<Residente> tablaResidentes;
    @FXML private TableColumn<Residente, String> colNombre;
    @FXML private TableColumn<Residente, String> colDni;
    @FXML private TableColumn<Residente, Number> colPrescripciones;
    @FXML private TableColumn<Residente, Number> colActivas;
    @FXML private TableColumn<Residente, String> colUltima;

    @FXML private Label lblSeleccion;
    @FXML private Button btnAbrirHistorial;
    @FXML private Button btnNuevaPrescripcion;

    private final HistorialClinicoService service = new HistorialClinicoService();

    private final ObservableList<Residente> residentes = FXCollections.observableArrayList();
    private final ObservableList<Residente> residentesFiltrados = FXCollections.observableArrayList();

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    public void initialize() {
        configurarTabla();
        configurarSeleccion();
        configurarAcciones();
        configurarFiltros();
        cargar();
    }

    private void configurarTabla() {
        tablaResidentes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        colNombre.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getNombre() + " " + cell.getValue().getApellidos()
                )
        );

        colDni.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getDni() != null ? cell.getValue().getDni() : "-"
                )
        );

        colPrescripciones.setCellValueFactory(cell ->
                new SimpleLongProperty(
                        cell.getValue().getPrescripciones() != null
                                ? cell.getValue().getPrescripciones().size()
                                : 0
                )
        );

        colActivas.setCellValueFactory(cell ->
                new SimpleLongProperty(
                        cell.getValue().getPrescripciones() == null ? 0 :
                                cell.getValue().getPrescripciones().stream()
                                        .filter(PrescripcionMedica::isActiva)
                                        .count()
                )
        );

        colUltima.setCellValueFactory(cell -> {
            LocalDate ultima = cell.getValue().getPrescripciones() == null ? null :
                    cell.getValue().getPrescripciones().stream()
                            .map(PrescripcionMedica::getFecha)
                            .filter(Objects::nonNull)
                            .max(LocalDate::compareTo)
                            .orElse(null);

            return new SimpleStringProperty(
                    ultima != null ? ultima.format(formatter) : "-"
            );
        });

        tablaResidentes.setItems(residentesFiltrados);
    }

    private void configurarSeleccion() {
        tablaResidentes.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            boolean hay = sel != null;
            btnAbrirHistorial.setDisable(!hay);
            btnNuevaPrescripcion.setDisable(!hay);

            lblSeleccion.setText(
                    hay ? sel.getNombre() + " " + sel.getApellidos()
                            : "Ningún residente seleccionado"
            );
        });

        tablaResidentes.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2
                    && tablaResidentes.getSelectionModel().getSelectedItem() != null) {
                abrirHistorialResidente(false);
            }
        });
    }

    private void configurarAcciones() {
        btnLimpiar.setOnAction(e -> limpiarFiltros());
        btnAbrirHistorial.setOnAction(e -> abrirHistorialResidente(false));
        btnNuevaPrescripcion.setOnAction(e -> abrirHistorialResidente(true));
    }

    private void configurarFiltros() {
        txtBuscar.textProperty().addListener((obs, o, n) -> aplicarFiltros());
        chkSoloActivos.selectedProperty().addListener((obs, o, n) -> aplicarFiltros());
    }

    private void cargar() {
        residentes.setAll(service.obtenerResidentesBase());
        aplicarFiltros();
        tablaResidentes.refresh();
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().toLowerCase().trim();
        boolean soloActivos = chkSoloActivos.isSelected();

        List<Residente> filtrados = residentes.stream()
                .filter(r -> {
                    boolean okTexto = texto.isBlank()
                            || (r.getNombre() + " " + r.getApellidos() + " " + r.getDni())
                            .toLowerCase().contains(texto);

                    boolean okEstado = !soloActivos || r.getEstado() == EstadoResidente.ACTIVO;
                    return okTexto && okEstado;
                })
                .sorted(Comparator
                        .comparing(Residente::getApellidos, Comparator.nullsLast(String::compareToIgnoreCase))
                        .thenComparing(Residente::getNombre, Comparator.nullsLast(String::compareToIgnoreCase))
                )
                .toList();

        residentesFiltrados.setAll(filtrados);
    }

    private void limpiarFiltros() {
        txtBuscar.clear();
        chkSoloActivos.setSelected(false);
        tablaResidentes.getSelectionModel().clearSelection();
        aplicarFiltros();
    }

    private void abrirHistorialResidente(boolean abrirNuevaPresc) {
        Residente sel = tablaResidentes.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/HistorialResidenteView.fxml"));
            Parent root = loader.load();

            HistorialResidenteController controller = loader.getController();
            controller.cargarResidente(sel.getId());

            Stage stage = new Stage();
            stage.setTitle("Historial clínico - " + sel.getNombre() + " " + sel.getApellidos());
            stage.setScene(new Scene(root, 980, 640));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaResidentes.getScene().getWindow());
            stage.show();

            if (abrirNuevaPresc) {
                controller.nuevaPrescripcion();
            }

            stage.setOnHidden(e -> cargar());

        } catch (IOException e) {
            e.printStackTrace();
            mostrarError("No se pudo abrir el historial del residente.");
        }
    }

    private void mostrarError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
