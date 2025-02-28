package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import model.Usuario;
import model.ZonaDAO;

import java.awt.event.MouseEvent;
import java.io.IOException;

public class DatosUsuarioController {

    @FXML
    private AnchorPane rootPane;

    @FXML
    private VBox contenedorCentro;

    @FXML
    private ImageView backgroundImage;

    @FXML
    private ImageView logoImage;

    @FXML
    private Label txtNombre;

    @FXML
    private Label txtEmail;

    @FXML
    private Label txtTipoUsuario, txtUbicacion;

    @FXML
    private ImageView imvwBack;

    @FXML
    private Label lblTitulo;

    @FXML
    private Label lblSlogan;

    /**
     * Inicializa el controlador.
     */
    public void initialize() {
        // Obtener el usuario logueado desde el controlador de sesión
        Usuario usuarioLogueado = SesionController.getUsuarioLogueado();

        if (usuarioLogueado != null) {
            txtNombre.setText("Nombre de usuario: " + usuarioLogueado.getNombre());
            txtEmail.setText("Email: " + usuarioLogueado.getEmail());
            txtTipoUsuario.setText("Tipo de usuario: " + usuarioLogueado.getRol());

            // Obtener la zona desde el ID
            int idZona = usuarioLogueado.getIdZona();
            String nombreZona = ZonaDAO.obtenerNombreZonaPorId(idZona);

            // Mostrar la zona (si no tiene, mostrar "Sin Zona")
            txtUbicacion.setText("Ubicación: " + nombreZona);

        } else {
            System.err.println("❌ No hay un usuario logueado en el sistema.");
        }

        // Ajuste inicial del layout
        Platform.runLater(() -> adjustLayout(rootPane.getWidth(), rootPane.getHeight()));
        rootPane.widthProperty().addListener((obs, oldVal, newVal) -> adjustLayout(newVal.doubleValue(), rootPane.getHeight()));
        rootPane.heightProperty().addListener((obs, oldVal, newVal) -> adjustLayout(rootPane.getWidth(), newVal.doubleValue()));
        Platform.runLater(() -> txtNombre.getParent().requestFocus());
    }


    private void adjustLayout(double width, double height) {
        // Ajuste del contenedor central
        double contenedorWidth = width * 0.4;
        double contenedorHeight = height * 0.5;

        contenedorCentro.setPrefWidth(contenedorWidth);
        contenedorCentro.setPrefHeight(contenedorHeight);
        contenedorCentro.setLayoutX((width - contenedorWidth) / 2);
        contenedorCentro.setLayoutY((height - contenedorHeight) / 2);

        // Ajuste del fondo
        if (backgroundImage != null) {
            backgroundImage.setFitWidth(width);
            backgroundImage.setFitHeight(height);
        }

        // Ajuste del logo
        if (logoImage != null) {
            logoImage.setLayoutX(width - logoImage.getFitWidth() - 10);
            logoImage.setLayoutY(height - logoImage.getFitHeight() - 10);
        }
    }

    public void cerrarSesion() {
        // Cambiar de pantalla
        PantallasController pc = new PantallasController();
        try {
            Stage stage = (Stage)this.imvwBack.getScene().getWindow();
            pc.navegar("/Mockups/IniciarSesion.fxml", stage);
        } catch (IOException var3) {
            IOException e = var3;
            System.err.println("Error al redireccionar: " + e.getMessage());
        }

        // Cerrar sesión
        SesionController.cerrarSesion();

    }

    public void navegar(javafx.scene.input.MouseEvent mouseEvent) {
        PantallasController pc = new PantallasController();
        Stage stage = (Stage)this.imvwBack.getScene().getWindow();
        pc.regresar(stage);
    }
}