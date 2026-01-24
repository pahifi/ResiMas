package com.residenciamayores.controllers;

import com.residenciamayores.model.Habitacion;
import com.residenciamayores.model.Residente;
import com.residenciamayores.service.HabitacionService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.stream.Collectors;

public class FichaHabitacionController {

    @FXML private Label lblNumero;
    @FXML private Label lblPlanta;
    @FXML private Label lblTipo;
    @FXML private Label lblCapacidad;
    @FXML private Label lblOcupacion;
    @FXML private Label lblEstado;

    @FXML private TextArea txtObservaciones;
    @FXML private TableView<Residente> tablaResidentes;
    @FXML private TableColumn<Residente, String> colNombre;

    @FXML private Button btnQuitar;
    @FXML private Button btnCambiar;



    private final HabitacionService service = new HabitacionService();

    public void setHabitacion(Long habitacionId) {

        Habitacion h = service.obtenerPorIdConResidentes(habitacionId);
        if (h == null) return;

        configurarTablaResidentes();

        lblNumero.setText(String.valueOf(h.getNumero()));
        lblPlanta.setText(String.valueOf(h.getPlanta()));
        lblTipo.setText(h.getTipo().name());
        lblCapacidad.setText(String.valueOf(h.getCapacidadTotal()));

        int ocupacion = (h.getResidentesActuales() != null)
                ? h.getResidentesActuales().size()
                : 0;

        lblOcupacion.setText(ocupacion + " / " + h.getCapacidadTotal());
        lblEstado.setText(h.getEstado().name());

        tablaResidentes.getItems().clear();

        if (h.getResidentesActuales() != null) {
            tablaResidentes.getItems().addAll(h.getResidentesActuales());
        }

        tablaResidentes.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, old, sel) -> {
                    boolean hay = sel != null;
                    btnQuitar.setDisable(!hay);
                    btnCambiar.setDisable(!hay);
                });



        txtObservaciones.setText(
                h.getObservaciones() != null && !h.getObservaciones().isBlank()
                        ? h.getObservaciones()
                        : "-"
        );
    }

    private void configurarTablaResidentes() {

        colNombre.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getNombre() + " " +
                                cell.getValue().getApellidos()
                )
        );

        tablaResidentes.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );
    }

    @FXML
    private void onQuitarResidente() {

        Residente r = tablaResidentes
                .getSelectionModel()
                .getSelectedItem();

        if (r == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar");
        confirm.setHeaderText("Quitar residente de la habitación");
        confirm.setContentText(
                "¿Deseas quitar a " + r.getNombre() + " " + r.getApellidos() +
                        " de esta habitación?"
        );

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        service.quitarResidenteDeHabitacion(
                r.getId(),
                "Salida desde ficha de habitación"
        );

        // refrescar vista
        setHabitacion(r.getHabitacionActual() != null
                ? r.getHabitacionActual().getId()
                : null);
    }

    @FXML
    private void onCambiarResidente() {

        Residente r = tablaResidentes
                .getSelectionModel()
                .getSelectedItem();

        if (r == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/CambiarHabitacionView.fxml")
            );

            Scene scene = new Scene(loader.load(), 600, 400);

            CambiarHabitacionController controller = loader.getController();
            controller.setResidente(r.getId());

            Stage stage = new Stage();
            stage.setTitle("Cambiar habitación");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(lblNumero.getScene().getWindow());
            stage.showAndWait();

            // refrescar ficha
            setHabitacion(r.getHabitacionActual() != null
                    ? r.getHabitacionActual().getId()
                    : null);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void onCerrar() {
        Stage stage = (Stage) lblNumero.getScene().getWindow();
        stage.close();
    }
}
