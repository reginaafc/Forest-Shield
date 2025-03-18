package controller;

import javafx.application.Platform;
import model.Mensaje;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MensajeDAO {
    private static final String URL = "jdbc:mariadb://localhost:3306/forest_shield";
    private static final String USER = "root";
    private static final String PASSWORD = "123456";

    public static void insertMensaje(Mensaje mensaje) {
        String query = "INSERT INTO Chatea (ID_emisor, ID_receptor, contenido, fechaEnvio) VALUES (?, ?, ?, NOW())";

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, mensaje.getRemitente());
            stmt.setInt(2, mensaje.getDestinatario());
            stmt.setString(3, mensaje.getContenido());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static List<Mensaje> cacheMensajes = new ArrayList<>();

    public static List<Mensaje> getHistorialMensajes(int idUsuario1, int idUsuario2) {
        if (!cacheMensajes.isEmpty()) {
            return cacheMensajes; // Si ya tenemos los mensajes en memoria, no recargamos
        }

        List<Mensaje> mensajes = new ArrayList<>();
        String query = "SELECT * FROM Chatea WHERE (ID_emisor = ? AND ID_receptor = ?) OR (ID_emisor = ? AND ID_receptor = ?) ORDER BY fechaEnvio ASC";

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idUsuario1);
            stmt.setInt(2, idUsuario2);
            stmt.setInt(3, idUsuario2);
            stmt.setInt(4, idUsuario1);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    mensajes.add(new Mensaje(
                            rs.getInt("ID_mensaje"),
                            rs.getInt("ID_emisor"),
                            rs.getInt("ID_receptor"),
                            rs.getString("contenido"),
                            rs.getTimestamp("fechaEnvio").toLocalDateTime()
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo historial de mensajes: " + e.getMessage());
        }

        cacheMensajes = mensajes; // Guardamos en caché
        return mensajes;
    }

}