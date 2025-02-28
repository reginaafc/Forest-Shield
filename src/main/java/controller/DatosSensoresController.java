package controller;

import model.HistorialSensor;
import model.HistorialSensorDAO;
import java.util.ArrayList;
import java.util.List;

public class DatosSensoresController {
    private static DatosSensoresController instancia;
    private ArrayList<Integer> temperaturas;
    private ArrayList<Integer> humedades;
    private ArrayList<Integer> temperaturaslimites;
    private ArrayList<Integer> humedadeslimites;
    private int idZonaActual;

    // Constructor privado
    private DatosSensoresController() {
        temperaturas = new ArrayList<>();
        humedades = new ArrayList<>();
        temperaturaslimites = new ArrayList<>();
        humedadeslimites = new ArrayList<>();

        // Obtener la zona del usuario logueado
        idZonaActual = SesionController.obtenerIdZonaUsuario(SesionController.getUsuarioLogueado().getId());

        // Cargar datos desde la base de datos
        cargarDatosDesdeBD();
        cargarDatosDesdeBDLimites();
    }

    // Método para obtener la instancia única (Singleton)
    public static DatosSensoresController getInstance() {
        if (instancia == null) {  // Se corrige la creación única
            instancia = new DatosSensoresController();
        }
        return instancia;
    }

    // Cargar datos de sensores desde la base de datos
    private void cargarDatosDesdeBD() {
        try {
            List<HistorialSensor> datos = HistorialSensorDAO.obtenerHistorialPorZona(idZonaActual);
            for (HistorialSensor dato : datos) {
                temperaturas.add((int) Math.round(dato.getUmbral()));
                humedades.add((int) Math.round(dato.getDato()));
            }
        } catch (Exception e) {
            System.err.println("❌ Error cargando datos de sensores: " + e.getMessage());
        }
    }

    // Cargar datos límites desde la base de datos
    private void cargarDatosDesdeBDLimites() {
        try {
            List<HistorialSensor> datoslimite = HistorialSensorDAO.obtenerHistorialLimitePorZona(idZonaActual);
            for (HistorialSensor datolimite : datoslimite) {
                temperaturaslimites.add((int) Math.round(datolimite.getUmbral()));
                humedadeslimites.add((int) Math.round(datolimite.getDato()));
            }
        } catch (Exception e) {
            System.err.println("Error cargando datos límite: " + e.getMessage());
        }
    }

    // Métodos para obtener la última temperatura y humedad
    public Integer obtenerUltimaTemperatura() {
        return temperaturas.isEmpty() ? null : temperaturas.get(temperaturas.size() - 1);
    }

    public Integer obtenerUltimaHumedad() {
        return humedades.isEmpty() ? null : humedades.get(humedades.size() - 1);
    }

    public Integer obtenerUltimaTemperaturalimite() {
        return temperaturaslimites.isEmpty() ? null : temperaturaslimites.get(temperaturaslimites.size() - 1);
    }

    public Integer obtenerUltimaHumedadlimite() {
        return humedadeslimites.isEmpty() ? null : humedadeslimites.get(humedadeslimites.size() - 1);
    }

    // Getters para acceder a las listas
    public ArrayList<Integer> getTemperaturas() {
        return temperaturas;
    }

    public ArrayList<Integer> getHumedades() {
        return humedades;
    }

    public ArrayList<Integer> getTemperaturaslimites() {
        return temperaturaslimites;
    }

    public ArrayList<Integer> getHumedadeslimites() {
        return humedadeslimites;
    }
}
