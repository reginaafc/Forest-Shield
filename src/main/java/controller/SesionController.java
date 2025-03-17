package controller;

import model.HistorialSensor;
import model.Usuario;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SesionController {
    // Manejo de sesion activa
    private static Usuario usuarioLogueado;

    public static Usuario getUsuarioLogueado() {
        return usuarioLogueado;
    }

    public static void setUsuarioLogueado(Usuario usuario) {
        usuarioLogueado = usuario;
    }

    public static void cerrarSesion() {
        usuarioLogueado = null;
    }

    public static int obtenerIdZonaUsuario(int userId) {

        return -1; // Si no se encuentra, devuelve -1
    }

}
