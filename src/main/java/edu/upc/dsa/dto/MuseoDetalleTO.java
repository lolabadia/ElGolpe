package edu.upc.dsa.dto;

import edu.upc.dsa.domain.models.Museo;
import edu.upc.dsa.domain.models.Vigilante;

import java.util.ArrayList;
import java.util.List;

/**
 * Un museo entero. El mapa va como lista de filas (una String por fila, "alto" filas de "ancho" caracteres):
 *   #  pared      .  suelo      E  entrada (donde empieza el jugador)      O  la obra que hay que robar
 * Los vigilantes van aparte, con su posicion (x = columna, y = fila, desde 0 arriba a la izquierda).
 */
public class MuseoDetalleTO {
    private int id;
    private String nombre;
    private int dificultad;
    private int ancho;
    private int alto;
    private List<String> mapa;
    private int recompensa;
    private String nombreObra;
    private List<Vigilante> vigilantes;

    public MuseoDetalleTO() {
    }

    public MuseoDetalleTO(Museo m, List<Vigilante> vigilantes) {
        this.id = m.getId();
        this.nombre = m.getNombre();
        this.dificultad = m.getDificultad();
        this.ancho = m.getAncho();
        this.alto = m.getAlto();
        this.mapa = filas(m.getMapa());
        this.recompensa = m.getRecompensa();
        this.nombreObra = m.getNombreObra();
        this.vigilantes = vigilantes;
    }

    /** El mapa se guarda en la BD como un solo texto con saltos de linea; aqui se parte en filas. */
    static List<String> filas(String mapa) {
        List<String> filas = new ArrayList<>();
        if (mapa == null || mapa.trim().isEmpty()) return filas;
        for (String fila : mapa.split("\r?\n")) filas.add(fila);
        return filas;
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

    public int getAncho() {
        return ancho;
    }

    public void setAncho(int ancho) {
        this.ancho = ancho;
    }

    public int getAlto() {
        return alto;
    }

    public void setAlto(int alto) {
        this.alto = alto;
    }

    public List<String> getMapa() {
        return mapa;
    }

    public void setMapa(List<String> mapa) {
        this.mapa = mapa;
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

    public List<Vigilante> getVigilantes() {
        return vigilantes;
    }

    public void setVigilantes(List<Vigilante> vigilantes) {
        this.vigilantes = vigilantes;
    }
}
