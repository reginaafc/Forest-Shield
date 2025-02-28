package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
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
import model.UsuarioDAO;
import model.ZonaDAO;

import java.io.IOException;
import java.util.List;

public class MensajeriaController {

    @FXML
    private Button btnEnviarMensaje;

    @FXML
    private ImageView imvwBack;

    @FXML
    private ScrollPane recBackRecents;  // El ScrollPane de botones

    @FXML
    private VBox vBox;  // El VBox para botones

    @FXML
    private Text nombreChat;  // El VBox para botones

    @FXML
    private AnchorPane rootPane;

    @FXML
    private VBox boxDcha;

    @FXML
    private VBox boxIzq;

    @FXML
    private Rectangle recTopRecents, recTopDm, recBackDm;


    @FXML
    public void initialize() throws IOException {
        // Obtener el usuario logueado
        Usuario usuarioLogueado = SesionController.getUsuarioLogueado();

        // Obtener el idZona del usuario logueado
        int idZonaLogueado = usuarioLogueado.getIdZona();
        String ubicacionLogueado = ZonaDAO.obtenerNombreZonaPorId(idZonaLogueado);

        // Cargar la lista de usuarios desde la base de datos
        List<Usuario> usuarios = UsuarioDAO.obtenerUsuarios();

        // Agregar sólo si tienen pantalla de Mensajería (Admin y guardia) y no es el usuario logueado
        for (Usuario usuario : usuarios) {
            int idZonaUsuario = usuario.getIdZona();
            String ubicacionUsuario = ZonaDAO.obtenerNombreZonaPorId(idZonaUsuario);

            boolean esAdminPremium = usuario.getNombre().equals("1"); // Es el admin general, tiene acceso a todo
            boolean mismaProvincia = ubicacionUsuario.equals(ubicacionLogueado);
            boolean esAdminOGuardia = usuario.getRol().equals("Guardia Forestal") || usuario.getRol().equals("Administrador");
            boolean esDiferenteUsuario = !usuario.getEmail().equals(usuarioLogueado.getEmail());

            // Determinar si se debe agregar el usuario
            if ((esAdminPremium || mismaProvincia) && esAdminOGuardia && esDiferenteUsuario) {
                // Crear un botón para cada usuario
                Button btnUsuario = new Button(usuario.getNombre() + " (" + usuario.getRol() + ")");

                // Formato de botones
                btnUsuario.setPrefWidth(600);
                btnUsuario.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                btnUsuario.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #000000; -fx-effect: null;");

                // Cargar chat al elegir usuario
                btnUsuario.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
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


        // Asegurar que boxIzq y boxDcha se distribuyan equitativamente
        boxIzq.setPrefWidth(width / 2 - 30); // Espacio para margen
        boxDcha.setPrefWidth(width / 2 - 30);

        double vBoxHeight = height - 70;
        boxIzq.setPrefHeight(vBoxHeight); // Ajusta altura dinámica
        boxDcha.setPrefHeight(vBoxHeight);

        // Centrar dinámicamente
        AnchorPane.setLeftAnchor(boxIzq, 20.0);
        AnchorPane.setRightAnchor(boxDcha, 20.0);

        // Ajustar dinámicamente las posiciones
        AnchorPane.setTopAnchor(boxIzq, 50.0);
        AnchorPane.setBottomAnchor(boxIzq, 20.0);

        AnchorPane.setTopAnchor(boxDcha, 50.0);
        AnchorPane.setBottomAnchor(boxDcha, 20.0);

        // Ajustar la posición de recTopRecents y recTopDm
        recTopRecents.setWidth(boxIzq.getPrefWidth());
        recTopDm.setWidth(boxDcha.getPrefWidth());
        recBackDm.setWidth(boxDcha.getPrefWidth());
        recBackDm.setHeight(boxDcha.getPrefHeight() - 70);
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
