package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.scene.layout.VBox;
import javafx.scene.layout.AnchorPane;
import javafx.scene.control.TextField;
import com.google.gson.JsonObject;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import com.google.gson.*;
import model.Usuario;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;



public class ConfigSensoresController {
    @FXML
    private VBox mainVBox; // El VBox que quieres posicionar
    @FXML
    private AnchorPane root, rootPane; // El contenedor principal (AnchorPane)

    @FXML
    private TextField txtTemperatura;

    @FXML
    private TextField txtHumedad;

    @FXML
    private Label lblMensajeConfirmacion;

    @FXML
    private Label lblError;

    @FXML
    private Button btnAceptar;

    @FXML
    private ImageView imvwRegresar;

    private static final String CONFIG_FILE = "limites.json"; // Archivo para guardar límites


    /*private static final String CONFIG_FILE = "limites.json"; // Archivo para guardar límites
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
*/

    /**
     * Inicializa el controlador.
     */
    public void initialize() throws IOException {
        Platform.runLater(() -> adjustLayout(rootPane.getWidth(), rootPane.getHeight()));
        rootPane.widthProperty().addListener((obs, oldVal, newVal) -> adjustLayout(newVal.doubleValue(), rootPane.getHeight()));
        rootPane.heightProperty().addListener((obs, oldVal, newVal) -> adjustLayout(rootPane.getWidth(), newVal.doubleValue()));

        // Listener para cambios de tamaño del AnchorPane
        root.widthProperty().addListener((observable, oldValue, newValue) -> adjustVBoxSize());
        root.heightProperty().addListener((observable, oldValue, newValue) -> adjustVBoxSize());

        // Configuración inicial
        adjustVBoxSize();
        updateTexto();

        Platform.runLater(() -> txtHumedad.getParent().requestFocus());
    }

    private void adjustLayout(double width, double height) {
        ImageView backgroundImage = (ImageView) rootPane.lookup("#backgroundImage");
        if (backgroundImage != null) {
            backgroundImage.setFitWidth(width);
            backgroundImage.setFitHeight(height);
        }

        ImageView logoImage = (ImageView) rootPane.lookup("#logoImage");
        logoImage.fitWidthProperty().bind(rootPane.widthProperty().multiply(0.08)); // 8% del ancho de la ventana
        logoImage.fitHeightProperty().bind(logoImage.fitWidthProperty()); // Mantener proporción


    }

    private void updateTexto() throws IOException {
        List<JsonObject> limites = GSONController.leerArchivo("limites.json", JsonObject.class);
        double temperatura = limites.get(limites.size() - 1).get("temperatura").getAsDouble();
        double humedad = limites.get(limites.size() - 1).get("humedad").getAsDouble();

        txtTemperatura.setPromptText(temperatura + " °C");
        txtHumedad.setPromptText(humedad + " %");
    }

    /**
     * Método para manejar la acción del botón "Aceptar".
     */
    @FXML
    private void handleAceptar() {
        try {
            // Validar y obtener los valores ingresados
            double limiteTemperatura = validarYObtenerValor(txtTemperatura.getText(), "Temperatura");
            double limiteHumedad = validarYObtenerValor(txtHumedad.getText(), "Humedad");

            // Obtener el nombre del usuario logueado
            String nombreUsuario = SesionController.getUsuarioLogueado().getNombre();

            // Guardar los valores en el archivo JSON
            guardarLimites(nombreUsuario, limiteTemperatura, limiteHumedad);

            // Mostrar mensaje de confirmación
            lblMensajeConfirmacion.setText("Umbrales guardados correctamente");
            lblMensajeConfirmacion.setTextFill(javafx.scene.paint.Color.GREEN);
            lblMensajeConfirmacion.setVisible(true);

            System.out.println("Límites guardados: Temperatura = " + limiteTemperatura + ", Humedad = " + limiteHumedad);

        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
        } catch (IOException e) {
            System.err.println("Error al guardar los límites: " + e.getMessage());
        }
    }

    /**
     * Valida y convierte el texto a un número.
     */
    private double validarYObtenerValor(String valor, String campo) {
        try {
            return Double.parseDouble(valor);
        } catch (NumberFormatException e) {
            lblMensajeConfirmacion.setText("Valores no válidos. Intenta de nuevo.");
            lblMensajeConfirmacion.setTextFill(javafx.scene.paint.Color.RED);
            lblMensajeConfirmacion.setVisible(true);

            throw new IllegalArgumentException("Por favor, introduce un valor numérico válido para " + campo + ".");
        }
    }


    /**
     * Guarda los límites en un archivo JSON.
     */
    private void guardarLimites(String nombreUsuario, double temperatura, double humedad) throws IOException {
        // Crear un objeto JSON para el nuevo límite
        JsonObject nuevoLimite = new JsonObject();
        nuevoLimite.addProperty("nombre", nombreUsuario);
        nuevoLimite.addProperty("temperatura", temperatura);
        nuevoLimite.addProperty("humedad", humedad);

        // Formatear la fecha y hora actual
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String fechaHoraActual = LocalDateTime.now().format(formatter);
        nuevoLimite.addProperty("fechaHora", fechaHoraActual);

        // Leer los datos existentes del archivo JSON
        List<JsonObject> limitesExistentes = new ArrayList<>();
        try (FileReader reader = new FileReader(CONFIG_FILE)) {
            JsonElement jsonElement = JsonParser.parseReader(reader);
            if (jsonElement.isJsonArray()) {
                for (JsonElement elemento : jsonElement.getAsJsonArray()) {
                    limitesExistentes.add(elemento.getAsJsonObject());
                }
            }
        } catch (IOException e) {
            System.out.println("No se encontró el archivo, se creará uno nuevo.");
        }

        // Añadir el nuevo límite a la lista de límites existentes
        limitesExistentes.add(nuevoLimite);

        // Guardar la lista actualizada en el archivo JSON
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(limitesExistentes, writer);
        }
    }


    private void adjustVBoxSize() {
        // Obtiene las dimensiones actuales del contenedor principal
        double width = root.getWidth();
        double height = root.getHeight();

        // Configura los anclajes dinámicos para el VBox
        AnchorPane.setLeftAnchor(mainVBox, width * 0.30); // 20% desde la izquierda
        AnchorPane.setRightAnchor(mainVBox, width * 0.30); // 20% desde la derecha
        AnchorPane.setTopAnchor(mainVBox, height * 0.50); // 10% desde arriba
        AnchorPane.setBottomAnchor(mainVBox, height * 0.30); // 20% desde abajo
    }

    public void navegar(MouseEvent event) {
        PantallasController pc = new PantallasController();
        Stage stage = (Stage)this.imvwRegresar.getScene().getWindow();
        pc.regresar(stage);
    }

}