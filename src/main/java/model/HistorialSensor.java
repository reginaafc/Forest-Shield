package model;

public class HistorialSensor {
    private String nombre;
    private double temperatura;
    private double humedad;
    private String fechaHora;
    private String ubicacion;

    // Constructor vacío (necesario para Gson)
    public HistorialSensor() {}

    // Constructor completo
    public HistorialSensor(String nombre, double temperatura, double humedad, String fechaHora, String ubicacion) {
        this.nombre = nombre;
        this.temperatura = temperatura;
        this.humedad = humedad;
        this.fechaHora = fechaHora;
        this.ubicacion = ubicacion;
    }

    // Getters y Setters
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(double temperatura) {
        this.temperatura = temperatura;
    }

    public double getHumedad() {
        return humedad;
    }

    public void setHumedad(double humedad) {
        this.humedad = humedad;
    }

    public String getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(String fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    // Sobrescribir toString para facilitar la impresión
    @Override
    public String toString() {
        return "HistorialSensor{" +
                "nombre='" + nombre + '\'' +
                ", temperatura=" + temperatura +
                ", humedad=" + humedad +
                ", fechaHora='" + fechaHora + '\'' +
                ", ubicacion='" + ubicacion + '\'' +
                '}';
    }
}