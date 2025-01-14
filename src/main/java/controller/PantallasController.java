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

    /**
     * Navega a una nueva pantalla especificada por la URL.
     * @param URL La ruta del archivo FXML.
     * @param stage El escenario actual.
     * @throws IOException Si ocurre un error al cargar el archivo FXML.
     */
    public void navegar(String URL, Stage stage) throws IOException {
        try {
            // Guardar las dimensiones actuales de la ventana
            windowWidth = stage.getWidth();
            windowHeight = stage.getHeight();

            // Cargar el archivo FXML correspondiente
            FXMLLoader loader = new FXMLLoader(getClass().getResource(URL));
            Parent root = loader.load(); // Cargar el contenido FXML en la escena
            stage.setResizable(true);

            // Crear una nueva escena con el contenido FXML cargado
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/Mockups/styles.css").toExternalForm());

            // Establecer la nueva escena en el escenario
            stage.setScene(scene);

            // Aplicar las dimensiones guardadas a la nueva escena
            stage.setWidth(windowWidth);
            stage.setHeight(windowHeight);

            stage.show(); // Mostrar la nueva escena

        } catch (IOException e) {
            System.err.println("Error al redirigir a la pantalla: " + e.getMessage());
        }
    }

    /**
     * Regresa a la pantalla principal según el rol del usuario logueado.
     * @param stage El escenario actual.
     */
    public void regresar(Stage stage) {
        // Obtener el tipo de usuario para determinar la ruta del dashboard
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
        } catch (IOException e) {
            System.err.println("Error al redireccionar: " + e.getMessage());
        }
    }
}