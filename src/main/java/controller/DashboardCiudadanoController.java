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
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;


import java.io.IOException;
import java.util.Random;

public class DashboardCiudadanoController {
    @FXML
    private AnchorPane root;
    @FXML
    private VBox topBar, sideBar, responsiveArea, rightResponsiveArea;
    @FXML
    private StackPane tempPane, humPane;

    @FXML
    private Label labeltempCiu, labelHumCiu, labelRisk, labelAlert, lblDatosUsuario, lblCondicionesActuales;
    @FXML
    private ImageView imvwDatosUsuario, logoIcon,backgroundImage;
    @FXML
    private Rectangle square1, square2, square3;
    @FXML
    private ImageView alertlabel;


    /**
     * Inicializa el controlador.
     */
    public void initialize() {
        // Configurar layout inicial
        Platform.runLater(() -> updateResponsiveLayoutright());
        updateResponsiveLayoutright();

        actualizarIndicadores();
        // Ajustar dinámicamente el tamaño del logo
        logoIcon.fitWidthProperty().bind(root.widthProperty().multiply(0.08)); // 8% del ancho de la ventana
        logoIcon.fitHeightProperty().bind(logoIcon.fitWidthProperty()); // Mantener proporción

        // Los ajustes de dimensiones
        root.widthProperty().addListener((obs, oldVal, newVal) -> updateResponsiveLayoutright());
        root.heightProperty().addListener((obs, oldVal, newVal) -> updateResponsiveLayoutright());

        root.widthProperty().addListener((obs, oldVal, newVal) -> {
            updateResponsiveLayout();
        });
        root.heightProperty().addListener((obs, oldVal, newVal) -> {
            updateResponsiveLayout();
        });


        // Ajustar tamaño dinámico del label de temperatura
        labeltempCiu.styleProperty().bind(root.widthProperty().divide(40).asString("-fx-font-size: %.0fpx; -fx-font-weight: bold;"));
        lblCondicionesActuales.styleProperty().bind(root.widthProperty().divide(50).asString("-fx-font-size: %.0fpx; -fx-font-weight: bold;"));

        // Ajustar tamaño dinámico de los componentes en tempPane
        tempPane.prefWidthProperty().bind(root.widthProperty().multiply(0.5)); // 50% del ancho
        tempPane.prefHeightProperty().bind(root.heightProperty().multiply(0.2)); // 20% de la altura

        backgroundImage.fitWidthProperty().bind(root.widthProperty());
        backgroundImage.fitHeightProperty().bind(root.heightProperty());


        labeltempCiu.styleProperty().bind(tempPane.widthProperty().divide(10).asString("-fx-font-size: %.0fpx; -fx-font-weight: bold;"));
        labelHumCiu.styleProperty().bind(humPane.widthProperty().divide(10).asString("-fx-font-size: %.0fpx; -fx-font-weight: bold;"));
        // Ajustar dinámicamente el tamaño del texto
        labeltempCiu.styleProperty().bind(root.widthProperty().divide(40).asString("-fx-font-size: %.0fpx; -fx-font-weight: bold; -fx-text-fill: #000;"));
        labelHumCiu.styleProperty().bind(root.widthProperty().divide(40).asString("-fx-font-size: %.0fpx; -fx-font-weight: bold; -fx-text-fill: #000;"));

        // Ajusta dinámicamente la altura y el ancho de la barra top-barra
        topBar.prefHeightProperty().bind(root.heightProperty().multiply(0.1)); // 10% de la altura
        topBar.prefWidthProperty().bind(root.widthProperty()); // 100% del ancho
        // Ajusta dinámicamente el ancho y la altura de la barra lateral
        sideBar.prefWidthProperty().bind(root.widthProperty().multiply(0.07)); // 20% del ancho
        sideBar.prefHeightProperty().bind(root.heightProperty()); // 100% de la altura

        lblDatosUsuario.setText(SesionController.getUsuarioLogueado().getNombre()); // Cambiar por el nombre del usuario logueado
        mostrarUltimaTemperaturaCiu();
        mostrarUltimaHumedadadCiu();
    }
    /**
     * Actualiza la opacidad de los rectángulos en función de las condiciones.
     */
    public void actualizarIndicadores() {
        System.out.println(" Acá estarán los límites establecidos por el guardia: ");
        // Obtener instancias y valores desde DatosSensoresController
        DatosSensoresController datosController = DatosSensoresController.getInstance();

        // Últimos valores del guardia
        Integer temperaturaLimite = datosController.obtenerUltimaTemperaturalimite();
        Integer humedadLimite = datosController.obtenerUltimaHumedadlimite();

/*
        Imprimir por pantalla para verificar que esté funcionando
*/
        System.out.println("Las últimas configuraciones de guardia: ");
        System.out.println(temperaturaLimite);
        System.out.println(humedadLimite);

        // Últimas lecturas del sensor
        Integer ultimaTemperatura = datosController.obtenerUltimaTemperatura();
        Integer ultimaHumedad = datosController.obtenerUltimaHumedad();
        System.out.println("Las últimas temperaturas: ");
        System.out.println(ultimaTemperatura);
        System.out.println(ultimaHumedad);
        // Validar que no haya valores nulos
        if (temperaturaLimite == null || humedadLimite == null || ultimaTemperatura == null || ultimaHumedad == null) {
            System.err.println("Faltan datos para calcular los indicadores.");
            return;
        }

        // Simular el valor del sensor de gas (true o false)
        boolean sensorGas = new Random().nextBoolean();

        System.out.println("El sensor de gas está activado: " + sensorGas);


        // Lógica para los rectángulos
        Platform.runLater(() -> {
            // La luz roja prenderá siempre que haya chispa de gas, a menos que la humedad sea buena
            if (sensorGas && ultimaHumedad <= humedadLimite) {
                // Cambiar el color a un rojo translúcido
                square1.setFill(Color.rgb(255, 0, 0, 0.8)); // RGB con 50% de opacidad
                // Activar el modo de alerta
                modoAlerta();

                // La luz ámbar prenderá si hay presencia de gas y la humedad es buena o si hay altas temperaturas sin humedad buena
            } else if ((sensorGas && (ultimaHumedad > humedadLimite)) || ((ultimaHumedad <= humedadLimite) && (ultimaTemperatura >= temperaturaLimite))) {
                // Crear el color con los valores RGBA
                Color colorAmbarTranslucido = Color.rgb(252, 255, 96, 0.8);
                square2.setFill(colorAmbarTranslucido);

                // La luz verde prenderá en los demás casos
            } else {
                square3.setFill(Color.rgb(76, 227, 38, 0.8)); // Color verde translúcido
            }

        });
    }

