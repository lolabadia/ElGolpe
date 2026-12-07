package edu.upc.dsa.dto;

public class DevolucionRespuestaTO {
    private int objetoId;
    private int cantidad;
    private int monedasDevueltas;
    private int monedasRestantes;

    public DevolucionRespuestaTO() {
    }

    public DevolucionRespuestaTO(int objetoId, int cantidad, int monedasDevueltas, int monedasRestantes) {
        this.objetoId = objetoId;
        this.cantidad = cantidad;
        this.monedasDevueltas = monedasDevueltas;
        this.monedasRestantes = monedasRestantes;
    }

    public int getObjetoId() {
        return objetoId;
    }

    public void setObjetoId(int objetoId) {
        this.objetoId = objetoId;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public int getMonedasDevueltas() {
        return monedasDevueltas;
    }

    public void setMonedasDevueltas(int monedasDevueltas) {
        this.monedasDevueltas = monedasDevueltas;
    }

    public int getMonedasRestantes() {
        return monedasRestantes;
    }

    public void setMonedasRestantes(int monedasRestantes) {
        this.monedasRestantes = monedasRestantes;
    }
}
