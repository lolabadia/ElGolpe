package edu.upc.dsa.elgolpe.models;

/** Resposta de GET /usuarios/{id}/estadisticas (mateixos camps que EstadisticasTO). */
public class Estadisticas {
    private int jugadas;
    private int ganadas;

    public int getJugadas() {
        return jugadas;
    }

    public int getGanadas() {
        return ganadas;
    }
}
