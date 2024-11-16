package pojo;

import java.time.LocalDateTime;

public class Alerta {
    private String mensaje;
    private LocalDateTime fechaHora;
    private String nivelRiesgo; // Ejemplo: Bajo, Moderado, Alto

    // Constructor
    public Alerta(String mensaje, LocalDateTime fechaHora, String nivelRiesgo) {
        this.mensaje = mensaje;
        this.fechaHora = fechaHora;
        this.nivelRiesgo = nivelRiesgo;
    }

    // Getters y setters
    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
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

    @Override
    public String toString() {
        return "Alerta{" +
                "mensaje='" + mensaje + '\'' +
                ", fechaHora=" + fechaHora +
                ", nivelRiesgo='" + nivelRiesgo + '\'' +
                '}';
    }
}
