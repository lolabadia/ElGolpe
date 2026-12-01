package edu.upc.dsa.orm;

import edu.upc.dsa.util.Conexion;

import java.sql.SQLException;

/**
 * Fabrica de sesiones. Usa Conexion, asi que lee conf/db.properties
 * (o src/test/resources/db.properties en los tests, que apunta a elgolpe_test).
 */
public class FactorySession {

    private FactorySession() {
    }

    public static Session abrir() {
        try {
            return new SessionImpl(Conexion.getConnection());
        } catch (SQLException e) {
            throw new ORMException("no se puede abrir la sesion: " + e.getMessage(), e);
        }
    }
}
