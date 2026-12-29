package edu.upc.dsa;

import edu.upc.dsa.domain.models.Museo;
import edu.upc.dsa.domain.models.TipoVigilante;
import edu.upc.dsa.domain.models.Vigilante;
import edu.upc.dsa.domain.repository.MuseoManager;
import edu.upc.dsa.domain.repository.MuseoManagerImpl;
import edu.upc.dsa.exceptions.MuseoNoEncontrado;
import edu.upc.dsa.util.Mapa;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;

/** Prueba los museos contra elgolpe_test (los museos 1 y 2 vienen de esquema.sql). */
public class MuseoManagerImplTest {
    MuseoManager mm = MuseoManagerImpl.getInstance();

    @Test
    public void testGetMuseos() {
        List<Museo> museos = mm.getMuseos();
        Assert.assertTrue(museos.size() >= 3);
        Assert.assertEquals(1, museos.get(0).getId()); // ordenados por id
        Assert.assertEquals("BCBL", museos.get(0).getNombre());
    }

    @Test
    public void testGetMuseo() {
        Museo m = mm.getMuseo(2);
        Assert.assertEquals("EESAB", m.getNombre());
        Assert.assertNull(mm.getMuseo(999));
    }

    @Test
    public void testMapasValidos() {
        // cada mapa tiene "alto" filas de "ancho" casillas y el juego lo puede cargar
        for (Museo m : mm.getMuseos()) {
            if (m.getMapa() == null || m.getMapa().isEmpty()) continue;
            Mapa mapa = new Mapa(m.getMapa());
            Assert.assertEquals(m.getNombre(), m.getAlto(), mapa.getAlto());
            Assert.assertEquals(m.getNombre(), m.getAncho(), mapa.getAncho());
            Assert.assertNull(m.getNombre() + ": " + mapa.error(), mapa.error());
        }
    }

    @Test
    public void testGetVigilantes() throws Exception {
        // el museo 1 de esquema.sql tiene un guardia y una camara dentro del mapa
        List<Vigilante> lista = mm.getVigilantes(1);
        Assert.assertEquals(2, lista.size());
        for (Vigilante v : lista) Assert.assertEquals(1, v.getMuseoId());
        Vigilante guardia = lista.get(0);
        Assert.assertEquals(TipoVigilante.GUARDIA, guardia.getTipo());
        Assert.assertEquals(3, guardia.getX());
        Assert.assertEquals(5, guardia.getY());
        Assert.assertEquals("3,5;11,5", guardia.getRuta());
        Assert.assertEquals(TipoVigilante.CAMARA, lista.get(1).getTipo());

        Assert.assertThrows(MuseoNoEncontrado.class, () -> mm.getVigilantes(999));
    }
}
