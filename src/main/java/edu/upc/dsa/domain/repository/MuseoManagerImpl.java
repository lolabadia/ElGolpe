package edu.upc.dsa.domain.repository;

import edu.upc.dsa.domain.models.Museo;
import edu.upc.dsa.domain.models.Vigilante;
import edu.upc.dsa.exceptions.MapaNoValido;
import edu.upc.dsa.exceptions.MuseoNoEncontrado;
import edu.upc.dsa.orm.FactorySession;
import edu.upc.dsa.orm.Session;
import edu.upc.dsa.util.Mapa;
import org.apache.log4j.Logger;

import java.util.List;

/** Museos y sus vigilantes. Los datos vienen de esquema.sql. */
public class MuseoManagerImpl implements MuseoManager {
    final static Logger logger = Logger.getLogger(MuseoManagerImpl.class);
    private static MuseoManager instance;

    private MuseoManagerImpl() {
    }

    public static MuseoManager getInstance() {
        if (instance == null) instance = new MuseoManagerImpl();
        return instance;
    }

    @Override
    public List<Museo> getMuseos() {
        logger.info("getMuseos");
        try (Session session = FactorySession.abrir()) {
            List<Museo> museos = session.listar(Museo.class);
            logger.info("getMuseos retorna " + museos.size() + " museos");
            return museos;
        }
    }

    @Override
    public Museo getMuseo(int id) {
        logger.info("getMuseo " + id);
        try (Session session = FactorySession.abrir()) {
            Museo m = session.obtener(Museo.class, id);
            logger.info("getMuseo retorna " + m);
            return m;
        }
    }

    @Override
    public List<Vigilante> getVigilantes(int museoId) throws MuseoNoEncontrado {
        logger.info("getVigilantes del museo " + museoId);
        try (Session session = FactorySession.abrir()) {
            Museo museo = session.obtener(Museo.class, museoId);
            if (museo == null) {
                logger.error("no existe el museo " + museoId);
                throw new MuseoNoEncontrado();
            }
            // los guardias y las camaras van dentro del mapa (G1,1 G1,2... C1,1...)
            List<Vigilante> vigilantes = new Mapa(museo.getMapa()).vigilantes(museoId);
            logger.info("getVigilantes retorna " + vigilantes.size() + " vigilantes");
            return vigilantes;
        }
    }

    @Override
    public void guardarMapa(int museoId, List<String> filas) throws MuseoNoEncontrado, MapaNoValido {
        logger.info("guardarMapa del museo " + museoId);
        try (Session session = FactorySession.abrir()) {
            Museo museo = session.obtener(Museo.class, museoId);
            if (museo == null) {
                logger.error("no existe el museo " + museoId);
                throw new MuseoNoEncontrado();
            }
            Mapa mapa = new Mapa(String.join("\n", filas));
            if (mapa.getAncho() != museo.getAncho() || mapa.getAlto() != museo.getAlto()) {
                String motivo = "El mapa tiene que ser de " + museo.getAncho() + "x" + museo.getAlto();
                logger.error(motivo);
                throw new MapaNoValido(motivo);
            }
            if (mapa.error() != null) {
                logger.error(mapa.error());
                throw new MapaNoValido(mapa.error());
            }
            museo.setMapa(String.join("\n", mapa.getFilas())); // con un solo espacio entre casillas
            session.actualizar(museo);
            logger.info("guardarMapa: mapa del museo " + museoId + " guardado");
        }
    }
}
