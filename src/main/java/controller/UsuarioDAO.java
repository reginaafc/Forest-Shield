package controller;

import model.Usuario;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {
    private static final String URL = "jdbc:mariadb://localhost:3306/forest_shield";
    private static final String USER = "root";
    private static final String PASSWORD = "";


    // Insertar un usuario y asignarlo a una zona (ahora directamente en la tabla Usuario)
    public static void insertarUsuario(Usuario usuario, int idZona) {
        String queryUsuario = "INSERT INTO Usuario (nombre, rol, email, password, idZona) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(queryUsuario, Statement.RETURN_GENERATED_KEYS)) {

            // Insertar usuario
            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getRol());
            stmt.setString(3, usuario.getEmail());
            String passwordPlano = usuario.getPassword();
            if (passwordPlano == null || passwordPlano.trim().isEmpty()) {
                throw new IllegalArgumentException("La contraseña no puede estar vacía al insertar un nuevo usuario.");
            }
            stmt.setString(4, BCrypt.hashpw(passwordPlano, BCrypt.gensalt()));

            stmt.setInt(5, idZona);
            stmt.executeUpdate();

            // Obtener el ID generado
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                int userId = rs.getInt(1);
                usuario.setId(userId); // Asignamos el ID al objeto Usuario

                System.out.println("Usuario insertado y asignado a la zona correctamente.");
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar usuario: " + e.getMessage());
        }
    }

    // Obtener todos los usuarios con su zona
    public static List<Usuario> obtenerUsuarios() {
        List<Usuario> usuarios = new ArrayList<>();
        String query = "SELECT ID, nombre, rol, email, password, idZona FROM Usuario";

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                usuarios.add(new Usuario(
                        rs.getInt("ID"),
                        rs.getString("nombre"),
                        rs.getString("rol"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getInt("idZona")
                ));
            }

        } catch (SQLException e) {
            System.err.println("Error obteniendo usuarios: " + e.getMessage());
        }
        return usuarios;
    }


    // Eliminar usuario
    public static void eliminarUsuario(int id) {
        String queryUsuario = "DELETE FROM Usuario WHERE ID = ?";

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(queryUsuario)) {

            // Eliminar usuario
            stmt.setInt(1, id);
            stmt.executeUpdate();

            System.out.println("Usuario eliminado correctamente.");
        } catch (SQLException e) {
            System.err.println("Error al eliminar usuario: " + e.getMessage());
        }
    }

    // Actualizar usuario
    public static void actualizarUsuario(Usuario usuario, int idZona) {
        String query;
        boolean actualizarPassword = usuario.getPassword() != null && !usuario.getPassword().isEmpty();

        if (actualizarPassword) {
            query = "UPDATE Usuario SET nombre = ?, rol = ?, email = ?, password = ?, idZona = ? WHERE ID = ?";
        } else {
            query = "UPDATE Usuario SET nombre = ?, rol = ?, email = ?, idZona = ? WHERE ID = ?";
        }

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getRol());
            stmt.setString(3, usuario.getEmail());
            stmt.setString(4, usuario.getPassword()); // que ya viene hasheada



            stmt.executeUpdate();
            System.out.println("Usuario actualizado correctamente.");

        } catch (SQLException e) {
            System.err.println("Error al actualizar usuario: " + e.getMessage());
        }
    }



    // Obtener usuario por email
    public static Usuario obtenerUsuarioPorEmail(String email) {
        String query = "SELECT * FROM Usuario WHERE email = ?";

        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Usuario(
                        rs.getInt("ID"),
                        rs.getString("nombre"),
                        rs.getString("rol"),
                        rs.getString("email"),
                        rs.getString("password"), // 🔥 Aquí se obtiene la contraseña hasheada
                        rs.getInt("idZona")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener usuario por email: " + e.getMessage());
        }

        return null;
    }


    // Obtener el ID de la zona de un usuario dado su ID de usuario
    public static int obtenerIdZonaPorUsuario(int idUsuario) {
        String query = "SELECT idZona FROM Usuario WHERE ID = ?";
        try (Connection conn = DatabaseConection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, idUsuario);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("idZona");
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo ID de zona del usuario: " + e.getMessage());
        }
        return -1; // Retorna -1 si no se encuentra el usuario o la zona
    }

}
