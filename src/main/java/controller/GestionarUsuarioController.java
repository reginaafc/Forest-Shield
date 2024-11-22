package controller;

import javafx.fxml.FXML;
import javafx.scene.control.MenuButton;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;

public class GestionarUsuarioController {

    @FXML
    private MenuButton menuTipoUsuario;

    @FXML
    private TextField txtNombreUsuario;

    @FXML
    private Button btnCrear;

    /**
     * Inicializa el controlador.
     */
    public void initialize() {
        // Método a implementar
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

}
