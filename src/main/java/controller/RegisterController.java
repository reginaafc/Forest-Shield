package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Usuario;
import java.io.IOException;
import java.util.List;

public class RegisterController {
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtPassword;
    @FXML
    private TextField txtNombre;
    @FXML
    private Label lblError;
    @FXML
    private AnchorPane rootPane;
    @FXML
    private VBox contenedorCentro;
    @FXML
    private Label lblTitulo;
    @FXML
    private Label lblSlogan;
    @FXML
    private ImageView imvwBack;
    @FXML
    private Button btnRegistrarse;
    @FXML
    private ComboBox txtUbicacion;


    public void initialize() {
        // Ajuste inicial
        Platform.runLater(() -> adjustLayout(rootPane.getWidth(), rootPane.getHeight()));
        rootPane.widthProperty().addListener((obs, oldVal, newVal) -> adjustLayout(newVal.doubleValue(), rootPane.getHeight()));
        rootPane.heightProperty().addListener((obs, oldVal, newVal) -> adjustLayout(rootPane.getWidth(), newVal.doubleValue()));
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
        btnRegistrarse.setPrefWidth(elementWidth);

        txtEmail.setPrefWidth(elementWidth);
        txtPassword.setPrefWidth(elementWidth);
        txtNombre.setPrefWidth(elementWidth);
        txtPassword.setPrefWidth(elementWidth);
        txtUbicacion.setPrefWidth(elementWidth);

        lblError.setLayoutX((contenedorWidth - lblError.getWidth()) / 2);
        lblError.setLayoutY(contenedorCentro.getLayoutY() + contenedorHeight * 0.7);

        if (imvwBack != null) {
            imvwBack.setLayoutX(10);
            imvwBack.setLayoutY(10);
        }

        ImageView backgroundImage = (ImageView) rootPane.lookup("#backgroundImage");
        if (backgroundImage != null) {
            backgroundImage.setFitWidth(width);
            backgroundImage.setFitHeight(height);
        }

        ImageView logoImage = (ImageView) rootPane.lookup("#logoImage");
        logoImage.fitWidthProperty().bind(rootPane.widthProperty().multiply(0.08)); // 8% del ancho de la ventana
        logoImage.fitHeightProperty().bind(logoImage.fitWidthProperty()); // Mantener proporción
    }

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

            if (txtEmail.getText().isBlank() || txtPassword.getText().isBlank() || txtNombre.getText().isBlank() || txtUbicacion.getValue() == null) {
                lblError.setText("Los campos no pueden estar vacíos.");
                lblError.setVisible(true);
                return;
            }

            // Crear y agregar nuevo usuario
            Usuario nuevoUsuario = new Usuario(
                    txtNombre.getText(),
                    "Ciudadano",
                    txtEmail.getText(),
                    txtPassword.getText(),
                    txtUbicacion.getValue().toString()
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

    @FXML
    public void regresar() {
        try {
            PantallasController pc = new PantallasController();
            Stage stage = (Stage) rootPane.getScene().getWindow();
            pc.navegar("/Mockups/IniciarSesion.fxml", stage);
        } catch (IOException e) {
            System.err.println("Error al redireccionar: " + e.getMessage());
        }
    }
}