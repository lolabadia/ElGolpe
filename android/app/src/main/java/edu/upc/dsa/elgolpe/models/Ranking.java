package edu.upc.dsa.elgolpe.models;

/** Una fila de GET /ranking (mateixos camps que RankingTO). tiempoTotal en segons. */
public class Ranking {
    private int posicion;
    private String nombre;
    private int museosCompletados;
    private int tiempoTotal;

    public int getPosicion() {
        return posicion;
    }

    public String getNombre() {
        return nombre;
    }

    public int getMuseosCompletados() {
        return museosCompletados;
    }

    public int getTiempoTotal() {
        return tiempoTotal;
    }
}