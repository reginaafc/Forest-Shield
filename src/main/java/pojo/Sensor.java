package pojo;

public class Sensor {
    private String tipo; // Temperatura, Humedad, Llama
    private String ubicacion;
    private boolean activo;
    private double ultimoValor;

    // Constructor
    public Sensor(String tipo, String ubicacion, boolean activo, double ultimoValor) {
        this.tipo = tipo;
        this.ubicacion = ubicacion;
        this.activo = activo;
        this.ultimoValor = ultimoValor;
    }

    // Getters y setters
    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public double getUltimoValor() {
        return ultimoValor;
    }

    public void setUltimoValor(double ultimoValor) {
        this.ultimoValor = ultimoValor;
    }

    @Override
    public String toString() {
        return "Sensor{" +
                "tipo='" + tipo + '\'' +
                ", ubicacion='" + ubicacion + '\'' +
                ", activo=" + activo +
                ", ultimoValor=" + ultimoValor +
                '}';
    }
}
