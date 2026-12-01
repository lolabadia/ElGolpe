package edu.upc.dsa;

import edu.upc.dsa.domain.models.TipoVigilante;
import edu.upc.dsa.domain.models.Usuario;
import edu.upc.dsa.domain.models.Vigilante;
import edu.upc.dsa.orm.FactorySession;
import edu.upc.dsa.orm.ORMException;
import edu.upc.dsa.orm.Session;
import edu.upc.dsa.domain.repository.UsuarioManagerImpl;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Prueba el ORM contra la base de datos de test (elgolpe_test). */
public class SessionImplTest {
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
    public void testGuardarYObtener() {
        Usuario u = new Usuario(0, "vera", "vera@mail.com", "1234", 100);
        session.guardar(u);
        Assert.assertEquals(1, u.getId()); // el id lo ha puesto la BD y el ORM lo ha copiado al objeto

        Usuario leido = session.obtener(Usuario.class, u.getId());
        Assert.assertEquals("vera", leido.getNombre());
        Assert.assertEquals("vera@mail.com", leido.getEmail());
        Assert.assertEquals(100, leido.getMonedas());
        Assert.assertNull(session.obtener(Usuario.class, 999));
    }

    @Test
    public void testListarBuscarContar() {
        session.guardar(new Usuario(0, "vera", "vera@mail.com", "1234", 100));
        session.guardar(new Usuario(0, "nico", "nico@mail.com", "abcd", 50));
        session.guardar(new Usuario(0, "ana", "ana@mail.com", "xyz", 50));

        Assert.assertEquals(3, session.contar(Usuario.class));
        Assert.assertEquals(3, session.listar(Usuario.class).size());
        Assert.assertEquals("nico", session.buscarUno(Usuario.class, "nombre", "nico").getNombre());
        Assert.assertNull(session.buscarUno(Usuario.class, "nombre", "nadie"));

        Map<String, Object> filtros = new LinkedHashMap<>();
        filtros.put("monedas", 50);
        Assert.assertEquals(2, session.buscar(Usuario.class, filtros).size());
        filtros.put("nombre", "ana");
        List<Usuario> encontrados = session.buscar(Usuario.class, filtros);
        Assert.assertEquals(1, encontrados.size());
        Assert.assertEquals("ana", encontrados.get(0).getNombre());

        Assert.assertThrows(ORMException.class,
                () -> session.buscar(Usuario.class, Collections.<String, Object>singletonMap("noExiste", 1)));
    }

    @Test
    public void testActualizarYBorrar() {
        Usuario u = session.guardar(new Usuario(0, "vera", "vera@mail.com", "1234", 100));
        u.setMonedas(30);
        u.setEmail("nuevo@mail.com");
        session.actualizar(u);

        Usuario leido = session.obtener(Usuario.class, u.getId());
        Assert.assertEquals(30, leido.getMonedas());
        Assert.assertEquals("nuevo@mail.com", leido.getEmail());

        session.borrar(u);
        Assert.assertNull(session.obtener(Usuario.class, u.getId()));
        Assert.assertEquals(0, session.contar(Usuario.class));
    }

    @Test
    public void testTransaccionDeshacer() {
        session.iniciarTransaccion();
        session.guardar(new Usuario(0, "vera", "vera@mail.com", "1234", 100));
        Assert.assertEquals(1, session.contar(Usuario.class)); // dentro de la transaccion se ve
        session.deshacer();
        Assert.assertEquals(0, session.contar(Usuario.class)); // deshecho: no queda nada
    }

    @Test
    public void testEnum() {
        // los enum se guardan por su nombre. El museo 1 viene en esquema.sql
        Vigilante v = session.guardar(new Vigilante(0, 1, TipoVigilante.CAMARA, 3, 4, "NORTE", "[]"));
        Assert.assertTrue(v.getId() > 0);
        Vigilante leido = session.obtener(Vigilante.class, v.getId());
        Assert.assertEquals(TipoVigilante.CAMARA, leido.getTipo());
        Assert.assertEquals(3, leido.getX());
        Assert.assertEquals("NORTE", leido.getDireccion());
        session.borrar(v);
    }
}
