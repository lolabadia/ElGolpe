package edu.upc.dsa.orm;

import java.util.List;
import java.util.Map;

/**
 * Una sesion = una conexion a la base de datos + las operaciones CRUD sobre cualquier clase del modelo.
 * Los managers piden una con FactorySession.abrir() y la cierran con try-with-resources:
 *
 *   try (Session s = FactorySession.abrir()) {
 *       Usuario u = s.obtener(Usuario.class, 3);
 *   }
 */
public interface Session extends AutoCloseable {

    /** INSERT. Si el objeto tiene id == 0, la BD lo genera y se lo pone al objeto. Devuelve el mismo objeto. */
    <T> T guardar(T objeto);

    /** SELECT por id. null si no existe. */
    <T> T obtener(Class<T> clase, int id);

    /** SELECT de toda la tabla, ordenado por id. */
    <T> List<T> listar(Class<T> clase);

    /** SELECT con filtros de igualdad unidos por AND ({"nombre": "vera"}). Los nombres tienen que ser atributos de la clase. */
    <T> List<T> buscar(Class<T> clase, Map<String, Object> filtros);

    /** Atajo de buscar con un solo filtro; devuelve el primero o null. */
    <T> T buscarUno(Class<T> clase, String campo, Object valor);

    /** UPDATE de todos los campos del objeto, usando su id. */
    void actualizar(Object objeto);

    /** DELETE del objeto, usando su id. */
    void borrar(Object objeto);

    /** SELECT COUNT(*). */
    int contar(Class<?> clase);

    /** DELETE de toda la tabla (sin reiniciar el contador de ids). */
    void borrarTodo(Class<?> clase);

    /** Vuelve a empezar los ids en 1 (solo para tests; hace commit implicito en MariaDB). */
    void reiniciarId(Class<?> clase);

    /** Las operaciones siguientes van juntas hasta confirmar() o deshacer(). */
    void iniciarTransaccion();

    void confirmar();

    void deshacer();

    /** Cierra la conexion. Si hay una transaccion sin confirmar, se deshace. */
    @Override
    void close();
}
