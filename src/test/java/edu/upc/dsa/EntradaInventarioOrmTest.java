package edu.upc.dsa;

import edu.upc.dsa.domain.models.EntradaInventario;
import edu.upc.dsa.domain.models.Usuario;
import edu.upc.dsa.domain.repository.UsuarioManagerImpl;
import edu.upc.dsa.orm.FactorySession;
import edu.upc.dsa.orm.Session;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

/** Prueba que el ORM puede guardar, leer y actualizar el inventario (issue #25). */
public class EntradaInventarioOrmTest {
    Session session;

    @Before
    public void setUp() {
        UsuarioManagerImpl.getInstance().clear();
        session = FactorySession.abrir();
    }

    @After
    public void tearDown() {
        session.close();
        UsuarioManagerImpl.getInstance().clear();
    }

    @Test
    public void testGuardarLeerActualizar() {
        // el objeto 1 viene en esquema.sql
        Usuario u = session.guardar(new Usuario(0, "vera", "vera@mail.com", "1234", 100));
        EntradaInventario e = session.guardar(new EntradaInventario(u.getId(), 1, 2));
        Assert.assertTrue(e.getId() > 0);

        EntradaInventario leida = session.obtener(EntradaInventario.class, e.getId());
        Assert.assertEquals(u.getId(), leida.getUsuarioId());
        Assert.assertEquals(1, leida.getObjetoId());
        Assert.assertEquals(2, leida.getCantidad());

        leida.setCantidad(5);
        session.actualizar(leida);
        Assert.assertEquals(5, session.obtener(EntradaInventario.class, e.getId()).getCantidad());
    }
}
