package com.residenciamayores.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class WindowManager {

    public static void openLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    WindowManager.class.getResource("/views/LoginView.fxml")
            );

            Scene scene = new Scene(loader.load());

            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("ResiMas - Inicio de sesión");
            stage.setResizable(false);
            stage.sizeToScene();
            stage.centerOnScreen();
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void openDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    WindowManager.class.getResource("/views/Dashboard.fxml")
            );

            Scene scene = new Scene(loader.load());

            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("ResiMas");
            stage.setResizable(true);
            stage.setMinWidth(1600);
            stage.setMinHeight(900);
            stage.setMaximized(false);
            stage.centerOnScreen();
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
