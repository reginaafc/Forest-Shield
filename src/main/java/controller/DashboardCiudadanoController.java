package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Random;

public class DashboardCiudadanoController {
    @FXML
    private AnchorPane root; // Contenedor raíz definido en el FXML
    @FXML
    private VBox topBar, sideBar, responsiveArea, rightResponsiveArea;
    @FXML
    private StackPane tempPane, humPane;
    @FXML
    private Label labeltempCiu, labelHumCiu, lblDatosUsuario, lblCondicionesActuales, lblZona;
    @FXML
    private ImageView imvwDatosUsuario, logoIcon, backgroundImage, alertlabel;
    @FXML
    private Rectangle square1, square2, square3;

    /**
     * Inicializa el controlador.
     */
    public void initialize() {
        Platform.runLater(this::updateResponsiveLayoutright);
        // Actualizar datos al entrar
        DatosSensoresController.getInstance().actualizarDatos();
        actualizarIndicadores();

        // Ajustar dinámicamente el tamaño del logo
        logoIcon.fitWidthProperty().bind(root.widthProperty().multiply(0.08)); // 8% del ancho de la ventana
        logoIcon.fitHeightProperty().bind(logoIcon.fitWidthProperty()); // Mantener proporción

        // Listeners para actualizar el layout responsivo
        root.widthProperty().addListener((obs, oldVal, newVal) -> updateResponsiveLayout());
        root.heightProperty().addListener((obs, oldVal, newVal) -> updateResponsiveLayout());

        // Ajustar tamaño dinámico de los labels
        labeltempCiu.styleProperty().bind(root.widthProperty().divide(40).asString("-fx-font-size: %.0fpx; -fx-font-weight: bold;"));
        lblCondicionesActuales.styleProperty().bind(root.widthProperty().divide(50).asString("-fx-font-size: %.0fpx; -fx-font-weight: bold;"));


        // Ajustar tamaño dinámico de los componentes en tempPane
        tempPane.prefWidthProperty().bind(root.widthProperty().multiply(0.5)); // 50% del ancho
        tempPane.prefHeightProperty().bind(root.heightProperty().multiply(0.2)); // 20% de la altura

        // Ajustar imagen de fondo
        backgroundImage.fitWidthProperty().bind(root.widthProperty());
        backgroundImage.fitHeightProperty().bind(root.heightProperty());

        // Ajustar tamaño dinámico de los labels de temperatura y humedad
        labeltempCiu.styleProperty().bind(tempPane.widthProperty().divide(10).asString("-fx-font-size: %.0fpx; -fx-font-weight: bold;"));
        labelHumCiu.styleProperty().bind(humPane.widthProperty().divide(10).asString("-fx-font-size: %.0fpx; -fx-font-weight: bold;"));
        labeltempCiu.styleProperty().bind(root.widthProperty().divide(40).asString("-fx-font-size: %.0fpx; -fx-font-weight: bold; -fx-text-fill: #000;"));
        labelHumCiu.styleProperty().bind(root.widthProperty().divide(40).asString("-fx-font-size: %.0fpx; -fx-font-weight: bold; -fx-text-fill: #000;"));

        // Ajustar dinámicamente la altura y el ancho de la barra superior y lateral
        topBar.prefHeightProperty().bind(root.heightProperty().multiply(0.1)); // 10% de la altura
        topBar.prefWidthProperty().bind(root.widthProperty()); // 100% del ancho
        sideBar.prefWidthProperty().bind(root.widthProperty().multiply(0.07)); // 7% del ancho
        sideBar.prefHeightProperty().bind(root.heightProperty()); // 100% de la altura

        // Mostrar datos del usuario logueado
        lblDatosUsuario.setText(SesionController.getUsuarioLogueado().getRol() + ": " + SesionController.getUsuarioLogueado().getNombre());

        mostrarUltimaTemperaturaCiu();
        mostrarUltimaHumedadadCiu();
    }

