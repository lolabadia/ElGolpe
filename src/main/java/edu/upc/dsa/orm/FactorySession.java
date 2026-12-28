package edu.upc.dsa.orm;

import edu.upc.dsa.util.Conexion;

import java.sql.SQLException;

/** Abre las sesiones con la base de datos. */
public class FactorySession {

    public static Session abrir() {
        try {
            return new SessionImpl(Conexion.getConnection());
        } catch (SQLException e) {
            throw new ORMException("no se puede abrir la sesion: " + e.getMessage(), e);
        }
    }
}
