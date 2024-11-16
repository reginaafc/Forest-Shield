package pojo;

public class Ciudadano extends Usuario {

    public Ciudadano(String nombre, String email) {
        super(nombre, email);
    }

    @Override
    public String getRol() {
        return "Ciudadano";
    }

    // Métodos específicos para el ciudadano
    public void recibirAlerta() {
        System.out.println("Recibiendo alerta...");
    }
}
