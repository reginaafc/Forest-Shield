package controller;

import model.Datos;

import java.awt.desktop.UserSessionEvent;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.reflect.TypeToken;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import model.HistorialSensor;

import java.io.FileReader;

public class DatosSensoresController {
    private static DatosSensoresController instancia;
    private ArrayList<Integer> temperaturas;
    private ArrayList<Integer> humedades;
    private ArrayList<Integer> temperaturaslimites;
    private ArrayList<Integer> humedadeslimites;
    private String ubicacion;


    // Constructor privado
    private DatosSensoresController() {
        temperaturas = new ArrayList<>();
        humedades = new ArrayList<>();
        temperaturaslimites = new ArrayList<>();
        humedadeslimites = new ArrayList<>();
        ubicacion = SesionController.getUsuarioLogueado().getUbicacion();
        cargarDatosDesdeJSON();
        cargarDatosDesdeJSONlimites();
    }

    // Método para obtener la instancia única
    public static DatosSensoresController getInstance() {
        instancia = new DatosSensoresController();
        return instancia;
    }

    // Cargar datos desde JSON usando GSONController (solo sensores de la ubicación actual)
    private void cargarDatosDesdeJSON() {
        Type listType = new TypeToken<List<Datos>>() {}.getType();
        try {
            List<Datos> datos = GSONController.leerArchivo("data.json", Datos.class);
            for (Datos dato : datos) {
                // Solo agregar datos si la ubicación del sensor coincide con la del controlador
                if (dato.getUbicacion().equals(ubicacion)) {
                    temperaturas.add((int) Math.round(dato.getTemperatura()));
                    humedades.add((int) Math.round(dato.getHumedad()));
                }
            }
        } catch (IOException e) {
            System.err.println("Error al leer JSON: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error inesperado: " + e.getMessage());
        }
    }

    private void cargarDatosDesdeJSONlimites() {
        Type listType = new TypeToken<List<HistorialSensor>>() {}.getType();
        try {
            List<HistorialSensor> datoslimite = GSONController.leerArchivo("limites.json", HistorialSensor.class);
            for (HistorialSensor datolimite : datoslimite) {
                // Solo agregar datos si la ubicación del sensor coincide con la del controlador
                if (datolimite.getUbicacion().equals(ubicacion)) {
                    temperaturaslimites.add((int) Math.round(datolimite.getTemperatura()));
                    humedadeslimites.add((int) Math.round(datolimite.getHumedad()));
                }
            }
        } catch (IOException e) {
            System.err.println("Error al leer JSONlimites: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error inesperado: " + e.getMessage());
        }
    }




    // Método para obtener la última temperatura
    public Integer obtenerUltimaTemperatura() {
        if (!temperaturas.isEmpty()) {
            return temperaturas.get(temperaturas.size() - 1);  // Retorna la última temperatura
        }
        return null;  // Si no hay temperaturas, retorna null
    }

    // Método para obtener la última humedad
    public Integer obtenerUltimaHumedad() {
        if (!humedades.isEmpty()) {
            return humedades.get(humedades.size() - 1);  // Retorna la última humedad
        }
        return null;  // Si no hay humedades, retorna null
    }
    // Método para obtener la última temperatura
    public Integer obtenerUltimaTemperaturalimite() {
        if (!temperaturaslimites.isEmpty()) {
            return temperaturaslimites.get(temperaturaslimites.size() - 1);  // Retorna la última temperatura
        }
        return null;  // Si no hay temperaturas, retorna null
    }

    // Método para obtener la última humedad
    public Integer obtenerUltimaHumedadlimite() {
        if (!humedadeslimites.isEmpty()) {
            return humedadeslimites.get(humedadeslimites.size() - 1);  // Retorna la última humedad
        }
        return null;  // Si no hay humedades, retorna null
    }





    // Getters para los ArrayList
    public ArrayList<Integer> getTemperaturas() {
        return temperaturas;
    }

    public ArrayList<Integer> getHumedades() {
        return humedades;
    }
    // Getters para los ArrayListlimites
    public ArrayList<Integer> getTemperaturaslimites() {
        return temperaturaslimites;
    }

    public ArrayList<Integer> getHumedadeslimites() {
        return humedadeslimites;
    }



}