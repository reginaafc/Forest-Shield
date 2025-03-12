package controller;

import model.HistorialSensor;
import java.util.ArrayList;

public class DatosSensoresController {
    private static DatosSensoresController instancia;
    private ArrayList<Integer> listaTemperaturas;
    private ArrayList<Integer> listaHumedades;
    private ArrayList<Integer> temperaturaslimites;
    private ArrayList<Integer> humedadeslimites;
    private int idZonaActual;

    // Constructor privado
    private DatosSensoresController() {
        listaTemperaturas = new ArrayList<>();
        listaHumedades = new ArrayList<>();
        //---------------------------------------
        temperaturaslimites = new ArrayList<>();
        humedadeslimites = new ArrayList<>();

        // Obtener la zona del usuario logueado
        //idZonaActual = SesionController.obtenerIdZonaUsuario(SesionController.getUsuarioLogueado().getId());
        idZonaActual=1;
        cargarDatosDesdeBaseDeDatos(idZonaActual);
        // Verificar que los datos se están cargando correctamente
        System.out.println("Temperaturas cargadas: " + listaTemperaturas.size());
        System.out.println("Humedades cargadas: " + listaHumedades.size());
    }
    // Método para obtener la instancia única
    public static DatosSensoresController getInstance() {
        if (instancia == null) {
            instancia = new DatosSensoresController();
        }
        return instancia;
    }
    public void cargarDatosDesdeBaseDeDatos(int idZona) {
        listaTemperaturas.clear();
        listaHumedades.clear();

        // Cargar temperaturas
        ArrayList<HistorialSensor> temperaturas = new ArrayList<>(HistorialSensorDAO.obtenerTemperaturasPorZona(idZona));
        for (HistorialSensor sensor : temperaturas) {
            listaTemperaturas.add((int)sensor.getDato());
        }

        // Cargar humedades
        ArrayList<HistorialSensor> humedades = new ArrayList<>(HistorialSensorDAO.obtenerHumedadesPorZona(idZona));
        for (HistorialSensor sensor : humedades) {
            listaHumedades.add((int)sensor.getDato());
        }
    }


    public Integer obtenerUltimaTemperaturalimite() {
        return temperaturaslimites.isEmpty() ? null : temperaturaslimites.get(temperaturaslimites.size() - 1);
    }

    public Integer obtenerUltimaHumedadlimite() {
        return humedadeslimites.isEmpty() ? null : humedadeslimites.get(humedadeslimites.size() - 1);
    }
    public ArrayList<Integer> getListaTemperaturas() {
        return listaTemperaturas;
    }

    public ArrayList<Integer> getListaHumedades() {
        return listaHumedades;
    }

    // Método para obtener la última temperatura
    public Integer obtenerUltimaTemperatura() {
        if (!listaTemperaturas.isEmpty()) {
            return listaTemperaturas.get(listaTemperaturas.size() - 1); // Última temperatura
        }
        return null; // Si no hay temperaturas en la lista
    }

    // Método para obtener la última humedad
    public Integer obtenerUltimaHumedad() {
        if (!listaHumedades.isEmpty()) {
            return listaHumedades.get(listaHumedades.size() - 1); // Última humedad
        }
        return null; // Si no hay humedades en la lista
    }



}
