package controller;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Usuario;

import java.io.IOException;
import java.util.List;

public class GestionarUsuarioController {
    @FXML
    private AnchorPane rootPane;
    @FXML
    private ImageView imvwDatosUsuario, backgroundImage, logoImage;
    @FXML
    private MenuButton menuTipoUsuario;
    @FXML
    private TextField txtNombreUsuario, txtEmailUsuario, txtPasswordUsuario;
    @FXML
    private Button btnCrearUsuario;
    @FXML
    private Label lblDatosUsuario, lblCrearUsuario;
    @FXML
    private VBox vboxUsuarios;
    @FXML
    private ScrollPane scrollPaneUsuarios;
    @FXML
    private VBox topBar, sideBar;
    @FXML
    private ComboBox<String> txtUbicacion;

    private final GSONController gsonController = new GSONController();

    public void initialize() throws IOException {
        lblDatosUsuario.setText(SesionController.getUsuarioLogueado().getRol() + ": " + SesionController.getUsuarioLogueado().getNombre()); // Cambiar por el nombre del usuario logueado
        Platform.runLater(() -> adjustLayout(rootPane.getWidth(), rootPane.getHeight()));
        rootPane.widthProperty().addListener((obs, oldVal, newVal) -> adjustLayout(newVal.doubleValue(), rootPane.getHeight()));
        rootPane.heightProperty().addListener((obs, oldVal, newVal) -> adjustLayout(rootPane.getWidth(), newVal.doubleValue()));
        adjustLayout(rootPane.getWidth(), rootPane.getHeight());
        cargarUsuarios();
        Platform.runLater(() -> txtNombreUsuario.getParent().requestFocus());
        // Ajusta dinámicamente la altura y el ancho de la barra top-barra
        topBar.prefHeightProperty().bind(rootPane.heightProperty().multiply(0.1)); // 10% de la altura
        topBar.prefWidthProperty().bind(rootPane.widthProperty()); // 100% del ancho
        // Ajusta dinámicamente el ancho y la altura de la barra lateral
        sideBar.prefWidthProperty().bind(rootPane.widthProperty().multiply(0.07)); // 20% del ancho
        sideBar.prefHeightProperty().bind(rootPane.heightProperty()); // 100% de la altura
        txtUbicacion.setPromptText("Provincia");
    }

    @FXML
    private void handleCrearUsuario() throws IOException {
        if (!validarCampos()) {
            return;
        }
        Usuario nuevoUsuario = new Usuario(txtNombreUsuario.getText(), menuTipoUsuario.getText(), txtEmailUsuario.getText(), txtPasswordUsuario.getText(), txtUbicacion.getValue().toString());
        List<Usuario> usuarios = gsonController.leerArchivo("usuarios.json", Usuario.class);
        usuarios.add(nuevoUsuario);
        gsonController.escribirArchivo("usuarios.json", usuarios);

        limpiarCampos();
        cargarUsuarios();
    }

    private void cargarUsuarios() throws IOException {
        List<Usuario> usuarios = gsonController.leerArchivo("usuarios.json", Usuario.class);
        String ubicacion = SesionController.getUsuarioLogueado().getUbicacion();

        Usuario usuarioLogueado = SesionController.getUsuarioLogueado();
        if (!usuarioLogueado.getNombre().equals("1")) {
            usuarios.removeIf(usuario -> !usuario.getUbicacion().equals(ubicacion));
        }

        vboxUsuarios.getChildren().clear();

        for (Usuario usuario : usuarios) {
            HBox hbox = crearUsuarioHBox(usuario);
            vboxUsuarios.getChildren().add(hbox);
        }
    }

