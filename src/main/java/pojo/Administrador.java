package pojo;

public class Administrador extends Usuario {

    public Administrador(String nombre, String email) {
        super(nombre, email);
    }

    @Override
    public String getRol() {
        return "Administrador";
    }

    // Métodos específicos para el administrador
    public void gestionarSensores() {
        System.out.println("Gestionando sensores...");
    }
}
