package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.IOException;

public class GestionarUsuarioController {
    @FXML
    private ImageView imvwDatosUsuario;

    @FXML
    private MenuButton menuTipoUsuario;

    @FXML
    private TextField txtNombreUsuario;

    @FXML
    private Button btnCrear;

    @FXML
    private Label lblDatosUsuario;

    /**
     * Inicializa el controlador.
     */
    public void initialize() {
        lblDatosUsuario.setText(SesionController.getUsuarioLogueado().getNombre()); // Cambiar por el nombre del usuario logueado

    }

    /**
     * Maneja la creación de un usuario.
     */
    @FXML
    private void handleCrearUsuario() {
        // Método a implementar
    }

    @FXML
    private void handleEditarUsuario() {
        // Implementar la lógica para editar un usuario seleccionado.
    }

    @FXML
    private void handleEliminarUsuario() {
        // Implementar la lógica para eliminar un usuario seleccionado.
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
