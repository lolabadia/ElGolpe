package edu.upc.dsa.domain.repository;

import edu.upc.dsa.domain.models.Compra;
import edu.upc.dsa.domain.models.EntradaInventario;
import edu.upc.dsa.domain.models.Partida;
import edu.upc.dsa.domain.models.Usuario;
import edu.upc.dsa.exceptions.CredencialesIncorrectas;
import edu.upc.dsa.exceptions.UsuarioYaExiste;
import edu.upc.dsa.orm.FactorySession;
import edu.upc.dsa.orm.ORMException;
import edu.upc.dsa.orm.Session;
import org.apache.log4j.Logger;

/**
 * Logica de usuarios. No escribe SQL: todo el acceso a la base de datos pasa por la capa ORM (paquete orm).
 */
public class UsuarioManagerImpl implements UsuarioManager {
    final static Logger logger = Logger.getLogger(UsuarioManagerImpl.class);
    private static UsuarioManager instance;

    public static final int MONEDAS_INICIALES = 100;

    private UsuarioManagerImpl() {
    }

    public static UsuarioManager getInstance() {
        if (instance == null) instance = new UsuarioManagerImpl();
        return instance;
    }

    @Override
    public Usuario registrar(String nombre, String email, String password) throws UsuarioYaExiste {
        logger.info("registrar usuario " + nombre + ", email " + email);
        try (Session session = FactorySession.abrir()) {
            if (session.buscarUno(Usuario.class, "nombre", nombre) != null) {
                logger.error("ya existe un usuario con el nombre " + nombre);
                throw new UsuarioYaExiste();
            }
            // id 0 = nuevo: la BD le pone el id y el ORM se lo copia al objeto
            Usuario u = session.guardar(new Usuario(0, nombre, email, password, MONEDAS_INICIALES));
            logger.info("usuario registrado: " + u);
            return u;
        }
    }

    @Override
    public Usuario login(String nombre, String password) throws CredencialesIncorrectas {
        logger.info("login de " + nombre);
        try (Session session = FactorySession.abrir()) {
            Usuario u = session.buscarUno(Usuario.class, "nombre", nombre);
            if (u == null || !u.getPassword().equals(password)) {
                logger.error("login incorrecto de " + nombre);
                throw new CredencialesIncorrectas();
            }
            logger.info("login correcto, id " + u.getId());
            return u;
        }
    }

    @Override
    public Usuario getUsuario(int id) {
        logger.info("getUsuario " + id);
        try (Session session = FactorySession.abrir()) {
            Usuario u = session.obtener(Usuario.class, id);
            logger.info("getUsuario retorna " + u);
            return u;
        }
    }

    @Override
    public int numUsuarios() {
        try (Session session = FactorySession.abrir()) {
            return session.contar(Usuario.class);
        }
    }

    @Override
    public void clear() {
        logger.info("clear usuarios");
        try (Session session = FactorySession.abrir()) {
            // primero las tablas que dependen de usuario (claves ajenas); todo junto en una transaccion
            session.iniciarTransaccion();
            try {
                session.borrarTodo(EntradaInventario.class);
                session.borrarTodo(Compra.class);
                session.borrarTodo(Partida.class);
                session.borrarTodo(Usuario.class);
                session.confirmar();
            } catch (ORMException e) {
                session.deshacer();
                throw e;
            }
            session.reiniciarId(Usuario.class);
        }
    }
}
