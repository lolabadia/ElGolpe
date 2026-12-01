package edu.upc.dsa;

import edu.upc.dsa.domain.models.Museo;
import edu.upc.dsa.domain.models.TipoVigilante;
import edu.upc.dsa.domain.models.Vigilante;
import edu.upc.dsa.domain.repository.MuseoManager;
import edu.upc.dsa.domain.repository.MuseoManagerImpl;
import edu.upc.dsa.exceptions.MuseoNoEncontrado;
import edu.upc.dsa.orm.FactorySession;
import edu.upc.dsa.orm.Session;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;

/** Prueba los museos contra elgolpe_test (los museos 1 y 2 vienen de esquema.sql). */
public class MuseoManagerImplTest {
    MuseoManager mm = MuseoManagerImpl.getInstance();

    @Test
    public void testGetMuseos() {
        List<Museo> museos = mm.getMuseos();
        Assert.assertTrue(museos.size() >= 2);
        Assert.assertEquals(1, museos.get(0).getId()); // ordenados por id
        Assert.assertEquals("Museo del Puerto", museos.get(0).getNombre());
    }

    @Test
    public void testGetMuseo() {
        Museo m = mm.getMuseo(2);
        Assert.assertEquals("Galería Real", m.getNombre());
        Assert.assertNull(mm.getMuseo(999));
    }

    @Test
    public void testMapasConElTamanoDelMuseo() {
        // el mapa de cada museo tiene "alto" filas de "ancho" caracteres
        for (Museo m : mm.getMuseos()) {
            if (m.getMapa() == null || m.getMapa().isEmpty()) continue;
            String[] filas = m.getMapa().split("\n");
            Assert.assertEquals(m.getAlto(), filas.length);
            for (String fila : filas) Assert.assertEquals(m.getAncho(), fila.length());
        }
    }

    @Test
    public void testGetVigilantes() throws Exception {
        // se crea uno propio para no depender de los datos de partida
        Vigilante v;
        try (Session session = FactorySession.abrir()) {
            v = session.guardar(new Vigilante(0, 1, TipoVigilante.CAMARA, 8, 5, "NORTE", ""));
        }
        try {
            List<Vigilante> lista = mm.getVigilantes(1);
            boolean esta = false;
            for (Vigilante x : lista) {
                Assert.assertEquals(1, x.getMuseoId());
                if (x.getId() == v.getId()) {
                    esta = true;
                    Assert.assertEquals(TipoVigilante.CAMARA, x.getTipo());
                }
            }
            Assert.assertTrue(esta);
        } finally {
            try (Session session = FactorySession.abrir()) {
                session.borrar(v);
            }
        }
        Assert.assertThrows(MuseoNoEncontrado.class, () -> mm.getVigilantes(999));
    }
}
