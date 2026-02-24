package com.residenciamayores.controllers;

import com.residenciamayores.model.*;
import com.residenciamayores.service.HabitacionService;
import com.residenciamayores.session.UserSession;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class HabitacionesController {

    // ===== FILTROS =====
    @FXML private TextField txtNumero;
    @FXML private TextField txtPlanta;
    @FXML private ComboBox<TipoHabitacion> cmbTipo;
    @FXML private ComboBox<EstadoHabitacion> cmbEstado;
    @FXML private Button btnLimpiar;

    // ===== TABLA =====
    @FXML private TableView<Habitacion> tablaHabitaciones;
    @FXML private TableColumn<Habitacion, Integer> colNumero;
    @FXML private TableColumn<Habitacion, Integer> colPlanta;
    @FXML private TableColumn<Habitacion, TipoHabitacion> colTipo;
    @FXML private TableColumn<Habitacion, Integer> colCapacidad;
    @FXML private TableColumn<Habitacion, String> colOcupacion;
    @FXML private TableColumn<Habitacion, EstadoHabitacion> colEstado;
    @FXML private TableColumn<Habitacion, String> colResidentes;

    // ===== BARRA INFERIOR =====
    @FXML private Label lblSeleccion;
    @FXML private Button btnVerDetalle;
    @FXML private Button btnAsignar;

    private final HabitacionService habitacionService = new HabitacionService();
    private final ObservableList<Habitacion> habitaciones = FXCollections.observableArrayList();

    private Consumer<Boolean> onSeleccionChange;

    @FXML
    public void initialize() {

        configurarCombos();
        configurarTabla();
        cargarHabitaciones();
        configurarSeleccion();
        configurarAcciones();
        configurarFiltrosEnVivo();



    }

    private void configurarCombos() {
        // Tipos
        cmbTipo.setItems(FXCollections.observableArrayList(TipoHabitacion.values()));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoHabitacion.values()));
    }

    private void configurarTabla() {
        tablaHabitaciones.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        colNumero.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getNumero()));
        colPlanta.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getPlanta()));
        colTipo.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getTipo()));
        colCapacidad.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getCapacidadTotal()));
        colEstado.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getEstado()));

        colOcupacion.setCellValueFactory(cell -> new SimpleStringProperty(
                habitacionService.formatoOcupacion(cell.getValue().getId())
        ));

        colResidentes.setCellValueFactory(cell -> new SimpleStringProperty(
                habitacionService.resumenResidentes(cell.getValue().getId())
        ));

        tablaHabitaciones.setItems(habitaciones);
    }

    private void cargarHabitaciones() {
        habitaciones.clear();
        List<Habitacion> lista = habitacionService.obtenerTodas();
        habitaciones.addAll(lista);
        habitacionService.recalcularEstadosSiProcede(lista);
        tablaHabitaciones.refresh();
    }

    private void configurarSeleccion() {
        tablaHabitaciones.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldSel, newSel) -> {

                    boolean haySeleccion = newSel != null;

                    btnVerDetalle.setDisable(!haySeleccion);
                    btnAsignar.setDisable(!haySeleccion);

                    if (haySeleccion) {
                        lblSeleccion.setText("Habitación " + newSel.getNumero() + " (Planta " + newSel.getPlanta() + ")");
                    } else {
                        lblSeleccion.setText("Ninguna habitación seleccionada");
                    }

                    if (onSeleccionChange != null) {
                        onSeleccionChange.accept(haySeleccion);
                    }
                });

        tablaHabitaciones.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2
                    && tablaHabitaciones.getSelectionModel().getSelectedItem() != null) {
                verDetalle();
            }
        });
    }

    private void configurarAcciones() {
        btnLimpiar.setOnAction(e -> limpiarFiltros());

        btnVerDetalle.setOnAction(e -> verDetalle());
        btnAsignar.setOnAction(e -> asignarResidente());
    }

    private void configurarFiltrosEnVivo() {
        txtNumero.textProperty().addListener((o, a, b) -> aplicarFiltros());
        txtPlanta.textProperty().addListener((o, a, b) -> aplicarFiltros());
        cmbTipo.valueProperty().addListener((o, a, b) -> aplicarFiltros());
        cmbEstado.valueProperty().addListener((o, a, b) -> aplicarFiltros());
    }

    private void limpiarFiltros() {
        txtNumero.clear();
        txtPlanta.clear();
        cmbTipo.getSelectionModel().clearSelection();
        cmbEstado.getSelectionModel().clearSelection();
        tablaHabitaciones.getSelectionModel().clearSelection();
        cargarHabitaciones();
    }

    private void aplicarFiltros() {
        Integer num = parseIntOrNull(txtNumero.getText());
        Integer planta = parseIntOrNull(txtPlanta.getText());
        TipoHabitacion tipo = cmbTipo.getValue();
        EstadoHabitacion estado = cmbEstado.getValue();

        List<Habitacion> filtradas = habitacionService.filtrar(num, planta, tipo, estado);
        habitaciones.setAll(filtradas);
        tablaHabitaciones.refresh();
    }

    private Integer parseIntOrNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        if (t.isEmpty()) return null;
        try { return Integer.parseInt(t); } catch (NumberFormatException ex) { return null; }
    }

    private void verDetalle() {

        Habitacion h = tablaHabitaciones.getSelectionModel().getSelectedItem();
        if (h == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/FichaHabitacionView.fxml")
            );

            Scene scene = new Scene(loader.load(), 700, 520);

            FichaHabitacionController controller = loader.getController();
            controller.setHabitacion(h.getId());

            Stage stage = new Stage();
            stage.setTitle("Detalle de habitación");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaHabitaciones.getScene().getWindow());
            stage.showAndWait();

            refrescar();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void asignarResidente() {

        Habitacion h = tablaHabitaciones.getSelectionModel().getSelectedItem();
        if (h == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/AsignarResidenteHabitacionView.fxml")
            );

            Scene scene = new Scene(loader.load(), 700, 450);

            AsignarResidenteHabitacionController controller = loader.getController();
            controller.setHabitacion(h.getId());

            Stage stage = new Stage();
            stage.setTitle("Asignar residente");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaHabitaciones.getScene().getWindow());
            stage.showAndWait();

            refrescar();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // ====== integración con Dashboard toolbar ======

    public void setOnSeleccionChange(Consumer<Boolean> listener) {
        this.onSeleccionChange = listener;
        boolean hay = tablaHabitaciones != null && tablaHabitaciones.getSelectionModel().getSelectedItem() != null;
        listener.accept(hay);
    }

    public void editarSeleccionada() {

        Habitacion h = tablaHabitaciones.getSelectionModel().getSelectedItem();
        if (h == null) return;

        Habitacion completa = habitacionService.obtenerPorIdConResidentes(h.getId());

        if (completa.getResidentesActuales() != null
                && !completa.getResidentesActuales().isEmpty()) {

            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Habitación ocupada");
            alert.setHeaderText(null);
            alert.setContentText(
                    "La habitación está ocupada. Desalójela primero antes de editar la habitación."
            );
            alert.initOwner(tablaHabitaciones.getScene().getWindow());
            alert.showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/HabitacionFormView.fxml")
            );

            Scene scene = new Scene(loader.load(), 700, 520);

            HabitacionFormController controller = loader.getController();
            controller.setModoEdicion(h.getId());

            Stage stage = new Stage();
            stage.setTitle("Editar habitación");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaHabitaciones.getScene().getWindow());
            stage.showAndWait();

            refrescar();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    public void refrescar() {
        cargarHabitaciones();
    }
}
