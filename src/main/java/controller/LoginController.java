package controller;


import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import model.LinkedList;
import model.Usuario;
import javafx.stage.Stage;
import javafx.scene.control.TextField;
import java.util.List;
import java.io.IOException;


public class LoginController {
    // Declaración de variables de instancia
    @FXML
    private TextField txtEmail;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private Label lblError;
    @FXML
    private AnchorPane rootPane;
    @FXML
    private Button btnIniciarSesion;
    @FXML
    private Button btnRegistrarse;
    @FXML
    private VBox contenedorCentro;
    @FXML
    private Label lblTitulo;
    @FXML
    private Label lblSlogan;
    @FXML
    private Label lblInicioSesion;
    @FXML
    private ImageView imgUsuario;


    public void initialize() {
        // Ajuste inicial
        Platform.runLater(() -> adjustLayout(rootPane.getWidth(), rootPane.getHeight()));
        rootPane.widthProperty().addListener((obs, oldVal, newVal) -> adjustLayout(newVal.doubleValue(), rootPane.getHeight()));
        rootPane.heightProperty().addListener((obs, oldVal, newVal) -> adjustLayout(rootPane.getWidth(), newVal.doubleValue()));

        // Ajuste inicial basado en el tamaño de la ventana
        adjustLayout(rootPane.getWidth(), rootPane.getHeight());
    }

    private void adjustLayout(double width, double height) {
        double contenedorWidth = width * 0.4;
        double contenedorHeight = height * 0.5;

        AnchorPane.setTopAnchor(lblTitulo, height * 0.05);
        AnchorPane.setTopAnchor(lblSlogan, height * 0.15);

        lblTitulo.setLayoutX((width - lblTitulo.getWidth()) / 2);
        lblSlogan.setLayoutX((width - lblSlogan.getWidth()) / 2);

        contenedorCentro.setPrefWidth(contenedorWidth);
        contenedorCentro.setPrefHeight(contenedorHeight);

        contenedorCentro.setLayoutX((width - contenedorWidth) / 2);
        contenedorCentro.setLayoutY((height - contenedorHeight) / 2);

        double elementWidth = contenedorWidth * 0.8;

        txtEmail.setPrefWidth(elementWidth);
        txtPassword.setPrefWidth(elementWidth);
        lblInicioSesion.setPrefWidth(elementWidth);
        btnIniciarSesion.setPrefWidth(elementWidth);
        btnRegistrarse.setPrefWidth(elementWidth);

        lblError.setPrefWidth(elementWidth);
        lblError.setLayoutX((width - lblError.getWidth()) / 2);
        lblError.setLayoutY(contenedorCentro.getLayoutY() + contenedorHeight * 0.7);

        ImageView backgroundImage = (ImageView) rootPane.lookup("#backgroundImage");
        if (backgroundImage != null) {
            backgroundImage.setFitWidth(width);
            backgroundImage.setFitHeight(height);
        }

        ImageView logoImage = (ImageView) rootPane.lookup("#logoImage");
        logoImage.fitWidthProperty().bind(rootPane.widthProperty().multiply(0.08)); // 8% del ancho de la ventana
        logoImage.fitHeightProperty().bind(logoImage.fitWidthProperty()); // Mantener proporción

    }


    public void iniciarSesion() {
        try {
            // Leer los usuarios desde el archivo JSON en una lista enlazada
            LinkedList<Usuario> usuarios = GSONController.leerArchivoEnlazado("usuarios.json", Usuario.class);

            // Validar credenciales
            boolean valido = false;
            String emailIngresado = txtEmail.getText().trim();
            String passwordIngresada = txtPassword.getText().trim();

            // Recorrer la lista enlazada de usuarios
            model.Node<Usuario> currentNode = usuarios.getFirst();  // Inicia desde el primer nodo
            while (currentNode != null) {
                Usuario u = currentNode.getData();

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

                // Avanzar al siguiente nodo en la lista enlazada
                currentNode = currentNode.getNext();
            }

            if (!valido) {
                lblError.setText("Credenciales incorrectas. Verifica tu email y contraseña.");
                lblError.setVisible(true);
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

