package edu.upc.dsa.orm;

/**
 * Error de la capa ORM (SQL mal formado, campo que no existe, base de datos caida...).
 * Es RuntimeException para no obligar a los managers a declararla en cada metodo.
 */
public class ORMException extends RuntimeException {

    public ORMException(String mensaje) {
        super(mensaje);
    }

    public ORMException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
