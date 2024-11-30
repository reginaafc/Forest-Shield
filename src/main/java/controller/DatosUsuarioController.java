package controller;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import model.Usuario;

import java.io.IOException;

public class DatosUsuarioController {

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtTipoUsuario;

    @FXML
    private ImageView imvwBack;


    /**
     * Inicializa el controlador.
     */
    public void initialize() {
        // Método a implementar
    }

    public void navegar(MouseEvent event) {
        PantallasController pc = new PantallasController();
        Stage stage = (Stage)this.imvwBack.getScene().getWindow();
        pc.regresar(stage);
    }

    public void cerrarSesion() {
        // Cambiar de pantalla
        PantallasController pc = new PantallasController();
        try {
            Stage stage = (Stage)this.imvwBack.getScene().getWindow();
            pc.navegar("/Mockups/IniciarSesion.fxml", stage);
        } catch (IOException var3) {
            IOException e = var3;
            System.err.println("Error al redireccionar: " + e.getMessage());
        }

        // Cerrar sesión
        SesionController.cerrarSesion();

    }
}
