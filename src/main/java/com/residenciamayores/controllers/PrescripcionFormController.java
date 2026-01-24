package com.residenciamayores.controllers;

import com.residenciamayores.model.MedicacionPrescrita;
import com.residenciamayores.model.PrescripcionMedica;
import com.residenciamayores.model.Residente;
import com.residenciamayores.repository.ResidenteRepository;
import com.residenciamayores.service.PrescripcionMedicaService;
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

public class PrescripcionFormController {

    @FXML private Label lblTitulo;

    @FXML private DatePicker dpFecha;
    @FXML private TextField txtMedico;
    @FXML private CheckBox chkActiva;
    @FXML private TextArea txtDiagnostico;
    @FXML private TextArea txtObservaciones;

    @FXML private Button btnAddLinea;
    @FXML private Button btnEditLinea;
    @FXML private Button btnDelLinea;

    @FXML private TableView<MedicacionPrescrita> tablaLineas;
    @FXML private TableColumn<MedicacionPrescrita, String> colMedicamento;
    @FXML private TableColumn<MedicacionPrescrita, String> colDosis;
    @FXML private TableColumn<MedicacionPrescrita, String> colFrecuencia;
    @FXML private TableColumn<MedicacionPrescrita, String> colInicio;
    @FXML private TableColumn<MedicacionPrescrita, String> colFin;
    @FXML private TableColumn<MedicacionPrescrita, String> colFacturable;

    @FXML private Button btnCancelar;
    @FXML private Button btnGuardar;

    private final ResidenteRepository residenteRepo = new ResidenteRepository();
    private final PrescripcionMedicaService prescripcionService = new PrescripcionMedicaService();

    private final ObservableList<MedicacionPrescrita> lineas = FXCollections.observableArrayList();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Residente residente;
    private PrescripcionMedica prescripcion;

    public void init(Long residenteId, Long prescripcionId) {
        residente = residenteRepo.findById(residenteId);

        if (prescripcionId == null) {
            prescripcion = new PrescripcionMedica();
            prescripcion.setResidente(residente);
            prescripcion.setFecha(LocalDate.now());
            prescripcion.setActiva(true);
            lblTitulo.setText("Nueva prescripción - " + residente.getNombre() + " " + residente.getApellidos());
        } else {
            prescripcion = prescripcionService.obtenerPorIdConMedicaciones(prescripcionId);
            lblTitulo.setText("Editar prescripción - " + residente.getNombre() + " " + residente.getApellidos());
        }

        cargarEnFormulario();
    }

    @FXML
    public void initialize() {
        configurarTabla();
        configurarSeleccion();
        configurarAcciones();
    }

    private void configurarTabla() {
        tablaLineas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        colMedicamento.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getMedicacion() != null ? cell.getValue().getMedicacion().getNombre() : "-"
        ));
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

        tablaLineas.setItems(lineas);
    }

    private void configurarSeleccion() {
        tablaLineas.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            boolean hay = sel != null;
            btnEditLinea.setDisable(!hay);
            btnDelLinea.setDisable(!hay);
        });

        tablaLineas.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && tablaLineas.getSelectionModel().getSelectedItem() != null) {
                editarLinea();
            }
        });
    }

    private void configurarAcciones() {
        btnAddLinea.setOnAction(e -> addLinea());
        btnEditLinea.setOnAction(e -> editarLinea());
        btnDelLinea.setOnAction(e -> eliminarLinea());

        btnCancelar.setOnAction(e -> cerrar());
        btnGuardar.setOnAction(e -> guardar());
    }

    private void cargarEnFormulario() {
        dpFecha.setValue(prescripcion.getFecha() != null ? prescripcion.getFecha() : LocalDate.now());
        txtMedico.setText(prescripcion.getMedico() != null ? prescripcion.getMedico() : "");
        chkActiva.setSelected(prescripcion.isActiva());
        txtDiagnostico.setText(prescripcion.getDiagnostico() != null ? prescripcion.getDiagnostico() : "");
        txtObservaciones.setText(prescripcion.getObservaciones() != null ? prescripcion.getObservaciones() : "");

        lineas.setAll(prescripcion.getMedicaciones());
    }

    private void addLinea() {
        MedicacionPrescrita nueva = abrirModalLinea(null);

        if (nueva != null) {
            nueva.setPrescripcion(prescripcion);
            prescripcion.getMedicaciones().add(nueva);
            lineas.add(nueva);
            tablaLineas.refresh();
        }
    }




    private void editarLinea() {
        MedicacionPrescrita sel = tablaLineas.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        abrirModalLinea(sel);
    }

    private void eliminarLinea() {
        MedicacionPrescrita sel = tablaLineas.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        Alert c = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar la medicación seleccionada?",
                ButtonType.CANCEL, ButtonType.OK);
        c.setTitle("Confirmar");
        c.setHeaderText(null);

        if (c.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            lineas.remove(sel);
            prescripcion.getMedicaciones().remove(sel); // orphanRemoval
        }
    }

    private MedicacionPrescrita abrirModalLinea(MedicacionPrescrita editar) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/MedicacionPrescritaFormView.fxml")
            );
            Parent root = loader.load();

            MedicacionPrescritaFormController controller = loader.getController();
            controller.setModelo(editar);

            Stage stage = new Stage();
            stage.setTitle(editar == null ? "Añadir medicación prescrita" : "Editar medicación prescrita");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaLineas.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.showAndWait();

            return controller.getResultado();

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }



    private void guardar() {
        // Validaciones definitivas (mínimas pero reales)
        if (dpFecha.getValue() == null) {
            mostrarAviso("La fecha es obligatoria.");
            return;
        }
        if (lineas.isEmpty()) {
            mostrarAviso("Debes añadir al menos una medicación prescrita.");
            return;
        }

        prescripcion.setResidente(residente);
        prescripcion.setFecha(dpFecha.getValue());
        prescripcion.setMedico(txtMedico.getText() != null ? txtMedico.getText().trim() : null);
        prescripcion.setActiva(chkActiva.isSelected());
        prescripcion.setDiagnostico(txtDiagnostico.getText() != null ? txtDiagnostico.getText().trim() : null);
        prescripcion.setObservaciones(txtObservaciones.getText() != null ? txtObservaciones.getText().trim() : null);


        try {
            prescripcionService.guardar(prescripcion);
            cerrar();
        } catch (Exception ex) {
            ex.printStackTrace();
            mostrarError("No se pudo guardar la prescripción (revisa datos y vuelve a intentar).");
        }
    }

    private void cerrar() {
        Stage st = (Stage) btnCancelar.getScene().getWindow();
        st.close();
    }

    private void mostrarAviso(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle("Validación");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    private void mostrarError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
