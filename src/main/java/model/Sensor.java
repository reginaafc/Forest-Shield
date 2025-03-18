package model;

import java.time.LocalDateTime;

public class Sensor {
    private int id;
    private int idZona; // Agregado
    private String tipo;
    private double umbral;
    private boolean activo;
    private LocalDateTime ultimaLectura;
    private String ubicacion;

    public Sensor(int id, int idZona, String tipo, double umbral, boolean activo, LocalDateTime ultimaLectura, String ubicacion) {
        this.id = id;
        this.idZona = idZona;
        this.tipo = tipo;
        this.umbral = umbral;
        this.activo = activo;
        this.ultimaLectura = ultimaLectura;
        this.ubicacion = ubicacion;
    }

    // Getters y setters
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public int getIdZona() {
        return idZona;
    }
    public void setIdZona(int idZona) {
        this.idZona = idZona;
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

