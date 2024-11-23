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

public class RegisterController {
    // Declaración de variables de instancia
    @javafx.fxml.FXML
    private TextField txtEmail;
    @javafx.fxml.FXML
    private TextField txtPassword;
    @javafx.fxml.FXML
    private TextField txtNombre;
    @javafx.fxml.FXML
    private ChoiceBox<String> tipoUsuario;

    public void initialize() {
        // Inicializar el ChoiceBox con las opciones
        tipoUsuario.getItems().addAll("Administrador", "Ciudadano", "Guardia Forestal");
    }

    // Registrar usuario
    public void registrarUsuario() {
        boolean valido = true;

        // Verificar que todos los campos estén llenos
        if (txtNombre.getText().isEmpty() || txtEmail.getText().isEmpty() || txtPassword.getText().isEmpty() || tipoUsuario.getValue() == null) {
            System.out.println("Todos los campos son obligatorios.");
            valido = false;
        }

        if (valido) {
            // Obtener los datos
            String nombre = txtNombre.getText();
            String email = txtEmail.getText();
            String password = txtPassword.getText();
            String tipo = tipoUsuario.getValue();

            // Crear objeto para JSON
            JSONObject usuario = new JSONObject();

            // Armar formato JSON
            usuario.put("nombre", nombre);
            usuario.put("email", email);
            usuario.put("password", password);
            usuario.put("tipo", tipo);

            // Leer archivo existente y agregar el nuevo usuario
            try (BufferedReader reader = new BufferedReader(new FileReader("usuarios.json"))) {
                StringBuilder jsonContent = new StringBuilder();
                String linea;
                while ((linea = reader.readLine()) != null) {
                    jsonContent.append(linea);
                }

                JSONArray usuariosArray;

                // Si el archivo ya tiene contenido, se convierte a JSONArray
                if (jsonContent.length() > 0) {
                    usuariosArray = new JSONArray(jsonContent.toString());
                } else {
                    // Si está vacío, creamos un nuevo JSONArray
                    usuariosArray = new JSONArray();
                }

                // Agregar el nuevo usuario al arreglo
                usuariosArray.put(usuario);

                // Guardar el arreglo actualizado de usuarios en el archivo
                try (FileWriter file = new FileWriter("usuarios.json")) {
                    file.write(usuariosArray.toString(4)); // Sangría para que se escriba formateado
                    System.out.println("Usuario registrado con éxito.");
                    redireccionar();
                }
            } catch (IOException e) {
                System.err.println("Error al guardar el usuario: " + e.getMessage());
            }
        }
    }

    public void redireccionar() {
        try {
            // Cargar el archivo FXML correspondiente
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Mockups/IniciarSesion.fxml"));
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