    /**
     * Actualiza la opacidad de los rectángulos en función de las condiciones.
     */
    public void actualizarIndicadores() {
        DatosSensoresController datosController = DatosSensoresController.getInstance(); // Utiliza el método getInstance()
        // Últimos valores del guardia
        int idZonaActual = UsuarioDAO.obtenerIdZonaPorUsuario(SesionController.getUsuarioLogueado().getId());

        Double humedadLimite = HistorialSensorDAO.obtenerUltimaHumedadLimite(idZonaActual);
        Double temperaturaLimite = HistorialSensorDAO.obtenerUltimaTemperaturaLimite(idZonaActual);

        // Últimas lecturas del sensor
        Integer ultimaTemperatura = datosController.obtenerUltimaTemperatura();
        Integer ultimaHumedad = datosController.obtenerUltimaHumedad();

        // Validar que no haya valores nulos
        if (temperaturaLimite == null || humedadLimite == null || ultimaTemperatura == null || ultimaHumedad == null) {
            System.err.println("Faltan datos para calcular los indicadores.");
            return;
        }

        // Obtener el dato de la llama (0 o 1)
        int datoLlama = HistorialSensorDAO.obtenerDatoLlama(idZonaActual);

        Platform.runLater(() -> {
            if (datoLlama == 1 && ultimaHumedad < humedadLimite) {
                // Cambiar el color a un rojo translúcido
                square1.setFill(Color.rgb(255, 0, 0, 0.8));
                modoAlerta();
            } else if (ultimaHumedad >= humedadLimite && ultimaTemperatura < temperaturaLimite) {
                // Cambiar el color a un verde translúcido
                square3.setFill(Color.rgb(76, 227, 38, 0.8));
            } else {
                // Cambiar el color a un ámbar translúcido
                square2.setFill(Color.rgb(252, 255, 96, 0.8));
            }
        });
    }


    /**
     * Activa el modo de alerta.
     */
    private void modoAlerta() {
        // Obtener el valor de la llama (0 o 1)
        int idZonaActual = UsuarioDAO.obtenerIdZonaPorUsuario(SesionController.getUsuarioLogueado().getId());
        int datoLlama = HistorialSensorDAO.obtenerDatoLlama(idZonaActual);

        // Si la llama está activa (datoLlama == 1), mostrar alerta
        if (datoLlama == 1) {
            alertlabel.setOpacity(1.0); // Prender imagen de fuego

            // Crear pop-up de alerta
            StackPane popUpPane = new StackPane();
            popUpPane.setPrefSize(400, 300);

            // Fondo del Pop-Up
            Rectangle fondoRectangulo = new Rectangle(400.0, 300.0);
            fondoRectangulo.setFill(Color.WHITE);
            fondoRectangulo.setArcWidth(20.0);
            fondoRectangulo.setArcHeight(20.0);
            fondoRectangulo.setEffect(new javafx.scene.effect.DropShadow(20, Color.BLACK));

            // Barra superior (roja, opaca)
            Rectangle barraSuperior = new Rectangle(400.0, 50.0);
            barraSuperior.setFill(Color.web("#a81313"));
            barraSuperior.setTranslateY(-125.0);

            // Imagen de alerta
            ImageView imagenAlerta = new ImageView(new Image(getClass().getResourceAsStream("/Images/alertaAmarilla.png")));
            imagenAlerta.setFitWidth(50.0);
            imagenAlerta.setFitHeight(50.0);

            // Texto de alerta
            Text textoAlerta = new Text("¡Peligro!");
            textoAlerta.setFill(Color.web("#a91111"));
            textoAlerta.setStyle("-fx-font-size: 30; -fx-font-weight: bold;");

            // Descripción de la alerta
            Text descripcionAlerta = new Text("Incendio en tu zona, tomar precauciones.");
            descripcionAlerta.setStyle("-fx-font-size: 16; -fx-text-fill: #333;");

            // Botón de cierre
            Label cerrarLabel = new Label("Enterad@");
            cerrarLabel.setPadding(new javafx.geometry.Insets(10, 20, 10, 20));
            cerrarLabel.setStyle("-fx-background-color: #A91111; -fx-border-radius: 30; -fx-background-radius: 30;");
            cerrarLabel.setTextFill(Color.WHITE);
            cerrarLabel.setOnMouseClicked(event -> cerrarPopUp(event, popUpPane));

            // Layout interno del Pop-Up
            VBox contenidoPopUp = new VBox(20, imagenAlerta, textoAlerta, descripcionAlerta, cerrarLabel);
            contenidoPopUp.setAlignment(Pos.CENTER);
            contenidoPopUp.setPrefSize(400, 300);
            contenidoPopUp.setPadding(new javafx.geometry.Insets(60, 10, 10, 10));

            // Añadir fondo, barra roja y contenido al StackPane
            popUpPane.getChildren().addAll(fondoRectangulo, contenidoPopUp, barraSuperior);

            // Añadir el pop-up al root
            root.getChildren().add(popUpPane);

            // Listener para mantener el pop-up centrado
            root.widthProperty().addListener((observable, oldValue, newValue) -> {
                popUpPane.setLayoutX((root.getWidth() - popUpPane.getPrefWidth()) / 2);
            });
            root.heightProperty().addListener((observable, oldValue, newValue) -> {
                popUpPane.setLayoutY((root.getHeight() - popUpPane.getPrefHeight()) / 2);
            });

            // Centrar inicialmente el pop-up
            Platform.runLater(() -> {
                popUpPane.setLayoutX((root.getWidth() - popUpPane.getPrefWidth()) / 2);
                popUpPane.setLayoutY((root.getHeight() - popUpPane.getPrefHeight()) / 2);
            });
        }
    }


