package edu.upc.dsa;

import edu.upc.dsa.domain.models.Museo;
import edu.upc.dsa.domain.models.TipoVigilante;
import edu.upc.dsa.domain.models.Vigilante;
import edu.upc.dsa.dto.MuseoDetalleTO;
import edu.upc.dsa.dto.MuseoResumenTO;
import org.junit.Assert;
import org.junit.Test;

import java.util.Collections;

/** Prueba los DTO de museos. No necesita base de datos. */
public class MuseoDetalleTOTest {

    @Test
    public void testMapaSeParteEnFilas() {
        // las casillas van separadas por espacios; sobran espacios para alinear, la API los quita
        Museo m = new Museo(1, "Museo", 1, 4, 3, "# # # #\n# E   O #\n# # # #", 100, "La obra");
        Vigilante v = new Vigilante(1, 1, TipoVigilante.GUARDIA, 1, 1, null, "1,1;2,1");
        MuseoDetalleTO d = new MuseoDetalleTO(m, Collections.singletonList(v));

        Assert.assertEquals(3, d.getMapa().size());
        Assert.assertEquals("# E O #", d.getMapa().get(1));
        Assert.assertEquals(1, d.getVigilantes().size());
        Assert.assertEquals("La obra", d.getNombreObra());
    }

    @Test
    public void testMapaVacioNoRompe() {
        Museo m = new Museo(2, "Sin mapa", 1, 4, 3, "", 100, "La obra");
        Assert.assertTrue(new MuseoDetalleTO(m, Collections.<Vigilante>emptyList()).getMapa().isEmpty());
        Museo sinNull = new Museo(3, "Null", 1, 4, 3, null, 100, "La obra");
        Assert.assertTrue(new MuseoDetalleTO(sinNull, Collections.<Vigilante>emptyList()).getMapa().isEmpty());
    }

    @Test
    public void testResumenNoLlevaMapa() {
        Museo m = new Museo(1, "Museo", 2, 4, 3, "####\n#EO#\n####", 300, "La obra");
        MuseoResumenTO r = new MuseoResumenTO(m);
        Assert.assertEquals(1, r.getId());
        Assert.assertEquals(2, r.getDificultad());
        Assert.assertEquals(300, r.getRecompensa());
    }
}
