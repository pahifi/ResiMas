package com.residenciamayores.controllers;

import com.residenciamayores.model.EstadoFactura;
import com.residenciamayores.model.Factura;
import com.residenciamayores.model.LineaFactura;
import com.residenciamayores.service.FacturaService;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.time.format.DateTimeFormatter;

public class FacturaResumenController {

    @FXML private Label lblResidente;
    @FXML private Label lblEstado;
    @FXML private Label lblPeriodo;
    @FXML private Label lblTotal;

    @FXML private TableView<LineaFactura> tablaLineas;
    @FXML private TableColumn<LineaFactura, String> colConcepto;
    @FXML private TableColumn<LineaFactura, String> colCantidad;
    @FXML private TableColumn<LineaFactura, String> colPrecio;
    @FXML private TableColumn<LineaFactura, String> colImporte;

    @FXML private Button btnPdf;

    private final FacturaService service = new FacturaService();
    private Factura factura;
    private Long facturaId;

    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    public void initialize() {
        tablaLineas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        colConcepto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getConcepto()));
        colCantidad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCantidad().toString()));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPrecioUnitario().toString()));
        colImporte.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getImporteTotal().toString()));
    }

    public void cargarFactura(Long facturaId) {

        this.facturaId = facturaId;
        this.factura = service.obtenerFacturaConLineas(facturaId);

        lblResidente.setText(
                factura.getResidente().getNombre() + " " + factura.getResidente().getApellidos()
        );
        lblEstado.setText(String.valueOf(factura.getEstado()));

        String ini = factura.getPeriodoInicio() != null ? factura.getPeriodoInicio().format(fmt) : "-";
        String fin = factura.getPeriodoFin() != null ? factura.getPeriodoFin().format(fmt) : "-";
        lblPeriodo.setText(ini + " - " + fin);

        lblTotal.setText(factura.getTotal() != null ? factura.getTotal().toString() : "0.00");

        tablaLineas.getItems().setAll(factura.getLineas());

        btnPdf.setDisable(factura.getEstado() != EstadoFactura.EMITIDA);
    }

    @FXML
    private void onCerrar() {
        Stage stage = (Stage) tablaLineas.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void onPdf() {

            FileChooser chooser = new FileChooser();
            chooser.setTitle("Guardar factura");
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("PDF", "*.pdf")
            );
            chooser.setInitialFileName("factura.pdf");

            File file = chooser.showSaveDialog(btnPdf.getScene().getWindow());
            if (file == null) return;

            try {
                service.exportarFacturaPdf(facturaId, file);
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
