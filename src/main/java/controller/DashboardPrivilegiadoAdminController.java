package controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import model.HistorialSensor;
import model.HistorialSensorDAO;
import model.ZonaDAO;
import model.Usuario;

import java.io.FileReader;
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
    private VBox topBar,rightResponsiveArea, sideBar;

    @FXML
    private VBox vboxHistorialCambios;

    private static final String CONFIG_FILE = "limites.json"; // Archivo JSON de umbrales

    /**
     * Inicializa el controlador.
     */
    public void initialize() {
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

    private void updateResponsiveLayout() {
        // Los ajustes de dimensiones
        root.widthProperty().addListener((obs, oldVal, newVal) -> updateResponsiveLayoutright());
        root.heightProperty().addListener((obs, oldVal, newVal) -> updateResponsiveLayoutright());

        // Configurar layout inicial
        updateResponsiveLayoutright();

    }

    private void updateResponsiveLayoutright() {
        double width = root.getWidth();
        double height = root.getHeight();

        // Ajustar el tamaño del rightResponsiveArea
        rightResponsiveArea.setPrefWidth(width * 0.40); // 35% del ancho
        rightResponsiveArea.setPrefHeight(height); // 60% de la altura

        // Configurar los anclajes dinámicamente
        AnchorPane.setLeftAnchor(rightResponsiveArea, width * 0.55); // 65% desde la izquierda
        AnchorPane.setTopAnchor(rightResponsiveArea, height * 0.10); // 20% desde arriba
        AnchorPane.setRightAnchor(rightResponsiveArea, null); // Clear right anchor
        AnchorPane.setBottomAnchor(rightResponsiveArea, height * 0.10); // Clear bottom anchor
    }

    private void adjustLayout(double width, double height) {
        // Adjust the background image to cover the entire window
        ImageView backgroundImage = (ImageView) root.lookup("#backgroundImage");
        if (backgroundImage != null) {
            backgroundImage.setFitWidth(width);
            backgroundImage.setFitHeight(height);
        }

        // Dynamically adjust the size of the logo
        logoIcon.fitWidthProperty().bind(root.widthProperty().multiply(0.08)); // 8% of the window width
        logoIcon.fitHeightProperty().bind(logoIcon.fitWidthProperty()); // Maintain proportion

        // Align elements in the left panel
        GridPane panelIzq = (GridPane) root.lookup("#panelIzq");

        // Adjust elements in the left panel
        if (panelIzq != null) {
            double panelIzqWidth = (width / 2) - 50;
            panelIzq.setPrefWidth(panelIzqWidth);

            // Adjust the VBox elements within panelIzq
            for (Node node : panelIzq.getChildren()) {
                if (node instanceof VBox) {
                    VBox vbox = (VBox) node;
                    vbox.setPrefWidth(panelIzqWidth - 40); // Adjust the width of the VBox
                    vbox.setPrefHeight(height * 0.3); // Adjust the height of the VBox
                    vbox.setMaxWidth(Double.MAX_VALUE); // Allow the VBox to expand
                    vbox.setMaxHeight(Double.MAX_VALUE); // Allow the VBox to expand
                    vbox.setAlignment(Pos.CENTER); // Center the content of the VBox
                }
            }
        }

        panelIzq.setAlignment(Pos.CENTER);

        // Adjust the ScrollPane for the latest data
        ScrollPane scrollPaneUltimosDatos = (ScrollPane) root.lookup("#scrollPaneUltimosDatos");
        if (scrollPaneUltimosDatos != null) {
            scrollPaneUltimosDatos.setPrefHeight(height * 0.5); // Make the ScrollPane larger
        }
    }

    /**
     * Método para cargar el historial de cambios en el panel de cambios.
     */
    private void cargarHistorialDeCambios() {
        // Limpiar VBox antes de agregar nuevos datos
        vboxHistorialCambios.getChildren().clear();

        // Obtener el usuario logueado y su zona
        Usuario usuarioLogueado = SesionController.getUsuarioLogueado();
        int idZonaUsuario = ZonaDAO.obtenerIdZonaPorUsuario(usuarioLogueado.getId());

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