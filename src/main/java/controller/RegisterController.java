package controller;

import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import java.io.IOException;

import javafx.scene.paint.Paint;
import javafx.stage.Stage;
import model.Usuario;
import java.util.List;


public class RegisterController {
    // Declaración de variables de instancia
    @javafx.fxml.FXML
    private TextField txtEmail;
    @javafx.fxml.FXML
    private TextField txtPassword;
    @javafx.fxml.FXML
    private TextField txtNombre;
    @javafx.fxml.FXML
    private Label lblError;

    public void initialize() {

    }

    // Registrar usuario
    public void registrarUsuario() {
        try {
            List<Usuario> usuarios = GSONController.leerArchivo("usuarios.json", Usuario.class);

            // Verificar si el correo ya existe
            for (Usuario u : usuarios) {
                if (u.getEmail().equals(txtEmail.getText())) {
                    lblError.setText("El correo ya está registrado.");
                    System.out.println("El correo ya está registrado.");
                    return;
                }
            }

            if (txtEmail.getText().isBlank() || txtPassword.getText().isBlank()){
                lblError.setText("Los campos no pueden estar vacíos. Intente de nuevo..");
                return;
            }

            // Crear y agregar nuevo usuario
            Usuario nuevoUsuario = new Usuario(
                    txtNombre.getText(),
                    "Ciudadano", // Ciudadano por defecto.
                    txtEmail.getText(),
                    txtPassword.getText()

            );
            usuarios.add(nuevoUsuario);

            // Guardar la lista actualizada
            GSONController.escribirArchivo("usuarios.json", usuarios);

            System.out.println("Usuario registrado con éxito.");
            PantallasController pc = new PantallasController();
            Stage stage = (Stage) txtEmail.getScene().getWindow();
            pc.navegar("/Mockups/IniciarSesion.fxml", stage);
        } catch (IOException e) {
            lblError.setText("Error al guardar el usuario: " + e.getMessage());
            System.err.println("Error al guardar el usuario: " + e.getMessage());
        }
    }

    // Redireccionar
    public void regresar() {
        try{
            PantallasController pc = new PantallasController();
            Stage stage = (Stage) txtEmail.getScene().getWindow();
            pc.navegar("/Mockups/IniciarSesion.fxml", stage);
        } catch (IOException e) {
            System.err.println("Error al redireccionar: " + e.getMessage());
        }
    }
}
