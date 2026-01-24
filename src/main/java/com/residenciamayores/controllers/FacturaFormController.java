package com.residenciamayores.controllers;

import com.residenciamayores.model.EstadoFactura;
import com.residenciamayores.model.Factura;
import com.residenciamayores.model.LineaFactura;
import com.residenciamayores.service.FacturaService;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;

public class FacturaFormController {

    @FXML private Label lblTitulo;
    @FXML private Label lblResidente;
    @FXML private Label lblEstado;

    @FXML private DatePicker dpInicio;
    @FXML private DatePicker dpFin;

    @FXML private TableView<LineaFactura> tablaLineas;
    @FXML private TableColumn<LineaFactura, String> colConcepto;
    @FXML private TableColumn<LineaFactura, String> colCantidad;
    @FXML private TableColumn<LineaFactura, String> colPrecio;
    @FXML private TableColumn<LineaFactura, String> colImporte;

    @FXML private Label lblTotal;

    @FXML private Button btnAñadirLinea;
    @FXML private Button btnEliminarLinea;
    @FXML private Button btnEmitir;

    private final FacturaService service = new FacturaService();

    private Long facturaId;
    private Long residenteId;

    @FXML
    public void initialize() {

        tablaLineas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        colConcepto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getConcepto()));
        colCantidad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCantidad().toString()));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPrecioUnitario().toString()));
        colImporte.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getImporteTotal().toString()));

        tablaLineas.getSelectionModel().selectedItemProperty()
                .addListener((obs, o, sel) -> btnEliminarLinea.setDisable(sel == null));

        btnAñadirLinea.setOnAction(e -> abrirAñadirLinea());
        btnEliminarLinea.setOnAction(e -> eliminarLinea());
        btnEmitir.setOnAction(e -> emitirFactura());
    }

    public void setModoNuevo(Long residenteId, String residenteNombre) {

        this.residenteId = residenteId;

        lblTitulo.setText("Nueva factura.jrxml");
        lblResidente.setText(residenteNombre);
        lblEstado.setText(EstadoFactura.BORRADOR.name());

        dpInicio.setValue(null);
        dpFin.setValue(null);
    }

    private void crearFacturaSiNecesario() {
        if (facturaId == null) {
            Factura f = service.crearFacturaBorrador(
                    residenteId,
                    dpInicio.getValue(),
                    dpFin.getValue()
            );
            facturaId = f.getId();
            refrescar();
        }
    }

    private void abrirAñadirLinea() {

        if (dpInicio.getValue() == null || dpFin.getValue() == null) {
            mostrarError("Debes indicar el periodo antes de añadir gastos");
            return;
        }

        crearFacturaSiNecesario();

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/LineaFacturaFormView.fxml")
            );
            Parent root = loader.load();

            LineaFacturaFormController controller = loader.getController();
            controller.setFacturaId(facturaId);

            Stage stage = new Stage();
            stage.setTitle("Añadir gasto");
            stage.setScene(new javafx.scene.Scene(root, 500, 350));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaLineas.getScene().getWindow());
            stage.showAndWait();

            refrescar();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void eliminarLinea() {

        LineaFactura sel = tablaLineas.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        service.eliminarLinea(facturaId, sel.getId());
        refrescar();
    }

    private void emitirFactura() {

        if (dpInicio.getValue() == null || dpFin.getValue() == null) {
            mostrarError("Debes indicar el periodo de la factura.jrxml antes de emitirla.");
            return;
        }

        if (facturaId == null) {
            mostrarError("No puedes emitir una factura.jrxml sin añadir al menos un gasto.");
            return;
        }

        if (tablaLineas.getItems().isEmpty()) {
            mostrarError("La factura.jrxml debe tener al menos un gasto para poder emitirse.");
            return;
        }

        try {
            service.emitirFactura(facturaId);
            cerrar();
        } catch (IllegalStateException e) {
            mostrarError(e.getMessage());
        } catch (Exception e) {
            mostrarError("Se produjo un error al emitir la factura.jrxml.");
            e.printStackTrace();
        }
    }


    private void refrescar() {

        Factura f = service.obtenerFacturaConLineas(facturaId);

        tablaLineas.getItems().setAll(f.getLineas());
        lblTotal.setText(
                f.getTotal() != null ? f.getTotal().toString() : BigDecimal.ZERO.toString()
        );
    }

    private void cerrar() {
        Stage stage = (Stage) tablaLineas.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    public void setModoEdicion(Long facturaId, String residenteNombre) {

        this.facturaId = facturaId;

        Factura factura = service.obtenerFacturaConLineas(facturaId);

        lblTitulo.setText("Editar factura.jrxml");
        lblResidente.setText(residenteNombre);
        lblEstado.setText(factura.getEstado().name());

        dpInicio.setValue(factura.getPeriodoInicio());
        dpFin.setValue(factura.getPeriodoFin());

        tablaLineas.getItems().setAll(factura.getLineas());

        lblTotal.setText(
                factura.getTotal() != null
                        ? factura.getTotal().toString()
                        : "0.00"
        );
    }

}
