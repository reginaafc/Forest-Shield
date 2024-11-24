package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import model.Usuario;

import java.io.IOException;

public class MensajeriaController {

    @FXML
    private Button btnEnviarMensaje;

    @FXML
    private ImageView imvwBack;

    /**
     * Inicializa el controlador.
     */
    public void initialize() {
        // Método a implementar
    }

    /**
     * Maneja el envío de mensajes.
     */
    @FXML
    private void handleEnviarMensaje() {
        // Método a implementar
    }

    public void navegar(MouseEvent event) {
        PantallasController pc = new PantallasController();
        Stage stage = (Stage)this.imvwBack.getScene().getWindow();
        pc.regresar(stage);
    }
}
