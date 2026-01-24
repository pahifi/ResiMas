package com.residenciamayores.controllers;

import com.residenciamayores.model.RolUsuario;
import com.residenciamayores.model.Usuario;
import com.residenciamayores.service.UsuarioService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

public class UsuariosController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<RolUsuario> cmbRol;
    @FXML private Button btnLimpiar;

    @FXML private TableView<Usuario> tablaUsuarios;
    @FXML private TableColumn<Usuario, String> colUsername;
    @FXML private TableColumn<Usuario, RolUsuario> colRol;

    @FXML private Label lblSeleccion;
    @FXML private Button btnAbrirFicha;
    @FXML private Button btnEliminar;


    private final UsuarioService service = new UsuarioService();

    private final ObservableList<Usuario> usuarios = FXCollections.observableArrayList();
    private final ObservableList<Usuario> filtrados = FXCollections.observableArrayList();

    private Consumer<Boolean> onSeleccionChange;

    @FXML
    public void initialize() {
        configurarTabla();
        configurarFiltros();
        configurarSeleccion();
        cargarUsuarios();
    }

    private void configurarTabla() {
        tablaUsuarios.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        colUsername.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getUsername()));

        colRol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getRol()));
    }

    private void cargarUsuarios() {
        usuarios.setAll(service.obtenerTodos());
        aplicarFiltros();
    }

    private void configurarFiltros() {
        cmbRol.getItems().setAll(RolUsuario.values());

        txtBuscar.textProperty().addListener((obs, o, n) -> aplicarFiltros());
        cmbRol.valueProperty().addListener((obs, o, n) -> aplicarFiltros());

        btnLimpiar.setOnAction(e -> {
            txtBuscar.clear();
            cmbRol.getSelectionModel().clearSelection();
            aplicarFiltros();
        });
    }

    private void aplicarFiltros() {
        List<Usuario> res = service.filtrar(
                usuarios,
                txtBuscar.getText(),
                cmbRol.getValue()
        );
        filtrados.setAll(res);
        tablaUsuarios.setItems(filtrados);
    }

    private void configurarSeleccion() {
        tablaUsuarios.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, sel) -> {

                    boolean hay = sel != null;
                    btnAbrirFicha.setDisable(!hay);
                    btnEliminar.setDisable(!hay);


                    lblSeleccion.setText(
                            hay ? sel.getUsername() : "Ningún usuario seleccionado"
                    );

                    if (onSeleccionChange != null) {
                        onSeleccionChange.accept(hay);
                    }
                });

        tablaUsuarios.setOnMouseClicked(this::dobleClick);
        btnAbrirFicha.setOnAction(e -> abrirFicha());
        btnEliminar.setOnAction(e -> eliminarSeleccionado());

    }

    private void dobleClick(MouseEvent e) {
        if (e.getClickCount() == 2 && tablaUsuarios.getSelectionModel().getSelectedItem() != null) {
            abrirFicha();
        }
    }

    private void abrirFicha() {
        Usuario u = tablaUsuarios.getSelectionModel().getSelectedItem();
        if (u == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/UsuarioFormView.fxml"));
            Parent root = loader.load();

            UsuarioFormController controller = loader.getController();
            controller.setModoEdicion(u.getUsername());

            Stage stage = new Stage();
            stage.setTitle("Usuario");
            stage.setScene(new Scene(root, 420, 380));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaUsuarios.getScene().getWindow());
            stage.showAndWait();

            cargarUsuarios();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public void crearNuevo() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/UsuarioFormView.fxml"));
            Parent root = loader.load();

            UsuarioFormController controller = loader.getController();
            controller.setModoNuevo();

            Stage stage = new Stage();
            stage.setTitle("Nuevo usuario");
            stage.setScene(new Scene(root, 420, 380));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaUsuarios.getScene().getWindow());
            stage.showAndWait();

            cargarUsuarios();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public void editarSeleccionado() {
        abrirFicha();
    }

    public void setOnSeleccionChange(Consumer<Boolean> c) {
        this.onSeleccionChange = c;
        c.accept(tablaUsuarios.getSelectionModel().getSelectedItem() != null);
    }

    private void eliminarSeleccionado() {

        Usuario usuario = tablaUsuarios.getSelectionModel().getSelectedItem();
        if (usuario == null) return;

        // No permitir eliminarse a sí mismo
        if (usuario.getUsername().equals(
                com.residenciamayores.session.UserSession
                        .getUsuario().getUsername())) {

            Alert a = new Alert(Alert.AlertType.WARNING);
            a.setHeaderText(null);
            a.setContentText("No puedes eliminar tu propio usuario.");
            a.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText("Eliminar usuario");
        confirm.setContentText(
                "¿Estás seguro de que deseas eliminar el usuario \"" +
                        usuario.getUsername() + "\"?"
        );

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            service.eliminar(usuario);
            cargarUsuarios();
            tablaUsuarios.getSelectionModel().clearSelection();
        } catch (Exception ex) {
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setHeaderText(null);
            a.setContentText("No se pudo eliminar el usuario.");
            a.showAndWait();
        }
    }


}
