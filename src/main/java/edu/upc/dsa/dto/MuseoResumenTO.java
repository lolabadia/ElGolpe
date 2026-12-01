package edu.upc.dsa.dto;

import edu.upc.dsa.domain.models.Museo;

/** Un museo en la lista: sin mapa ni vigilantes (eso va en el detalle). */
public class MuseoResumenTO {
    private int id;
    private String nombre;
    private int dificultad;
    private int recompensa;
    private String nombreObra;

    public MuseoResumenTO() {
    }

    public MuseoResumenTO(Museo m) {
        this.id = m.getId();
        this.nombre = m.getNombre();
        this.dificultad = m.getDificultad();
        this.recompensa = m.getRecompensa();
        this.nombreObra = m.getNombreObra();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getDificultad() {
        return dificultad;
    }

    public void setDificultad(int dificultad) {
        this.dificultad = dificultad;
    }

    public int getRecompensa() {
        return recompensa;
    }

    public void setRecompensa(int recompensa) {
        this.recompensa = recompensa;
    }

    public String getNombreObra() {
        return nombreObra;
    }

    public void setNombreObra(String nombreObra) {
        this.nombreObra = nombreObra;
    }
}
