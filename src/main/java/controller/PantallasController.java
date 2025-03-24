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

            // Liberar la escena anterior para evitar acumulación de memoria
            if (stage.getScene() != null) {
                stage.getScene().setRoot(new Parent() {});
            }

            // Forzar el recolector de basura para liberar memoria
            System.gc();

            // Cargar el archivo FXML correspondiente
            FXMLLoader loader = new FXMLLoader(getClass().getResource(URL));
            Parent root = loader.load();
            stage.setResizable(true);

            // Crear una nueva escena con el contenido FXML cargado
            Scene scene = new Scene(root);

            // Agregar la hoja de estilos solo si no está ya aplicada
            String stylesheet = getClass().getResource("/Mockups/styles.css").toExternalForm();
            if (!scene.getStylesheets().contains(stylesheet)) {
                scene.getStylesheets().add(stylesheet);
            }

            // Establecer la nueva escena en el escenario
            stage.setScene(scene);

            // Aplicar las dimensiones guardadas a la nueva escena
            stage.setWidth(windowWidth);
            stage.setHeight(windowHeight);

            stage.show();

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

        if (usuario == null) {
            System.err.println("Error: No hay usuario logueado.");
            return;
        }

        String url = "";

        switch (usuario.getRol()) {
            case "ADMIN":
                url = "/Mockups/DashboardAdmin.fxml";
                break;
            case "CIUDADANO":
                url = "/Mockups/DashboardCiudadano.fxml";
                break;
            case "GUARDIA":
                url = "/Mockups/DashboardGuardia.fxml";
                break;
            default:
                System.err.println("Error: Rol de usuario desconocido.");
                return;
        }

        try {
            navegar(url, stage);
        } catch (IOException e) {
            System.err.println("Error al redireccionar: " + e.getMessage());
        }
    }
}
