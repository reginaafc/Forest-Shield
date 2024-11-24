package model;

public class Usuario {
    private String nombre;
    private String rol; // ADMIN, GUARDIA, CIUDADANO
    private String email;
    private String password;

    public Usuario(String nombre, String rol, String email, String password) {
        this.nombre = nombre;
        this.rol = rol;
        this.email = email;
        this.password = password;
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

}