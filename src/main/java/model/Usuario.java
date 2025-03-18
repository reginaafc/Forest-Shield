package model;
import org.mindrot.jbcrypt.BCrypt;


public class Usuario {
    private int id;
    private String nombre;
    private String rol; // ADMIN, GUARDIA, CIUDADANO
    private String email;
    private String password;
    private int idZona;

    // Constructor vacío
    public Usuario() {}

    public Usuario(int id, String nombre, String rol, String email, String password, int idZona) {
        this.id = id;
        this.nombre = nombre;
        this.rol = rol;
        this.email = email;
        this.password = hashPassword(password);
        this.idZona = idZona;
    }

    public Usuario(int id, String nombre, String rol, String email, String password) {
        this.id = id;
        this.nombre = nombre;
        this.rol = rol;
        this.email = email;
        this.password = hashPassword(password);
        this.idZona = -1;  // Valor por defecto indicando que no tiene zona asignada
    }

    // 🔐 Método para encriptar contraseñas con BCrypt
    private String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    public boolean verificarPassword(String passwordIngresada) {
        return BCrypt.checkpw(passwordIngresada, this.password);
    }

    public String getPassword() { return password; } // ⚠️ No exponer contraseñas reales
    public void setPassword(String password) { this.password = hashPassword(password); } // Encriptar siempre


    // Getters y Setters
    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public String getRol() {
        return rol;
    }
    public void setRol(String rol) {
        this.rol = rol;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdZona() { return idZona; }
    public void setIdZona(int idZona) { this.idZona = idZona; }
}