package com.residenciamayores.controllers;

import com.residenciamayores.model.*;
import com.residenciamayores.service.ResidenteFichaService;
import com.residenciamayores.session.UserSession;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import static javafx.scene.control.TableView.*;

public class ResidenteFichaController {

    // CABECERA
    @FXML private Label lblNombre;
    @FXML private Label lblDni;
    @FXML private Label lblEstadoBadge;
    @FXML private Label lblEstadoTexto;


    // DATOS
    @FXML private GridPane gridDatos;
    @FXML private GridPane gridDatosGenerales;
    @FXML private GridPane gridContacto;
    @FXML private GridPane gridResidencia;
    @FXML private Label lblObservaciones;


    // ACTIVIDADES
    @FXML private TableView<ActividadInscripcion> tablaActividades;
    @FXML private TableColumn<ActividadInscripcion, String> colActividad;
    @FXML private TableColumn<ActividadInscripcion, String> colMonitor;
    @FXML private TableColumn<ActividadInscripcion, String> colFechaInscripcion;
    @FXML private TableColumn<ActividadInscripcion, String> colNotasActividad;
    @FXML private Button btnFinalizarActividad;
    @FXML private Button btnCrearActividad;


    // DIETAS
    @FXML private TableView<DietaHistorial> tablaDietas;
    @FXML private TableColumn<DietaHistorial, String> colTipoDieta;
    @FXML private TableColumn<DietaHistorial, String> colInicioDieta;
    @FXML private TableColumn<DietaHistorial, String> colFinDieta;
    @FXML private TableColumn<DietaHistorial, String> colActivaDieta;
    @FXML private Button btnFinalizarDieta;

    // APOYOS
    @FXML private TableView<ApoyoResidente> tablaApoyos;
    @FXML private TableColumn<ApoyoResidente, String> colApoyo;
    @FXML private TableColumn<ApoyoResidente, String> colTipoApoyo;
    @FXML private TableColumn<ApoyoResidente, String> colInicioApoyo;
    @FXML private TableColumn<ApoyoResidente, String> colFinApoyo;
    @FXML private TableColumn<ApoyoResidente, String> colIntensidadApoyo;
    @FXML private Button btnInscribirApoyo;
    @FXML private Button btnFinalizarApoyo;
    @FXML private Button btnCrearApoyo;


    private final ResidenteFichaService service = new ResidenteFichaService();
    private Long residenteIdActual;


