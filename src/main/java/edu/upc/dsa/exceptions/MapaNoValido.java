package edu.upc.dsa.exceptions;

/** El mapa no se puede guardar. El mensaje dice por que. */
public class MapaNoValido extends Exception {
    public MapaNoValido(String motivo) {
        super(motivo);
    }
}
