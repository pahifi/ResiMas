package com.residenciamayores.controllers;

import com.residenciamayores.model.EstadoFactura;
import com.residenciamayores.model.Factura;
import com.residenciamayores.service.FacturaService;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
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

public class FacturasResidenteController {

    @FXML private Label lblTitulo;

    @FXML private TableView<Factura> tablaFacturas;
    @FXML private TableColumn<Factura, String> colFecha;
    @FXML private TableColumn<Factura, String> colPeriodo;
    @FXML private TableColumn<Factura, EstadoFactura> colEstado;
    @FXML private TableColumn<Factura, String> colTotal;

    @FXML private Button btnConsultar;
    @FXML private Button btnNueva;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    private final FacturaService facturaService = new FacturaService();

    private Long residenteId;
    private String residenteNombre;

    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public void setResidente(Long residenteId, String residenteNombre) {
        this.residenteId = residenteId;
        this.residenteNombre = residenteNombre;
        lblTitulo.setText("Facturas de " + residenteNombre);
        cargar();
    }

    @FXML
    public void initialize() {
        tablaFacturas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        colFecha.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getFechaEmision() != null
                                ? cell.getValue().getFechaEmision().format(fmt)
                                : "-"
                )
        );

        colPeriodo.setCellValueFactory(cell -> {
            String ini = cell.getValue().getPeriodoInicio() != null ? cell.getValue().getPeriodoInicio().format(fmt) : "-";
            String fin = cell.getValue().getPeriodoFin() != null ? cell.getValue().getPeriodoFin().format(fmt) : "-";
            return new SimpleStringProperty(ini + " - " + fin);
        });

        colEstado.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(cell.getValue().getEstado())
        );

        colTotal.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getTotal() != null
                                ? cell.getValue().getTotal().toString()
                                : "0.00"
                )
        );

        tablaFacturas.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, old, sel) -> {

                    if (sel == null) {
                        btnEditar.setDisable(true);
                        btnConsultar.setDisable(true);
                        btnEliminar.setDisable(true);
                        return;
                    }

                    boolean esBorrador = sel.getEstado() == EstadoFactura.BORRADOR;
                    boolean esEmitida = sel.getEstado() == EstadoFactura.EMITIDA;

                    btnEditar.setDisable(!esBorrador);
                    btnEliminar.setDisable(!esBorrador);
                    btnConsultar.setDisable(!esEmitida);
                });


        tablaFacturas.setOnMouseClicked(this::dobleClickTabla);

        btnConsultar.setOnAction(e -> consultarSeleccionada());
        btnNueva.setOnAction(e -> nuevaFactura());
        btnEditar.setOnAction(e -> editarFacturaSeleccionada());
        btnEliminar.setOnAction(e -> eliminarFactura());


    }



    private void cargar() {
        if (residenteId == null) return;
        tablaFacturas.getItems().setAll(
                facturaService.obtenerFacturasPorResidente(residenteId)
        );
    }

    private void cargarFacturas() {
        tablaFacturas.getItems().setAll(
                facturaService.obtenerFacturasPorResidente(residenteId)
        );
        tablaFacturas.getSelectionModel().clearSelection();
        actualizarBotones(null);
    }

    private void actualizarBotones(Factura sel) {

        if (sel == null) {
            btnEditar.setDisable(true);
            btnConsultar.setDisable(true);
            btnEliminar.setDisable(true);
            return;
        }

        boolean esBorrador = sel.getEstado() == EstadoFactura.BORRADOR;
        boolean esEmitida = sel.getEstado() == EstadoFactura.EMITIDA;

        btnEditar.setDisable(!esBorrador);
        btnEliminar.setDisable(!esBorrador);
        btnConsultar.setDisable(!esEmitida);
    }

    private void dobleClickTabla(MouseEvent e) {
        if (e.getClickCount() != 2) return;

        Factura sel = tablaFacturas.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        if (sel.getEstado() == EstadoFactura.BORRADOR) {
            editarFacturaSeleccionada();
        } else {
            consultarSeleccionada();
        }
    }

    private void consultarSeleccionada() {
        Factura sel = tablaFacturas.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/FacturaResumenView.fxml")
            );
            Parent root = loader.load();

            FacturaResumenController controller = loader.getController();
            controller.cargarFactura(sel.getId());

            Stage stage = new Stage();
            stage.setTitle("Factura - " + residenteNombre);
            stage.setScene(new javafx.scene.Scene(root, 900, 600));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaFacturas.getScene().getWindow());
            stage.showAndWait();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void nuevaFactura() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/FacturaFormView.fxml")
            );
            Parent root = loader.load();

            FacturaFormController controller = loader.getController();
            controller.setModoNuevo(residenteId, residenteNombre);

            Stage stage = new Stage();
            stage.setTitle("Nueva factura.jrxml - " + residenteNombre);
            stage.setScene(new javafx.scene.Scene(root, 1000, 650));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaFacturas.getScene().getWindow());
            stage.showAndWait();

            cargar();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void editarFacturaSeleccionada() {

        Factura sel = tablaFacturas.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/FacturaFormView.fxml")
            );

            Parent root = loader.load();

            FacturaFormController controller = loader.getController();
            controller.setModoEdicion(
                    sel.getId(),
                    residenteNombre
            );

            Stage stage = new Stage();
            stage.setTitle("Editar factura.jrxml");
            stage.setScene(new Scene(root, 900, 600));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaFacturas.getScene().getWindow());
            stage.showAndWait();

            cargarFacturas();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void eliminarFactura() {

        Factura sel = tablaFacturas.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar factura.jrxml");
        confirm.setHeaderText(null);
        confirm.setContentText(
                "¿Deseas eliminar la factura.jrxml en borrador?"
        );

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            facturaService.eliminarFacturaBorrador(sel.getId());
            cargarFacturas();
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }


}