    /**
     * Método para cerrar el Pop-Up.
     */
    private void cerrarPopUp(MouseEvent event, Pane popUpPane) {
        root.getChildren().remove(popUpPane);
    }

    /**
     * Actualiza el layout responsivo.
     */
    private void updateResponsiveLayout() {
        double width = root.getWidth();
        double height = root.getHeight();
        updateResponsiveLayoutright();

        // Márgenes dinámicos para `responsiveArea`
        AnchorPane.setLeftAnchor(responsiveArea, width * 0.10);
        AnchorPane.setRightAnchor(responsiveArea, width * 0.50);
        AnchorPane.setTopAnchor(responsiveArea, height * 0.20);
        AnchorPane.setBottomAnchor(responsiveArea, height * 0.20);

        tempPane.prefWidthProperty().bind(responsiveArea.widthProperty().multiply(0.8));
        tempPane.prefHeightProperty().bind(responsiveArea.heightProperty().multiply(0.4));

        humPane.prefWidthProperty().bind(responsiveArea.widthProperty().multiply(0.8));
        humPane.prefHeightProperty().bind(responsiveArea.heightProperty().multiply(0.4));

        // Ajustar dinámicamente el tamaño de fuente de los Labels
        labeltempCiu.styleProperty().bind(root.widthProperty().divide(40).asString("-fx-font-size: %.0fpx; -fx-font-weight: bold;"));
        labelHumCiu.styleProperty().bind(root.widthProperty().divide(40).asString("-fx-font-size: %.0fpx; -fx-font-weight: bold;"));
    }

    /**
     * Actualiza el layout responsivo del área derecha.
     */
    private void updateResponsiveLayoutright() {
        double width = root.getWidth();
        double height = root.getHeight();

        // Configurar los anclajes dinámicamente
        AnchorPane.setLeftAnchor(rightResponsiveArea, width * 0.65);
        AnchorPane.setRightAnchor(rightResponsiveArea, width * 0.10);
        AnchorPane.setTopAnchor(rightResponsiveArea, height * 0.20);
        AnchorPane.setBottomAnchor(rightResponsiveArea, height * 0.20);

        double squareSize = rightResponsiveArea.getWidth() * 0.40;
        square1.setWidth(squareSize);
        square1.setHeight(squareSize);
        square2.setWidth(squareSize);
        square2.setHeight(squareSize);
        square3.setWidth(squareSize);
        square3.setHeight(squareSize);

        // Ajustar el tamaño del icono de alerta
        alertlabel.setFitWidth(width * 0.1);
        alertlabel.setFitHeight(width * 0.1);
    }

    /**
     * Muestra la última temperatura en el Label.
     */
    public void mostrarUltimaTemperaturaCiu() {
        DatosSensoresController datosManager = DatosSensoresController.getInstance();
        Integer ultimaTemperatura = datosManager.obtenerUltimaTemperatura();

        if (ultimaTemperatura != null) {
            labeltempCiu.setText(ultimaTemperatura + "º");
            System.out.println("La última temperatura es: " + ultimaTemperatura + "º");
        } else {
            labeltempCiu.setText("No hay datos de temperatura disponibles.");
        }
    }

    /**
     * Muestra la última humedad en el Label.
     */
    public void mostrarUltimaHumedadadCiu() {
        DatosSensoresController datosManager = DatosSensoresController.getInstance();
        Integer ultimaHumedad = datosManager.obtenerUltimaHumedad();

        if (ultimaHumedad != null) {
            labelHumCiu.setText(ultimaHumedad + "%");
            System.out.println("La última humedad es: " + ultimaHumedad + "%");
        } else {
            labelHumCiu.setText("No hay datos de humedad disponibles.");
        }
    }

    /**
     * Navegación entre pantallas.
     */
    public void navegar(MouseEvent event) {
        ImageView selectedImageView = (ImageView) event.getSource();
        PantallasController pc = new PantallasController();

        // Obtener el ID del ImageView seleccionado
        String selectedImageId = selectedImageView.getId();
        System.out.println(selectedImageId);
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
        }

        try {
            Stage stage = (Stage) this.imvwDatosUsuario.getScene().getWindow();
            pc.navegar(path, stage);
        } catch (IOException e) {
            System.err.println("Error al redireccionar: " + e.getMessage());
        }
    }
}