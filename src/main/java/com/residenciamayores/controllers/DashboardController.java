package com.residenciamayores.controllers;

import com.residenciamayores.model.RolUsuario;
import com.residenciamayores.model.SeccionMenu;
import com.residenciamayores.session.UserSession;
import com.residenciamayores.util.WindowManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.shape.SVGPath;
import javafx.stage.Modality;
import javafx.stage.Stage;


import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class DashboardController {

    @FXML private ImageView logoImage;
    @FXML private Label lblSection;
    @FXML private Button btnAction;
    @FXML private Button btnEdit;
    @FXML private VBox menuBox;
    @FXML private StackPane contentArea;

    private final Map<RolUsuario, List<SeccionMenu>> menuPorRol = Map.of(
            RolUsuario.SANITARIO, List.of(
                    SeccionMenu.RESIDENTES,
                    SeccionMenu.HABITACIONES,
                    SeccionMenu.HISTORIALCLINICO,
                    SeccionMenu.MEDICACION
            ),
            RolUsuario.ADMINISTRACION, List.of(
                    SeccionMenu.RESIDENTES,
                    SeccionMenu.HABITACIONES,
                    SeccionMenu.USUARIOS,
                    SeccionMenu.FACTURACION
            ),
            RolUsuario.DIRECCION, List.of(
                    SeccionMenu.FACTURACION,
                    SeccionMenu.ESTADISTICAS,
                    SeccionMenu.USUARIOS,
                    SeccionMenu.RESIDENTES
            )
    );

    private RolUsuario rolActual;

    private ResidentesController residentesController;
    private HabitacionesController habitacionesController;
    private UsuariosController usuariosController;



    @FXML
    public void initialize() {
        cargarLogo();
        rolActual = UserSession.getUsuario().getRol();
        crearMenu();

        configurarBotonesToolbar(null, null);

    }



    private void cargarLogo() {
        logoImage.setImage(
                new Image(Objects.requireNonNull(getClass().getResourceAsStream(
                        "/images/ResiMas_logo_horizontal_white_on_blue.png")))
        );
    }

    private void crearMenu() {
        menuBox.getChildren().clear();

        List<SeccionMenu> secciones = menuPorRol.get(rolActual);

        for (SeccionMenu seccion : secciones) {
            Button boton = crearBotonMenuSvg(
                    seccion.texto,
                    seccion.svg,
                    () -> cargarSeccion(seccion)
            );
            menuBox.getChildren().add(boton);
        }
    }


    private void cargarSeccion(SeccionMenu seccion) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/" + seccion.name() + "View.fxml")
            );
            System.out.println("/views/" + seccion.texto + "View.fxml");
            Node vista = loader.load();
            contentArea.getChildren().setAll(vista);

            lblSection.setText(seccion.texto);

            if (seccion == SeccionMenu.RESIDENTES) {
                residentesController = loader.getController();
                habitacionesController = null;
                usuariosController = null;
            }
            else if (seccion == SeccionMenu.HABITACIONES) {
                habitacionesController = loader.getController();
                residentesController = null;
                usuariosController = null;
            }
            else if (seccion == SeccionMenu.USUARIOS) {
                usuariosController = loader.getController();
                residentesController = null;
                habitacionesController = null;
            }
            else {
                residentesController = null;
                habitacionesController = null;
                usuariosController = null;
            }


            configurarBotonesToolbar(seccion, loader);


        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void configurarBotonesToolbar(SeccionMenu seccion, FXMLLoader loader) {

        // reset
        btnAction.setVisible(false);
        btnAction.setManaged(false);
        btnAction.setDisable(false);
        btnAction.setOnAction(null);

        btnEdit.setVisible(false);
        btnEdit.setManaged(false);
        btnEdit.setDisable(true);
        btnEdit.setOnAction(null);

        if (seccion == null) return;

        switch (seccion) {

            case RESIDENTES -> {

                boolean puedeCrearOEditar =
                        rolActual == RolUsuario.ADMINISTRACION ||
                                rolActual == RolUsuario.DIRECCION;

                if (puedeCrearOEditar) {

                    // + Nuevo residente
                    btnAction.setText("+ Nuevo residente");
                    btnAction.setVisible(true);
                    btnAction.setManaged(true);
                    btnAction.setOnAction(e -> crearNuevoResidente());

                    // Editar residente
                    btnEdit.setText("Editar residente");
                    btnEdit.setVisible(true);
                    btnEdit.setManaged(true);
                    btnEdit.setDisable(true); // por defecto

                    // el controller de residentes notificará cuando hay selección
                    if (residentesController != null) {
                        residentesController.setOnSeleccionChange(haySeleccion -> btnEdit.setDisable(!haySeleccion));
                    }

                    btnEdit.setOnAction(e -> {
                        if (residentesController != null) {
                            residentesController.editarSeleccionado(); // abre el formulario en modo edición
                        }
                    });
                }
            }

            case HABITACIONES -> {

                boolean esAdmin = (rolActual == RolUsuario.ADMINISTRACION);

                // Botón acción: crear habitación (solo admin)
                btnAction.setText("+ Nueva habitación");
                btnAction.setVisible(esAdmin);
                btnAction.setManaged(esAdmin);
                btnAction.setDisable(false);
                btnAction.setOnAction(e -> crearNuevaHabitacion());

                // Botón editar: editar habitación (solo admin)
                btnEdit.setText("Editar habitación");
                btnEdit.setVisible(esAdmin);
                btnEdit.setManaged(esAdmin);
                btnEdit.setDisable(true);


                if (habitacionesController != null) {
                    habitacionesController.setOnSeleccionChange(haySeleccion -> btnEdit.setDisable(!haySeleccion));
                }

                btnEdit.setOnAction(e -> {
                    if (habitacionesController != null) {
                        habitacionesController.editarSeleccionada();
                    }
                });
            }

            case USUARIOS -> {

                boolean puedeGestionar =
                        rolActual == RolUsuario.ADMINISTRACION ||
                                rolActual == RolUsuario.DIRECCION;

                // Botón acción: crear usuario
                btnAction.setText("+ Nuevo usuario");
                btnAction.setVisible(puedeGestionar);
                btnAction.setManaged(puedeGestionar);
                btnAction.setDisable(false);

                // Botón editar: editar usuario
                btnEdit.setText("Editar usuario");
                btnEdit.setVisible(puedeGestionar);
                btnEdit.setManaged(puedeGestionar);
                btnEdit.setDisable(true);

                if (usuariosController != null) {

                    // Habilitar / deshabilitar editar según selección
                    usuariosController.setOnSeleccionChange(
                            haySeleccion -> btnEdit.setDisable(!haySeleccion)
                    );

                    // Acción crear
                    btnAction.setOnAction(e ->
                            usuariosController.crearNuevo()
                    );

                    // Acción editar
                    btnEdit.setOnAction(e ->
                            usuariosController.editarSeleccionado()
                    );
                }
            }



            default -> {
                // nada
            }
        }
    }

    private Button crearBotonMenuSvg(
            String texto,
            String svgPathData,
            Runnable accion) {

        SVGPath icono = new SVGPath();
        icono.setContent(svgPathData);
        icono.getStyleClass().add("menu-icon");

        Button boton = new Button(texto);
        boton.setGraphic(icono);
        boton.setContentDisplay(ContentDisplay.LEFT);
        boton.setGraphicTextGap(10);
        boton.setMaxWidth(Double.MAX_VALUE);
        boton.getStyleClass().add("menu-button");
        boton.setOnAction(e -> accion.run());

        return boton;
    }

    private void crearNuevoResidente() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/ResidenteFormView.fxml")
            );
            Scene scene = new Scene(loader.load());

            ResidenteFormController controller = loader.getController();
            controller.setModoNuevo();

            Stage stage = new Stage();
            stage.setTitle("Nuevo residente");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(contentArea.getScene().getWindow());
            stage.showAndWait();

            if (residentesController != null) {
                residentesController.refrescar();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private void crearNuevaHabitacion() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/HabitacionFormView.fxml")
            );

            Scene scene = new Scene(loader.load(), 700, 520);

            HabitacionFormController controller = loader.getController();
            controller.setModoNuevo();

            Stage stage = new Stage();
            stage.setTitle("Nueva habitación");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(contentArea.getScene().getWindow());
            stage.showAndWait();

            // refrescar vista de habitaciones si está abierta
            if (contentArea.getChildren().get(0) instanceof javafx.scene.Parent) {
                // El controller de habitaciones ya se refresca desde su propio flujo
            }
            if (habitacionesController != null) {
                habitacionesController.refrescar();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onLogout() {

        UserSession.clear();

        WindowManager.openLogin();

        Stage stage = (Stage) contentArea.getScene().getWindow();
        stage.close();

    }
}
