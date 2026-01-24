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
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

public class ResidentesController {

    // ===== FILTROS =====
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<EstadoResidente> cmbEstado;
    @FXML private ComboBox<String> cmbHabitacion;
    @FXML private Button btnLimpiar;

    // ===== TABLA =====
    @FXML private TableView<Residente> tablaResidentes;
    @FXML private TableColumn<Residente, String> colNombre;
    @FXML private TableColumn<Residente, String> colHabitacion;
    @FXML private TableColumn<Residente, EstadoResidente> colEstado;
    @FXML private TableColumn<Residente, String> colDependencia;
    @FXML private TableColumn<Residente, String> colIngreso;

    // ===== BARRA INFERIOR =====
    @FXML private Label lblSeleccion;
    @FXML private Button btnAbrirFicha;
    @FXML private Button btnHistorial;

    private final ResidenteService residenteService = new ResidenteService();

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Consumer<Boolean> onSeleccionChange;

    private final ObservableList<Residente> residentes = FXCollections.observableArrayList();
    private final ObservableList<Residente> residentesFiltrados = FXCollections.observableArrayList();


    @FXML
    public void initialize() {

        configurarTabla();
        cargarResidentes();
        configurarSeleccion();
        configurarAcciones();
        configurarFiltros();

    }

    // ================= TABLA =================

    private void configurarTabla() {

        tablaResidentes.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        colNombre.setCellValueFactory(cell ->
                Bindings.createStringBinding(
                        () -> cell.getValue().getNombre() + " " +
                                cell.getValue().getApellidos()
                )
        );

        colHabitacion.setCellValueFactory(cell ->
                Bindings.createStringBinding(
                        () -> cell.getValue().getHabitacionActual() != null
                                ? String.valueOf(cell.getValue().getHabitacionActual().getNumero())
                                : "-"
                )
        );

        colEstado.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(
                        cell.getValue().getEstado()
                )
        );

        colDependencia.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getGradoDependencia() != null
                                ? cell.getValue().getGradoDependencia()
                                : "-"
                )
        );

        colIngreso.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getFechaIngreso() != null
                                ? cell.getValue().getFechaIngreso().format(formatter)
                                : "-"
                )
        );

        tablaResidentes.setItems(residentes);
    }

    // ================= CARGA BD =================

    private void cargarResidentes() {
        residentes.clear();
        residentes.addAll(residenteService.obtenerTodos());

        aplicarFiltros();
        cargarComboHabitaciones();
    }


    // ================= SELECCIÓN =================

    private void configurarSeleccion() {

        tablaResidentes.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldSel, newSel) -> {

                    boolean haySeleccion = newSel != null;

                    btnAbrirFicha.setDisable(!haySeleccion);
                    btnHistorial.setDisable(!haySeleccion);

                    if (haySeleccion) {
                        lblSeleccion.setText(
                                newSel.getNombre() + " " +
                                        newSel.getApellidos()
                        );
                    } else {
                        lblSeleccion.setText("Ningún residente seleccionado");
                    }

                    if (onSeleccionChange != null) {
                        onSeleccionChange.accept(haySeleccion);
                    }
                });

        tablaResidentes.setOnMouseClicked(this::dobleClickTabla);
    }

    private void dobleClickTabla(MouseEvent e) {
        if (e.getClickCount() == 2 && tablaResidentes.getSelectionModel().getSelectedItem() != null) {
            abrirFicha();
        }
    }

    // ================= ACCIONES =================

    private void configurarAcciones() {

        btnAbrirFicha.setOnAction(e -> abrirFicha());

        btnHistorial.setOnAction(e -> {
            Residente r = tablaResidentes
                    .getSelectionModel().getSelectedItem();
            System.out.println("Ver historial de: " + r.getId());
        });

        btnLimpiar.setOnAction(e -> limpiarFiltros());
    }

    private void abrirFicha() {

        Residente residente = tablaResidentes
                .getSelectionModel()
                .getSelectedItem();

        if (residente == null) {
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/ResidenteFichaView.fxml")
            );

            Parent root = loader.load();

            ResidenteFichaController controller = loader.getController();
            controller.cargarRedidenteporId(residente.getId());

            Stage stage = new Stage();
            stage.setTitle("Ficha del residente");
            stage.setScene(new Scene(root, 900, 600));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaResidentes.getScene().getWindow());
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setOnSeleccionChange(Consumer<Boolean> listener) {
        this.onSeleccionChange = listener;
        // Estado inicial
        boolean hay = tablaResidentes != null && tablaResidentes.getSelectionModel().getSelectedItem() != null;
        listener.accept(hay);
    }

    public void editarSeleccionado() {
        Residente sel = tablaResidentes.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        try {
            abrirFormularioEdicion(sel.getId());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void refrescar() {
        cargarResidentes();
    }

    private void abrirFormularioEdicion(Long residenteId) throws IOException {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/views/ResidenteFormView.fxml")
        );
        Parent root = loader.load();

        ResidenteFormController controller = loader.getController();
        controller.setModoEdicion(residenteId);

        Stage stage = new Stage();
        stage.setTitle("Editar residente");
        stage.setScene(new Scene(root, 900, 650));
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initOwner(tablaResidentes.getScene().getWindow());
        stage.showAndWait();

        // refresca lista al cerrar
        refrescar();
    }

    private void cargarComboHabitaciones() {

        cmbHabitacion.getItems().clear();
        cmbHabitacion.getItems().add("Sin habitación");

        residentes.stream()
                .map(r -> r.getHabitacionActual())
                .filter(h -> h != null)
                .map(h -> String.valueOf(h.getNumero()))
                .distinct()
                .sorted()
                .forEach(cmbHabitacion.getItems()::add);
    }

    private void configurarFiltros() {

        cmbEstado.getItems().setAll(EstadoResidente.values());

        txtBuscar.textProperty().addListener((obs, old, val) -> aplicarFiltros());
        cmbEstado.valueProperty().addListener((obs, old, val) -> aplicarFiltros());
        cmbHabitacion.valueProperty().addListener((obs, old, val) -> aplicarFiltros());
    }

    private void aplicarFiltros() {

        List<Residente> filtrados = residenteService.filtrar(
                residentes,
                txtBuscar.getText(),
                cmbEstado.getValue(),
                cmbHabitacion.getValue()
        );

        residentesFiltrados.setAll(filtrados);
        tablaResidentes.setItems(residentesFiltrados);
    }


    private void limpiarFiltros() {
        txtBuscar.clear();
        cmbEstado.getSelectionModel().clearSelection();
        cmbHabitacion.getSelectionModel().clearSelection();
        tablaResidentes.getSelectionModel().clearSelection();

        aplicarFiltros();
    }




}

