package edu.upc.dsa.orm;

import java.util.List;
import java.util.Map;

/** Una conexion a la base de datos con las operaciones CRUD para cualquier clase del modelo. */
public interface Session extends AutoCloseable {

    /** INSERT. Si el objeto tiene id == 0, la BD lo genera y se lo pone al objeto. Devuelve el mismo objeto. */
    <T> T guardar(T objeto);

    /** SELECT por id. null si no existe. */
    <T> T obtener(Class<T> clase, int id);

    /** SELECT de toda la tabla, ordenado por id. */
    <T> List<T> listar(Class<T> clase);

    /** SELECT con filtros unidos por AND. Las claves son los nombres de los atributos. */
    <T> List<T> buscar(Class<T> clase, Map<String, Object> filtros);

    /** Como buscar pero con un solo filtro. Devuelve el primero o null. */
    <T> T buscarUno(Class<T> clase, String campo, Object valor);

    /** UPDATE de todos los campos del objeto, usando su id. */
    void actualizar(Object objeto);

    /** DELETE del objeto, usando su id. */
    void borrar(Object objeto);

    /** SELECT COUNT(*). */
    int contar(Class<?> clase);

    /** DELETE de toda la tabla (sin reiniciar el contador de ids). */
    void borrarTodo(Class<?> clase);

    /** Vuelve a empezar los ids en 1 (para los tests). */
    void reiniciarId(Class<?> clase);

    /** Las operaciones siguientes van juntas hasta confirmar() o deshacer(). */
    void iniciarTransaccion();

    void confirmar();

    void deshacer();

    /** Cierra la conexion. Si hay una transaccion sin confirmar, se deshace. */
    @Override
    void close();
}
