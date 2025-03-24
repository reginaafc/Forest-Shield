package model;

import java.time.LocalDateTime;

public class Mensaje {
    private int idMensaje; // Cambiado de String a int
    private int remitente; // Cambiado de String a int (ID de Usuario)
    private int destinatario; // Cambiado de String a int (ID de Usuario)
    private String contenido;
    private LocalDateTime fechaEnvio;

    public Mensaje(int idMensaje, int remitente, int destinatario, String contenido, LocalDateTime fechaEnvio) {
        this.idMensaje = idMensaje;
        this.remitente = remitente;
        this.destinatario = destinatario;
        this.contenido = contenido;
        this.fechaEnvio = fechaEnvio;
    }

    // Getters y Setters
    public int getIdMensaje() {
        return idMensaje;
    }
    public void setIdMensaje(int idMensaje) {
        this.idMensaje = idMensaje;
    }
    public int getRemitente() {
        return remitente;
    }

    public void setRemitente(int remitente) {
        this.remitente = remitente;
    }

    public int getDestinatario() {
        return destinatario;
    }

    public void setDestinatario(int destinatario) {
        this.destinatario = destinatario;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public LocalDateTime getFechaEnvio() {
        return fechaEnvio;
    }

    public void setFechaEnvio(LocalDateTime fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }

}