    @FXML
    public void initialize() {

        // ACTIVIDADES
        colActividad.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getActividad().getNombre()
                )
        );
        colMonitor.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getActividad().getMonitor()
                )
        );
        colFechaInscripcion.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        String.valueOf(c.getValue().getFechaInscripcion())
                )
        );
        colNotasActividad.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getNotas()
                )
        );

        // DIETAS
        colTipoDieta.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getTipo().name()
                )
        );
        colInicioDieta.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        String.valueOf(c.getValue().getFechaInicio())
                )
        );
        colFinDieta.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getFechaFin() != null ? c.getValue().getFechaFin().toString() : "-"
                )
        );
        colActivaDieta.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().isActiva() ? "Sí" : "No"
                )
        );

        // APOYOS
        colApoyo.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getApoyo().getNombre()
                )
        );
        colTipoApoyo.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getApoyo().getTipo().name()
                )
        );
        colInicioApoyo.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        String.valueOf(c.getValue().getFechaInicio())
                )
        );
        colFinApoyo.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getFechaFin() != null ? c.getValue().getFechaFin().toString() : "-"
                )
        );
        colIntensidadApoyo.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getIntensidad()
                )
        );

        tablaActividades.setColumnResizePolicy(CONSTRAINED_RESIZE_POLICY);
        tablaDietas.setColumnResizePolicy(CONSTRAINED_RESIZE_POLICY);
        tablaApoyos.setColumnResizePolicy(CONSTRAINED_RESIZE_POLICY);

        tablaDietas.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                DietaHistorial sel = tablaDietas
                        .getSelectionModel()
                        .getSelectedItem();
                if (sel != null) {
                    abrirFichaDieta(sel);
                }
            }
        });

        tablaActividades.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                ActividadInscripcion sel =
                        tablaActividades.getSelectionModel().getSelectedItem();
                if (sel != null) {
                    abrirFichaActividad(sel);
                }
            }
        });

        tablaApoyos.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                ApoyoResidente sel =
                        tablaApoyos.getSelectionModel().getSelectedItem();
                if (sel != null) {
                    abrirFichaApoyo(sel);
                }
            }
        });



        tablaActividades.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldSel, newSel) -> {
                    btnFinalizarActividad.setDisable(newSel == null);
                });

        tablaApoyos.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldSel, newSel) -> {
                    btnFinalizarApoyo.setDisable(newSel == null || newSel.getFechaFin() != null);
                });

    }


    public void cargarRedidenteporId(Long residenteId) {

        this.residenteIdActual = residenteId;

        Residente r = service.obtenerResidente(residenteId);

        // CABECERA
        lblNombre.setText(r.getNombre() + " " + r.getApellidos());
        lblDni.setText("DNI: " + r.getDni());

        // LIMPIAR GRIDS
        gridDatosGenerales.getChildren().clear();
        gridContacto.getChildren().clear();
        gridResidencia.getChildren().clear();

        // DATOS GENERALES
        addDato(gridDatosGenerales, "Fecha nacimiento", r.getFechaNacimiento(), 0);
        addDato(gridDatosGenerales, "Fecha ingreso", r.getFechaIngreso(), 1);
        addDato(gridDatosGenerales, "Estado", r.getEstado(), 2);
        addDato(gridDatosGenerales, "Dependencia", r.getGradoDependencia(), 3);

        // CONTACTO
        addDato(gridContacto, "Teléfono", r.getTelefono(), 0);
        addDato(gridContacto, "Dirección", r.getDireccion(), 1);
        addDato(gridContacto, "Persona contacto", r.getPersonaContacto(), 2);
        addDato(gridContacto, "Tel. contacto", r.getTelefonoContacto(), 3);

        // RESIDENCIA
        addDato(
                gridResidencia,
                "Habitación",
                r.getHabitacionActual() != null ? r.getHabitacionActual().getNumero() : "-",
                0
        );

        // OBSERVACIONES
        lblObservaciones.setText(
                r.getObservaciones() != null ? r.getObservaciones() : "-"
        );

        // TABLAS
        tablaActividades.getItems().setAll(service.obtenerActividades(residenteId));
        tablaDietas.getItems().setAll(service.obtenerDietas(residenteId));
        tablaApoyos.getItems().setAll(service.obtenerApoyos(residenteId));

        //DIETAS
        configurarSeleccionDieta();

        //PINTAR ESTADO

        pintarEstado(r.getEstado());

        //CONFIGURAR BOTON DE AÑADIR ACTIVIDAD
        configurarPermisos();

    }


    private void addDato(GridPane grid, String label, Object value, int row) {
        Label l = new Label(label + ":");
        l.getStyleClass().add("field-label");

        Label v = new Label(value != null ? value.toString() : "-");
        v.getStyleClass().add("field-value");

        grid.add(l, 0, row);
        grid.add(v, 1, row);
    }


    @FXML
    private void onCerrar() {
        Stage stage = (Stage) lblNombre.getScene().getWindow();
        stage.close();
    }

    private void pintarEstado(EstadoResidente estado) {

        lblEstadoBadge.getStyleClass().removeAll(
                "estado-activo",
                "estado-hospitalizado",
                "estado-fallecido",
                "estado-baja",
                "estado-temporal"
        );

        if (estado == null) {
            lblEstadoTexto.setText("-");
            return;
        }

        lblEstadoTexto.setText(formatearEstado(estado));

        switch (estado) {
            case ACTIVO ->
                    lblEstadoBadge.getStyleClass().add("estado-activo");

            case HOSPITALIZADO ->
                    lblEstadoBadge.getStyleClass().add("estado-hospitalizado");

            case FALLECIDO ->
                    lblEstadoBadge.getStyleClass().add("estado-fallecido");

            case BAJA_DEFINITIVA ->
                    lblEstadoBadge.getStyleClass().add("estado-baja");

            case SALIDA_TEMPORAL ->
                    lblEstadoBadge.getStyleClass().add("estado-temporal");
        }
    }

    private String formatearEstado(EstadoResidente estado) {
        return switch (estado) {
            case ACTIVO -> "Activo";
            case HOSPITALIZADO -> "Hospitalizado";
            case FALLECIDO -> "Fallecido";
            case BAJA_DEFINITIVA -> "Baja definitiva";
            case SALIDA_TEMPORAL -> "Salida temporal";
        };
    }

    private void configurarSeleccionDieta() {
        tablaDietas.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldSel, newSel) -> {
                    boolean activa = newSel != null && newSel.isActiva();
                    btnFinalizarDieta.setDisable(!activa);
                });
    }

    @FXML
    private void onNuevaDieta() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/NuevaDietaView.fxml")
            );
            Parent root = loader.load();

            NuevaDietaController controller = loader.getController();
            controller.setResidenteId(residenteIdActual);

            Stage stage = new Stage();
            stage.setTitle("Nueva dieta");
            stage.setScene(new Scene(root, 400, 300));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaDietas.getScene().getWindow());
            stage.showAndWait();

            tablaDietas.getItems().setAll(
                    service.obtenerDietas(residenteIdActual)
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onFinalizarDieta() {

        DietaHistorial dieta = tablaDietas.getSelectionModel().getSelectedItem();
        if (dieta == null || !dieta.isActiva()) return;

        service.finalizarDieta(dieta.getId());

        tablaDietas.getItems().setAll(
                service.obtenerDietas(residenteIdActual)
        );
    }

    private void abrirFichaDieta(DietaHistorial dieta) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/FichaDietaView.fxml")
            );
            Parent root = loader.load();

            FichaDietaController controller = loader.getController();
            controller.setDieta(dieta);

            Stage stage = new Stage();
            stage.setTitle("Detalle de dieta");
            stage.setScene(new Scene(root, 400, 300));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaDietas.getScene().getWindow());
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onInscribirActividad() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/InscribirActividadView.fxml")
            );
            Parent root = loader.load();

            InscribirActividadController controller = loader.getController();
            controller.setResidenteId(residenteIdActual);

            Stage stage = new Stage();
            stage.setTitle("Inscribir en actividad");
            stage.setScene(new Scene(root, 400, 300));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaActividades.getScene().getWindow());
            stage.showAndWait();

            tablaActividades.getItems().setAll(
                    service.obtenerActividades(residenteIdActual)
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onFinalizarActividad() {

        ActividadInscripcion sel = tablaActividades
                .getSelectionModel()
                .getSelectedItem();

        if (sel == null) return;

        service.finalizarActividad(sel.getId());

        tablaActividades.getItems().setAll(
                service.obtenerActividades(residenteIdActual)
        );
    }

    private void configurarPermisos() {

        RolUsuario rol = UserSession.getUsuario().getRol();

        boolean esSanitario = rol == RolUsuario.SANITARIO;
        boolean esAdminODir = rol == RolUsuario.ADMINISTRACION || rol == RolUsuario.DIRECCION;

        // ACTIVIDADES
        btnCrearActividad.setVisible(esAdminODir);
        btnCrearActividad.setManaged(esAdminODir);

        // APOYOS (SOLO SANITARIO)
        btnInscribirApoyo.setVisible(esSanitario);
        btnInscribirApoyo.setManaged(esSanitario);

        btnFinalizarApoyo.setVisible(esSanitario);
        btnFinalizarApoyo.setManaged(esSanitario);

        btnCrearApoyo.setVisible(esSanitario);
        btnCrearApoyo.setManaged(esSanitario);
    }

    @FXML
    private void onCrearActividad() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/CrearActividadView.fxml")
            );
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Crear actividad");
            stage.setScene(new Scene(root, 400, 300));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaActividades.getScene().getWindow());
            stage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void abrirFichaActividad(ActividadInscripcion inscripcion) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/FichaActividadView.fxml")
            );
            Parent root = loader.load();

            FichaActividadController controller = loader.getController();
            controller.setActividadInscripcion(inscripcion);

            Stage stage = new Stage();
            stage.setTitle("Detalle de actividad");
            stage.setScene(new Scene(root, 420, 380));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaActividades.getScene().getWindow());
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void onInscribirApoyo() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/InscribirApoyoView.fxml")
            );
            Parent root = loader.load();

            InscribirApoyoController c = loader.getController();
            c.setResidenteId(residenteIdActual);

            Stage stage = new Stage();
            stage.setTitle("Asignar apoyo");
            stage.setScene(new Scene(root, 420, 320));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            tablaApoyos.getItems().setAll(
                    service.obtenerApoyos(residenteIdActual)
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onFinalizarApoyo() {

        ApoyoResidente sel = tablaApoyos.getSelectionModel().getSelectedItem();
        if (sel == null || sel.getFechaFin() != null) return;

        service.finalizarApoyo(sel.getId());

        tablaApoyos.getItems().setAll(
                service.obtenerApoyos(residenteIdActual)
        );
    }

    @FXML
    private void onCrearApoyo() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/CrearApoyoView.fxml")
            );
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Crear apoyo");
            stage.setScene(new Scene(root, 420, 300));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void abrirFichaApoyo(ApoyoResidente apoyo) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/FichaApoyoView.fxml")
            );
            Parent root = loader.load();

            FichaApoyoController controller = loader.getController();
            controller.setApoyoResidente(apoyo);

            Stage stage = new Stage();
            stage.setTitle("Detalle de apoyo");
            stage.setScene(new Scene(root, 420, 380));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaApoyos.getScene().getWindow());
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }




}
