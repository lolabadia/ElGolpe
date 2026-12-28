package edu.upc.dsa.orm.util;

import edu.upc.dsa.orm.ORMException;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Saca por reflexion los datos de una clase del modelo.
 * La tabla se llama como la clase (EntradaInventario -> entrada_inventario), las columnas como los
 * atributos y la clave primaria es el atributo "id".
 */
public class ObjectHelper {

    public static final String CAMPO_ID = "id";

    /** Nombre de la tabla de una clase. */
    public static String tabla(Class<?> clase) {
        String nombre = clase.getSimpleName();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < nombre.length(); i++) {
            char ch = nombre.charAt(i);
            if (Character.isUpperCase(ch) && i > 0) sb.append('_');
            sb.append(Character.toLowerCase(ch));
        }
        return sb.toString();
    }

    /** Atributos que se guardan en BD: todos menos los static y los transient. */
    public static List<Field> campos(Class<?> clase) {
        List<Field> lista = new ArrayList<>();
        for (Field f : clase.getDeclaredFields()) {
            int m = f.getModifiers();
            if (Modifier.isStatic(m) || Modifier.isTransient(m) || f.isSynthetic()) continue;
            f.setAccessible(true);
            lista.add(f);
        }
        return lista;
    }

    /** El atributo "id" o null si la clase no lo tiene. */
    public static Field campoId(Class<?> clase) {
        for (Field f : campos(clase)) {
            if (f.getName().equals(CAMPO_ID)) return f;
        }
        return null;
    }

    /** El atributo con ese nombre. Si no existe lanza una excepcion. */
    public static Field campo(Class<?> clase, String nombre) {
        for (Field f : campos(clase)) {
            if (f.getName().equals(nombre)) return f;
        }
        throw new ORMException("la clase " + clase.getSimpleName() + " no tiene el campo '" + nombre + "'");
    }

    public static Object getValor(Object objeto, Field campo) {
        try {
            return campo.get(objeto);
        } catch (IllegalAccessException e) {
            throw new ORMException("no se puede leer " + campo.getName(), e);
        }
    }

    public static void setValor(Object objeto, Field campo, Object valor) {
        try {
            campo.set(objeto, valor);
        } catch (IllegalAccessException e) {
            throw new ORMException("no se puede escribir " + campo.getName(), e);
        }
    }

    /** Valor tal como se manda a la BD: los enum se guardan con su nombre (GUARDIA, CAMARA...). */
    public static Object aBD(Object valor) {
        if (valor instanceof Enum) return ((Enum<?>) valor).name();
        return valor;
    }

    /** Lee una columna del ResultSet con el tipo del atributo. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Object leer(ResultSet rs, Field campo) throws SQLException {
        String col = campo.getName();
        Class<?> tipo = campo.getType();
        if (tipo == int.class || tipo == Integer.class) return rs.getInt(col);
        if (tipo == long.class || tipo == Long.class) return rs.getLong(col);
        if (tipo == double.class || tipo == Double.class) return rs.getDouble(col);
        if (tipo == boolean.class || tipo == Boolean.class) return rs.getBoolean(col);
        if (tipo == String.class) return rs.getString(col);
        if (tipo.isEnum()) {
            String texto = rs.getString(col);
            return texto == null ? null : Enum.valueOf((Class<Enum>) tipo, texto);
        }
        return rs.getObject(col);
    }

    /** Crea un objeto vacio (los modelos tienen constructor sin argumentos). */
    public static <T> T nuevo(Class<T> clase) {
        try {
            Constructor<T> c = clase.getDeclaredConstructor();
            c.setAccessible(true);
            return c.newInstance();
        } catch (ReflectiveOperationException e) {
            throw new ORMException(clase.getSimpleName() + " necesita un constructor sin argumentos", e);
        }
    }
}
