package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class PopUpController {

    @FXML
    private Pane principalPane;
    @FXML
    private Label lblMensajeAlerta;

    /**
     * Inicializa el controlador.
     */
    public void initialize() {
        if (lblMensajeAlerta == null) {
            lblMensajeAlerta = new Label();
            lblMensajeAlerta.setLayoutX(20); // Posición X
            lblMensajeAlerta.setLayoutY(20); // Posición Y
            lblMensajeAlerta.setWrapText(true);
            lblMensajeAlerta.setPrefWidth(260);
            principalPane.getChildren().add(lblMensajeAlerta);
        }
    }

    /**
     * Configura el mensaje de la alerta.
     *
     * @param mensaje Mensaje de la alerta.
     */
    public void setMensaje(String mensaje) {
        if (lblMensajeAlerta != null) {
            lblMensajeAlerta.setText(mensaje);
        } else {
            System.err.println("El Label para el mensaje de alerta no está disponible.");
        }

    }
    public void cerrarPopUp() {
        Stage stage = (Stage) principalPane.getScene().getWindow();
        stage.close();
    }
}