package edu.upc.dsa;

import edu.upc.dsa.domain.models.Compra;
import edu.upc.dsa.domain.models.EntradaInventario;
import edu.upc.dsa.domain.models.Usuario;
import edu.upc.dsa.domain.repository.TiendaManager;
import edu.upc.dsa.domain.repository.TiendaManagerImpl;
import edu.upc.dsa.domain.repository.UsuarioManager;
import edu.upc.dsa.domain.repository.UsuarioManagerImpl;
import edu.upc.dsa.exceptions.MonedasInsuficientes;
import edu.upc.dsa.exceptions.ObjetoNoEncontrado;
import edu.upc.dsa.exceptions.ObjetosNoDisponibles;
import edu.upc.dsa.exceptions.UsuarioNoEncontrado;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class TiendaManagerImplTest {
    UsuarioManager um;
    TiendaManager tm;
    Usuario vera;

    @Before
    public void setUp() throws Exception {
        um = UsuarioManagerImpl.getInstance();
        tm = TiendaManagerImpl.getInstance();
        vera = um.registrar("vera", "vera@mail.com", "1234");
    }

    @After
    public void tearDown() {
        tm.clear();
        um.clear();
    }

    @Test
    public void testCatalogo() {
        Assert.assertEquals(3, tm.getObjetos().size());
        Assert.assertEquals("Ganzúa", tm.getObjeto(1).getNombre());
        Assert.assertEquals(50, tm.getObjeto(1).getPrecio());
    }

    @Test
    public void testComprar() throws Exception {
        Compra c = tm.comprar(vera.getId(), 1, 2);
        Assert.assertEquals(100, c.getPrecioTotal());
        Assert.assertEquals(0, um.getUsuario(vera.getId()).getMonedas());
        Assert.assertEquals(1, tm.numCompras());

        List<EntradaInventario> inventario = tm.getInventario(vera.getId());
        Assert.assertEquals(1, inventario.size());
        Assert.assertEquals(1, inventario.get(0).getObjetoId());
        Assert.assertEquals(2, inventario.get(0).getCantidad());
    }

    @Test
    public void testMonedasInsuficientes() {
        Assert.assertThrows(MonedasInsuficientes.class, () -> tm.comprar(vera.getId(), 3, 1));
        Assert.assertEquals(100, um.getUsuario(vera.getId()).getMonedas());
        Assert.assertEquals(0, tm.numCompras());
    }

    @Test
    public void testCantidadEnorme() throws Exception {
        // 50 * 50000000 no cabe en un int: en int saldria un precio negativo y le sumaria monedas
        Assert.assertThrows(MonedasInsuficientes.class, () -> tm.comprar(vera.getId(), 1, 50000000));
        Assert.assertThrows(MonedasInsuficientes.class, () -> tm.comprar(vera.getId(), 1, Integer.MAX_VALUE));
        Assert.assertEquals(100, um.getUsuario(vera.getId()).getMonedas());
        Assert.assertEquals(0, tm.numCompras());
        Assert.assertTrue(tm.getInventario(vera.getId()).isEmpty());
    }

    @Test
    public void testObjetoNoEncontrado() {
        Assert.assertThrows(ObjetoNoEncontrado.class, () -> tm.comprar(vera.getId(), 99, 1));
        Assert.assertThrows(UsuarioNoEncontrado.class, () -> tm.comprar(99, 1, 1));
    }

    @Test
    public void testCantidadInvalida() {
        Assert.assertThrows(IllegalArgumentException.class, () -> tm.comprar(vera.getId(), 1, 0));
        Assert.assertThrows(IllegalArgumentException.class, () -> tm.comprar(vera.getId(), 1, -1));
        Assert.assertEquals(100, um.getUsuario(vera.getId()).getMonedas());
    }

    @Test
    public void testInventarioVacio() throws Exception {
        Assert.assertTrue(tm.getInventario(vera.getId()).isEmpty());
        Assert.assertThrows(UsuarioNoEncontrado.class, () -> tm.getInventario(99));
    }

    @Test
    public void testDevolver() throws Exception {
        tm.comprar(vera.getId(), 1, 2); // 2 ganzuas = 100 monedas, se queda con 0
        int devueltas = tm.devolver(vera.getId(), 1, 1);
        Assert.assertEquals(50, devueltas);
        Assert.assertEquals(50, um.getUsuario(vera.getId()).getMonedas());
        Assert.assertEquals(1, tm.getInventario(vera.getId()).get(0).getCantidad());

        // al devolver la ultima unidad, la entrada desaparece del inventario
        tm.devolver(vera.getId(), 1, 1);
        Assert.assertEquals(100, um.getUsuario(vera.getId()).getMonedas());
        Assert.assertTrue(tm.getInventario(vera.getId()).isEmpty());
    }

    @Test
    public void testDevolverMasDeLoQueTiene() throws Exception {
        tm.comprar(vera.getId(), 1, 1);
        Assert.assertThrows(ObjetosNoDisponibles.class, () -> tm.devolver(vera.getId(), 1, 2));
        Assert.assertThrows(ObjetosNoDisponibles.class, () -> tm.devolver(vera.getId(), 2, 1)); // no lo tiene
        Assert.assertEquals(50, um.getUsuario(vera.getId()).getMonedas());
        Assert.assertEquals(1, tm.getInventario(vera.getId()).get(0).getCantidad());
    }

    @Test
    public void testDevolverNoEncontrado() {
        Assert.assertThrows(ObjetoNoEncontrado.class, () -> tm.devolver(vera.getId(), 99, 1));
        Assert.assertThrows(UsuarioNoEncontrado.class, () -> tm.devolver(99, 1, 1));
    }

    @Test
    public void testDevolverCantidadInvalida() {
        Assert.assertThrows(IllegalArgumentException.class, () -> tm.devolver(vera.getId(), 1, 0));
        Assert.assertThrows(IllegalArgumentException.class, () -> tm.devolver(vera.getId(), 1, -1));
    }
}