    private void modoAlerta() {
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
        barraSuperior.setFill(Color.web("#a81313")); // Color rojo completamente opaco
        barraSuperior.setTranslateY(-125.0); // Coloca la barra en la parte superior del popup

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

        // Layout interno del Pop-Up (sin incluir la barra roja)
        VBox contenidoPopUp = new VBox(20, imagenAlerta, textoAlerta, descripcionAlerta, cerrarLabel);
        contenidoPopUp.setAlignment(Pos.CENTER);
        contenidoPopUp.setPrefSize(400, 300);
        contenidoPopUp.setPadding(new javafx.geometry.Insets(60, 10, 10, 10)); // Espacio debajo de la barra roja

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


    // Método para cerrar el Pop-Up
    private void cerrarPopUp(MouseEvent event, Pane popUpPane) {
        // Eliminar el pop-up del contenedor principal
        root.getChildren().remove(popUpPane);
    }

    private void updateResponsiveLayout() {
        double width = root.getWidth();
        double height = root.getHeight();


        // Márgenes dinámicos para `responsiveArea`
        AnchorPane.setLeftAnchor(responsiveArea, width * 0.10); // 10% desde la izquierda
        AnchorPane.setRightAnchor(responsiveArea, width * 0.50); // 50% desde la derecha
        AnchorPane.setTopAnchor(responsiveArea, height * 0.20); // Cambia a 20% desde arriba
        AnchorPane.setBottomAnchor(responsiveArea, height * 0.20); // Cambia a 20% desde abajo

        tempPane.prefWidthProperty().bind(responsiveArea.widthProperty().multiply(0.8)); // 80% del ancho del contenedor
        tempPane.prefHeightProperty().bind(responsiveArea.heightProperty().multiply(0.4)); // 40% de la altura del contenedor

        humPane.prefWidthProperty().bind(responsiveArea.widthProperty().multiply(0.8));
        humPane.prefHeightProperty().bind(responsiveArea.heightProperty().multiply(0.4));


        // Ajustar dinámicamente el tamaño de fuente de los Labels
        labeltempCiu.styleProperty().bind(root.widthProperty().divide(40).asString("-fx-font-size: %.0fpx; -fx-font-weight: bold;"));
        labelHumCiu.styleProperty().bind(root.widthProperty().divide(40).asString("-fx-font-size: %.0fpx; -fx-font-weight: bold;"));
    }
    private void updateResponsiveLayoutright() {

        double width = root.getWidth();
        double height = root.getHeight();

        // Configurar los anclajes dinámicamente
        AnchorPane.setLeftAnchor(rightResponsiveArea, width * 0.65); // 50% desde la izquierda
        AnchorPane.setRightAnchor(rightResponsiveArea, width * 0.10); // 10% desde la derecha
        AnchorPane.setTopAnchor(rightResponsiveArea, height * 0.20); // 20% desde arriba
        AnchorPane.setBottomAnchor(rightResponsiveArea, height * 0.20); // 20% desde abajo

        double squareSize = rightResponsiveArea.getWidth() * 0.40; // 10% del ancho del contenedor
        square1.setWidth(squareSize);
        square1.setHeight(squareSize);
        square2.setWidth(squareSize);
        square2.setHeight(squareSize);
        square3.setWidth(squareSize);
        square3.setHeight(squareSize);


        // Ajustar el tamaño del icono de alerta
        alertlabel.setFitWidth(width * 0.1); // 10% del ancho
        alertlabel.setFitHeight(width * 0.1); // Mantener proporción cuadrada
    }


    // Método para mostrar la última temperatura en el Label
    public void mostrarUltimaTemperaturaCiu() {
        DatosSensoresController datosManager = DatosSensoresController.getInstance();

        // Obtener la última temperatura usando el método obtenerUltimaTemperatura
        Integer ultimaTemperatura = datosManager.obtenerUltimaTemperatura();

        if (ultimaTemperatura != null) {
            // Actualizar el texto del Label con el símbolo º
            labeltempCiu.setText(ultimaTemperatura + "º");
            System.out.println("La última temperatura es: " + ultimaTemperatura + "º"); // Agregar el símbolo º
        } else {
            labeltempCiu.setText("No hay datos de temperatura disponibles.");
        }
    }




    public void mostrarUltimaHumedadadCiu() {
        DatosSensoresController datosManager = DatosSensoresController.getInstance();

        // Obtener la última humedad usando el método obtenerUltimaHumedad
        Integer ultimaHumedad = datosManager.obtenerUltimaHumedad();

        if (ultimaHumedad != null) {
            // Actualizar el texto del Label con la última humedad
            labelHumCiu.setText(ultimaHumedad + "%"); // Agregar el símbolo %
            System.out.println("La última humedad es: " + ultimaHumedad + "%"); // Imprimir la humedad en consola
        } else {
            labelHumCiu.setText("No hay datos de humedad disponibles.");
        }
    }

    // Navegción entre pantallas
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
            Stage stage = (Stage)this.imvwDatosUsuario.getScene().getWindow();
            pc.navegar(path, stage);
        } catch (IOException var3) {
            IOException e = var3;
            System.err.println("Error al redireccionar: " + e.getMessage());
        }

    }
}