package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import model.Usuario;
import java.io.IOException; // Importar IOException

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
        // Obtener el usuario logueado desde el controlador de sesión
        Usuario usuarioLogueado = SesionController.getUsuarioLogueado();

        // Validar que haya un usuario logueado
        if (usuarioLogueado != null) {
            // Mostrar los datos del usuario en los campos de texto
            txtNombre.setText(usuarioLogueado.getNombre());
            txtEmail.setText(usuarioLogueado.getEmail());
            txtTipoUsuario.setText(usuarioLogueado.getRol());
        } else {
            // Mostrar mensaje en consola si no hay un usuario logueado
            System.err.println("No hay un usuario logueado en el sistema.");
        }
        Platform.runLater(() -> txtNombre.getParent().requestFocus());
    }

    /**
     * Método para manejar la navegación hacia la pantalla anterior.
     */
    public void navegar(MouseEvent event) {
        PantallasController pc = new PantallasController();
        Stage stage = (Stage) this.imvwBack.getScene().getWindow();
        pc.regresar(stage);
    }

    /**
     * Método para cerrar sesión y redirigir a la pantalla de inicio de sesión.
     */
    public void cerrarSesion() {
        // Cerrar la sesión del usuario
        SesionController.cerrarSesion();

        // Redirigir a la pantalla de inicio de sesión
        PantallasController pc = new PantallasController();
        try {
            Stage stage = (Stage) this.imvwBack.getScene().getWindow();
            pc.navegar("/Mockups/IniciarSesion.fxml", stage);
        } catch (IOException e) {
            System.err.println("Error al redireccionar: " + e.getMessage());
        }
    }
}