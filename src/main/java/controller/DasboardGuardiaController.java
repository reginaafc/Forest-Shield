package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.*;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import java.awt.*;
import java.io.IOException;
import java.util.List;
import java.util.Random;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.*;


public class DasboardGuardiaController {

    // Declaración de elementos FXML
    @FXML
    private BarChart<String, Number> barChartTemperatura;  // Gráfico de temperatura
    @FXML
    private StackedBarChart<String, Number> stackedBarChart;  // Gráfico apilado
    @FXML
    private ImageView imvwDatosUsuario, logoIcon, alertlabel;  // Imágenes en la UI

    @FXML
    private Label lblDatosUsuario, lblUltimaHumedad, lblUltimaTemperatura;  // Etiquetas de texto

    @FXML
    private AnchorPane root;  // Pane principal

    @FXML
    private GridPane panelDcha;  // Panel derecho

    @FXML
    private javafx.scene.shape.Rectangle square1, square2, square3;  // Rectángulos para indicadores


    /**
     * Inicializa el controlador.
     */
    public void initialize() {
        // Actualizar datos al entrar
        DatosSensoresController.getInstance().actualizarDatos();
        actualizarIndicadores();
        // Actualiza los indicadores y muestra la información inicial
        actualizarIndicadores();
        lblDatosUsuario.setText(SesionController.getUsuarioLogueado().getRol() + ": " + SesionController.getUsuarioLogueado().getNombre());

        // Instancia el controlador de datos de sensores
        DatosSensoresController datosManager = DatosSensoresController.getInstance();

        // Muestra las últimas lecturas de temperatura y humedad
        mostrarUltimaTemperatura();
        mostrarUltimaHumedad();
        mostrarGraficoDeHumedades();
        mostrarGraficoDeTemperaturas();

        // Ajuste dinámico de la UI en función del tamaño de la ventana
        Platform.runLater(() -> adjustLayout(root.getWidth(), root.getHeight()));
        root.widthProperty().addListener((obs, oldVal, newVal) -> adjustLayout(newVal.doubleValue(), root.getHeight()));
        root.heightProperty().addListener((obs, oldVal, newVal) -> adjustLayout(root.getWidth(), newVal.doubleValue()));

        // Ajuste inicial de la interfaz
        adjustLayout(root.getWidth(), root.getHeight());
    }


    /**
     * Actualiza la opacidad de los rectángulos según las condiciones del sensor.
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
     * Activa el modo de alerta visual.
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
            javafx.scene.shape.Rectangle fondoRectangulo = new javafx.scene.shape.Rectangle(400.0, 300.0);
            fondoRectangulo.setFill(Color.WHITE);
            fondoRectangulo.setArcWidth(20.0);
            fondoRectangulo.setArcHeight(20.0);
            fondoRectangulo.setEffect(new javafx.scene.effect.DropShadow(20, Color.BLACK));

            // Barra superior (roja, opaca)
            javafx.scene.shape.Rectangle barraSuperior = new Rectangle(400.0, 50.0);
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

    // Método para cerrar el Pop-Up
    private void cerrarPopUp(MouseEvent event, Pane popUpPane) {
        // Eliminar el pop-up del contenedor principal
        root.getChildren().remove(popUpPane);
    }

    private void adjustLayout(double width, double height) {
        // Ajusta la imagen de fondo para cubrir toda la ventana
        ImageView backgroundImage = (ImageView) root.lookup("#backgroundImage");
        if (backgroundImage != null) {
            backgroundImage.setFitWidth(width);
            backgroundImage.setFitHeight(height);
        }

        // Ajustar dinámicamente el tamaño del logo
        logoIcon.fitWidthProperty().bind(root.widthProperty().multiply(0.08)); // 8% del ancho de la ventana
        logoIcon.fitHeightProperty().bind(logoIcon.fitWidthProperty()); // Mantener proporción

        // Pinnear elementos en anchorpane

        AnchorPane.setLeftAnchor(panelDcha, (width/2) + 15);
        panelDcha.setPrefWidth((width/2) - 20);

        // Alinieación de los elementos en el panel izquierdo
        GridPane panelIzq = (GridPane) root.lookup("#panelIzq");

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
        Integer ultimaTemperatura = datosManager.obtenerUltimaTemperatura();

        if (ultimaTemperatura != null) {
            lblUltimaTemperatura.setText(ultimaTemperatura + "º");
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
        int idZonaActual = UsuarioDAO.obtenerIdZonaPorUsuario(SesionController.getUsuarioLogueado().getId());

        List<Double> humedadesPorDia = HistorialSensorDAO.obtenerHumedadesPorDia(idZonaActual);
        int longitudhumedades= humedadesPorDia.size();

        // Crear una lista observable para las series del gráfico
        ObservableList<XYChart.Series<String, Number>> seriesList = FXCollections.observableArrayList();

        // Crear la serie de humedad
        XYChart.Series<String, Number> humedadSeries = new XYChart.Series<>();
        humedadSeries.setName("Humedad");

        // Cargar los datos de humedad en la serie hasta terminar la lista de humedades (despues posibilidad de limitarlo)
        for (int i = 0; i < longitudhumedades; i++) {
            String fecha = "Día " + (i + 1);  // Puede cambiarse según el formato que desees
            double humedad = humedadesPorDia.get(i);

            humedadSeries.getData().add(new XYChart.Data<>(fecha, humedad));
        }

        // Agregar la serie a la lista de series
        seriesList.add(humedadSeries);

        // Asignar las series al gráfico
        stackedBarChart.setData(seriesList);
    }


    private void mostrarGraficoDeTemperaturas() {
        int idZonaActual = UsuarioDAO.obtenerIdZonaPorUsuario(SesionController.getUsuarioLogueado().getId());
        List<Double> TemperaturasPorDia = HistorialSensorDAO.obtenerTemperaturasPorDia(idZonaActual);
        int longitudTemperaturas= TemperaturasPorDia.size();


        // Crear una lista observable para las series del gráfico
        ObservableList<XYChart.Series<String, Number>> seriesList = FXCollections.observableArrayList();

        // Crear la serie de temperatura
        XYChart.Series<String, Number> temperaturaSeries = new XYChart.Series<>();
        temperaturaSeries.setName("Temperatura");

        // Cargar los datos de temperatura en la serie
        for (int i = 0; i < longitudTemperaturas; i++) {
            String fecha = "Día " + (i + 1);  // Etiqueta para el eje X
            double temperatura = TemperaturasPorDia.get(i);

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