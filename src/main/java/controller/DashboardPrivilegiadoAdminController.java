package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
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
    private ImageView imvwDatosUsuario, logoIcon, imvwMensajeria, imvwDashboardPrivilegiado,
            imvwGestionarUsuario, imvwGestionarSensores, imvwDashboard;

    @FXML
    private AnchorPane root;

    @FXML
    private Label lblDatosUsuario;

    @FXML
    private VBox topBar, rightResponsiveArea, sideBar;

    @FXML
    private VBox vboxHistorialCambios;

    // SplitMenuButton para sensores
    @FXML
    private SplitMenuButton splitSensoresInactivos, splitSensoresDisponibles;

    // VBox para “Últimos datos recibidos”
    @FXML
    private VBox vboxUltimosDatos;

    @FXML
    public void initialize() {
        // 1) Verificar usuario logueado
        Usuario usuarioLogueado = SesionController.getUsuarioLogueado();
        if (usuarioLogueado == null) {
            System.err.println("⚠ Error: No hay usuario logueado en SesionController.");
            lblDatosUsuario.setText("Usuario no identificado");
            return;
        } else {
            lblDatosUsuario.setText(usuarioLogueado.getRol() + ": " + usuarioLogueado.getNombre());
        }

        // 2) Cargar y mostrar Sensores
        cargarSensores(usuarioLogueado.getIdZona());

        // 3) Cargar y mostrar Últimos datos
        cargarUltimosDatos(usuarioLogueado.getIdZona());

        // 4) Cargar y mostrar Historial de cambios
        cargarHistorialDeCambios();

        // 5) Ajustes de layout
        Platform.runLater(() -> {
            adjustLayout(root.getWidth(), root.getHeight());
            updateResponsiveLayoutright();
        });

        root.widthProperty().addListener((obs, oldVal, newVal) ->
                Platform.runLater(() -> updateResponsiveLayout())
        );
        root.heightProperty().addListener((obs, oldVal, newVal) ->
                Platform.runLater(() -> updateResponsiveLayout())
        );

        // Ajusta dinámicamente la barra lateral y superior
        sideBar.prefWidthProperty().bind(root.widthProperty().multiply(0.07));
        sideBar.prefHeightProperty().bind(root.heightProperty());
        topBar.prefHeightProperty().bind(root.heightProperty().multiply(0.1));
        topBar.prefWidthProperty().bind(root.widthProperty());

        Platform.runLater(() -> logoIcon.getParent().requestFocus());
    }

    /**
     * Carga los sensores (disponibles e inactivos) en los SplitMenuButton.
     */
    private void cargarSensores(int idZona) {
        splitSensoresInactivos.getItems().clear();
        splitSensoresDisponibles.getItems().clear();

        // Sensores disponibles
        List<String> disponibles = HistorialSensorDAO.obtenerSensoresDisponibles(idZona);
        for (String sensor : disponibles) {
            MenuItem item = new MenuItem(sensor);
            splitSensoresDisponibles.getItems().add(item);
        }

        // Sensores inactivos
        List<String> inactivos = HistorialSensorDAO.obtenerSensoresInactivos(idZona);
        for (String sensor : inactivos) {
            MenuItem item = new MenuItem(sensor);
            splitSensoresInactivos.getItems().add(item);
        }
    }

    /**
     * Carga los últimos datos recibidos (ej: últimos 10 registros) en vboxUltimosDatos.
     */
    private void cargarUltimosDatos(int idZona) {
        vboxUltimosDatos.getChildren().clear();

        // Obtenemos los últimos 10 registros (ajusta a tu gusto)
        List<HistorialSensor> ultimosDatos = HistorialSensorDAO.obtenerUltimosDatosPorZona(idZona, 10);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        for (HistorialSensor hs : ultimosDatos) {
            HBox contenedor = new HBox(10);
            contenedor.setAlignment(Pos.CENTER_LEFT);
            contenedor.setStyle("-fx-background-color: #FFFDFD66; -fx-background-radius: 10px; -fx-padding: 10px;");

            ImageView icono = new ImageView("/Images/alerta.png");
            icono.setFitWidth(32);
            icono.setFitHeight(32);

            Label lblInfo = new Label(
                    String.format("Sensor %s registró %.2f (%s) a las %s",
                            hs.getNombreSensor(),
                            hs.getDato(),
                            hs.getTipo(),
                            hs.getFecha().format(formatter)
                    )
            );
            lblInfo.setWrapText(true);

            contenedor.getChildren().addAll(icono, lblInfo);
            vboxUltimosDatos.getChildren().add(contenedor);
        }
    }

    /**
     * Carga el historial de cambios en el panel de cambios.
     * Se muestra "Power User ha cambiado..." en lugar del nombre del usuario.
     */
    private void cargarHistorialDeCambios() {
        vboxHistorialCambios.getChildren().clear();

        Usuario usuarioLogueado = SesionController.getUsuarioLogueado();
        if (usuarioLogueado == null) return;

        int idZonaUsuario = usuarioLogueado.getIdZona();
        List<HistorialSensor> cambiosArray = HistorialSensorDAO.obtenerHistorialPorZona(idZonaUsuario);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        for (HistorialSensor cambio : cambiosArray) {
            double valor = cambio.getDato();
            String tipo = cambio.getTipo();
            LocalDateTime fechaHora = cambio.getFecha();
            String fechaFormateada = fechaHora.format(formatter);

            Label cambioLabel = new Label(
                    "Power User ha cambiado los umbrales de " + tipo +
                            " a " + valor +
                            " el " + fechaFormateada
            );
            cambioLabel.setStyle("-fx-background-color: #FFFDFD66; -fx-padding: 10px; " +
                    "-fx-border-color: #878686b6; -fx-border-radius: 5px; " +
                    "-fx-background-radius: 5px;");
            cambioLabel.setWrapText(true);

            vboxHistorialCambios.getChildren().add(cambioLabel);
        }
    }

    private void updateResponsiveLayout() {
        root.widthProperty().addListener((obs, oldVal, newVal) -> updateResponsiveLayoutright());
        root.heightProperty().addListener((obs, oldVal, newVal) -> updateResponsiveLayoutright());
        updateResponsiveLayoutright();
    }

    private void updateResponsiveLayoutright() {
        double width = root.getWidth();
        double height = root.getHeight();

        rightResponsiveArea.setPrefWidth(width * 0.40);
        rightResponsiveArea.setPrefHeight(height);
        AnchorPane.setLeftAnchor(rightResponsiveArea, width * 0.55);
        AnchorPane.setTopAnchor(rightResponsiveArea, height * 0.10);
        AnchorPane.setRightAnchor(rightResponsiveArea, null);
        AnchorPane.setBottomAnchor(rightResponsiveArea, height * 0.10);
    }

    private void adjustLayout(double width, double height) {
        ImageView backgroundImage = (ImageView) root.lookup("#backgroundImage");
        if (backgroundImage != null) {
            backgroundImage.setFitWidth(width);
            backgroundImage.setFitHeight(height);
        }

        logoIcon.fitWidthProperty().bind(root.widthProperty().multiply(0.08));
        logoIcon.fitHeightProperty().bind(logoIcon.fitWidthProperty());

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
            panelIzq.setAlignment(Pos.CENTER);
        }

        ScrollPane scrollPaneUltimosDatos = (ScrollPane) root.lookup("#scrollPaneUltimosDatos");
        if (scrollPaneUltimosDatos != null) {
            scrollPaneUltimosDatos.setPrefHeight(height * 0.5);
        }
    }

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
            Parent newRoot = loader.load();
            Scene scene = new Scene(newRoot);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            System.err.println("Error al redireccionar: " + e.getMessage());
        }
    }
}
