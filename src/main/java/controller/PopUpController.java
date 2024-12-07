package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class PopUpController {

    @FXML
    private Label lblMensajeAlerta;

    /**
     * Inicializa el controlador.
     */
    public void initialize() {
        // Método a implementar
    }

    /**
     * Configura el mensaje de la alerta.
     *
     * @param mensaje Mensaje de la alerta.
     */
    public void setMensaje(String mensaje) {
        lblMensajeAlerta.setText(mensaje);
    }
}
