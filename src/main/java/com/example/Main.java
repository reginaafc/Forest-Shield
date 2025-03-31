package com.example;

import controller.UsuarioDAO;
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
            Scene scene = new Scene(root, 800, 600);
            scene.getStylesheets().add(getClass().getResource("/Mockups/styles.css").toExternalForm());
            primaryStage.setTitle("Forest Shield");
            primaryStage.setScene(scene);
            primaryStage.setResizable(true);
            primaryStage.show();

            // Establecer el tamaño mínimo de la ventana
            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(600);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        // UsuarioDAO.hashearUsuariosExistentes();
        launch(args);
    }
}
