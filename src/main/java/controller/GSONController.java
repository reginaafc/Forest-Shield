package controller;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import model.LinkedList;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class GSONController {
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create(); // Con pretty printing para que lo imprima *bonito*

    // Leer archivo JSON y convertir a una lista de objetos
    public static <T> List<T> leerArchivo(String filePath, Class<T> clazz) throws IOException {
        try (FileReader reader = new FileReader(filePath)) {
            JsonElement jsonElement = JsonParser.parseReader(reader);

            // Verifica si el archivo contiene un array JSON
            if (jsonElement.isJsonArray()) {
                Type listType = TypeToken.getParameterized(List.class, clazz).getType();
                return gson.fromJson(jsonElement, listType);
            } else {
                // Devuelve una lista vacía y mutable
                return new ArrayList<>();
            }
        } catch (IOException e) {
            return new ArrayList<>(); // Si está vacío el archivo, regresa lista vacía
        }
    }

    // Escribir lista de objetos en archivo JSON
    public static <T> void escribirArchivo(String filePath, List<T> data) throws IOException {
        try (FileWriter writer = new FileWriter(filePath)) {
            gson.toJson(data, writer);
        }
    }

    // Leer fichero con listas enlazadas
    public static <T> LinkedList<T> leerArchivoEnlazado(String filePath, Class<T> clazz) throws IOException {
        // Leer el archivo JSON como una lista estándar
        List<T> dataList = leerArchivo(filePath, clazz); // clazz para saber el tipo de objeto

        // Crear la lista enlazada
        LinkedList<T> linkedList = new LinkedList<>();

        // Agregar los elementos a la lista enlazada
        for (T data : dataList) {
            linkedList.addEnd(data);
        }

        return linkedList;
    }
}
