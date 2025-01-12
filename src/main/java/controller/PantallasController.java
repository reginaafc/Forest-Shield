package controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import model.Usuario;

import java.io.IOException;

public class PantallasController {

    public void navegar(String URL, Stage stage) throws IOException {
        try {
            // Cargar el archivo FXML correspondiente
            FXMLLoader loader = new FXMLLoader(getClass().getResource(URL));
            Parent root = loader.load(); // Cargar el contenido FXML en la escena
            stage.setResizable(true);

            // Crear una nueva escena con el contenido FXML cargado
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/Mockups/styles.css").toExternalForm());

            // Establecer la nueva escena en el stage
            stage.setScene(scene);
            stage.show(); // Mostrar la nueva escena

        } catch (IOException e) {
            System.err.println("Error al redirigir a la pantalla: " + e.getMessage());
        }

    }

    public void regresar(Stage stage) {
        // Corroborar tipo de usuario para ruta de dashboard
        Usuario usuario = SesionController.getUsuarioLogueado();
        String url = "";

        switch (usuario.getRol()){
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
