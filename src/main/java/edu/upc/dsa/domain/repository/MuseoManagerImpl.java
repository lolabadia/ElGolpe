package edu.upc.dsa.domain.repository;

import edu.upc.dsa.domain.models.Museo;
import edu.upc.dsa.domain.models.Vigilante;
import edu.upc.dsa.exceptions.MuseoNoEncontrado;
import edu.upc.dsa.orm.FactorySession;
import edu.upc.dsa.orm.Session;
import org.apache.log4j.Logger;

import java.util.Collections;
import java.util.List;

/**
 * Museos y sus vigilantes. Solo lectura: los datos vienen de esquema.sql.
 * Usa la capa ORM, igual que UsuarioManagerImpl.
 */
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
            if (session.obtener(Museo.class, museoId) == null) {
                logger.error("no existe el museo " + museoId);
                throw new MuseoNoEncontrado();
            }
            List<Vigilante> vigilantes = session.buscar(Vigilante.class,
                    Collections.<String, Object>singletonMap("museoId", museoId));
            logger.info("getVigilantes retorna " + vigilantes.size() + " vigilantes");
            return vigilantes;
        }
    }
}
