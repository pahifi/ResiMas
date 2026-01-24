package com.residenciamayores.controllers;

import com.residenciamayores.service.EstadisticasService;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.Label;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class EstadisticasController {

    @FXML private Label lblTotalResidentes;
    @FXML private Label lblOcupacion;
    @FXML private Label lblPrescripciones;

    @FXML private PieChart chartOcupacion;
    @FXML private LineChart<String, Number> chartEvolucionResidentes;
    @FXML private BarChart<String, Number> chartPrescripciones;
    @FXML private BarChart<String, Number> chartActividades;

    private final EstadisticasService service = new EstadisticasService();

    @FXML
    public void initialize() {
        cargarKPIs();
        cargarOcupacion();
        cargarEvolucionResidentes();
        cargarPrescripciones();
        cargarActividades();
    }

    private void cargarKPIs() {
        lblTotalResidentes.setText(
                String.valueOf(service.totalResidentesActivos())
        );

        lblOcupacion.setText(
                String.format("%.1f %%", service.porcentajeOcupacion())
        );

        lblPrescripciones.setText(
                String.valueOf(service.totalPrescripcionesActivas())
        );
    }

    private void cargarOcupacion() {
        chartOcupacion.getData().clear();

        service.ocupacionHabitaciones().forEach((k, v) ->
                chartOcupacion.getData().add(new PieChart.Data(k, v))
        );
    }

    private void cargarEvolucionResidentes() {
        chartEvolucionResidentes.getData().clear();

        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName("Residentes activos");

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM/yyyy");

        for (Map.Entry<YearMonth, Long> e : service.evolucionResidentes().entrySet()) {
            serie.getData().add(
                    new XYChart.Data<>(e.getKey().format(fmt), e.getValue())
            );
        }

        chartEvolucionResidentes.getData().add(serie);
    }

    private void cargarPrescripciones() {
        chartPrescripciones.getData().clear();

        XYChart.Series<String, Number> serie = new XYChart.Series<>();

        service.prescripcionesPorEstado().forEach((k, v) ->
                serie.getData().add(new XYChart.Data<>(k, v))
        );

        chartPrescripciones.getData().add(serie);
    }

    private void cargarActividades() {
        chartActividades.getData().clear();

        XYChart.Series<String, Number> serie = new XYChart.Series<>();

        service.participacionPorActividad().forEach((k, v) ->
                serie.getData().add(new XYChart.Data<>(k, v))
        );

        chartActividades.getData().add(serie);
    }
}
