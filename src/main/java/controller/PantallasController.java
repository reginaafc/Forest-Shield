package controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Usuario;

import java.io.IOException;

public class PantallasController {

    private double windowWidth;
    private double windowHeight;

    public void navegar(String URL, Stage stage) throws IOException {
        try {
            // Save the current window dimensions
            windowWidth = stage.getWidth();
            windowHeight = stage.getHeight();

            // Load the corresponding FXML file
            FXMLLoader loader = new FXMLLoader(getClass().getResource(URL));
            Parent root = loader.load(); // Load the FXML content into the scene
            stage.setResizable(true);

            // Create a new scene with the loaded FXML content
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/Mockups/styles.css").toExternalForm());

            // Set the new scene on the stage
            stage.setScene(scene);

            // Apply the saved window dimensions to the new scene
            stage.setWidth(windowWidth);
            stage.setHeight(windowHeight);

            stage.show(); // Show the new scene

        } catch (IOException e) {
            System.err.println("Error al redirigir a la pantalla: " + e.getMessage());
        }
    }

    public void regresar(Stage stage) {
        // Check user type for dashboard route
        Usuario usuario = SesionController.getUsuarioLogueado();
        String url = "";

        switch (usuario.getRol()) {
            case "Administrador":
                url = "/Mockups/DashboardAdmin.fxml";
                break;
            case "Ciudadano":
                url = "/Mockups/DashboardCiudadano.fxml";
                break;
            case "Guardia Forestal":
                url = "/Mockups/DashboardGuardia.fxml";
                break;
        }

        try {
            navegar(url, stage);
        } catch (IOException var3) {
            IOException e = var3;
            System.err.println("Error al redireccionar: " + e.getMessage());
        }
    }
}