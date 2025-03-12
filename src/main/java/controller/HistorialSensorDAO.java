package controller;

import model.HistorialSensor;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class HistorialSensorDAO {
    private static final String URL = "jdbc:mariadb://localhost:3306/forest_shield";
    private static final String USER = "root";
    private static final String PASSWORD = "123456";

    // Obtener todos los registros de sensores por zona
    public static List<HistorialSensor> obtenerHistorialPorZona(int idZona) {
        List<HistorialSensor> lista = new ArrayList<>();
        String query = "SELECT * FROM HistorialSensor WHERE idZona = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            try (ResultSet rs = stmt.executeQuery()) {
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
                    lista.add(sensor);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error obteniendo historial de sensores: " + e.getMessage());
        }
        return lista;
    }

    // Obtener valores límite de sensores por zona
    public static List<HistorialSensor> obtenerHistorialLimitePorZona(int idZona) {
        List<HistorialSensor> lista = new ArrayList<>();
        String query = "SELECT * FROM HistorialSensor WHERE idZona = ? AND umbral > 0";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            try (ResultSet rs = stmt.executeQuery()) {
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
                    lista.add(sensor);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error obteniendo historial límite: " + e.getMessage());
        }
        return lista;
    }

    public static void insertarHistorial(int idZona, String tipo, double dato, LocalDateTime fechaHora) {
        String query = "INSERT INTO HistorialSensor (idZona, nombreSensor, umbral, tipo, dato, fecha) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            stmt.setString(2, "Sensor-" + tipo);
            stmt.setDouble(3, 0.0);
            stmt.setString(4, tipo);
            stmt.setDouble(5, dato);
            stmt.setTimestamp(6, Timestamp.valueOf(fechaHora));

            stmt.executeUpdate();
            System.out.println("Registro insertado en HistorialSensor: " + tipo);

        } catch (SQLException e) {
            System.err.println("Error al insertar historial de sensores: " + e.getMessage());
        }
    }
    public static HistorialSensor obtenerUltimaTemperaturaPorZona(int idZona) {
        String query = "SELECT * FROM HistorialSensor WHERE tipo = 'temperatura' AND idZona = ? ORDER BY fecha DESC LIMIT 1";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new HistorialSensor(
                            rs.getInt("IDhistorial"),
                            rs.getInt("idZona"),
                            rs.getString("nombreSensor"),
                            rs.getDouble("umbral"),
                            rs.getString("tipo"),
                            rs.getDouble("dato"),
                            rs.getTimestamp("fecha").toLocalDateTime()
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener la última temperatura: " + e.getMessage());
        }
        return null;
    }
    public static HistorialSensor obtenerMayorTemperaturaPorZona(int idZona) {
        String query = "SELECT * FROM HistorialSensor WHERE tipo = 'temperatura' AND idZona = ? ORDER BY dato DESC LIMIT 1";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new HistorialSensor(
                            rs.getInt("IDhistorial"),
                            rs.getInt("idZona"),
                            rs.getString("nombreSensor"),
                            rs.getDouble("umbral"),
                            rs.getString("tipo"),
                            rs.getDouble("dato"),
                            rs.getTimestamp("fecha").toLocalDateTime()
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener la temperatura más alta: " + e.getMessage());
        }
        return null;
    }
    public static HistorialSensor obtenerUltimaHumedadPorZona(int idZona) {
        String query = "SELECT * FROM HistorialSensor WHERE tipo = 'humedad' AND idZona = ? ORDER BY fecha DESC LIMIT 1";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new HistorialSensor(
                            rs.getInt("IDhistorial"),
                            rs.getInt("idZona"),
                            rs.getString("nombreSensor"),
                            rs.getDouble("umbral"),
                            rs.getString("tipo"),
                            rs.getDouble("dato"),
                            rs.getTimestamp("fecha").toLocalDateTime()
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener la última humedad: " + e.getMessage());
        }
        return null;
    }
    //----------------------------------- Obtener solo registros de temperatura por zona------------------------------
    public static List<HistorialSensor> obtenerTemperaturasPorZona(int idZona) {
        List<HistorialSensor> lista = new ArrayList<>();
        String query = "SELECT * FROM HistorialSensor WHERE tipo = 'temperatura' AND idZona = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            try (ResultSet rs = stmt.executeQuery()) {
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
                    lista.add(sensor);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error obteniendo temperaturas por zona: " + e.getMessage());
        }
        return lista;
    }

    // Obtener solo registros de humedad por zona
    public static List<HistorialSensor> obtenerHumedadesPorZona(int idZona) {
        List<HistorialSensor> lista = new ArrayList<>();
        String query = "SELECT * FROM HistorialSensor WHERE tipo = 'humedad' AND idZona = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            try (ResultSet rs = stmt.executeQuery()) {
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
                    lista.add(sensor);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error obteniendo humedades por zona: " + e.getMessage());
        }
        return lista;
    }




}
