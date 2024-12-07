package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

public class ConfigSensoresController {

    @FXML
    private Label lblTemperatura;

    @FXML
    private Label lblHumedad;

    @FXML
    private Button btnAceptar;

    @FXML
    private ImageView imvwRegresar;

    /**
     * Inicializa el controlador.
     */
    public void initialize() {
        // Método a implementar
    }

    /**
     * Método para manejar la acción del botón "Aceptar".
     */
    @FXML
    private void handleAceptar() {
        // Método a implementar
    }

    private void guardarUmbrales() {
        // Lógica para almacenar los nuevos valores de umbrales.
    }

    public void navegar(MouseEvent event) {
        PantallasController pc = new PantallasController();
        Stage stage = (Stage)this.imvwRegresar.getScene().getWindow();
        pc.regresar(stage);
    }

}
