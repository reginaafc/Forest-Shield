package controller;

import model.Datos;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.reflect.TypeToken;

public class DatosSensoresController {
    private static DatosSensoresController instancia;
    private ArrayList<Integer> temperaturas;
    private ArrayList<Integer> humedades;

    // Constructor privado para Singleton
    private DatosSensoresController() {
        temperaturas = new ArrayList<>();
        humedades = new ArrayList<>();
        cargarDatosDesdeJSON();
    }

    // Método para obtener la instancia única
    public static DatosSensoresController getInstance() {
        if (instancia == null) {
            instancia = new DatosSensoresController();
        }
        return instancia;
    }

    // Cargar datos desde JSON usando GSONController
    private void cargarDatosDesdeJSON() {
        Type listType = new TypeToken<List<Datos>>() {}.getType();
        try {
            List<Datos> datos = GSONController.leerArchivo("data.json", Datos.class);
            for (Datos dato : datos) {
                // Convertimos los datos double a int antes de agregar a las listas
                temperaturas.add((int) Math.round(dato.getTemperatura()));
                humedades.add((int) Math.round(dato.getHumedad()));
            }
        } catch (IOException e) {
            System.err.println("Error al leer JSON: " + e.getMessage());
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

    // Getters para los ArrayList
    public ArrayList<Integer> getTemperaturas() {
        return temperaturas;
    }

    public ArrayList<Integer> getHumedades() {
        return humedades;
    }
}
