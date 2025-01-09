package com.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        try {
            // Cargar el archivo FXML
            System.out.println(getClass().getResource("/Mockups/IniciarSesion.fxml"));

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Mockups/IniciarSesion.fxml"));
            Parent root = loader.load();

            // Configurar la escena
            Scene scene = new Scene(root, 600, 400);
            primaryStage.setTitle("Registro de Usuario");
            primaryStage.setScene(scene);
            primaryStage.setResizable(true);
            primaryStage.show();

            // Establecer el tamaño mínimo de la ventana
            primaryStage.setMinWidth(600);
            primaryStage.setMinHeight(420);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
