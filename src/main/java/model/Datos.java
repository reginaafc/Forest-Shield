package model;

public class Datos {
    private double temperatura;
    private double humedad;

    // Constructor vacío
    public Datos() {
    }

    // Constructor con parámetros
    public Datos(double temperatura, double humedad) {
        this.temperatura = temperatura;
        this.humedad = humedad;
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

    // Método toString para mostrar los datos
    @Override
    public String toString() {
        return "Datos{" +
                "temperatura=" + temperatura +
                ", humedad=" + humedad +
                '}';
    }
}
