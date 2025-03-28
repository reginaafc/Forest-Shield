package controller;

import model.HistorialSensor;

import java.util.ArrayList;

public class DatosSensoresController {
    private static DatosSensoresController instancia;
    private Integer ultimaTemperatura;
    private Integer ultimaHumedad;
    private int idZonaActual;

    // Constructor privado
    private DatosSensoresController() {
        // Obtener la zona del usuario logueado
        idZonaActual = UsuarioDAO.obtenerIdZonaPorUsuario(SesionController.getUsuarioLogueado().getId());
        cargarUltimosDatosDesdeBaseDeDatos(idZonaActual);
    }

    // Singleton
    public static DatosSensoresController getInstance() {
        if (instancia == null) {
            instancia = new DatosSensoresController();
        }
        return instancia;
    }

    public void actualizarDatos() {
        int nuevaZona = UsuarioDAO.obtenerIdZonaPorUsuario(SesionController.getUsuarioLogueado().getId());

        if (nuevaZona != idZonaActual) {
            idZonaActual = nuevaZona;
            System.out.println("📍 Zona cambiada a: " + idZonaActual);
        }

        cargarUltimosDatosDesdeBaseDeDatos(idZonaActual);
    }

    private void cargarUltimosDatosDesdeBaseDeDatos(int idZona) {
        ultimaTemperatura = null;
        ultimaHumedad = null;

        var temperaturas = HistorialSensorDAO.obtenerTemperaturasPorZona(idZona);
        if (!temperaturas.isEmpty()) {
            ultimaTemperatura = (int) temperaturas.get(0).getDato(); // el más reciente
        }

        var humedades = HistorialSensorDAO.obtenerHumedadesPorZona(idZona);
        if (!humedades.isEmpty()) {
            ultimaHumedad = (int) humedades.get(0).getDato(); // el más reciente
        }

        System.out.println("La última temperatura es: " + (ultimaTemperatura != null ? ultimaTemperatura + "º" : "nula"));
        System.out.println("La última humedad es: " + (ultimaHumedad != null ? ultimaHumedad + "%" : "nula"));
    }

    public Integer obtenerUltimaTemperatura() {
        return ultimaTemperatura;
    }

    public Integer obtenerUltimaHumedad() {
        return ultimaHumedad;
    }
}
