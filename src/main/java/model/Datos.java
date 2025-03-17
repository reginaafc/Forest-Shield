package model;

public class Datos {
    private double temperatura;
    private double humedad;
    private String ubicacion;

    // Constructor vacío
    public Datos() {
    }

    // Constructor con parámetros
    public Datos(double temperatura, double humedad, String ubicacion) {
        this.temperatura = temperatura;
        this.humedad = humedad;
        this.ubicacion = ubicacion;
    }

    // Getters y Setters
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

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    // Método toString para mostrar los datos
    @Override
    public String toString() {
        return "Datos{" +
                "temperatura=" + temperatura +
                ", humedad=" + humedad +
                '}';
    }
}
