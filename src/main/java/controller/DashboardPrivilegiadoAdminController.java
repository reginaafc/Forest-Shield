package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import model.HistorialSensor;
import model.Usuario;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardPrivilegiadoAdminController {

    @FXML
    private ImageView imvwDatosUsuario;

    @FXML
    private AnchorPane root;

    @FXML
    private ImageView logoIcon;

    @FXML
    private Label lblDatosUsuario;

    @FXML
    private VBox topBar, rightResponsiveArea, sideBar;


    @FXML
    private VBox vboxHistorialCambios;

    /**
     * Inicializa el controlador.
     */
    public void initialize() {
        // Configurar datos del usuario logueado
        Usuario usuarioLogueado = SesionController.getUsuarioLogueado();
        lblDatosUsuario.setText(usuarioLogueado.getRol() + ": " + usuarioLogueado.getNombre());

        // Cargar historial de cambios desde la base de datos
        // Carga de historial en segundo plano
        new Thread(() -> {
            List<HistorialSensor> historial = HistorialSensorDAO.obtenerHistorialPorZona(usuarioLogueado.getIdZona());
            Platform.runLater(() -> mostrarHistorial(historial));
        }).start();

        // Ajuste inicial del layout
        Platform.runLater(() -> adjustLayout(root.getWidth(), root.getHeight()));
        Platform.runLater(() -> updateResponsiveLayoutright());
        root.widthProperty().addListener((obs, oldVal, newVal) -> adjustLayout(newVal.doubleValue(), root.getHeight()));
        root.heightProperty().addListener((obs, oldVal, newVal) -> adjustLayout(root.getWidth(), newVal.doubleValue()));

        // Ajuste inicial basado en el tamaño de la ventana
        adjustLayout(root.getWidth(), root.getHeight());

        root.widthProperty().addListener((obs, oldVal, newVal) -> {
            Platform.runLater(() -> updateResponsiveLayout());
        });
        root.heightProperty().addListener((obs, oldVal, newVal) -> {
            Platform.runLater(() -> updateResponsiveLayout());
        });

        // Ajusta dinámicamente el ancho y la altura de la barra lateral
        sideBar.prefWidthProperty().bind(root.widthProperty().multiply(0.07));
        sideBar.prefHeightProperty().bind(root.heightProperty());
        // Ajusta dinámicamente la altura y el ancho de la barra superior
        topBar.prefHeightProperty().bind(root.heightProperty().multiply(0.1));
        topBar.prefWidthProperty().bind(root.widthProperty());

        Platform.runLater(() -> logoIcon.getParent().requestFocus());
    }

    private void mostrarHistorial(List<HistorialSensor> cambiosArray) {
        vboxHistorialCambios.getChildren().clear();
        for (HistorialSensor cambio : cambiosArray) {
            Label cambioLabel = new Label(
                    "Cambio en " + cambio.getTipo() + ": " + cambio.getDato() + " el " +
                            cambio.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
            );
            cambioLabel.setStyle("-fx-background-color: #FFFDFD66; -fx-padding: 10px;");
            cambioLabel.setWrapText(true);
            vboxHistorialCambios.getChildren().add(cambioLabel);
        }
    }


    private void updateResponsiveLayout() {
        // Escuchar cambios en dimensiones
        root.widthProperty().addListener((obs, oldVal, newVal) -> updateResponsiveLayoutright());
        root.heightProperty().addListener((obs, oldVal, newVal) -> updateResponsiveLayoutright());
        // Configurar layout inicial
        updateResponsiveLayoutright();
    }

    private void updateResponsiveLayoutright() {
        double width = root.getWidth();
        double height = root.getHeight();

        // Ajustar el tamaño del rightResponsiveArea
        rightResponsiveArea.setPrefWidth(width * 0.40);
        rightResponsiveArea.setPrefHeight(height);
        // Configurar anclajes dinámicos
        AnchorPane.setLeftAnchor(rightResponsiveArea, width * 0.55);
        AnchorPane.setTopAnchor(rightResponsiveArea, height * 0.10);
        AnchorPane.setRightAnchor(rightResponsiveArea, null);
        AnchorPane.setBottomAnchor(rightResponsiveArea, height * 0.10);
        lblDatosUsuario.setText(SesionController.getUsuarioLogueado().getRol() + ": " + SesionController.getUsuarioLogueado().getNombre()); // Cambiar por el nombre del usuario logueado
        cargarHistorialDeCambios();

        // Ajuste inicial
        Platform.runLater(() -> adjustLayout(root.getWidth(), root.getHeight()));
        Platform.runLater(() -> updateResponsiveLayoutright());
        root.widthProperty().addListener((obs, oldVal, newVal) -> adjustLayout(newVal.doubleValue(), root.getHeight()));
        root.heightProperty().addListener((obs, oldVal, newVal) -> adjustLayout(root.getWidth(), newVal.doubleValue()));

        // Ajuste inicial basado en el tamaño de la ventana
        adjustLayout(root.getWidth(), root.getHeight());

        root.widthProperty().addListener((obs, oldVal, newVal) -> {
            Platform.runLater(() -> updateResponsiveLayout());
        });
        root.heightProperty().addListener((obs, oldVal, newVal) -> {
            Platform.runLater(() -> updateResponsiveLayout());
        });

        // Ajusta dinámicamente el ancho y la altura de la barra lateral
        sideBar.prefWidthProperty().bind(root.widthProperty().multiply(0.07)); // 20% del ancho
        sideBar.prefHeightProperty().bind(root.heightProperty()); // 100% de la altura
        // Ajusta dinámicamente la altura y el ancho de la barra top-barra
        topBar.prefHeightProperty().bind(root.heightProperty().multiply(0.1)); // 10% de la altura
        topBar.prefWidthProperty().bind(root.widthProperty()); // 100% del ancho

        Platform.runLater(() -> logoIcon.getParent().requestFocus());
    }

    /**
     * Método para cargar el historial de cambios en el panel de cambios.
     */
    private void cargarHistorialDeCambios() {
        // Limpiar VBox antes de agregar nuevos datos
        vboxHistorialCambios.getChildren().clear();

        // Obtener el usuario logueado y su zona
        Usuario usuarioLogueado = SesionController.getUsuarioLogueado();
        int idZonaUsuario = usuarioLogueado.getIdZona();

        // Obtener historial de cambios desde la base de datos
        List<HistorialSensor> cambiosArray = HistorialSensorDAO.obtenerHistorialPorZona(idZonaUsuario);

        for (HistorialSensor cambio : cambiosArray) {
            String nombreUsuario = usuarioLogueado.getNombre();  // No está en la BD, pero podríamos unirlo en una consulta avanzada
            double temperatura = cambio.getDato();  // Puede ser temperatura o humedad, depende del tipo
            String tipo = cambio.getTipo();
            LocalDateTime fechaHora = cambio.getFecha();

            // Formatear fecha y hora
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            String fechaFormateada = fechaHora.format(formatter);

            // Crear un Label para cada cambio y agregarlo al VBox
            Label cambioLabel = new Label(
                    nombreUsuario + " ha cambiado los umbrales de " + tipo + " a " + temperatura + " el " + fechaFormateada
            );
            cambioLabel.setStyle("-fx-background-color: #FFFDFD66; -fx-padding: 10px; -fx-border-color: #878686b6; -fx-border-radius: 5px; -fx-background-radius: 5px;");
            cambioLabel.setWrapText(true);

            vboxHistorialCambios.getChildren().add(cambioLabel);
        }
    }

    private void adjustLayout(double width, double height) {
        // Ajustar imagen de fondo para cubrir toda la ventana
        ImageView backgroundImage = (ImageView) root.lookup("#backgroundImage");
        if (backgroundImage != null) {
            backgroundImage.setFitWidth(width);
            backgroundImage.setFitHeight(height);
        }

        // Ajustar el tamaño del logo dinámicamente
        logoIcon.fitWidthProperty().bind(root.widthProperty().multiply(0.08));
        logoIcon.fitHeightProperty().bind(logoIcon.fitWidthProperty());

        // Ajustar elementos del panel izquierdo
        GridPane panelIzq = (GridPane) root.lookup("#panelIzq");
        if (panelIzq != null) {
            double panelIzqWidth = (width / 2) - 50;
            panelIzq.setPrefWidth(panelIzqWidth);
            for (Node node : panelIzq.getChildren()) {
                if (node instanceof VBox) {
                    VBox vbox = (VBox) node;
                    vbox.setPrefWidth(panelIzqWidth - 40);
                    vbox.setPrefHeight(height * 0.3);
                    vbox.setMaxWidth(Double.MAX_VALUE);
                    vbox.setMaxHeight(Double.MAX_VALUE);
                    vbox.setAlignment(Pos.CENTER);
                }
            }
        }
        if(panelIzq != null){
            panelIzq.setAlignment(Pos.CENTER);
        }

        // Ajustar el ScrollPane para los últimos datos
        ScrollPane scrollPaneUltimosDatos = (ScrollPane) root.lookup("#scrollPaneUltimosDatos");
        if (scrollPaneUltimosDatos != null) {
            scrollPaneUltimosDatos.setPrefHeight(height * 0.5);
        }
    }



    /**
     * Método de navegación entre pantallas.
     */
    @FXML
    public void navegar(MouseEvent event) {
        ImageView selectedImageView = (ImageView) event.getSource();
        String selectedImageId = selectedImageView.getId();
        String path = "";

        switch (selectedImageId) {
            case "imvwDashboardPrivilegiado":
                path = "/Mockups/DashboardPrivilegiadoAdmin.fxml";
                break;
            case "imvwMensajeria":
                path = "/Mockups/Mensajeria.fxml";
                break;
            case "imvwDashboard":
                path = "/Mockups/DashboardAdmin.fxml";
                break;
            case "imvwDatosUsuario":
                path = "/Mockups/DatosUsuario.fxml";
                break;
            case "imvwGestionarUsuario":
                path = "/Mockups/GestionarUsuario.fxml";
                break;
            case "imvwGestionarSensores":
                path = "/Mockups/ConfigSensores.fxml";
                break;
            default:
                System.err.println("Ruta no encontrada para la navegación.");
                return;
        }

        try {
            Stage stage = (Stage) selectedImageView.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            System.err.println("Error al redireccionar: " + e.getMessage());
        }
    }
}