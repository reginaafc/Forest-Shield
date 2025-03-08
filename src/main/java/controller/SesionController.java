package controller;

import model.HistorialSensor;
import model.Usuario;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SesionController {
    // Manejo de sesion activa
    private static Usuario usuarioLogueado;

    public static Usuario getUsuarioLogueado() {
        return usuarioLogueado;
    }

    public static void setUsuarioLogueado(Usuario usuario) {
        usuarioLogueado = usuario;
    }

    public static void cerrarSesion() {
        usuarioLogueado = null;
    }

    public static int obtenerIdZonaUsuario(int userId) {
        String query = "SELECT ID_zona FROM Pertenece WHERE ID_usuario = ? LIMIT 1";

        try (Connection conn = DriverManager.getConnection("jdbc:mariadb://localhost:3306/forest_shield", "root", "");
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("ID_zona");
            }

        } catch (SQLException e) {
            System.err.println("Error obteniendo ID de zona del usuario: " + e.getMessage());
        }

        return -1; // Si no se encuentra, devuelve -1
    }

}
