package edu.upc.dsa.elgolpe.models;

import java.util.List;

/**
 * Un museu. GET /museos només omple id, nom, dificultat, recompensa i obra (MuseoResumenTO);
 * GET /museos/{id} també porta la mida i el mapa (MuseoDetalleTO).
 */
public class Museo {
    private int id;
    private String nombre;
    private int dificultad;
    private int recompensa;
    private String nombreObra;
    private int ancho;
    private int alto;
    private List<String> mapa; // una fila per element, caselles separades per espais

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public int getDificultad() {
        return dificultad;
    }

    public int getRecompensa() {
        return recompensa;
    }

    public String getNombreObra() {
        return nombreObra;
    }

    public int getAncho() {
        return ancho;
    }

    public int getAlto() {
        return alto;
    }

    public List<String> getMapa() {
        return mapa;
    }
}
