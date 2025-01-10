package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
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
        actualizarIndicadores();
        // Ajustar dinámicamente el tamaño del logo
        logoIcon.fitWidthProperty().bind(root.widthProperty().multiply(0.08)); // 8% del ancho de la ventana
        logoIcon.fitHeightProperty().bind(logoIcon.fitWidthProperty()); // Mantener proporción

        // Los ajustes de dimensiones
        root.widthProperty().addListener((obs, oldVal, newVal) -> updateResponsiveLayoutright());
        root.heightProperty().addListener((obs, oldVal, newVal) -> updateResponsiveLayoutright());

        // Configurar layout inicial
        updateResponsiveLayoutright();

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
        System.out.println(" Aca estaran los limites establecidos por el guardia: ");
        // Obtener instancias y valores desde DatosSensoresController
        DatosSensoresController datosController = DatosSensoresController.getInstance();

        // Últimos valores del guardia
        Integer temperaturaLimite = datosController.obtenerUltimaTemperaturalimite();
        Integer humedadLimite = datosController.obtenerUltimaHumedadlimite();

/*
        Imprimir por pantalla para verificar que este funcionando
*/
        System.out.println("Las ultimas configuraciones de guardia: ");
        System.out.println(temperaturaLimite);
        System.out.println(humedadLimite);

        // Últimas lecturas del sensor
        Integer ultimaTemperatura = datosController.obtenerUltimaTemperatura();
        Integer ultimaHumedad = datosController.obtenerUltimaHumedad();
        System.out.println("Las ultimas temperaturas: ");
        System.out.println(ultimaTemperatura);
        System.out.println(ultimaHumedad);
        // Validar que no haya valores nulos
        if (temperaturaLimite == null || humedadLimite == null || ultimaTemperatura == null || ultimaHumedad == null) {
            System.err.println("Faltan datos para calcular los indicadores.");
            return;
        }

        // Simular el valor del sensor de gas (true o false)
        boolean sensorGas = new Random().nextBoolean();


        // Lógica para los rectángulos
        Platform.runLater(() -> {
            // Verde: temperatura < límite y humedad > límite
            if (ultimaTemperatura < temperaturaLimite && ultimaHumedad > humedadLimite) {
                square3.setFill(Color.rgb(76, 227, 38, 0.8)); // Color verde translúcido
            }

            // Ámbar: temperatura >= límite y humedad <= límite, gas == false
            if (ultimaTemperatura >= temperaturaLimite && ultimaHumedad <= humedadLimite && !sensorGas) {
                // Crear el color con los valores RGBA
                Color colorAmbarTranslucido = Color.rgb(252, 255, 96, 0.8);
                square2.setFill(colorAmbarTranslucido);
            }

            // Rojo: temperatura >= límite y humedad <= límite, gas == true
            if (ultimaTemperatura >= temperaturaLimite && ultimaHumedad <= humedadLimite && sensorGas) {
                // Cambiar el color a un rojo translúcido
                square1.setFill(Color.rgb(255, 0, 0, 0.8)); // RGB con 50% de opacidad
                alertlabel.setOpacity(1.0); // Imagen completamente visible
            }
        });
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
        lblCondicionesActuales.setStyle("-fx-font-size: " + (width / 40) + "px; -fx-font-weight: bold;");
        labeltempCiu.setStyle("-fx-font-size: " + (width / 30) + "px; -fx-font-weight: bold;");
        labelHumCiu.setStyle("-fx-font-size: " + (width / 30) + "px; -fx-font-weight: bold;");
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