package model;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {
    private static final String URL = "jdbc:mariadb://localhost:3306/forest_shield";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Agrega tu contraseña si tienes una

    // Insertar un usuario y asignarlo a una zona
    public static void insertarUsuario(Usuario usuario, int idZona) {
        String queryUsuario = "INSERT INTO Usuario (nombre, rol, email, password) VALUES (?, ?, ?, ?)";
        String queryPertenece = "INSERT INTO Pertenece (ID_usuario, ID_zona) VALUES (?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmtUsuario = conn.prepareStatement(queryUsuario, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement stmtPertenece = conn.prepareStatement(queryPertenece)) {

            // Insertar usuario
            stmtUsuario.setString(1, usuario.getNombre());
            stmtUsuario.setString(2, usuario.getRol());
            stmtUsuario.setString(3, usuario.getEmail());
            stmtUsuario.setString(4, usuario.getPassword());
            stmtUsuario.executeUpdate();

            // Obtener el ID generado
            ResultSet rs = stmtUsuario.getGeneratedKeys();
            if (rs.next()) {
                int userId = rs.getInt(1);

                // Insertar relación en `Pertenece`
                stmtPertenece.setInt(1, userId);
                stmtPertenece.setInt(2, idZona);
                stmtPertenece.executeUpdate();

                System.out.println("✅ Usuario insertado y asignado a la zona correctamente.");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al insertar usuario: " + e.getMessage());
        }
    }

    // Obtener todos los usuarios con su zona
    public static List<Usuario> obtenerUsuarios() {
        List<Usuario> usuarios = new ArrayList<>();
        String query = "SELECT Usuario.ID, Usuario.nombre, Usuario.rol, Usuario.email, Usuario.password, " +
                "COALESCE(Pertenece.ID_zona, -1) AS idZona " +
                "FROM Usuario " +
                "LEFT JOIN Pertenece ON Usuario.ID = Pertenece.ID_usuario";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Usuario usuario = new Usuario(
                        rs.getInt("ID"),
                        rs.getString("nombre"),
                        rs.getString("rol"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getInt("idZona") // Ahora obtenemos el ID de la zona en lugar del nombre
                );
                usuarios.add(usuario);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error obteniendo usuarios: " + e.getMessage());
        }
        return usuarios;
    }


    // Eliminar usuario y su relación en `Pertenece`
    public static void eliminarUsuario(int id) {
        String queryPertenece = "DELETE FROM Pertenece WHERE ID_usuario = ?";
        String queryUsuario = "DELETE FROM Usuario WHERE ID = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmtPertenece = conn.prepareStatement(queryPertenece);
             PreparedStatement stmtUsuario = conn.prepareStatement(queryUsuario)) {

            // Eliminar relación en `Pertenece`
            stmtPertenece.setInt(1, id);
            stmtPertenece.executeUpdate();

            // Eliminar usuario
            stmtUsuario.setInt(1, id);
            stmtUsuario.executeUpdate();

            System.out.println("✅ Usuario eliminado correctamente.");
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar usuario: " + e.getMessage());
        }
    }

    public static void actualizarUsuario(Usuario usuario, int idZona) {
        String queryUsuario = "UPDATE Usuario SET nombre = ?, rol = ?, email = ?, password = ? WHERE ID = ?";
        String queryPertenece = "UPDATE Pertenece SET ID_zona = ? WHERE ID_usuario = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmtUsuario = conn.prepareStatement(queryUsuario);
             PreparedStatement stmtPertenece = conn.prepareStatement(queryPertenece)) {

            // Actualizar los datos del usuario
            stmtUsuario.setString(1, usuario.getNombre());
            stmtUsuario.setString(2, usuario.getRol());
            stmtUsuario.setString(3, usuario.getEmail());
            stmtUsuario.setString(4, usuario.getPassword());
            stmtUsuario.setInt(5, usuario.getId());
            stmtUsuario.executeUpdate();

            // Actualizar la zona en Pertenece
            stmtPertenece.setInt(1, idZona);
            stmtPertenece.setInt(2, usuario.getId());
            stmtPertenece.executeUpdate();

            System.out.println("Usuario actualizado correctamente.");

        } catch (SQLException e) {
            System.err.println("Error al actualizar usuario: " + e.getMessage());
        }
    }

    public static Usuario obtenerUsuarioPorCredenciales(String email, String password) {
        String query = "SELECT * FROM Usuario WHERE email = ? AND password = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, email);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Usuario(
                        rs.getInt("ID"),
                        rs.getString("nombre"),
                        rs.getString("rol"),
                        rs.getString("email"),
                        rs.getString("password")  // ⚠️ NOTA: Idealmente la contraseña debería estar encriptada
                );
            }

        } catch (SQLException e) {
            System.err.println("❌ Error validando credenciales: " + e.getMessage());
        }
        return null;  // Si no se encontró el usuario, devuelve null
    }

    public static Usuario obtenerUsuarioPorEmail(String email) {
        String query = "SELECT * FROM Usuario WHERE email = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Usuario(
                        rs.getInt("ID"),
                        rs.getString("nombre"),
                        rs.getString("rol"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getInt("ID_zona")
                );
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener usuario por email: " + e.getMessage());
        }

        return null;  // Si no se encuentra, se devuelve null
    }

}

