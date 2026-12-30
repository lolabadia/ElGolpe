package edu.upc.dsa.elgolpe.models;

/** Una fila de GET /ranking/monedas (mateixos camps que RankingMonedasTO). */
public class RankingMonedas {
    private int posicion;
    private String nombre;
    private int monedas;

    public int getPosicion() {
        return posicion;
    }

    public String getNombre() {
        return nombre;
    }

    public int getMonedas() {
        return monedas;
    }
}