package controller;


import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.scene.layout.*;
import model.Usuario;

import java.io.*;
import java.time.LocalDateTime;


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
        int idZonaActual = UsuarioDAO.obtenerIdZonaPorUsuario(SesionController.getUsuarioLogueado().getId());

        Double temperaturaLimite = HistorialSensorDAO.obtenerUltimaTemperaturaLimite(idZonaActual);
        Double humedadLimite = HistorialSensorDAO.obtenerUltimaHumedadLimite(idZonaActual);

        // Establecer los valores como texto de sugerencia en los campos
        if (temperaturaLimite != null) {
            txtTemperatura.setPromptText(temperaturaLimite + " °C");
        }
        if (humedadLimite != null) {
            txtHumedad.setPromptText(humedadLimite + " %");
        }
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
            Usuario usuarioLogueado = SesionController.getUsuarioLogueado();
            int idZona = usuarioLogueado.getIdZona();

            if (idZona == -1){
                System.err.println("⚠️ El usuario no tiene una zona asignada.");
                return;
            }

            // Actualizar umbrales en la BD
            HistorialSensorDAO.actualizarUmbral(idZona, "Temperatura", limiteTemperatura);
            HistorialSensorDAO.actualizarUmbral(idZona, "Humedad", limiteHumedad);

            lblMensajeConfirmacion.setText("✅ Umbrales guardados correctamente");
            lblMensajeConfirmacion.setTextFill(javafx.scene.paint.Color.GREEN);
            lblMensajeConfirmacion.setVisible(true);

        } catch (IllegalArgumentException e) {
            lblMensajeConfirmacion.setText("⚠️ Valores inválidos.");
            lblMensajeConfirmacion.setTextFill(javafx.scene.paint.Color.RED);
            lblMensajeConfirmacion.setVisible(true);
            System.err.println(e.getMessage());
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
    private void guardarLimites(String nombreUsuario, double temperatura, double humedad, String ubicacion) {
        // Obtener el ID de la zona según la ubicación
        int idZona = ZonaDAO.obtenerIdZonaPorNombre(ubicacion);

        if (idZona == -1) {
            System.err.println("Error: No se encontró la zona con nombre " + ubicacion);
            return;
        }

        // Obtener la fecha y hora actual
        LocalDateTime fechaHoraActual = LocalDateTime.now();

        double datoSimulado = 0.0;

        // Insertar los límites en la base de datos
        HistorialSensorDAO.insertarHistorial(idZona, "Sensor-Temperatura", "temperatura",temperatura, datoSimulado, fechaHoraActual);
        HistorialSensorDAO.insertarHistorial(idZona, "Sensor-Humedad", "humedad",humedad,datoSimulado, fechaHoraActual);

        System.out.println("Límites guardados correctamente en la BD.");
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