package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.scene.layout.*;
import com.google.gson.*;
import model.Usuario;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ConfigSensoresController {
    // Elementos de la interfaz de usuario
    @FXML
    private VBox mainVBox; // VBox para configurar el tamaño y posición
    @FXML
    private AnchorPane root, rootPane; // Contenedores para el diseño
    @FXML
    private TextField txtTemperatura, txtHumedad; // Campos de texto para ingresar valores
    @FXML
    private Label lblMensajeConfirmacion; // Etiqueta para mostrar confirmaciones
    @FXML
    private ImageView imvwRegresar; // Imagen para regresar a la pantalla anterior

    // Archivo donde se almacenarán los límites configurados
    private static final String CONFIG_FILE = "limites.json";

    /**
     * Método de inicialización que se ejecuta al cargar el controlador.
     */
    public void initialize() throws IOException {
        // Ajustar el diseño de acuerdo al tamaño de la ventana
        Platform.runLater(() -> adjustLayout(rootPane.getWidth(), rootPane.getHeight()));
        rootPane.widthProperty().addListener((obs, oldVal, newVal) -> adjustLayout(newVal.doubleValue(), rootPane.getHeight()));
        rootPane.heightProperty().addListener((obs, oldVal, newVal) -> adjustLayout(rootPane.getWidth(), newVal.doubleValue()));

        // Ajustar el tamaño dinámicamente del VBox
        root.widthProperty().addListener((observable, oldValue, newValue) -> adjustVBoxSize());
        root.heightProperty().addListener((observable, oldValue, newValue) -> adjustVBoxSize());

        // Configuración inicial de la interfaz
        adjustVBoxSize();
        updateTexto();

        // Solicitar el foco en el campo de humedad
        Platform.runLater(() -> txtHumedad.getParent().requestFocus());
    }

    /**
     * Ajusta el tamaño y el fondo según las dimensiones de la ventana.
     */
    private void adjustLayout(double width, double height) {
        // Ajustar el fondo de la interfaz
        ImageView backgroundImage = (ImageView) rootPane.lookup("#backgroundImage");
        if (backgroundImage != null) {
            backgroundImage.setFitWidth(width);
            backgroundImage.setFitHeight(height);
        }

        // Ajustar el tamaño del logo
        ImageView logoImage = (ImageView) rootPane.lookup("#logoImage");
        logoImage.fitWidthProperty().bind(rootPane.widthProperty().multiply(0.08)); // 8% del ancho
        logoImage.fitHeightProperty().bind(logoImage.fitWidthProperty()); // Mantener la proporción
    }

    /**
     * Actualiza los textos de los campos con los valores actuales de los límites.
     */
    private void updateTexto() throws IOException {
        // Leer los límites desde el archivo JSON
        List<JsonObject> limites = GSONController.leerArchivo("limites.json", JsonObject.class);
        double temperatura = limites.get(limites.size() - 1).get("temperatura").getAsDouble();
        double humedad = limites.get(limites.size() - 1).get("humedad").getAsDouble();

        // Establecer los valores como texto de sugerencia en los campos
        txtTemperatura.setPromptText(temperatura + " °C");
        txtHumedad.setPromptText(humedad + " %");
    }

    /**
     * Maneja la acción de hacer clic en el botón "Aceptar".
     */
    @FXML
    private void handleAceptar() {
        try {
            // Validar y obtener los valores ingresados
            double limiteTemperatura = validarYObtenerValor(txtTemperatura.getText(), "Temperatura");
            double limiteHumedad = validarYObtenerValor(txtHumedad.getText(), "Humedad");

            // Obtener el nombre del usuario logueado
            String nombreUsuario = SesionController.getUsuarioLogueado().getNombre();

            // Guardar los límites en el archivo JSON
            guardarLimites(nombreUsuario, limiteTemperatura, limiteHumedad);

            // Mostrar un mensaje de confirmación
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
     * Valida y convierte el texto ingresado a un número (double).
     */
    private double validarYObtenerValor(String valor, String campo) {
        try {
            return Double.parseDouble(valor);
        } catch (NumberFormatException e) {
            // Mostrar mensaje de error si el valor no es válido
            lblMensajeConfirmacion.setText("Valores no válidos. Intenta de nuevo.");
            lblMensajeConfirmacion.setTextFill(javafx.scene.paint.Color.RED);
            lblMensajeConfirmacion.setVisible(true);

            // Lanzar una excepción con el mensaje correspondiente
            throw new IllegalArgumentException("Por favor, introduce un valor numérico válido para " + campo + ".");
        }
    }

    /**
     * Guarda los límites configurados en un archivo JSON.
     */
    private void guardarLimites(String nombreUsuario, double temperatura, double humedad) throws IOException {
        // Crear un objeto JSON para almacenar el nuevo límite
        JsonObject nuevoLimite = new JsonObject();
        nuevoLimite.addProperty("nombre", nombreUsuario);
        nuevoLimite.addProperty("temperatura", temperatura);
        nuevoLimite.addProperty("humedad", humedad);

        // Formatear la fecha y hora actual
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String fechaHoraActual = LocalDateTime.now().format(formatter);
        nuevoLimite.addProperty("fechaHora", fechaHoraActual);

        // Leer los límites existentes desde el archivo JSON
        List<JsonObject> limitesExistentes = new ArrayList<>();
        try (FileReader reader = new FileReader(CONFIG_FILE)) {
            JsonElement jsonElement = JsonParser.parseReader(reader);
            if (jsonElement.isJsonArray()) {
                for (JsonElement elemento : jsonElement.getAsJsonArray()) {
                    limitesExistentes.add(elemento.getAsJsonObject());
                }
            }
        } catch (IOException e) {
            // Si el archivo no existe, se crea uno nuevo
            System.out.println("No se encontró el archivo, se creará uno nuevo.");
        }

        // Añadir el nuevo límite a la lista de límites existentes
        limitesExistentes.add(nuevoLimite);

        // Guardar los límites actualizados en el archivo JSON
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(limitesExistentes, writer);
        }
    }

    /**
     * Ajusta el tamaño del VBox según el tamaño del contenedor principal.
     */
    private void adjustVBoxSize() {
        // Obtener las dimensiones actuales del contenedor principal
        double width = root.getWidth();
        double height = root.getHeight();

        // Establecer los márgenes dinámicos del VBox
        AnchorPane.setLeftAnchor(mainVBox, width * 0.30); // 30% desde la izquierda
        AnchorPane.setRightAnchor(mainVBox, width * 0.30); // 30% desde la derecha
        AnchorPane.setTopAnchor(mainVBox, height * 0.50); // 50% desde arriba
        AnchorPane.setBottomAnchor(mainVBox, height * 0.30); // 30% desde abajo
    }

    /**
     * Maneja la acción de hacer clic en la imagen de regresar.
     */
    public void navegar(MouseEvent event) {
        PantallasController pc = new PantallasController();
        Stage stage = (Stage) this.imvwRegresar.getScene().getWindow();
        pc.regresar(stage); // Regresar a la pantalla anterior
    }
}
