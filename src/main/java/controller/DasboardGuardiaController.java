package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.awt.*;
import java.io.IOException;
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
    private ImageView imvwDatosUsuario, imvwMensajeria;

    @FXML
    private Label lblRiesgoIncendio, lblTitulo, lblAlertasActivas, lblDatosUsuario, lblUltimaHumedad, lblCondicionesActuales, lblUltimaTemperatura;

    @FXML
    private AnchorPane rootPane;
    @FXML
    private Button btnAjustar;
    @FXML
    private GridPane panelDcha;

    @FXML
    private Rectangle rectanguloGrisClaro;



    /**
     * Inicializa el controlador.
     */
    public void initialize() {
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
