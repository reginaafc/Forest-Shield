package model;

import java.time.LocalDateTime;

public class HistorialSensor {
    private int idHistorial;
    private int idZona; // Agregado
    private String nombreSensor;
    private double umbral;
    private String tipo;
    private double dato;
    private LocalDateTime fecha;

    // Constructor vacío (necesario para Gson)
    public HistorialSensor() {}

    // Constructor con ID
    public HistorialSensor(int idHistorial, int idZona, String nombreSensor, double umbral, String tipo, double dato, LocalDateTime fecha) {
        this.idHistorial = idHistorial;
        this.idZona = idZona;
        this.nombreSensor = nombreSensor;
        this.umbral = umbral;
        this.tipo = tipo;
        this.dato = dato;
        this.fecha = fecha;
    }

    // Getters y Setters
    public int getIdHistorial() {
        return idHistorial;
    }
    public void setIdHistorial(int idHistorial) {
        this.idHistorial = idHistorial;
    }

    public int getIdZona() {
        return idZona;
    }
    public void setIdZona(int idZona) {
        this.idZona = idZona;
    }

    public String getNombreSensor() {
        return nombreSensor;
    }
    public void setNombreSensor(String nombreSensor) {
        this.nombreSensor = nombreSensor;
    }

    public double getUmbral() {
        return umbral;
    }

    public void setUmbral(double umbral) {
        this.umbral = umbral;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public double getDato() {
        return dato;
    }

    public void setDato(double dato) {
        this.dato = dato;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }


    // Sobrescribir toString para facilitar la impresión
    @Override
    public String toString() {
        return "HistorialSensor{" +
                "id='" + idHistorial + '\'' +
                ", zona=" + idZona +
                ", nombre=" + nombreSensor +
                ", umbral='" + umbral + '\'' +
                ", tipo='" + tipo + '\'' +
                ", dato='" + dato + '\'' +
                ", fecha='" + fecha + '\'' +
                '}';
    }

    public double getValor() {
        return dato;    
    }
}