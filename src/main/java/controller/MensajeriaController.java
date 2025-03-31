package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import model.Mensaje;
import model.Usuario;


import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

public class MensajeriaController {


    @FXML
    private Label labelMensaje;

    @FXML
    private VBox vBoxMensajes;  // Contenedor de mensajes en la UI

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
    private TextArea textAreaMensaje;

    @FXML
    private Rectangle recTopRecents, recTopDm, recBackDm;

    private Usuario usuarioLogueado;
    private Usuario usuarioSeleccionado;
    private List<Usuario> cacheUsuarios = new ArrayList<>();

    private Timeline refrescoMensajes;
    private int ultimoTamañoMensajes = 0;



    @FXML
    public void initialize() throws IOException {
        // Obtener el usuario logueado
        usuarioLogueado = SesionController.getUsuarioLogueado();

        // Obtener el idZona del usuario logueado
        int idZonaLogueado = usuarioLogueado.getIdZona();
        String ubicacionLogueado = ZonaDAO.obtenerNombreZonaPorId(idZonaLogueado);


        // Carga de usuarios en segundo plano
        new Thread(() -> {
            cacheUsuarios = UsuarioDAO.obtenerUsuarios(); // Cargar en caché

            List<Usuario> usuariosFiltrados = cacheUsuarios.stream()
                    .filter(usuario -> !usuario.getEmail().equals(usuarioLogueado.getEmail())) // No incluir al logueado
                    .filter(usuario -> usuario.getRol().equals("GUARDIA") || usuario.getRol().equals("ADMIN"))
                    .filter(usuario -> usuario.getNombre().equals("1") ||
                            ZonaDAO.obtenerNombreZonaPorId(usuario.getIdZona()).equals(ubicacionLogueado))
                    .toList();

            Platform.runLater(() -> mostrarUsuarios(usuariosFiltrados));
        }).start();

        Platform.runLater(() -> adjustLayout(rootPane.getWidth(), rootPane.getHeight()));
        rootPane.widthProperty().addListener((obs, oldVal, newVal) -> adjustLayout(newVal.doubleValue(), rootPane.getHeight()));
        rootPane.heightProperty().addListener((obs, oldVal, newVal) -> adjustLayout(rootPane.getWidth(), newVal.doubleValue()));

        // Ajuste inicial basado en el tamaño de la ventana
        adjustLayout(rootPane.getWidth(), rootPane.getHeight());
        iniciarRefrescoAutomático();


    }

    private void iniciarRefrescoAutomático() {
        refrescoMensajes = new Timeline(
                new KeyFrame(Duration.seconds(2), event -> {
                    if (usuarioSeleccionado != null) {
                        new Thread(() -> {
                            List<Mensaje> mensajes = MensajeDAO.getHistorialMensajes(usuarioLogueado.getId(), usuarioSeleccionado.getId());
                            if (mensajes.size() > ultimoTamañoMensajes) {
                                List<Mensaje> nuevos = mensajes.subList(ultimoTamañoMensajes, mensajes.size());
                                ultimoTamañoMensajes = mensajes.size();
                                Platform.runLater(() -> {
                                    for (Mensaje m : nuevos) {
                                        agregarMensajeUI(m);
                                    }
                                });
                            }
                        }).start();
                    }
                })
        );
        refrescoMensajes.setCycleCount(Timeline.INDEFINITE);
        refrescoMensajes.play();
    }


    private void mostrarUsuarios(List<Usuario> usuarios) {
        vBox.getChildren().clear();
        for (Usuario usuario : usuarios) {
            Button btnUsuario = new Button(usuario.getNombre() + " (" + usuario.getRol() + ")");
            btnUsuario.setPrefWidth(600);
            btnUsuario.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            btnUsuario.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #000000;");

            ImageView icono = new ImageView(new Image(getClass().getResourceAsStream("/Images/user.png")));
            icono.setFitHeight(25);
            icono.setFitWidth(37);
            btnUsuario.setGraphic(icono);
            btnUsuario.setOnMouseClicked(event -> cargarConversacion(usuario));

            vBox.getChildren().add(btnUsuario);
        }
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
        //recBackDm.setWidth(boxDcha.getPrefWidth());
        //recBackDm.setHeight(boxDcha.getPrefHeight() - 70);
    }

    public void navegar(MouseEvent event) {
        PantallasController pc = new PantallasController();
        Stage stage = (Stage)this.imvwBack.getScene().getWindow();
        pc.regresar(stage);
    }


    public void cargarConversacion(Usuario usuario) {
        this.usuarioSeleccionado = usuario;
        nombreChat.setText(usuario.getNombre());
        vBoxMensajes.getChildren().clear();

        new Thread(() -> {
            List<Mensaje> mensajes = MensajeDAO.getHistorialMensajes(usuarioLogueado.getId(), usuario.getId());
            ultimoTamañoMensajes = mensajes.size();
            Platform.runLater(() -> {
                for (Mensaje mensaje : mensajes) {
                    agregarMensajeUI(mensaje);
                }
            });
        }).start();
    }

    public void cargarMensajesEnSegundoPlano(int idUsuario1, int idUsuario2) {
        new Thread(() -> {
            List<Mensaje> mensajes = MensajeDAO.getHistorialMensajes(idUsuario1, idUsuario2);
            Platform.runLater(() -> mostrarMensajes(mensajes));
        }).start();
    }


    private void mostrarMensajes(List<Mensaje> mensajes) {
        vBoxMensajes.getChildren().clear();
        for (Mensaje mensaje : mensajes) {
            Label mensajeLabel = new Label(mensaje.getContenido());
            mensajeLabel.setStyle("-fx-background-color: #FFFDFD66; -fx-padding: 5px;");
            mensajeLabel.setWrapText(true);
            vBoxMensajes.getChildren().add(mensajeLabel);
        }
    }

    private void agregarMensajeUI(Mensaje mensaje) {
        HBox contenedorMensaje = new HBox();
        Text mensajeTexto = new Text((mensaje.getRemitente() == usuarioLogueado.getId() ? "Tú: " : usuarioSeleccionado.getNombre() + ": ") + mensaje.getContenido());
        contenedorMensaje.getChildren().add(mensajeTexto);
        contenedorMensaje.setStyle("-fx-background-color: " + (mensaje.getRemitente() == usuarioLogueado.getId() ? "#DFF0D8" : "#F2F2F2") + "; padding: 5px; margin: 5px; border-radius: 8px;");
        vBoxMensajes.getChildren().add(contenedorMensaje);
    }

    @FXML
    private void handleEnviarMensaje() {
        if (usuarioSeleccionado != null && !textAreaMensaje.getText().trim().isEmpty()) {
            String contenido = textAreaMensaje.getText().trim();
            textAreaMensaje.clear(); // Limpiar de inmediato para mejorar la experiencia de usuario

            Mensaje mensaje = new Mensaje(0, usuarioLogueado.getId(), usuarioSeleccionado.getId(), contenido, LocalDateTime.now());
            agregarMensajeUI(mensaje); // Agregar el mensaje de inmediato a la UI

            new Thread(() -> {
                MensajeDAO.insertMensaje(mensaje);
                Platform.runLater(() -> {
                    ultimoTamañoMensajes++; // Solo si se guarda bien
                });
            }).start();

        }
    }


}
