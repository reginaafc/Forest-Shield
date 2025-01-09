package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import model.Usuario;

import java.io.IOException;
import java.util.List;

public class MensajeriaController {

    @FXML
    private Button btnEnviarMensaje;

    @FXML
    private ImageView imvwBack;

    @FXML
    private ScrollPane scrollPane;  // El ScrollPane de botones

    @FXML
    private VBox vBox;  // El VBox para botones

    @FXML
    private Text nombreChat;  // El VBox para botones

    @FXML
    private AnchorPane rootPane;


    @FXML
    public void initialize() throws IOException {
        // Cargar la lista de usuarios desde el archivo JSON
        List<Usuario> usuarios = GSONController.leerArchivo("usuarios.json", Usuario.class);


        // Agregar sólo si tienen pantalla de Mensajería (Admin y guardia) y no es el usuario logueado
        for (Usuario usuario : usuarios) {
            if ((usuario.getRol().equals("Guardia Forestal") || usuario.getRol().equals("Administrador")) && !usuario.getEmail().equals(SesionController.getUsuarioLogueado().getNombre())) {
                // Crear un botón para cada usuario
                Button btnUsuario = new Button(usuario.getNombre());

                // Formato de botones
                btnUsuario.setPrefWidth(196.0);
                btnUsuario.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                btnUsuario.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #000000; -fx-effect: null;");

                // Cargar chat al elegir usuario
                btnUsuario.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
                    // Cargar la conversación con el usuario
                    cargarConversacion(usuario.getNombre());
                });

                // Asignar el icono de usuario al botón
                ImageView icono = new ImageView(new Image(getClass().getResourceAsStream("/Images/user.png")));
                icono.setFitHeight(25);
                icono.setFitWidth(37);

                // Establecer el icono y el texto en el botón
                btnUsuario.setGraphic(icono);

                // Agregar el botón al VBox (que está dentro del ScrollPane)
                vBox.getChildren().add(btnUsuario);
            }
        }

        // Ajuste inicial
        Platform.runLater(() -> adjustLayout(rootPane.getWidth(), rootPane.getHeight()));
        rootPane.widthProperty().addListener((obs, oldVal, newVal) -> adjustLayout(newVal.doubleValue(), rootPane.getHeight()));
        rootPane.heightProperty().addListener((obs, oldVal, newVal) -> adjustLayout(rootPane.getWidth(), newVal.doubleValue()));

        // Ajuste inicial basado en el tamaño de la ventana
        adjustLayout(rootPane.getWidth(), rootPane.getHeight());


    }

    private void adjustLayout(double width, double height) {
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

    @FXML
    private void handleEnviarMensaje() {
        // Método a implementar
    }

    private void cargarConversacion(String nombre) {
        // Cambiar el nombre del botón
        nombreChat.setText(nombre);
    }

    public void navegar(MouseEvent event) {
        PantallasController pc = new PantallasController();
        Stage stage = (Stage)this.imvwBack.getScene().getWindow();
        pc.regresar(stage);
    }
}
