package controller;


import javafx.scene.control.Label;
import model.Usuario;
import javafx.stage.Stage;
import javafx.scene.control.TextField;
import java.util.List;
import java.io.IOException;


public class LoginController {
    // Declaración de variables de instancia
    @javafx.fxml.FXML
    private TextField txtEmail;
    @javafx.fxml.FXML
    private TextField txtPassword;
    @javafx.fxml.FXML
    private Label lblError;


    public void initialize() {

    }

    public void iniciarSesion() {
        try {
            List<Usuario> usuarios = GSONController.leerArchivo("usuarios.json", Usuario.class);

            // Validar credenciales
            boolean valido = false;
            String emailIngresado = txtEmail.getText().trim();
            String passwordIngresada = txtPassword.getText().trim();

            for (Usuario u : usuarios) {
                // Verificar si el correo y la contraseña coinciden
                if (u.getEmail().equalsIgnoreCase(emailIngresado) && u.getPassword().equals(passwordIngresada)) {
                    valido = true;
                    System.out.println("Inicio de sesión exitoso. Tipo de usuario: " + u.getRol());

                    // Redirigir según el tipo
                    String fxmlFile;

                    switch (u.getRol()) {
                        case "Administrador":
                            fxmlFile = "/Mockups/DashboardAdmin.fxml";
                            break;
                        case "Ciudadano":
                            fxmlFile = "/Mockups/DashboardCiudadano.fxml";
                            break;
                        case "Guardia Forestal":
                            fxmlFile = "/Mockups/DashboardGuardia.fxml";
                            break;
                        default:
                            fxmlFile = "";
                            break;
                    }

                    // Guardar sesión
                    SesionController.setUsuarioLogueado(u);

                    PantallasController pc = new PantallasController();
                    Stage stage = (Stage) txtEmail.getScene().getWindow();
                    pc.navegar(fxmlFile, stage);

                    break;
                }
            }

            if (!valido) {
                lblError.setText("Credenciales incorrectas. Verifica tu email y contraseña.");
                System.out.println("Credenciales incorrectas. Verifica tu email y contraseña.");
            }
        } catch (IOException e) {
            System.err.println("Error al leer el archivo de usuarios: " + e.getMessage());
        }
    }


    // Redireccionar
    public void redireccionar() {
        try{
            PantallasController pc = new PantallasController();
            Stage stage = (Stage) txtEmail.getScene().getWindow();
            pc.navegar("/Mockups/Registro.fxml", stage);
        } catch (IOException e) {
            System.err.println("Error al redireccionar: " + e.getMessage());
        }
    }


}

