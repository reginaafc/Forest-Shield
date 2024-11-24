package controller;

import javafx.scene.control.ChoiceBox;
import model.Usuario;
import org.json.JSONObject;
import org.json.JSONArray;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import javafx.scene.control.TextField;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;



public class LoginController {
    // Declaración de variables de instancia
    @javafx.fxml.FXML
    private TextField txtEmail;
    @javafx.fxml.FXML
    private TextField txtPassword;
    @javafx.fxml.FXML
    private TextField txtNombre;

    public void initialize() {

    }

    public void iniciarSesion() {
        boolean valido = true;

        // Verificar que los campos no estén vacíos
        if (txtEmail.getText().isEmpty() || txtPassword.getText().isEmpty()) {
            System.out.println("El email y la contraseña son obligatorios.");
            valido = false;
        }

        // Obtener los datos ingresados
        String email = txtEmail.getText();
        String password = txtPassword.getText();

        // Leer archivo completo y parsear a JSON
        try (BufferedReader reader = new BufferedReader(new FileReader("usuarios.json"))) {
            StringBuilder jsonContent = new StringBuilder();
            String linea;
            while ((linea = reader.readLine()) != null) {
                jsonContent.append(linea); // Concatenar todo el archivo en una sola cadena
            }

            // Convertir el contenido a un JSONArray
            JSONArray usuariosArray = new JSONArray(jsonContent.toString());

            // Verificar si las credenciales son correctas
            for (int i = 0; i < usuariosArray.length(); i++) {
                JSONObject usuario = usuariosArray.getJSONObject(i);

                // Comparar credenciales
                if (usuario.getString("email").equals(email) && usuario.getString("password").equals(password)) {
                    valido = true;

                    // Mostrar información del usuario según su tipo
                    String tipoUsuario = usuario.getString("tipo");
                    System.out.println("Inicio de sesión exitoso. Tipo de usuario: " + tipoUsuario);

                    // Redirigir a diferentes vistas según el tipo de usuario
                    String fxmlFile = "";
                    switch (tipoUsuario) {
                        case "Administrador":
                            fxmlFile = "/Mockups/DashboardAdmin.fxml";
                            System.out.println("Redirigiendo a la vista de Administrador...");
                            break;
                        case "Ciudadano":
                            fxmlFile = "/Mockups/DashboardCiudadano.fxml";
                            System.out.println("Redirigiendo a la vista de Ciudadano...");
                            break;
                        case "Guardia Forestal":
                            fxmlFile = "/Mockups/DashboardGuardia.fxml";
                            System.out.println("Redirigiendo a la vista de Guardia Forestal...");
                            break;
                    }

                    // Cambiar de pantalla
                    try{
                        PantallasController pc = new PantallasController();
                        Stage stage = (Stage) txtEmail.getScene().getWindow();
                        pc.navegar(fxmlFile, stage);
                    } catch (IOException e) {
                        System.err.println("Error al redireccionar: " + e.getMessage());
                    }

                    // Manejo de sesión
                    Usuario ul = new Usuario(usuario.getString("nombre"), usuario.getString("tipo"), usuario.getString("email"), usuario.getString("password"));
                    SesionController.setUsuarioLogueado(ul);
                }
            }

            if (!valido) {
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

