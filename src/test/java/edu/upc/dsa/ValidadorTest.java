package edu.upc.dsa;

import edu.upc.dsa.util.Validador;
import org.junit.Assert;
import org.junit.Test;

/** Reglas de validacion de los formularios (issue #32). No necesita base de datos. */
public class ValidadorTest {

    @Test
    public void testNombre() {
        Assert.assertNull(Validador.validarNombre("vera_99"));
        Assert.assertNotNull(Validador.validarNombre(""));
        Assert.assertNotNull(Validador.validarNombre("ab"));
        Assert.assertNotNull(Validador.validarNombre("nombre con espacios"));
    }

    @Test
    public void testEmail() {
        Assert.assertNull(Validador.validarEmail("vera@mail.com"));
        Assert.assertNotNull(Validador.validarEmail("vera@mail"));
        Assert.assertNotNull(Validador.validarEmail("veramail.com"));
    }

    @Test
    public void testPasswordYCantidad() {
        Assert.assertNull(Validador.validarPassword("1234"));
        Assert.assertNotNull(Validador.validarPassword("123"));
        Assert.assertNull(Validador.validarCantidad(1));
        Assert.assertNotNull(Validador.validarCantidad(0));
        Assert.assertNotNull(Validador.validarCantidad(100));
    }
}
