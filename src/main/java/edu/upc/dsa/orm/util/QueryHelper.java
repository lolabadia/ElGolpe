package edu.upc.dsa.orm.util;

import edu.upc.dsa.orm.ORMException;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Construye las sentencias SQL de una clase. Solo genera texto (con ? para los valores),
 * no toca la base de datos: por eso se puede probar sin MariaDB.
 */
public class QueryHelper {

    private QueryHelper() {
    }

    /** INSERT INTO usuario (nombre, email) VALUES (?, ?). Con conId=false se salta el id (lo pone la BD). */
    public static String insert(Class<?> clase, boolean conId) {
        List<String> columnas = new ArrayList<>();
        for (Field f : ObjectHelper.campos(clase)) {
            if (!conId && f.getName().equals(ObjectHelper.CAMPO_ID)) continue;
            columnas.add(f.getName());
        }
        StringBuilder interrogantes = new StringBuilder();
        for (int i = 0; i < columnas.size(); i++) {
            if (i > 0) interrogantes.append(", ");
            interrogantes.append("?");
        }
        return "INSERT INTO " + ObjectHelper.tabla(clase) + " (" + String.join(", ", columnas) + ") VALUES ("
                + interrogantes + ")";
    }

    /** SELECT * FROM usuario WHERE id = ? */
    public static String selectPorId(Class<?> clase) {
        exigirId(clase);
        return "SELECT * FROM " + ObjectHelper.tabla(clase) + " WHERE " + ObjectHelper.CAMPO_ID + " = ?";
    }

    /** SELECT * FROM usuario [WHERE a = ? AND b = ?] [ORDER BY id] */
    public static String select(Class<?> clase, List<String> columnasFiltro) {
        StringBuilder sb = new StringBuilder("SELECT * FROM " + ObjectHelper.tabla(clase));
        sb.append(where(columnasFiltro));
        if (ObjectHelper.campoId(clase) != null) sb.append(" ORDER BY ").append(ObjectHelper.CAMPO_ID);
        return sb.toString();
    }

    /** UPDATE usuario SET nombre = ?, email = ? WHERE id = ? */
    public static String update(Class<?> clase) {
        exigirId(clase);
        List<String> sets = new ArrayList<>();
        for (Field f : ObjectHelper.campos(clase)) {
            if (f.getName().equals(ObjectHelper.CAMPO_ID)) continue;
            sets.add(f.getName() + " = ?");
        }
        return "UPDATE " + ObjectHelper.tabla(clase) + " SET " + String.join(", ", sets)
                + " WHERE " + ObjectHelper.CAMPO_ID + " = ?";
    }

    /** DELETE FROM usuario WHERE id = ? */
    public static String deletePorId(Class<?> clase) {
        exigirId(clase);
        return "DELETE FROM " + ObjectHelper.tabla(clase) + " WHERE " + ObjectHelper.CAMPO_ID + " = ?";
    }

    /** DELETE FROM usuario */
    public static String deleteTodo(Class<?> clase) {
        return "DELETE FROM " + ObjectHelper.tabla(clase);
    }

    /** SELECT COUNT(*) FROM usuario */
    public static String contar(Class<?> clase) {
        return "SELECT COUNT(*) FROM " + ObjectHelper.tabla(clase);
    }

    /** ALTER TABLE usuario AUTO_INCREMENT = 1 */
    public static String reiniciarId(Class<?> clase) {
        return "ALTER TABLE " + ObjectHelper.tabla(clase) + " AUTO_INCREMENT = 1";
    }

    private static String where(List<String> columnas) {
        if (columnas == null || columnas.isEmpty()) return "";
        List<String> condiciones = new ArrayList<>();
        for (String c : columnas) condiciones.add(c + " = ?");
        return " WHERE " + String.join(" AND ", condiciones);
    }

    private static void exigirId(Class<?> clase) {
        if (ObjectHelper.campoId(clase) == null) {
            throw new ORMException(clase.getSimpleName() + " no tiene campo 'id': no se puede usar por id");
        }
    }
}
