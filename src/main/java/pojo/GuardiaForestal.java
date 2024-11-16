package pojo;

public class GuardiaForestal extends Usuario {

    public GuardiaForestal(String nombre, String email) {
        super(nombre, email);
    }

    @Override
    public String getRol() {
        return "Guardia Forestal";
    }

    // Métodos específicos para el guardia forestal
    public void responderAlerta() {
        System.out.println("Respondiendo a alerta...");
    }
}
