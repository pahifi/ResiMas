package com.residenciamayores.app;

import com.residenciamayores.util.JPAUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/views/LoginView.fxml")));

        Scene scene = new Scene(root);
        stage.setScene(scene);

        stage.setTitle("ResiMas - Inicio de sesión");
        stage.setResizable(false);
        stage.show();
    }
    public void stop() {
        JPAUtil.close();
    }

    public static void main(String[] args) {
        launch();
    }
}
