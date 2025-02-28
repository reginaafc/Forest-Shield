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
import model.UsuarioDAO;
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


    public void iniciarSesion() throws IOException {
        // Obtener el correo y la contraseña ingresados por el usuario
        String emailIngresado = txtEmail.getText().trim();
        String passwordIngresada = txtPassword.getText().trim();

        // Validar que los campos no estén vacíos
        if (emailIngresado.isEmpty() || passwordIngresada.isEmpty()) {
            lblError.setText("Por favor, completa todos los campos.");
            lblError.setVisible(true);
            return;
        }

        // Consultar en la base de datos si el usuario existe
        Usuario usuario = UsuarioDAO.obtenerUsuarioPorCredenciales(emailIngresado, passwordIngresada);

        if (usuario != null) {
            System.out.println("✅ Inicio de sesión exitoso. Tipo de usuario: " + usuario.getRol());

            // Guardar sesión
            SesionController.setUsuarioLogueado(usuario);

            // Determinar la pantalla a la que se debe redirigir según el rol del usuario
            String fxmlFile = determinarPantallaPorRol(usuario.getRol());

            if (!fxmlFile.isEmpty()) {
                PantallasController pc = new PantallasController();
                Stage stage = (Stage) txtEmail.getScene().getWindow();
                pc.navegar(fxmlFile, stage);
            }
        } else {
            lblError.setText("❌ Credenciales incorrectas. Verifica tu email y contraseña.");
            lblError.setVisible(true);
            System.out.println("❌ Credenciales incorrectas.");
        }
    }

    // Método auxiliar para determinar la pantalla según el rol del usuario
    private String determinarPantallaPorRol(String rol) {
        switch (rol.toUpperCase()) {  // Convertir a mayúsculas para evitar errores de comparación
            case "ADMIN":
                return "/Mockups/DashboardAdmin.fxml";
            case "CIUDADANO":
                return "/Mockups/DashboardCiudadano.fxml";
            case "GUARDIA":
                return "/Mockups/DashboardGuardia.fxml";
            default:
                return "";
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

