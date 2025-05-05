package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.HistorialSensor;
import model.Usuario;

import java.io.IOException;
import java.util.List;

/**
 * Controlador de la pantalla de configuración de sensores,
 * con opción de auto-ajustar umbrales usando un algoritmo de optimización.
 */
public class ConfigSensoresController {
    @FXML private VBox       mainVBox;
    @FXML private AnchorPane root, rootPane;
    @FXML private TextField  txtTemperatura, txtHumedad;
    @FXML private Label      lblMensajeConfirmacion;
    @FXML private ImageView  imvwRegresar;
    @FXML private Button     btnAceptar, btnAutoAjuste;

    @FXML
    public void initialize() throws IOException {
        // Layout dinámico
        Platform.runLater(() -> adjustLayout(rootPane.getWidth(), rootPane.getHeight()));
        rootPane.widthProperty().addListener((o, oldV, newV) -> adjustLayout(newV.doubleValue(), rootPane.getHeight()));
        rootPane.heightProperty().addListener((o, oldV, newV) -> adjustLayout(rootPane.getWidth(), newV.doubleValue()));
        root.widthProperty().addListener((o, oldV, newV) -> adjustVBoxSize());
        root.heightProperty().addListener((o, oldV, newV) -> adjustVBoxSize());
        adjustVBoxSize();
        updateTexto();

        // Enlazar acciones
        btnAceptar.setOnAction(e -> handleAceptar());
        btnAutoAjuste.setOnAction(e -> handleAutoUmbrales());

        // Evitar foco inicial en textField
        Platform.runLater(() -> txtHumedad.getParent().requestFocus());
    }

    private void adjustLayout(double width, double height) {
        ImageView bg = (ImageView) rootPane.lookup("#backgroundImage");
        if (bg != null) {
            bg.setFitWidth(width);
            bg.setFitHeight(height);
        }
        ImageView logo = (ImageView) rootPane.lookup("#logoImage");
        if (logo != null) {
            logo.fitWidthProperty().bind(rootPane.widthProperty().multiply(0.08));
            logo.fitHeightProperty().bind(logo.fitWidthProperty());
        }
    }

    private void adjustVBoxSize() {
        double w = root.getWidth(), h = root.getHeight();
        AnchorPane.setLeftAnchor(mainVBox,   w * 0.30);
        AnchorPane.setRightAnchor(mainVBox,  w * 0.30);
        AnchorPane.setTopAnchor(mainVBox,    h * 0.50);
        AnchorPane.setBottomAnchor(mainVBox, h * 0.30);
    }

    private void updateTexto() throws IOException {
        int idZona = UsuarioDAO.obtenerIdZonaPorUsuario(SesionController.getUsuarioLogueado().getId());
        Double tempLim = HistorialSensorDAO.obtenerUltimaTemperaturaLimite(idZona);
        Double humLim  = HistorialSensorDAO.obtenerUltimaHumedadLimite(idZona);
        if (tempLim != null) txtTemperatura.setPromptText(tempLim + " °C");
        if (humLim  != null) txtHumedad.setPromptText(humLim  + " %");
    }

    @FXML
    private void handleAceptar() {
        try {
            double limTemp = Double.parseDouble(txtTemperatura.getText());
            double limHum  = Double.parseDouble(txtHumedad.getText());
            int idZona = SesionController.getUsuarioLogueado().getIdZona();
            if (idZona == -1) throw new IllegalStateException("Usuario sin zona asignada");

            HistorialSensorDAO.actualizarUmbral(idZona, "Temperatura", limTemp);
            HistorialSensorDAO.actualizarUmbral(idZona, "Humedad",    limHum);

            lblMensajeConfirmacion.setText("✅ Umbrales guardados correctamente");
            lblMensajeConfirmacion.setTextFill(javafx.scene.paint.Color.GREEN);
            lblMensajeConfirmacion.setVisible(true);

        } catch (Exception e) {
            lblMensajeConfirmacion.setText("⚠️ Valores inválidos o zona no asignada.");
            lblMensajeConfirmacion.setTextFill(javafx.scene.paint.Color.RED);
            lblMensajeConfirmacion.setVisible(true);
        }
    }

    @FXML
    private void handleAutoUmbrales() {
        try {
            int idZona = SesionController.getUsuarioLogueado().getIdZona();
            if (idZona == -1) throw new IllegalStateException("Usuario sin zona");

            // Obtener datos históricos
            List<HistorialSensor> datosTemp = HistorialSensorDAO.obtenerHistorialPorZonaYTipo(idZona, "temperatura");
            List<HistorialSensor> datosHum  = HistorialSensorDAO.obtenerHistorialPorZonaYTipo(idZona, "humedad");

            // Calcular umbrales óptimos
            UmbralOptimizer opt = new UmbralOptimizer();
            double umbralTemp = opt.findOptimalThreshold(datosTemp);
            double umbralHum  = opt.findOptimalThreshold(datosHum);

            // Formatear con puntos en lugar de comas
            String txtTemp = String.format("%.2f", umbralTemp).replace(',', '.');
            String txtHum  = String.format("%.2f", umbralHum).replace(',', '.');

            // Actualizar campos y BD
            txtTemperatura.setText(txtTemp);
            txtHumedad   .setText(txtHum);

            HistorialSensorDAO.actualizarUmbral(idZona, "Temperatura", umbralTemp);
            HistorialSensorDAO.actualizarUmbral(idZona, "Humedad",    umbralHum);

            lblMensajeConfirmacion.setText(
                    "✅ Umbrales optimizados: Temp=" + txtTemp + "°C, Hum=" + txtHum + "%"
            );
            lblMensajeConfirmacion.setTextFill(javafx.scene.paint.Color.GREEN);
            lblMensajeConfirmacion.setVisible(true);

        } catch (Exception e) {
            lblMensajeConfirmacion.setText("⚠️ Error optimizando umbrales.");
            lblMensajeConfirmacion.setTextFill(javafx.scene.paint.Color.RED);
            lblMensajeConfirmacion.setVisible(true);
            e.printStackTrace();
        }
    }

    public void navegar(MouseEvent event) {
        new PantallasController().regresar((Stage) imvwRegresar.getScene().getWindow());
    }
}
2