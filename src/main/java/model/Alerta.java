package model;

import java.time.LocalDateTime;

public class Alerta {
    private String id;
    private String idSensor;
    private String descripcion;
    private LocalDateTime fechaHora;
    private String nivelRiesgo; // Bajo, Medio, Alto

    public Alerta(String id, String idSensor, String descripcion, LocalDateTime fechaHora, String nivelRiesgo) {
        this.id = id;
        this.idSensor = idSensor;
        this.descripcion = descripcion;
        this.fechaHora = fechaHora;
        this.nivelRiesgo = nivelRiesgo;
    }

    // Getters y Setters
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getIdSensor() {
        return idSensor;
    }
    public void setIdSensor(String idSensor) {
        this.idSensor = idSensor;
    }
    public String getDescripcion() {
        return descripcion;
    }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    public LocalDateTime getFechaHora() {
        return fechaHora;
    }
    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }
    public String getNivelRiesgo() {
        return nivelRiesgo;
    }
    public void setNivelRiesgo(String nivelRiesgo) {
        this.nivelRiesgo = nivelRiesgo;
    }

}
