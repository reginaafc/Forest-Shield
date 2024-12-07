package controller;

import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.IOException;

public class DasboardGuardiaController {

    @FXML
    private ImageView imvwDatosUsuario;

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

    @FXML
    private Label lblDatosUsuario;

    /**
     * Inicializa el controlador.
     */
    public void initialize() {
        lblDatosUsuario.setText(SesionController.getUsuarioLogueado().getNombre()); // Cambiar por el nombre del usuario logueado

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
