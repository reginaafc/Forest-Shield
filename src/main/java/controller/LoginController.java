package controller;

import javafx.scene.control.ChoiceBox;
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
                    try {
                        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
                        Parent root = loader.load();
                        Stage stage = (Stage) txtEmail.getScene().getWindow();
                        Scene scene = new Scene(root);
                        stage.setScene(scene);
                        stage.show();
                    } catch (IOException e) {
                        System.err.println("Error al redirigir a la pantalla: " + e.getMessage());
                    }

                    break;
                }
            }

            if (!valido) {
                System.out.println("Credenciales incorrectas. Verifica tu email y contraseña.");
            }

        } catch (IOException e) {
            System.err.println("Error al leer el archivo de usuarios: " + e.getMessage());
        }
    }


    public void redireccionar() {
        try {
            // Cargar el archivo FXML correspondiente
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Mockups/Registro.fxml"));
            Parent root = loader.load(); // Cargar el contenido FXML en la escena

            // Obtener el stage (ventana) actual
            Stage stage = (Stage) txtEmail.getScene().getWindow();

            // Crear una nueva escena con el contenido FXML cargado
            Scene scene = new Scene(root);

            // Establecer la nueva escena en el stage
            stage.setScene(scene);
            stage.show(); // Mostrar la nueva escena

        } catch (IOException e) {
            System.err.println("Error al redirigir a la pantalla: " + e.getMessage());
        }

    }


}

