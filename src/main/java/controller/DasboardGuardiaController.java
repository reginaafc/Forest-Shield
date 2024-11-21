package controller;

import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.control.Label;

public class DasboardGuardiaController {

    @FXML
    private BarChart<?, ?> barChartTemperatura;

    @FXML
    private StackedBarChart<?, ?> stackedBarChartHumedad;

    @FXML
    private Label lblCondicionesActuales;

    @FXML
    private Label lblRiesgoIncendio;

    @FXML
    private Label lblAlertasActivas;

    /**
     * Inicializa el controlador.
     */
    public void initialize() {
        // Método a implementar
    }

    /**
     * Actualiza los datos de las gráficas y etiquetas.
     */
    public void actualizarDatos() {
        // Método a implementar
    }

    public void cargarHistorialSensores() {
        // Lógica para cargar datos históricos en las gráficas.
    }

}
