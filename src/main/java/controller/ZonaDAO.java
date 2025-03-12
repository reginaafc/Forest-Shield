package controller;

import model.HistorialSensor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ZonaDAO {
    private static final String URL = "jdbc:mariadb://localhost:3306/forest_shield";
    private static final String USER = "root";
    private static final String PASSWORD = "123456";

    public static int obtenerIdZonaPorNombre(String nombreZona) {
        String query = "SELECT ID FROM Zona WHERE nombre = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, nombreZona);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("ID");
            }

        } catch (SQLException e) {
            System.err.println("Error obteniendo ID de zona: " + e.getMessage());
        }
        return -1; // Si no se encuentra, devolver -1
    }

    public static List<String> obtenerNombresDeZonas() {
        List<String> zonas = new ArrayList<>();
        String query = "SELECT nombre FROM Zona";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                zonas.add(rs.getString("nombre"));
            }

        } catch (SQLException e) {
            System.err.println("Error obteniendo nombres de zonas: " + e.getMessage());
        }
        return zonas;
    }

    public static List<HistorialSensor> obtenerHistorialPorZona(int idZona) {
        List<HistorialSensor> historial = new ArrayList<>();
        String query = "SELECT * FROM HistorialSensor WHERE idZona = ? ORDER BY fecha DESC";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                HistorialSensor sensor = new HistorialSensor(
                        rs.getInt("IDhistorial"),
                        rs.getInt("idZona"),
                        rs.getString("nombreSensor"),
                        rs.getDouble("umbral"),
                        rs.getString("tipo"),
                        rs.getDouble("dato"),
                        rs.getTimestamp("fecha").toLocalDateTime()
                );
                historial.add(sensor);
            }

        } catch (SQLException e) {
            System.err.println("Error obteniendo historial de sensores: " + e.getMessage());
        }
        return historial;
    }

    public static String obtenerNombreZonaPorId(int idZona) {
        String query = "SELECT nombre FROM Zona WHERE ID = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getString("nombre");
            }

        } catch (SQLException e) {
            System.err.println("Error obteniendo nombre de zona: " + e.getMessage());
        }

        return "Sin Zona";  // Si no se encuentra la zona, mostrar "Sin Zona"
    }

    public static int obtenerIdZonaPorUsuario(int idUsuario) {
        String query = "SELECT ID_zona FROM Pertenece WHERE ID_usuario = ? LIMIT 1";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idUsuario);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("ID_zona");
            }

        } catch (SQLException e) {
            System.err.println("Error obteniendo ID de zona del usuario: " + e.getMessage());
        }

        return -1; // Si no se encuentra la zona, devolver -1
    }

}
