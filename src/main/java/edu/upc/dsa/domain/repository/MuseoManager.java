package edu.upc.dsa.domain.repository;

import edu.upc.dsa.domain.models.Museo;
import edu.upc.dsa.domain.models.Vigilante;
import edu.upc.dsa.exceptions.MapaNoValido;
import edu.upc.dsa.exceptions.MuseoNoEncontrado;

import java.util.List;

public interface MuseoManager {

    /** Todos los museos, por id (de menor a mayor dificultad en los datos de partida). */
    List<Museo> getMuseos();

    /** El museo con ese id, o null si no existe. */
    Museo getMuseo(int id);

    /** Los vigilantes (guardias y camaras) de un museo, sacados de su mapa. */
    List<Vigilante> getVigilantes(int museoId) throws MuseoNoEncontrado;

    /** Cambia el mapa de un museo. Tiene que tener su ancho y alto y estar bien (Mapa.error()). */
    void guardarMapa(int museoId, List<String> filas) throws MuseoNoEncontrado, MapaNoValido;
}
