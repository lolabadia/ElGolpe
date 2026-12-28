package edu.upc.dsa.orm;

/** Error del ORM (SQL mal hecho, campo que no existe, base de datos caida...). */
public class ORMException extends RuntimeException {

    public ORMException(String mensaje) {
        super(mensaje);
    }

    public ORMException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
