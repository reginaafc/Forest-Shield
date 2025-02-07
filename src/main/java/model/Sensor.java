package model;

import java.time.LocalDateTime;

public class Sensor {
    private String id;
    private String tipo; // Ej: "Temperatura", "Humedad", "Llama"
    private double umbral;
    private boolean activo;
    private LocalDateTime ultimaLectura;
    private String ubicacion;

    public Sensor(String id, String tipo, double umbral, boolean activo, LocalDateTime ultimaLectura, String ubicacion) {
        this.id = id;
        this.tipo = tipo;
        this.umbral = umbral;
        this.activo = activo;
        this.ultimaLectura = ultimaLectura;
        this.ubicacion = ubicacion;
    }

    // Getters y Setters
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getTipo() {
        return tipo;
    }
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
    public double getUmbral() {
        return umbral;
    }
    public void setUmbral(double umbral) {
        this.umbral = umbral;
    }
    public boolean isActivo() {
        return activo;
    }
    public void setActivo(boolean activo) {
        this.activo = activo;
    }
    public LocalDateTime getUltimaLectura() {
        return ultimaLectura;
    }
    public void setUltimaLectura(LocalDateTime ultimaLectura) {
        this.ultimaLectura = ultimaLectura;
    }
    public String getUbicacion() {
        return ubicacion;
    }
    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

}
