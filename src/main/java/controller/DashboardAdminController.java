package controller;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.SplitMenuButton;

public class DashboardAdminController {

    @FXML
    private TextField txtSensores;

    @FXML
    private TextField txtUltimosDatos;

    @FXML
    private SplitMenuButton menuSensoresDisponibles;

    @FXML
    private SplitMenuButton menuSensoresInactivos;

    /**
     * Inicializa el controlador.
     */
    public void initialize() {
        // Método a implementar
    }

    /**
     * Maneja la selección de sensores.
     */
    public void manejarSeleccionSensores() {
        // Método a implementar
    }

    public void cargarHistorialCambios() {
        // Lógica para obtener y mostrar el historial de cambios.
    }

}