    private HBox crearUsuarioHBox(Usuario usuario) {
        TextField usuarioTextField = new TextField(usuario.getNombre());
        usuarioTextField.setPromptText(usuario.getNombre());
        usuarioTextField.setStyle("-fx-background-radius: 30; -fx-background-color: #FFFDFD66;");
        usuarioTextField.setEditable(false);

        HBox hbox = new HBox(10);
        if (usuario.getNombre().equals("1")) {
            hbox.getChildren().addAll(usuarioTextField);
        } else {
            ImageView editarImageView = crearImageView("/Images/editar.png", event -> editarUsuario(usuario));
            ImageView eliminarImageView = crearImageView("/Images/eliminar.png", event -> {
                try {
                    eliminarUsuario(usuario);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
            hbox.getChildren().addAll(usuarioTextField, editarImageView, eliminarImageView);
        }

        return hbox;
    }

    private ImageView crearImageView(String imagePath, EventHandler<MouseEvent> eventHandler) {
        ImageView imageView = new ImageView(new Image(getClass().getResourceAsStream(imagePath)));
        imageView.setFitHeight(27);
        imageView.setFitWidth(24);
        imageView.setPickOnBounds(true);
        imageView.setOnMouseClicked(eventHandler);
        return imageView;
    }

    private void editarUsuario(Usuario usuario) {
        txtNombreUsuario.setText(usuario.getNombre());
        txtEmailUsuario.setText(usuario.getEmail());
        txtPasswordUsuario.setText(usuario.getPassword());
        menuTipoUsuario.setText(usuario.getRol());
        txtUbicacion.setValue(usuario.getUbicacion());

        btnCrearUsuario.setText("Guardar");
        lblCrearUsuario.setText("Editar usuario");
        btnCrearUsuario.setOnAction(event -> {
            try {
                guardarCambiosUsuario(usuario);
            } catch (IOException e) {
                mostrarAlerta("Error al guardar los cambios: " + e.getMessage());
            }
        });
    }

    private void guardarCambiosUsuario(Usuario usuario) throws IOException {
        List<Usuario> usuarios = gsonController.leerArchivo("usuarios.json", Usuario.class);

        for (Usuario u : usuarios) {
            if (u.getNombre().equals(usuario.getNombre())) {
                u.setNombre(txtNombreUsuario.getText());
                u.setEmail(txtEmailUsuario.getText());
                u.setPassword(txtPasswordUsuario.getText());
                u.setRol(menuTipoUsuario.getText());
                u.setUbicacion(txtUbicacion.getValue().toString());
                break;
            }
        }

        gsonController.escribirArchivo("usuarios.json", usuarios);
        cargarUsuarios();
        limpiarCampos();
    }

    private void eliminarUsuario(Usuario usuario) throws IOException {
        List<Usuario> usuarios = gsonController.leerArchivo("usuarios.json", Usuario.class);
        usuarios.removeIf(u -> u.getNombre().equals(usuario.getNombre()));
        gsonController.escribirArchivo("usuarios.json", usuarios);
        cargarUsuarios();
    }

    private boolean validarCampos() {
        if (txtNombreUsuario.getText().trim().isEmpty()) {
            mostrarAlerta("Error: El campo Nombre está vacío.");
            txtNombreUsuario.requestFocus();
            return false;
        }
        if (txtPasswordUsuario.getText().trim().isEmpty()) {
            mostrarAlerta("Error: El campo Contraseña está vacío.");
            txtPasswordUsuario.requestFocus();
            return false;
        }
        if (menuTipoUsuario.getText().equals("Tipo de usuario")) {
            mostrarAlerta("Error: Seleccione un tipo de usuario.");
            menuTipoUsuario.requestFocus();
            return false;
        }
        if (txtEmailUsuario.getText().trim().isEmpty()) {
            mostrarAlerta("Error: El campo Email está vacío.");
            txtEmailUsuario.requestFocus();
            return false;
        }

        return true;
    }

    private void limpiarCampos() {
        txtNombreUsuario.clear();
        txtEmailUsuario.clear();
        txtPasswordUsuario.clear();
        menuTipoUsuario.setText("Tipo de usuario");
        txtUbicacion.getSelectionModel().clearSelection();
        txtUbicacion.setValue("Provincia");
        resetButtonToCreate();
    }

    private void resetButtonToCreate() {
        btnCrearUsuario.setText("Crear");
        btnCrearUsuario.setOnAction(event -> {
            try {
                handleCrearUsuario();
            } catch (IOException e) {
                mostrarAlerta("Error al crear el usuario: " + e.getMessage());
            }
        });
    }

    private void mostrarAlerta(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public void seleccionarRol(ActionEvent actionEvent) {
        MenuItem item = (MenuItem) actionEvent.getSource();
        menuTipoUsuario.setText(item.getText());
    }

    public void navegar(MouseEvent event) {
        ImageView selectedImageView = (ImageView) event.getSource();
        PantallasController pc = new PantallasController();
        String path = getPathForImageView(selectedImageView.getId());

        try {
            Stage stage = (Stage) this.imvwDatosUsuario.getScene().getWindow();
            pc.navegar(path, stage);
        } catch (IOException e) {
            System.err.println("Error al redireccionar: " + e.getMessage());
        }
    }

    private String getPathForImageView(String imageViewId) {
        switch (imageViewId) {
            case "imvwDashboardPrivilegiado":
                return "/Mockups/DashboardPrivilegiadoAdmin.fxml";
            case "imvwMensajeria":
                return "/Mockups/Mensajeria.fxml";
            case "imvwDashboard":
                return "/Mockups/DashboardAdmin.fxml";
            case "imvwDatosUsuario":
                return "/Mockups/DatosUsuario.fxml";
            case "imvwGestionarUsuario":
                return "/Mockups/GestionarUsuario.fxml";
            case "imvwGestionarSensores":
                return "/Mockups/ConfigSensores.fxml";
            default:
                return "";
        }
    }

    private void adjustLayout(double width, double height) {
        if (backgroundImage != null) {
            backgroundImage.setFitWidth(width);
            backgroundImage.setFitHeight(height);
        }

        if (logoImage != null) {
            logoImage.setLayoutX(width - logoImage.getFitWidth() - 10);
            logoImage.setLayoutY(height - logoImage.getFitHeight() - 10);
        }
    }
}