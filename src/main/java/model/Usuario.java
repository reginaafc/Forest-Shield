package model;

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
        this.password = password;
        this.idZona = idZona;
    }

    // 🔹 Constructor sin idZona (cuando aún no se ha asignado una zona)
    public Usuario(int id, String nombre, String rol, String email, String password) {
        this.id = id;
        this.nombre = nombre;
        this.rol = rol;
        this.email = email;
        this.password = password;
        this.idZona = -1;  // Valor por defecto indicando que no tiene zona asignada
    }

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
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdZona() { return idZona; }
    public void setIdZona(int idZona) { this.idZona = idZona; }
}