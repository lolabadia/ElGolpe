package edu.upc.dsa.dto;

public class RankingMonedasTO {
    private int posicion;
    private String nombre;
    private int monedas;

    public RankingMonedasTO() {
    }

    public RankingMonedasTO(int posicion, String nombre, int monedas) {
        this.posicion = posicion;
        this.nombre = nombre;
        this.monedas = monedas;
    }

    public int getPosicion() {
        return posicion;
    }

    public void setPosicion(int posicion) {
        this.posicion = posicion;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getMonedas() {
        return monedas;
    }

    public void setMonedas(int monedas) {
        this.monedas = monedas;
    }
}
