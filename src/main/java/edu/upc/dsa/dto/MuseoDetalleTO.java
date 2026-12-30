package edu.upc.dsa.dto;

import edu.upc.dsa.domain.models.Museo;
import edu.upc.dsa.domain.models.Vigilante;
import edu.upc.dsa.util.Mapa;

import java.util.List;

/**
 * Un museo entero. El mapa va como lista de filas con el formato del juego (ver util/Mapa):
 * "alto" filas de "ancho" casillas separadas por un espacio, por ejemplo "# E . G1,1 . #".
 * Los vigilantes se sacan del propio mapa y van tambien aparte, con su posicion y su ruta.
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
        this.mapa = new Mapa(m.getMapa()).getFilas();
        this.recompensa = m.getRecompensa();
        this.nombreObra = m.getNombreObra();
        this.vigilantes = vigilantes;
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
