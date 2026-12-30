package edu.upc.dsa.dto;

/** Cuantas partidas ha jugado y ganado un usuario (issue #66). */
public class EstadisticasTO {
    private int jugadas;
    private int ganadas;

    public EstadisticasTO() {
    }

    public EstadisticasTO(int jugadas, int ganadas) {
        this.jugadas = jugadas;
        this.ganadas = ganadas;
    }

    public int getJugadas() {
        return jugadas;
    }

    public void setJugadas(int jugadas) {
        this.jugadas = jugadas;
    }

    public int getGanadas() {
        return ganadas;
    }

    public void setGanadas(int ganadas) {
        this.ganadas = ganadas;
    }
}
