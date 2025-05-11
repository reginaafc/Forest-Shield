// File: src/main/java/controller/HistorialSensorDAO.java
package controller;

import model.HistorialSensor;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class HistorialSensorDAO {

    // 1. Obtener todos los registros de sensores por zona
    public static List<HistorialSensor> obtenerHistorialPorZona(int idZona) {
        List<HistorialSensor> lista = new ArrayList<>();
        String query = "SELECT * FROM HistorialSensor WHERE idZona = ?";

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new HistorialSensor(
                            rs.getInt("IDhistorial"),
                            rs.getInt("idZona"),
                            rs.getString("nombreSensor"),
                            rs.getDouble("umbral"),
                            rs.getString("tipo"),
                            rs.getDouble("dato"),
                            rs.getTimestamp("fecha").toLocalDateTime()
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo historial de sensores: " + e.getMessage());
        }
        return lista;
    }

    // 2. Obtener sólo los registros con umbral > 0 (límites) por zona
    public static List<HistorialSensor> obtenerHistorialLimitePorZona(int idZona) {
        List<HistorialSensor> lista = new ArrayList<>();
        String query = "SELECT * FROM HistorialSensor WHERE idZona = ? AND umbral > 0";

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new HistorialSensor(
                            rs.getInt("IDhistorial"),
                            rs.getInt("idZona"),
                            rs.getString("nombreSensor"),
                            rs.getDouble("umbral"),
                            rs.getString("tipo"),
                            rs.getDouble("dato"),
                            rs.getTimestamp("fecha").toLocalDateTime()
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo historial límite: " + e.getMessage());
        }
        return lista;
    }

    // 3. Insertar nuevo registro en el historial de sensores
    public static void insertarHistorial(int idZona, String nombreSensor, String tipo,
                                         double umbral, double dato, LocalDateTime fechaHora) {
        String query = "INSERT INTO HistorialSensor (idZona, nombreSensor, tipo, umbral, dato, fecha) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            stmt.setString(2, nombreSensor);
            stmt.setString(3, tipo);
            stmt.setDouble(4, umbral);
            stmt.setDouble(5, dato);
            stmt.setTimestamp(6, Timestamp.valueOf(fechaHora));

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Registro guardado: " + tipo + " | Umbral: " + umbral + " | Dato: " + dato);
            } else {
                System.out.println("⚠ No se guardó el registro.");
            }

        } catch (SQLException e) {
            System.err.println("Error al insertar historial de sensores: " + e.getMessage());
        }
    }

    // 4. Obtener la última lectura de temperatura para una zona
    public static HistorialSensor obtenerUltimaTemperaturaPorZona(int idZona) {
        String query = "SELECT * FROM HistorialSensor " +
                "WHERE tipo = 'Temperatura' AND idZona = ? " +
                "ORDER BY fecha DESC LIMIT 1";

        try (Connection conn = DatabaseConection.getConnection();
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

    // 5. Obtener todas las temperaturas de una zona
    public static List<HistorialSensor> obtenerTemperaturasPorZona(int idZona) {
        List<HistorialSensor> lista = new ArrayList<>();
        String query = "SELECT * FROM HistorialSensor WHERE tipo = 'Temperatura' AND idZona = ? ORDER BY fecha DESC";

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new HistorialSensor(
                            rs.getInt("IDhistorial"),
                            rs.getInt("idZona"),
                            rs.getString("nombreSensor"),
                            rs.getDouble("umbral"),
                            rs.getString("tipo"),
                            rs.getDouble("dato"),
                            rs.getTimestamp("fecha").toLocalDateTime()
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo temperaturas por zona: " + e.getMessage());
        }
        return lista;
    }

    // 6. Obtener todas las humedades de una zona
    public static List<HistorialSensor> obtenerHumedadesPorZona(int idZona) {
        List<HistorialSensor> lista = new ArrayList<>();
        String query = "SELECT * FROM HistorialSensor WHERE tipo = 'Humedad' AND idZona = ? ORDER BY fecha DESC";

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new HistorialSensor(
                            rs.getInt("IDhistorial"),
                            rs.getInt("idZona"),
                            rs.getString("nombreSensor"),
                            rs.getDouble("umbral"),
                            rs.getString("tipo"),
                            rs.getDouble("dato"),
                            rs.getTimestamp("fecha").toLocalDateTime()
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo humedades por zona: " + e.getMessage());
        }
        return lista;
    }

    // 7. Método genérico para obtener historial por zona y tipo
    public static List<HistorialSensor> obtenerHistorialPorZonaYTipo(int idZona, String tipo) {
        List<HistorialSensor> lista = new ArrayList<>();
        String query = "SELECT * FROM HistorialSensor WHERE idZona = ? AND tipo = ? ORDER BY fecha";

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            stmt.setString(2, tipo.toLowerCase());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new HistorialSensor(
                            rs.getInt("IDhistorial"),
                            rs.getInt("idZona"),
                            rs.getString("nombreSensor"),
                            rs.getDouble("umbral"),
                            rs.getString("tipo"),
                            rs.getDouble("dato"),
                            rs.getTimestamp("fecha").toLocalDateTime()
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo historial por tipo: " + e.getMessage());
        }
        return lista;
    }

    // 8. Obtener el último umbral de cualquier tipo para una zona
    private static Double obtenerUltimoUmbral(String tipoSensor, int idZona) {
        String query = "SELECT umbral FROM HistorialSensor " +
                "WHERE tipo = ? AND idZona = ? " +
                "ORDER BY fecha DESC LIMIT 1";

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, tipoSensor.toLowerCase());
            stmt.setInt(2, idZona);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("umbral");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo umbral para " + tipoSensor + ": " + e.getMessage());
        }
        return null;
    }

    public static Double obtenerUltimaTemperaturaLimite(int idZona) {
        return obtenerUltimoUmbral("Temperatura", idZona);
    }

    public static Double obtenerUltimaHumedadLimite(int idZona) {
        return obtenerUltimoUmbral("Humedad", idZona);
    }

    // 9. Actualizar el umbral (o insertar si no existía)
    public static void actualizarUmbral(int idZona, String tipo, double nuevoUmbral) {
        String checkQuery  = "SELECT COUNT(*) FROM HistorialSensor WHERE idZona = ? AND tipo = ?";
        String updateQuery = "UPDATE HistorialSensor SET umbral = ?, fecha = ? " +
                "WHERE idZona = ? AND tipo = ?";

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {

            checkStmt.setInt(1, idZona);
            checkStmt.setString(2, tipo);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            int count = rs.getInt(1);

            if (count > 0) {
                try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                    updateStmt.setDouble(1, nuevoUmbral);
                    updateStmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                    updateStmt.setInt(3, idZona);
                    updateStmt.setString(4, tipo);
                    updateStmt.executeUpdate();
                    System.out.println("✅ Umbral actualizado: " + tipo + " = " + nuevoUmbral);
                }
            } else {
                // Si no existía, insertamos uno nuevo
                insertarHistorial(idZona, "Sensor-" + tipo, tipo, nuevoUmbral, 0.0, LocalDateTime.now());
            }

        } catch (SQLException e) {
            System.err.println("Error al actualizar umbral: " + e.getMessage());
        }
    }

    // 10. Obtener la máxima temperatura diaria de una zona
    public static List<Double> obtenerTemperaturasPorDia(int idZona) {
        String query = "SELECT DATE(fecha) AS dia, MAX(dato) AS mayorTemperatura " +
                "FROM HistorialSensor WHERE tipo = 'Temperatura' AND idZona = ? " +
                "GROUP BY DATE(fecha) ORDER BY DATE(fecha)";
        List<Double> lista = new ArrayList<>();

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(rs.getDouble("mayorTemperatura"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener temperaturas por día: " + e.getMessage());
        }
        return lista;
    }

    // 11. Obtener la máxima humedad diaria de una zona
    public static List<Double> obtenerHumedadesPorDia(int idZona) {
        String query = "SELECT DATE(fecha) AS dia, MAX(dato) AS mayorHumedad " +
                "FROM HistorialSensor WHERE tipo = 'Humedad' AND idZona = ? " +
                "GROUP BY DATE(fecha) ORDER BY DATE(fecha)";
        List<Double> lista = new ArrayList<>();

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(rs.getDouble("mayorHumedad"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener humedades por día: " + e.getMessage());
        }
        return lista;
    }

    // 12. Últimos N datos de una zona
    public static List<HistorialSensor> obtenerUltimosDatosPorZona(int idZona, int limit) {
        List<HistorialSensor> lista = new ArrayList<>();
        String query = "SELECT * FROM HistorialSensor WHERE idZona = ? " +
                "ORDER BY fecha DESC LIMIT ?";

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            stmt.setInt(2, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new HistorialSensor(
                            rs.getInt("IDhistorial"),
                            rs.getInt("idZona"),
                            rs.getString("nombreSensor"),
                            rs.getDouble("umbral"),
                            rs.getString("tipo"),
                            rs.getDouble("dato"),
                            rs.getTimestamp("fecha").toLocalDateTime()
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo últimos datos: " + e.getMessage());
        }
        return lista;
    }

    // 13. Sensores con datos en las últimas 24h (disponibles)
    public static List<String> obtenerSensoresDisponibles(int idZona) {
        List<String> sensores = new ArrayList<>();
        String query = """
            SELECT DISTINCT nombreSensor
            FROM HistorialSensor
            WHERE idZona = ?
              AND fecha >= DATE_SUB(NOW(), INTERVAL 1 DAY)
        """;

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    sensores.add(rs.getString("nombreSensor"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo sensores disponibles: " + e.getMessage());
        }
        return sensores;
    }

    // 14. Sensores sin datos en las últimas 24h (inactivos)
    public static List<String> obtenerSensoresInactivos(int idZona) {
        List<String> sensores = new ArrayList<>();
        String query = """
            SELECT DISTINCT nombreSensor
            FROM HistorialSensor
            WHERE idZona = ?
              AND nombreSensor NOT IN (
                  SELECT DISTINCT nombreSensor
                  FROM HistorialSensor
                  WHERE idZona = ?
                    AND fecha >= DATE_SUB(NOW(), INTERVAL 1 DAY)
              )
        """;

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            stmt.setInt(2, idZona);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    sensores.add(rs.getString("nombreSensor"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo sensores inactivos: " + e.getMessage());
        }
        return sensores;
    }

    public static int obtenerDatoLlama(int idZona) {
        String query = """
        SELECT dato
        FROM HistorialSensor
        WHERE idZona = ?
          AND tipo = 'Llama'
        ORDER BY fecha DESC
        LIMIT 1
    """;

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("dato"); // Retorna 0 o 1
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo dato de llama: " + e.getMessage());
        }

        return 0; // Si no se encuentra, asumimos que no hay llama
    }

}