package edu.upc.dsa.util;

import java.util.regex.Pattern;

/**
 * Reglas de validacion de los formularios (issue #32).
 * Son las mismas que comprueba la web en public/js/validacion.js.
 * Cada metodo devuelve null si el dato es correcto, o el mensaje de error.
 */
public class Validador {

    public static final int NOMBRE_MIN = 3;
    public static final int NOMBRE_MAX = 20;
    public static final int PASSWORD_MIN = 4;
    public static final int PASSWORD_MAX = 50;
    public static final int EMAIL_MAX = 100;
    public static final int CANTIDAD_MAX = 99;

    private static final Pattern NOMBRE = Pattern.compile("^[A-Za-z0-9_]+$");
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private Validador() {
    }

    public static String validarNombre(String nombre) {
        if (vacio(nombre)) return "Falta el nombre";
        if (nombre.length() < NOMBRE_MIN || nombre.length() > NOMBRE_MAX)
            return "El nombre debe tener entre " + NOMBRE_MIN + " y " + NOMBRE_MAX + " caracteres";
        if (!NOMBRE.matcher(nombre).matches())
            return "El nombre solo puede tener letras, numeros y _";
        return null;
    }

    public static String validarEmail(String email) {
        if (vacio(email)) return "Falta el email";
        if (email.length() > EMAIL_MAX || !EMAIL.matcher(email).matches())
            return "El email no es valido";
        return null;
    }

    public static String validarPassword(String password) {
        if (vacio(password)) return "Falta la contraseña";
        if (password.length() < PASSWORD_MIN || password.length() > PASSWORD_MAX)
            return "La contraseña debe tener entre " + PASSWORD_MIN + " y " + PASSWORD_MAX + " caracteres";
        return null;
    }

    public static String validarCantidad(int cantidad) {
        if (cantidad < 1 || cantidad > CANTIDAD_MAX)
            return "La cantidad debe estar entre 1 y " + CANTIDAD_MAX;
        return null;
    }

    /** Devuelve el primer error de la lista, o null si todos son correctos. */
    public static String primerError(String... errores) {
        for (String e : errores) {
            if (e != null) return e;
        }
        return null;
    }

    private static boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }
}
