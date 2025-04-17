package controller;

import model.HistorialSensor;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class HistorialSensorDAO {

    // Obtener todos los registros de sensores por zona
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


    // Obtener valores límite de sensores por zona
    public static List<HistorialSensor> obtenerHistorialLimitePorZona(int idZona) {
        List<HistorialSensor> lista = new ArrayList<>();
        String query = "SELECT * FROM HistorialSensor WHERE idZona = ? AND umbral > 0";

        try (Connection conn = DatabaseConection.getConnection();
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

    // Insertar nuevo registro en el historial de sensores
    public static void insertarHistorial(int idZona, String nombreSensor,String tipo, double umbral, double dato, LocalDateTime fechaHora) {
        String query = "INSERT INTO HistorialSensor (idZona, nombreSensor, tipo, umbral, dato, fecha) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona);
            stmt.setString(2, nombreSensor); // Nombre del sensor dinámico
            stmt.setString(3, tipo); // Se guarda como umbral para mantener coherencia
            stmt.setDouble(4, umbral);
            stmt.setDouble(5, dato);
            stmt.setTimestamp(6, Timestamp.valueOf(fechaHora));

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Registro guardado: " + tipo + " | Umbral: " + umbral + " | Dato: " + dato);
            } else {
                System.out.println("⚠️ No se guardó el registro.");
            }

        } catch (SQLException e) {
            System.err.println("Error al insertar historial de sensores: " + e.getMessage());
        }
    }
    public static HistorialSensor obtenerUltimaTemperaturaPorZona(int idZona) {
        String query = "SELECT * FROM HistorialSensor WHERE tipo = 'Temperatura' AND idZona = ? ORDER BY fecha DESC LIMIT 1";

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

    //----------------------------------- Obtener solo registros de temperatura por zona------------------------------
    public static List<HistorialSensor> obtenerTemperaturasPorZona(int idZona) {
        List<HistorialSensor> lista = new ArrayList<>();
        String query = "SELECT * FROM HistorialSensor WHERE tipo = 'Temperatura' AND idZona = ? ORDER BY fecha DESC";


        try (Connection conn = DatabaseConection.getConnection();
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
        String query = "SELECT * FROM HistorialSensor WHERE tipo = 'Humedad' AND idZona = ? ORDER BY fecha DESC";


        try (Connection conn = DatabaseConection.getConnection();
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
    //------------------------------- Ajustes UMBRAL -----------------------------------------------
    // Método genérico para obtener el último umbral de cualquier sensor

    // MÉTODO GENÉRICO CORREGIDO
    private static Double obtenerUltimoUmbral(String tipoSensor, int idZona) {
        String query = "SELECT umbral FROM HistorialSensor WHERE tipo = ? AND idZona = ? ORDER BY fecha DESC LIMIT 1";

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, tipoSensor.toLowerCase()); // usar minúscula por consistencia
            stmt.setInt(2, idZona);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Double umbral = rs.getDouble("umbral");
                System.out.println("🔍 Umbral de " + tipoSensor + " para zona " + idZona + ": " + umbral);
                return umbral;
            } else {
                System.out.println("⚠️ No se encontró un umbral para " + tipoSensor + " en zona " + idZona);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error obteniendo umbral para " + tipoSensor + ": " + e.getMessage());
        }
        return null;
    }

    // MÉTODOS PÚBLICOS ACTUALIZADOS
    public static Double obtenerUltimaTemperaturaLimite(int idZona) {
        return obtenerUltimoUmbral("Temperatura", idZona);
    }

    public static Double obtenerUltimaHumedadLimite(int idZona) {
        return obtenerUltimoUmbral("Humedad", idZona);
    }

    public static void actualizarUmbral(int idZona, String tipo, double nuevoUmbral) {
        String checkQuery = "SELECT COUNT(*) FROM HistorialSensor WHERE idZona = ? AND tipo = ?";
        String updateQuery = "UPDATE HistorialSensor SET umbral = ?, fecha = ? WHERE idZona = ? AND tipo = ?";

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
                System.out.println("⚠️ No se encontró el registro. Insertando nuevo...");
                insertarHistorial(idZona, "Sensor-" + tipo, tipo, nuevoUmbral, 0.0, LocalDateTime.now());
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar umbral: " + e.getMessage());
        }
    }
    //--------------Crear lista con las mayores temperaturas por dia ------
    public static List<Double> obtenerTemperaturasPorDia(int idZona) {
        String query = "SELECT DATE(fecha) AS fecha, MAX(dato) AS mayorTemperatura " +
                "FROM HistorialSensor " +
                "WHERE tipo = 'Temperatura' AND idZona = ? " +
                "GROUP BY DATE(fecha) " +
                "ORDER BY DATE(fecha)";

        List<Double> temperaturasPorDia = new ArrayList<>();

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona); // Set the zona parameter

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                double mayorTemperatura = rs.getDouble("mayorTemperatura");
                temperaturasPorDia.add(mayorTemperatura);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener temperaturas por día: " + e.getMessage());
        }

        return temperaturasPorDia;
    }
    public static List<Double> obtenerHumedadesPorDia(int idZona) {
        String query = "SELECT DATE(fecha) AS fecha, MAX(dato) AS mayorHumedad " +
                "FROM HistorialSensor " +
                "WHERE tipo = 'humedad' AND idZona = ? " +
                "GROUP BY DATE(fecha) " +
                "ORDER BY DATE(fecha)";

        List<Double> humedadesPorDia = new ArrayList<>();

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idZona); // Set the zona parameter

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                double mayorHumedad = rs.getDouble("mayorHumedad");
                humedadesPorDia.add(mayorHumedad);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener humedades por día: " + e.getMessage());
        }

        return humedadesPorDia;
    }

// ------------------------------------------------------------------------
    // Métodos adicionales para “sensores disponibles/inactivos” y “últimos datos”
    // ------------------------------------------------------------------------

    /**
     * Devuelve los últimos 'limit' registros de una zona, ordenados por fecha descendente.
     */
    public static List<HistorialSensor> obtenerUltimosDatosPorZona(int idZona, int limit) {
        List<HistorialSensor> lista = new ArrayList<>();
        String query = "SELECT * FROM HistorialSensor WHERE idZona = ? ORDER BY fecha DESC LIMIT ?";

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

    /**
     * Sensores que han registrado datos en las últimas 24 horas (zona específica).
     * Definición de "disponibles" = cualquier sensor con un registro posterior a NOW() - 1 día.
     */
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

    /**
     * Sensores que NO han registrado datos en las últimas 24 horas (pero alguna vez sí lo hicieron).
     * Definición de "inactivos" = cualquier sensor con registros anteriores a NOW() - 1 día,
     * pero que no aparece en las últimas 24 horas.
     */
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