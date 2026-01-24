package com.residenciamayores.controllers;

import com.residenciamayores.model.EstadoResidente;
import com.residenciamayores.model.Residente;
import com.residenciamayores.service.ResidenteService;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class FacturacionController {

    @FXML private TextField txtBuscar;
    @FXML private Button btnLimpiar;

    @FXML private TableView<Residente> tablaResidentes;
    @FXML private TableColumn<Residente, String> colNombre;
    @FXML private TableColumn<Residente, String> colHabitacion;
    @FXML private TableColumn<Residente, EstadoResidente> colEstado;

    @FXML private Label lblSeleccion;
    @FXML private Button btnGestionarFacturas;

    private final ResidenteService residenteService = new ResidenteService();

    private final ObservableList<Residente> residentes = FXCollections.observableArrayList();
    private final ObservableList<Residente> residentesFiltrados = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarTabla();
        cargarResidentes();
        configurarSeleccion();
        configurarFiltros();
        configurarAcciones();
    }

    private void configurarTabla() {
        tablaResidentes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        colNombre.setCellValueFactory(cell ->
                Bindings.createStringBinding(() ->
                        cell.getValue().getNombre() + " " + cell.getValue().getApellidos()
                )
        );

        colHabitacion.setCellValueFactory(cell ->
                Bindings.createStringBinding(() ->
                        cell.getValue().getHabitacionActual() != null
                                ? String.valueOf(cell.getValue().getHabitacionActual().getNumero())
                                : "-"
                )
        );

        colEstado.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(cell.getValue().getEstado())
        );

        tablaResidentes.setItems(residentesFiltrados);
    }

    private void cargarResidentes() {
        residentes.clear();
        residentes.addAll(residenteService.obtenerTodos());
        aplicarFiltro();
    }

    private void configurarSeleccion() {
        tablaResidentes.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, sel) -> {

                    boolean hay = sel != null;
                    btnGestionarFacturas.setDisable(!hay);

                    if (hay) {
                        lblSeleccion.setText(sel.getNombre() + " " + sel.getApellidos());
                    } else {
                        lblSeleccion.setText("Ningún residente seleccionado");
                    }
                });

        tablaResidentes.setOnMouseClicked(this::dobleClickTabla);
    }

    private void dobleClickTabla(MouseEvent e) {
        if (e.getClickCount() == 2 && tablaResidentes.getSelectionModel().getSelectedItem() != null) {
            abrirGestionFacturas();
        }
    }

    private void configurarFiltros() {
        txtBuscar.textProperty().addListener((obs, old, val) -> aplicarFiltro());
        btnLimpiar.setOnAction(e -> {
            txtBuscar.clear();
            tablaResidentes.getSelectionModel().clearSelection();
            aplicarFiltro();
        });
    }

    private void aplicarFiltro() {
        String q = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();

        List<Residente> filtrados = residentes.stream()
                .filter(r -> {
                    String nombre = (r.getNombre() + " " + r.getApellidos()).toLowerCase();
                    String dni = (r.getDni() != null ? r.getDni() : "").toLowerCase();
                    return q.isBlank() || nombre.contains(q) || dni.contains(q);
                })
                .toList();

        residentesFiltrados.setAll(filtrados);
    }

    private void configurarAcciones() {
        btnGestionarFacturas.setOnAction(e -> abrirGestionFacturas());
    }

    private void abrirGestionFacturas() {
        Residente sel = tablaResidentes.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/FacturasResidenteView.fxml")
            );
            Parent root = loader.load();

            FacturasResidenteController controller = loader.getController();
            controller.setResidente(sel.getId(), sel.getNombre() + " " + sel.getApellidos());

            Stage stage = new Stage();
            stage.setTitle("Facturas - " + sel.getNombre() + " " + sel.getApellidos());
            stage.setScene(new javafx.scene.Scene(root, 950, 600));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaResidentes.getScene().getWindow());
            stage.showAndWait();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
