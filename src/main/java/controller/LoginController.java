package controller;


import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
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
    private TextField txtPassword;
    @FXML
    private Label lblError;
    @FXML
    private AnchorPane rootPane;
    @FXML
    private Button btnIniciarSesion;
    @FXML
    private Button btnRegistrarse;
    @FXML
    private AnchorPane contenedorCentro;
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
        // Calcula el tamaño dinámico del contenedor central
        double contenedorWidth = width * 0.4;  // Contenedor ocupa 40% del ancho de la ventana
        double contenedorHeight = height * 0.5; // Contenedor ocupa 50% del alto de la ventana

        // Centra el título y el slogan fuera del contenedor central
        AnchorPane.setTopAnchor(lblTitulo, height * 0.05); // Ubica el título en la parte superior de la ventana
        AnchorPane.setTopAnchor(lblSlogan, height * 0.2); // Coloca el slogan un poco debajo del título

        // Centra horizontalmente el título y el slogan
        lblTitulo.setLayoutX((width - lblTitulo.getWidth()) / 2);
        lblSlogan.setLayoutX((width - lblSlogan.getWidth()) / 2);

        // Ajusta el tamaño del contenedor
        contenedorCentro.setPrefWidth(contenedorWidth);
        contenedorCentro.setPrefHeight(contenedorHeight);

        // Centra dinámicamente el contenedor
        contenedorCentro.setLayoutX((width - contenedorWidth) / 2);
        contenedorCentro.setLayoutY((height - contenedorHeight) / 2);

        // Ajusta dinámicamente el tamaño de los elementos internos
        double elementWidth = contenedorWidth * 0.8; // Elementos internos ocupan 80% del ancho del contenedor
        double elementHeight = contenedorHeight * 0.15; // Elementos internos ocupan 15% del alto del contenedor

        txtEmail.setPrefWidth(elementWidth);
        txtPassword.setPrefWidth(elementWidth);
        txtEmail.setPrefHeight(elementHeight);
        txtPassword.setPrefHeight(elementHeight);
        lblInicioSesion.setPrefWidth(elementWidth);
        lblInicioSesion.setPrefHeight(elementHeight);
        imgUsuario.setFitWidth(elementWidth);

        btnIniciarSesion.setPrefWidth(elementWidth);
        btnRegistrarse.setPrefWidth(elementWidth);

        // Centra los elementos internamente en el contenedor
        AnchorPane.setTopAnchor(lblInicioSesion, contenedorHeight * 0.05);
        AnchorPane.setTopAnchor(imgUsuario, contenedorHeight * 0.2);
        AnchorPane.setTopAnchor(txtEmail, contenedorHeight * 0.4);
        AnchorPane.setTopAnchor(txtPassword, contenedorHeight * 0.6);
        AnchorPane.setBottomAnchor(btnIniciarSesion, contenedorHeight * 0.3);
        AnchorPane.setBottomAnchor(btnRegistrarse, contenedorHeight * 0.1);

        // Centra los botones (Iniciar sesión y Registrarse)
        AnchorPane.setLeftAnchor(btnIniciarSesion, (contenedorWidth - btnIniciarSesion.getPrefWidth()) / 2);
        AnchorPane.setLeftAnchor(btnRegistrarse, (contenedorWidth - btnRegistrarse.getPrefWidth()) / 2);

        AnchorPane.setLeftAnchor(lblInicioSesion, ((contenedorWidth - lblInicioSesion.getWidth())/2));
        AnchorPane.setLeftAnchor(imgUsuario, (contenedorWidth * 0.4));

        // Ajusta el texto de error si es visible
        lblError.setLayoutX((contenedorWidth - lblError.getWidth()) / 2);
        lblError.setLayoutY(contenedorCentro.getLayoutY() + contenedorHeight * 0.7);

        // Ajusta la imagen de fondo para cubrir toda la ventana
        ImageView backgroundImage = (ImageView) rootPane.lookup("#backgroundImage");
        if (backgroundImage != null) {
            backgroundImage.setFitWidth(width);
            backgroundImage.setFitHeight(height);
        }

        // Ajusta el logo en la esquina inferior derecha
        ImageView logoImage = (ImageView) rootPane.lookup("#logoImage");
        if (logoImage != null) {
            logoImage.setLayoutX(width - logoImage.getFitWidth() - 10); // 10px de margen
            logoImage.setLayoutY(height - logoImage.getFitHeight() - 10); // 10px de margen
        }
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
            Node<Usuario> currentNode = usuarios.first;  // Inicia desde el primer nodo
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

