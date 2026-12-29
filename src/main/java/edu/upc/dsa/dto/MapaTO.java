package edu.upc.dsa.dto;

import java.util.List;

/** El mapa que envia el editor: una fila por elemento, con las casillas separadas por espacios. */
public class MapaTO {
    private List<String> filas;

    public MapaTO() {
    }

    public List<String> getFilas() {
        return filas;
    }

    public void setFilas(List<String> filas) {
        this.filas = filas;
    }
}
