package com.residenciamayores.controllers;

import com.residenciamayores.model.Medicacion;
import com.residenciamayores.service.MedicacionService;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;

public class MedicacionesController {

    @FXML private TableView<Medicacion> tablaMedicaciones;
    @FXML private TableColumn<Medicacion, String> colNombre;
    @FXML private TableColumn<Medicacion, String> colVia;
    @FXML private TableColumn<Medicacion, String> colPrecio;
    @FXML private TableColumn<Medicacion, String> colReceta;

    @FXML private Label lblSeleccion;
    @FXML private Button btnAdd;
    @FXML private Button btnEdit;
    @FXML private Button btnDelete;

    private final MedicacionService service = new MedicacionService();

    @FXML
    public void initialize() {
        configurarTabla();
        cargar();
        configurarSeleccion();
        configurarAcciones();
    }

    private void configurarTabla() {
        tablaMedicaciones.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        colNombre.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getNombre())
        );

        colVia.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getVia() != null
                                ? c.getValue().getVia().name()
                                : "-"
                )
        );

        colPrecio.setCellValueFactory(c -> {
            BigDecimal p = c.getValue().getPrecioUnidad();
            return new SimpleStringProperty(p != null ? p.toString() : "-");
        });

        colReceta.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().isRequiereReceta() ? "Sí" : "No")
        );
    }

    private void cargar() {
        tablaMedicaciones.getItems().setAll(service.obtenerTodas());
    }

    private void configurarSeleccion() {
        tablaMedicaciones.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, old, sel) -> {

                    boolean hay = sel != null;
                    btnEdit.setDisable(!hay);
                    btnDelete.setDisable(!hay);

                    lblSeleccion.setText(
                            hay
                                    ? sel.getNombre()
                                    : "Ninguna medicación seleccionada"
                    );
                });
    }

    private void configurarAcciones() {
        btnAdd.setOnAction(e -> abrirFormulario(null));
        btnEdit.setOnAction(e -> abrirFormulario(
                tablaMedicaciones.getSelectionModel().getSelectedItem()
        ));
        btnDelete.setOnAction(e -> eliminar());
    }

    private void abrirFormulario(Medicacion editar) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/MedicacionFormView.fxml")
            );
            Parent root = loader.load();

            MedicacionFormController controller = loader.getController();
            if (editar == null) controller.setModoNuevo();
            else controller.setModoEdicion(editar.getId());

            Stage stage = new Stage();
            stage.setTitle("Medicación");
            stage.setScene(new Scene(root, 650, 520));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaMedicaciones.getScene().getWindow());
            stage.showAndWait();

            cargar();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void eliminar() {
        Medicacion sel = tablaMedicaciones.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        Alert c = new Alert(
                Alert.AlertType.CONFIRMATION,
                "¿Eliminar la medicación seleccionada?",
                ButtonType.CANCEL,
                ButtonType.OK
        );
        c.setHeaderText(null);

        if (c.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            service.eliminar(sel);
            cargar();
        }
    }
}
