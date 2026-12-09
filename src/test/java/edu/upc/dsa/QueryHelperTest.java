package edu.upc.dsa;

import edu.upc.dsa.domain.models.EntradaInventario;
import edu.upc.dsa.domain.models.Usuario;
import edu.upc.dsa.orm.ORMException;
import edu.upc.dsa.orm.util.ObjectHelper;
import edu.upc.dsa.orm.util.QueryHelper;
import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

/** Prueba el SQL que genera el ORM. No necesita base de datos. */
public class QueryHelperTest {

    @Test
    public void testNombreDeTabla() {
        Assert.assertEquals("usuario", ObjectHelper.tabla(Usuario.class));
        Assert.assertEquals("entrada_inventario", ObjectHelper.tabla(EntradaInventario.class));
    }

    @Test
    public void testInsert() {
        Assert.assertEquals("INSERT INTO usuario (nombre, email, password, monedas) VALUES (?, ?, ?, ?)",
                QueryHelper.insert(Usuario.class, false));
        Assert.assertEquals("INSERT INTO usuario (id, nombre, email, password, monedas) VALUES (?, ?, ?, ?, ?)",
                QueryHelper.insert(Usuario.class, true));
    }

    @Test
    public void testSelect() {
        Assert.assertEquals("SELECT * FROM usuario WHERE id = ?", QueryHelper.selectPorId(Usuario.class));
        Assert.assertEquals("SELECT * FROM usuario ORDER BY id",
                QueryHelper.select(Usuario.class, Collections.<String>emptyList()));
        Assert.assertEquals("SELECT * FROM usuario WHERE nombre = ? AND email = ? ORDER BY id",
                QueryHelper.select(Usuario.class, Arrays.asList("nombre", "email")));
        // sin campo id no hay ORDER BY
        Assert.assertEquals("SELECT * FROM entrada_inventario WHERE usuarioId = ? ORDER BY id",
                QueryHelper.select(EntradaInventario.class, Collections.singletonList("usuarioId")));
    }

    @Test
    public void testUpdateDeleteContar() {
        Assert.assertEquals("UPDATE usuario SET nombre = ?, email = ?, password = ?, monedas = ? WHERE id = ?",
                QueryHelper.update(Usuario.class));
        Assert.assertEquals("DELETE FROM usuario WHERE id = ?", QueryHelper.deletePorId(Usuario.class));
        Assert.assertEquals("DELETE FROM usuario", QueryHelper.deleteTodo(Usuario.class));
        Assert.assertEquals("SELECT COUNT(*) FROM usuario", QueryHelper.contar(Usuario.class));
        Assert.assertEquals("ALTER TABLE usuario AUTO_INCREMENT = 1", QueryHelper.reiniciarId(Usuario.class));
    }

    @Test
    public void testErrores() {
        // un campo que no existe se rechaza (asi no se cuela texto raro en el SQL)
        Assert.assertThrows(ORMException.class, () -> ObjectHelper.campo(Usuario.class, "nombre; DROP TABLE usuario"));
        // por id solo se puede si la clase tiene "id"
        Assert.assertThrows(ORMException.class, () -> QueryHelper.update(SinId.class));
    }

    /** Clase de prueba sin atributo "id" (todas las del modelo ya lo tienen). */
    static class SinId {
        int valor;
    }
}
