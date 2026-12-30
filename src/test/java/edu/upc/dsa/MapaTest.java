package edu.upc.dsa;

import edu.upc.dsa.domain.models.TipoVigilante;
import edu.upc.dsa.domain.models.Vigilante;
import edu.upc.dsa.util.Mapa;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;

/** Prueba la lectura de los mapas con el formato del juego. No necesita base de datos. */
public class MapaTest {

    static final String BUENO =
            "# # # # # # #\n" +
            "# E . . C1,1 C1,2 #\n" +
            "# G1,1 . . . G1,2 #\n" +
            "# S . B . O #\n" +
            "# # # # # # #";

    @Test
    public void testMapaBueno() {
        Mapa m = new Mapa(BUENO);
        Assert.assertNull(m.error());
        Assert.assertEquals(7, m.getAncho());
        Assert.assertEquals(5, m.getAlto());
        Assert.assertEquals("# S . B . O #", m.getFilas().get(3));
    }

    @Test
    public void testVigilantes() {
        List<Vigilante> v = new Mapa(BUENO).vigilantes(4);
        Assert.assertEquals(2, v.size());
        Assert.assertEquals(TipoVigilante.CAMARA, v.get(0).getTipo()); // la C1,1 sale antes, esta en la fila 1
        Assert.assertEquals(4, v.get(0).getX());
        Assert.assertEquals(1, v.get(0).getY());
        Assert.assertEquals("4,1;5,1", v.get(0).getRuta());
        Assert.assertEquals(TipoVigilante.GUARDIA, v.get(1).getTipo());
        Assert.assertEquals("1,2;5,2", v.get(1).getRuta());
        Assert.assertEquals(4, v.get(1).getMuseoId());
    }

    @Test
    public void testPuerta() {
        Mapa m = new Mapa("# # # # #\n# E D O #\n# S . . #\n# # # # #");
        Assert.assertNull(m.error());
    }

    @Test
    public void testCuadroDeLuzYPuertaElectrica() {
        Mapa m = new Mapa("# # # # #\n# E P O #\n# S L L #\n# # # # #");
        Assert.assertNull(m.error());
        Assert.assertEquals(1, m.buscar("P").size());
        Assert.assertEquals(2, m.buscar("L").size());
    }

    @Test
    public void testMapaVacio() {
        Assert.assertTrue(new Mapa(null).estaVacio());
        Assert.assertTrue(new Mapa("").getFilas().isEmpty());
        Assert.assertNotNull(new Mapa("").error());
    }

    @Test
    public void testErrores() {
        Assert.assertEquals("Tiene que haber una salida (S)", new Mapa(BUENO.replace("S", ".")).error());
        Assert.assertEquals("Tiene que haber una entrada (E)", new Mapa(BUENO.replace("E", ".")).error());
        Assert.assertEquals("El mapa no esta cerrado", new Mapa(BUENO.replace("# E", ". E")).error());
        // letra que no existe, fila mas corta y camino de un solo paso
        Assert.assertNotNull(new Mapa(BUENO.replace("B", "X")).error());
        Assert.assertNotNull(new Mapa(BUENO.replace("# S . B . O #", "# S . O #")).error());
        Assert.assertNotNull(new Mapa(BUENO.replace("G1,2", ".")).error());
    }
}
