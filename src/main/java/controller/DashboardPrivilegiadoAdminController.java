package controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DashboardPrivilegiadoAdminController {

    @FXML
    private ImageView imvwDatosUsuario;

    @FXML
    private Label lblDatosUsuario;

    @FXML
    private VBox vboxHistorialCambios;

    private static final String CONFIG_FILE = "limites.json"; // Archivo JSON de umbrales

    /**
     * Inicializa el controlador.
     */
    public void initialize() {
        lblDatosUsuario.setText(SesionController.getUsuarioLogueado().getNombre()); // Cambiar por el nombre del usuario logueado
        cargarHistorialDeCambios();
    }

    /**
     * Método para cargar el historial de cambios en el panel de cambios.
     */
    private void cargarHistorialDeCambios() {
        try (FileReader reader = new FileReader(CONFIG_FILE)) {
            JsonArray cambiosArray = JsonParser.parseReader(reader).getAsJsonArray();

            for (int i = 0; i < cambiosArray.size(); i++) {
                JsonObject cambio = cambiosArray.get(i).getAsJsonObject();
                String nombreUsuario = cambio.get("nombre").getAsString();
                double temperatura = cambio.get("temperatura").getAsDouble();
                double humedad = cambio.get("humedad").getAsDouble();
                String fechaHora = cambio.get("fechaHora").getAsString();

                // Crear un Label para cada cambio y agregarlo al VBox
                Label cambioLabel = new Label(
                        nombreUsuario + " ha cambiado los umbrales a " + temperatura + "º y " + humedad + "% el " + fechaHora
                );
                cambioLabel.setStyle("-fx-background-color: #FFFDFD66; -fx-padding: 10px; -fx-border-color: #878686b6; -fx-border-radius: 5px; -fx-background-radius: 5px;");
                cambioLabel.setWrapText(true);

                vboxHistorialCambios.getChildren().add(cambioLabel);
            }
        } catch (IOException e) {
            System.err.println("Error al leer el archivo JSON: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error inesperado: " + e.getMessage());
        }
    }

    /**
     * Método de navegación entre pantallas.
     */
    @FXML
    public void navegar(MouseEvent event) {
        ImageView selectedImageView = (ImageView) event.getSource();
        String selectedImageId = selectedImageView.getId();
        String path = "";

        switch (selectedImageId) {
            case "imvwDashboardPrivilegiado":
                path = "/Mockups/DashboardPrivilegiadoAdmin.fxml";
                break;
            case "imvwMensajeria":
                path = "/Mockups/Mensajeria.fxml";
                break;
            case "imvwDashboard":
                path = "/Mockups/DashboardAdmin.fxml";
                break;
            case "imvwDatosUsuario":
                path = "/Mockups/DatosUsuario.fxml";
                break;
            case "imvwGestionarUsuario":
                path = "/Mockups/GestionarUsuario.fxml";
                break;
            default:
                System.err.println("Ruta no encontrada para la navegación.");
                return;
        }

        try {
            Stage stage = (Stage) selectedImageView.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            System.err.println("Error al redireccionar: " + e.getMessage());
        }
    }
}