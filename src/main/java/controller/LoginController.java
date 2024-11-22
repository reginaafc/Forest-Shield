package controller;

import javafx.scene.control.ChoiceBox;
import org.json.JSONObject;
import org.json.JSONArray;

import javafx.scene.control.TextField;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.FileWriter;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;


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

        // Leer archivo
        try (BufferedReader reader = new BufferedReader(new FileReader("usuarios.json"))) {
            String linea; // Para leer las líneas
            String fxmlFile = ""; // Para redireccionar según tipo

            while ((linea = reader.readLine()) != null) { // Mientras haya línea por leer
                JSONArray usuariosArray = new JSONArray(linea); // Crear JSONArray de usuarios

                for (int i = 0; i < usuariosArray.length(); i++) {
                    JSONObject usuario = usuariosArray.getJSONObject(i);

                    // Comparar credenciales
                    if (usuario.getString("email").equals(email) && usuario.getString("password").equals(password)) {
                        valido = true;

                        // Mostrar información del usuario según su tipo
                        String tipoUsuario = usuario.getString("tipo");
                        System.out.println("Inicio de sesión exitoso. Tipo de usuario: " + tipoUsuario); // ******

                        // Redirigir a diferentes vistas según el tipo de usuario
                        switch (tipoUsuario) {
                            case "Administrador":
                                // Redirigir a la vista de Administrador
                                fxmlFile = "/Mockups/DashboardAdmin.fxml";
                                System.out.println("Redirigiendo a la vista de Administrador..."); // ******
                                break;
                            case "Ciudadano":
                                // Redirigir a la vista de Ciudadano
                                fxmlFile = "/Mockups/DashboardCiudadano.fxml";
                                System.out.println("Redirigiendo a la vista de Ciudadano..."); // ******
                                break;
                            case "Guardia Forestal":
                                // Redirigir a la vista de Guardia Forestal
                                fxmlFile = "/Mockups/DashboardGuardia.fxml";
                                System.out.println("Redirigiendo a la vista de Guardia Forestal..."); // ******
                                break;
                        }
                        break;
                    }
                }
            }

            if (!valido) {
                System.out.println("Credenciales incorrectas. Verifica tu email y contraseña.");
            }
        } catch (IOException e) {
            System.err.println("Error al leer el archivo de usuarios: " + e.getMessage());
        }
    }

}

