package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.IOException;

public class DashboardCiudadanoController {

    @FXML
    private ImageView imvwDatosUsuario;

    @FXML
    private Label lblRiesgoIncendio;

    @FXML
    private Label lblCondicionesActuales;

    @FXML
    private Label lblAlertasActivas;

    @FXML
    private Label lblDatosUsuario;

    /**
     * Inicializa el controlador.
     */
    public void initialize() {
        lblDatosUsuario.setText(SesionController.getUsuarioLogueado().getNombre()); // Cambiar por el nombre del usuario logueado

    }

    /**
     * Actualiza los datos de las alertas.
     */
    public void actualizarDatosAlertas() {
        // Método a implementar
    }


    // Navegción entre pantallas
    public void navegar(MouseEvent event) {
        ImageView selectedImageView = (ImageView) event.getSource();
        PantallasController pc = new PantallasController();

        // Obtener el ID del ImageView seleccionado
        String selectedImageId = selectedImageView.getId();
        System.out.println(selectedImageId);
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
        }

        try {
            Stage stage = (Stage)this.imvwDatosUsuario.getScene().getWindow();
            pc.navegar(path, stage);
        } catch (IOException var3) {
            IOException e = var3;
            System.err.println("Error al redireccionar: " + e.getMessage());
        }

    }
}
