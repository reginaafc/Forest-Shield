package controller;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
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
    private VBox vboxEditarUsuario; // Rectángulo de "Editar usuario"
    @FXML
    private Button btnBack; // Botón de retroceso
    @FXML
    private Button btnGuardarUsuario;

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
    private void handleCrearUsuario() {
        if (!validarCampos()) {
            return;
        }

        // Obtener el ID de la zona seleccionada
        String nombreZona = txtUbicacion.getValue();
        int idZona = ZonaDAO.obtenerIdZonaPorNombre(nombreZona);

        if (idZona == -1) {
            System.err.println("Error: No se encontró la zona seleccionada.");
            return;
        }

        // Crear usuario sin ID (se auto-generará en la BD)
        Usuario nuevoUsuario = new Usuario(
                0, // ID auto-generado
                txtNombreUsuario.getText(),
                menuTipoUsuario.getText(),
                txtEmailUsuario.getText(),
                txtPasswordUsuario.getText()
        );

        // Guardar en la base de datos y asignar zona
        UsuarioDAO.insertarUsuario(nuevoUsuario, idZona);

        // Limpiar campos y recargar la lista de usuarios
        limpiarCampos();
        cargarUsuarios();
    }


    // Obtener ID de zona desde la UI
    private int obtenerIdZonaDesdeUI(String nombreZona) {
        return ZonaDAO.obtenerIdZonaPorNombre(nombreZona);
    }


    private void cargarUsuarios() {
        List<Usuario> usuarios = UsuarioDAO.obtenerUsuarios();

        // Obtener la zona del usuario logueado
        Usuario usuarioLogueado = SesionController.getUsuarioLogueado();
        int idZonaUsuarioLogueado = usuarioLogueado.getIdZona();

        // Filtrar usuarios por la misma zona
        if (!usuarioLogueado.getNombre().equals("1")) {
            usuarios.removeIf(usuario -> usuario.getIdZona() != idZonaUsuarioLogueado);
        }

        // Limpiar la vista antes de cargar los usuarios
        vboxUsuarios.getChildren().clear();

        for (Usuario usuario : usuarios) {
            HBox hbox = crearUsuarioHBox(usuario);
            vboxUsuarios.getChildren().add(hbox);
        }
    }


    // Método para cargar las zonas en el ComboBox
    private void cargarZonas() {
        List<String> zonas = ZonaDAO.obtenerNombresDeZonas();
        txtUbicacion.getItems().clear();
        txtUbicacion.getItems().addAll(zonas);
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
                eliminarUsuario(usuario);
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

        // Obtener el nombre de la zona a partir del ID
        String nombreZona = ZonaDAO.obtenerNombreZonaPorId(usuario.getIdZona());
        txtUbicacion.setValue(nombreZona);

        btnCrearUsuario.setText("Guardar");
        lblCrearUsuario.setText("Editar usuario");
        btnCrearUsuario.setOnAction(event -> {
            guardarCambiosUsuario(usuario);
        });
        // MUESTRA el botón "Back" porque ahora estamos en modo edición
        btnBack.setVisible(true);
    }



    private void guardarCambiosUsuario(Usuario usuario) {
        if (!validarCampos()) {
            return;
        }

        // Obtener la nueva zona seleccionada
        int idZona = obtenerIdZonaDesdeUI(txtUbicacion.getValue());

        // Actualizar usuario en la BD
        usuario.setNombre(txtNombreUsuario.getText());
        usuario.setEmail(txtEmailUsuario.getText());
        usuario.setPassword(txtPasswordUsuario.getText());
        usuario.setRol(menuTipoUsuario.getText());

        UsuarioDAO.actualizarUsuario(usuario, idZona);

        // Limpiar y recargar
        cargarUsuarios();
        limpiarCampos();
    }


    private void eliminarUsuario(Usuario usuario) {
        UsuarioDAO.eliminarUsuario(usuario.getId());
        cargarUsuarios();
    }

    @FXML
    private void volver(MouseEvent event) {
        // 🔥 Asegurar que el botón Back se oculte al volver al estado inicial
        btnBack.setVisible(false);

        // Cambia el título a "Crear nuevo usuario"
        lblCrearUsuario.setText("Crear nuevo usuario");

        // Limpia los campos del formulario
        txtNombreUsuario.clear();
        txtEmailUsuario.clear();
        txtPasswordUsuario.clear();
        menuTipoUsuario.setText("Tipo de usuario");
        txtUbicacion.getSelectionModel().clearSelection();
        txtUbicacion.setPromptText("Provincia");

        // Cambia el botón de "Guardar" a "Crear"
        btnGuardarUsuario.setText("Crear");
        btnGuardarUsuario.setOnAction(evento -> handleCrearUsuario()); // Restablece la función original
    }


    private void cargarUsuarios() {
        List<Usuario> usuarios = UsuarioDAO.obtenerUsuarios();

        // Obtener la zona del usuario logueado
        Usuario usuarioLogueado = SesionController.getUsuarioLogueado();
        int idZonaUsuarioLogueado = usuarioLogueado.getIdZona();

        // Filtrar usuarios por la misma zona
        if (!usuarioLogueado.getNombre().equals("1")) {
            usuarios.removeIf(usuario -> usuario.getIdZona() != idZonaUsuarioLogueado);
        }

        // Limpiar la vista antes de cargar los usuarios
        vboxUsuarios.getChildren().clear();

        for (Usuario usuario : usuarios) {
            HBox hbox = crearUsuarioHBox(usuario);
            vboxUsuarios.getChildren().add(hbox);
        }
    }


    // Método para cargar las zonas en el ComboBox
    private void cargarZonas() {
        List<String> zonas = ZonaDAO.obtenerNombresDeZonas();
        txtUbicacion.getItems().clear();
        txtUbicacion.getItems().addAll(zonas);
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
                eliminarUsuario(usuario);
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

        // Obtener el nombre de la zona a partir del ID
        String nombreZona = ZonaDAO.obtenerNombreZonaPorId(usuario.getIdZona());
        txtUbicacion.setValue(nombreZona);

        btnCrearUsuario.setText("Guardar");
        lblCrearUsuario.setText("Editar usuario");
        btnCrearUsuario.setOnAction(event -> {
            guardarCambiosUsuario(usuario);
        });
    }



    private void guardarCambiosUsuario(Usuario usuario) {
        if (!validarCampos()) {
            return;
        }

        // Obtener la nueva zona seleccionada
        int idZona = obtenerIdZonaDesdeUI(txtUbicacion.getValue());

        // Actualizar usuario en la BD
        usuario.setNombre(txtNombreUsuario.getText());
        usuario.setEmail(txtEmailUsuario.getText());
        usuario.setPassword(txtPasswordUsuario.getText());
        usuario.setRol(menuTipoUsuario.getText());

        UsuarioDAO.actualizarUsuario(usuario, idZona);

        // Limpiar y recargar
        cargarUsuarios();
        limpiarCampos();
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
            handleCrearUsuario();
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
    @FXML
    private ImageView imvwBack;


    private void eliminarUsuario(Usuario usuario) {
        UsuarioDAO.eliminarUsuario(usuario.getId());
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
            handleCrearUsuario();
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