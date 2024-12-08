package controller;

import javafx.fxml.FXML;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.scene.control.Label;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import java.awt.*;
import java.io.IOException;

public class DashboardAdminController {

    @FXML
    private ImageView imvwDatosUsuario;

    @FXML
    private Label lblDatosUsuario;

    @FXML
    private Label labeltempAdmin;

    @FXML
    private Label labelHumAdmin;


    /**
     * Inicializa el controlador.
     */
    public void initialize() {
        lblDatosUsuario.setText(SesionController.getUsuarioLogueado().getNombre()); // Cambiar por el nombre del usuario logueado
        mostrarUltimaTemperaturaadmin();
        mostrarUltimaHumedadadmin();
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


    // Método para mostrar la última temperatura en el Label
    public void mostrarUltimaTemperaturaadmin() {
        DatosSensoresController datosManager = DatosSensoresController.getInstance();

        // Obtener la última temperatura usando el método obtenerUltimaTemperatura
        Integer ultimaTemperatura = datosManager.obtenerUltimaTemperatura();

        if (ultimaTemperatura != null) {
            // Actualizar el texto del Label con el símbolo º
            labeltempAdmin.setText(ultimaTemperatura + "º");
            System.out.println("La última temperatura es: " + ultimaTemperatura + "º"); // Agregar el símbolo º
        } else {
            labeltempAdmin.setText("No hay datos de temperatura disponibles.");
        }
    }




    public void mostrarUltimaHumedadadmin() {
        DatosSensoresController datosManager = DatosSensoresController.getInstance();

        // Obtener la última humedad usando el método obtenerUltimaHumedad
        Integer ultimaHumedad = datosManager.obtenerUltimaHumedad();

        if (ultimaHumedad != null) {
            // Actualizar el texto del Label con la última humedad
            labelHumAdmin.setText(ultimaHumedad + "%"); // Agregar el símbolo %
            System.out.println("La última humedad es: " + ultimaHumedad + "%"); // Imprimir la humedad en consola
        } else {
            labelHumAdmin.setText("No hay datos de humedad disponibles.");
        }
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
            System.err.println("Error al redireccionar : " + e.getMessage());
        }

    }



}
