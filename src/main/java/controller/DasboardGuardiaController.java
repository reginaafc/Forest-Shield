package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.awt.*;
import java.io.IOException;
import java.util.Random;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;

public class DasboardGuardiaController {
    @FXML
    private BarChart<String, Number> barChartTemperatura;
    @FXML
    private StackedBarChart<String, Number> stackedBarChart;  // Referencia al gráfico
    @FXML
    private CategoryAxis xAxis;  // Eje X
    @FXML
    private NumberAxis yAxis;    // Eje Y
    @FXML
    private ImageView imvwDatosUsuario, imvwMensajeria, alertlabel;

    @FXML
    private Label lblRiesgoIncendio, lblTitulo, lblAlertasActivas, lblDatosUsuario, lblUltimaHumedad, lblCondicionesActuales, lblUltimaTemperatura;

    @FXML
    private AnchorPane rootPane;
    @FXML
    private Button btnAjustar;
    @FXML
    private GridPane panelDcha;
    @FXML
    private Circle circle1;

    @FXML
    private Circle circle2;

    @FXML
    private Circle circle3;

    @FXML
    private Rectangle rectanguloGrisClaro;



    /**
     * Inicializa el controlador.
     */
    public void initialize() {
        actualizarIndicadores();
        lblDatosUsuario.setText(SesionController.getUsuarioLogueado().getNombre()); // Cambiar por el nombre del usuario logueado

        // Obtener instancia de DatosManager
        DatosSensoresController datosManager = DatosSensoresController.getInstance();
        // Imprimir las temperaturas
        System.out.println("Temperaturas:");
        for (int temperatura : datosManager.getTemperaturas()) {
            System.out.println(temperatura);
        }

        // Imprimir las humedades
        System.out.println("Humedades:");
        for (int humedad : datosManager.getHumedades()) {
            System.out.println(humedad);
        }
        mostrarUltimaTemperatura();
        mostrarUltimaHumedad();
        mostrarGraficoDeHumedades();
        mostrarGraficoDeTemperaturas();

        // Ajuste inicial
        Platform.runLater(() -> adjustLayout(rootPane.getWidth(), rootPane.getHeight()));
        rootPane.widthProperty().addListener((obs, oldVal, newVal) -> adjustLayout(newVal.doubleValue(), rootPane.getHeight()));
        rootPane.heightProperty().addListener((obs, oldVal, newVal) -> adjustLayout(rootPane.getWidth(), newVal.doubleValue()));

        // Ajuste inicial basado en el tamaño de la ventana
        adjustLayout(rootPane.getWidth(), rootPane.getHeight());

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
            // La luz roja prenderá siempre que haya chispa de gas, a menos que la humedad sea buena
            if (sensorGas && ultimaHumedad <= humedadLimite) {
                // Cambiar el color a un rojo translúcido
                circle1.setOpacity(1.0);
                // Activar el modo de alerta
                modoAlerta();

                // La luz ámbar prenderá si hay presencia de gas y la humedad es buena o si hay altas temperaturas sin humedad buena
            } else if ((sensorGas && (ultimaHumedad > humedadLimite)) || ((ultimaHumedad <= humedadLimite) && (ultimaTemperatura >= temperaturaLimite))) {
                circle2.setOpacity(1.0);

                // La luz verde prenderá en los demás casos
            } else {
                circle3.setOpacity(1.0);
            }

        });
    }

    private void modoAlerta(){
        alertlabel.setOpacity(1.0); // Prender imagen de fuego

        // Crear popUp de alerta
        // Crear pop-up de alerta
        Pane popUpPane = new Pane();
        popUpPane.setPrefHeight(300.0);
        popUpPane.setPrefWidth(300.0);

        // Fondo del Pop-Up (opaco)
        javafx.scene.shape.Rectangle fondoRectangulo = new javafx.scene.shape.Rectangle(0, 0, 400.0, 300.0);
        fondoRectangulo.setFill(Color.WHITE);
        fondoRectangulo.setArcWidth(20.0);
        fondoRectangulo.setArcHeight(20.0);
        popUpPane.getChildren().add(fondoRectangulo);

        // Barra superior (de color rojo)
        javafx.scene.shape.Rectangle barraSuperior = new javafx.scene.shape.Rectangle(0.0, 0.0, 400.0, 50.0);
        barraSuperior.setFill(Color.web("#a81313ea"));
        popUpPane.getChildren().add(barraSuperior);

        // Imagen de alerta
        ImageView imagenAlerta = new ImageView(new Image(getClass().getResourceAsStream("/Images/alertaAmarilla.png")));
        imagenAlerta.setFitWidth(50.0);
        imagenAlerta.setFitHeight(50.0);
        imagenAlerta.setLayoutX(175.0);
        imagenAlerta.setLayoutY(60.0);
        popUpPane.getChildren().add(imagenAlerta);

        // Texto de alerta
        Text textoAlerta = new Text(150.0, 150.0, "¡Peligro!");
        textoAlerta.setFill(Color.web("#a91111"));
        textoAlerta.setStyle("-fx-font-size: 30;");
        popUpPane.getChildren().add(textoAlerta);

        Text descripcionAlerta = new Text(100.0, 190.0, "Incendio en tu zona, tomar precauciones.");
        popUpPane.getChildren().add(descripcionAlerta);

        // Label de cierre
        Label cerrarLabel = new Label("Enterad@");
        cerrarLabel.setLayoutX(170.0);
        cerrarLabel.setLayoutY(230.0);
        cerrarLabel.setPadding(new javafx.geometry.Insets(10.0, 20.0, 10.0, 20.0));
        cerrarLabel.setStyle("-fx-background-color: #A91111; -fx-border-radius: 30; -fx-background-radius: 30;");
        cerrarLabel.setTextFill(Color.WHITE);
        cerrarLabel.setOnMouseClicked(event -> cerrarPopUp(event, popUpPane));
        popUpPane.getChildren().add(cerrarLabel);

        // Agregar el pop-up a la escena
        rootPane.getChildren().add(popUpPane);

        Platform.runLater(() -> {
            popUpPane.setLayoutX(((rootPane.getWidth() - popUpPane.getPrefWidth()) / 2) - 50);
            popUpPane.setLayoutY((rootPane.getHeight() - popUpPane.getPrefHeight()) / 2);
        });
    }

    // Método para cerrar el Pop-Up
    private void cerrarPopUp(MouseEvent event, Pane popUpPane) {
        // Eliminar el pop-up del contenedor principal
        rootPane.getChildren().remove(popUpPane);
    }

    private void adjustLayout(double width, double height) {
        // Ajusta la imagen de fondo para cubrir toda la ventana
        ImageView backgroundImage = (ImageView) rootPane.lookup("#backgroundImage");
        if (backgroundImage != null) {
            backgroundImage.setFitWidth(width);
            backgroundImage.setFitHeight(height);
        }

        // Ajusta el logo en la esquina inferior derecha
        ImageView logoImage = (ImageView) rootPane.lookup("#logoImage");
        if (logoImage != null) {
            logoImage.setLayoutX(width - logoImage.getFitWidth() - 10); // 10px de margen
            logoImage.setLayoutY(height - logoImage.getFitHeight() - 10); // 10px de margen
        }

        // Pinnear elementos en anchorpane
        AnchorPane.setLeftAnchor(imvwMensajeria, 10.0);
        AnchorPane.setBottomAnchor(imvwMensajeria, 10.0);

        AnchorPane.setRightAnchor(imvwDatosUsuario, 10.0);
        AnchorPane.setTopAnchor(imvwDatosUsuario, 10.0);

        AnchorPane.setRightAnchor(lblDatosUsuario, imvwDatosUsuario.getFitWidth() + 6);
        AnchorPane.setTopAnchor(lblDatosUsuario, 14.0);

        AnchorPane.setLeftAnchor(lblTitulo, 10.0);
        AnchorPane.setTopAnchor(lblTitulo, 6.0);

        AnchorPane.setLeftAnchor(panelDcha, (width/2) + 15);
        panelDcha.setPrefWidth((width/2) - 20);

        // Alinieación de los elementos en el panel izquierdo
        GridPane panelIzq = (GridPane) rootPane.lookup("#panelIzq");

        // Ajustar elementos del panel izquierdo
        if (panelIzq != null) {
            double panelIzqWidth = (width / 2) - 40;
            panelIzq.setPrefWidth(panelIzqWidth);

            // Ajustar el ancho de los gráficos
            if (barChartTemperatura != null) {
                barChartTemperatura.setPrefWidth(panelIzqWidth - 30); // 20px padding
            }

            if (stackedBarChart != null) {
                stackedBarChart.setPrefWidth(panelIzqWidth - 30); // 20px padding
            }
        }

        panelDcha.setAlignment(Pos.CENTER);
        panelIzq.setAlignment(Pos.CENTER);


    }


    // Método para mostrar la última temperatura en el Label
    public void mostrarUltimaTemperatura() {
        DatosSensoresController datosManager = DatosSensoresController.getInstance();

        // Obtener la última temperatura usando el método obtenerUltimaTemperatura
        Integer ultimaTemperatura = datosManager.obtenerUltimaTemperatura();

        if (ultimaTemperatura != null) {
            // Actualizar el texto del Label con el símbolo º
            lblUltimaTemperatura.setText(ultimaTemperatura + "º");
            System.out.println("La última temperatura es: " + ultimaTemperatura + "º"); // Agregar el símbolo º
        } else {
            lblUltimaTemperatura.setText("No hay datos de temperatura disponibles.");
        }
    }



    public void mostrarUltimaHumedad() {
        DatosSensoresController datosManager = DatosSensoresController.getInstance();

        // Obtener la última humedad usando el método obtenerUltimaHumedad
        Integer ultimaHumedad = datosManager.obtenerUltimaHumedad();

        if (ultimaHumedad != null) {
            // Actualizar el texto del Label con la última humedad
            lblUltimaHumedad.setText(ultimaHumedad + "%"); // Agregar el símbolo %
            System.out.println("La última humedad es: " + ultimaHumedad + "%"); // Imprimir la humedad en consola
        } else {
            lblUltimaHumedad.setText("No hay datos de humedad disponibles.");
        }
    }

    private void mostrarGraficoDeHumedades() {
        // Obtener instancia de DatosSensoresController
        DatosSensoresController datosManager = DatosSensoresController.getInstance();

        // Crear una lista observable para las series del gráfico
        ObservableList<XYChart.Series<String, Number>> seriesList = FXCollections.observableArrayList();

        // Crear la serie de humedad
        XYChart.Series<String, Number> humedadSeries = new XYChart.Series<>();
        humedadSeries.setName("Humedad");

        // Cargar los datos de humedad en la serie
        for (int i = 0; i < datosManager.getHumedades().size(); i++) {
            String fecha = "Día " + (i + 1);  // Puede cambiarse según el formato que desees
            int humedad = datosManager.getHumedades().get(i);

            humedadSeries.getData().add(new XYChart.Data<>(fecha, humedad));
        }

        // Agregar la serie a la lista de series
        seriesList.add(humedadSeries);

        // Asignar las series al gráfico
        stackedBarChart.setData(seriesList);
    }



    private void mostrarGraficoDeTemperaturas() {
        // Obtener instancia de DatosSensoresController
        DatosSensoresController datosManager = DatosSensoresController.getInstance();

        // Crear una lista observable para las series del gráfico
        ObservableList<XYChart.Series<String, Number>> seriesList = FXCollections.observableArrayList();

        // Crear la serie de temperatura
        XYChart.Series<String, Number> temperaturaSeries = new XYChart.Series<>();
        temperaturaSeries.setName("Temperatura");

        // Cargar los datos de temperatura en la serie
        for (int i = 0; i < datosManager.getTemperaturas().size(); i++) {
            String fecha = "Día " + (i + 1);  // Etiqueta para el eje X
            int temperatura = datosManager.getTemperaturas().get(i);

            temperaturaSeries.getData().add(new XYChart.Data<>(fecha, temperatura));
        }

        // Agregar la serie a la lista de series
        seriesList.add(temperaturaSeries);

        // Asignar las series al gráfico
        barChartTemperatura.setData(seriesList);
    }

    // Navegción entre pantallas
    public void navegar(MouseEvent event) {
        PantallasController pc = new PantallasController();

        // Obtener el ID del ImageView seleccionado
        String id = ((javafx.scene.Node) event.getSource()).getId();
        System.out.println(id);
        String path = "";

        switch (id) {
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
            case "btnAjustar":
                path = "/Mockups/ConfigSensores.fxml";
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