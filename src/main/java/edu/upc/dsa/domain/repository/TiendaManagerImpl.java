package edu.upc.dsa.domain.repository;

import edu.upc.dsa.domain.models.Compra;
import edu.upc.dsa.domain.models.EntradaInventario;
import edu.upc.dsa.domain.models.Objeto;
import edu.upc.dsa.domain.models.Usuario;
import edu.upc.dsa.exceptions.MonedasInsuficientes;
import edu.upc.dsa.exceptions.ObjetoNoEncontrado;
import edu.upc.dsa.exceptions.ObjetosNoDisponibles;
import edu.upc.dsa.exceptions.UsuarioNoEncontrado;
import edu.upc.dsa.util.Conexion;
import org.apache.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class TiendaManagerImpl implements TiendaManager {
    final static Logger logger = Logger.getLogger(TiendaManagerImpl.class);
    private static TiendaManager instance;

    private TiendaManagerImpl() {
    }

    public static TiendaManager getInstance() {
        if (instance == null) instance = new TiendaManagerImpl();
        return instance;
    }

    @Override
    public List<Objeto> getObjetos() {
        logger.info("getObjetos");
        try (Connection c = Conexion.getConnection()) {
            ResultSet rs = c.prepareStatement("SELECT * FROM objeto ORDER BY id").executeQuery();
            List<Objeto> lista = new ArrayList<>();
            while (rs.next()) lista.add(leerObjeto(rs));
            return lista;
        } catch (SQLException e) {
            throw errorBD(e);
        }
    }

    @Override
    public Objeto getObjeto(int id) {
        logger.info("getObjeto " + id);
        try (Connection c = Conexion.getConnection()) {
            PreparedStatement ps = c.prepareStatement("SELECT * FROM objeto WHERE id = ?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return leerObjeto(rs);
            return null;
        } catch (SQLException e) {
            throw errorBD(e);
        }
    }

    @Override
    public Compra comprar(int usuarioId, int objetoId, int cantidad) throws UsuarioNoEncontrado, ObjetoNoEncontrado, MonedasInsuficientes {
        logger.info("comprar usuario " + usuarioId + ", objeto " + objetoId + ", cantidad " + cantidad);
        if (cantidad <= 0) {
            logger.error("cantidad invalida " + cantidad);
            throw new IllegalArgumentException("cantidad invalida");
        }
        Usuario u = UsuarioManagerImpl.getInstance().getUsuario(usuarioId);
        if (u == null) {
            logger.error("no existe el usuario " + usuarioId);
            throw new UsuarioNoEncontrado();
        }
        Objeto o = getObjeto(objetoId);
        if (o == null) {
            logger.error("no existe el objeto " + objetoId);
            throw new ObjetoNoEncontrado();
        }
        // en long para que una cantidad enorme no se desborde y salga un precio negativo
        long precio = (long) o.getPrecio() * cantidad;
        if (u.getMonedas() < precio) {
            logger.error("monedas insuficientes: tiene " + u.getMonedas() + ", necesita " + precio);
            throw new MonedasInsuficientes();
        }
        int precioTotal = (int) precio; // cabe en un int porque no pasa de las monedas que tiene

        String fecha = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        try (Connection c = Conexion.getConnection()) {
            // las tres operaciones van juntas: o se hacen todas o ninguna
            c.setAutoCommit(false);
            try {
                // solo resta si tiene suficientes monedas (la comprobacion y la resta van en una sola sentencia,
                // asi dos compras a la vez no pueden dejarle en negativo)
                PreparedStatement ps = c.prepareStatement("UPDATE usuario SET monedas = monedas - ? WHERE id = ? AND monedas >= ?");
                ps.setInt(1, precioTotal);
                ps.setInt(2, usuarioId);
                ps.setInt(3, precioTotal);
                if (ps.executeUpdate() == 0) {
                    c.rollback();
                    logger.error("monedas insuficientes al restar " + precioTotal);
                    throw new MonedasInsuficientes();
                }

                ps = c.prepareStatement("UPDATE entrada_inventario SET cantidad = cantidad + ? WHERE usuarioId = ? AND objetoId = ?");
                ps.setInt(1, cantidad);
                ps.setInt(2, usuarioId);
                ps.setInt(3, objetoId);
                if (ps.executeUpdate() == 0) {
                    ps = c.prepareStatement("INSERT INTO entrada_inventario (usuarioId, objetoId, cantidad) VALUES (?, ?, ?)");
                    ps.setInt(1, usuarioId);
                    ps.setInt(2, objetoId);
                    ps.setInt(3, cantidad);
                    ps.executeUpdate();
                }

                ps = c.prepareStatement(
                        "INSERT INTO compra (usuarioId, objetoId, cantidad, precioTotal, fecha) VALUES (?, ?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS);
                ps.setInt(1, usuarioId);
                ps.setInt(2, objetoId);
                ps.setInt(3, cantidad);
                ps.setInt(4, precioTotal);
                ps.setString(5, fecha);
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                rs.next();
                Compra compra = new Compra(rs.getInt(1), usuarioId, objetoId, cantidad, precioTotal, fecha);

                c.commit();
                logger.info("compra realizada: " + compra);
                return compra;
            } catch (SQLException e) {
                c.rollback();
                logger.error("compra cancelada (rollback)");
                throw e;
            }
        } catch (SQLException e) {
            throw errorBD(e);
        }
    }

    @Override
    public int devolver(int usuarioId, int objetoId, int cantidad) throws UsuarioNoEncontrado, ObjetoNoEncontrado, ObjetosNoDisponibles {
        logger.info("devolver usuario " + usuarioId + ", objeto " + objetoId + ", cantidad " + cantidad);
        if (cantidad <= 0) {
            logger.error("cantidad invalida " + cantidad);
            throw new IllegalArgumentException("cantidad invalida");
        }
        if (UsuarioManagerImpl.getInstance().getUsuario(usuarioId) == null) {
            logger.error("no existe el usuario " + usuarioId);
            throw new UsuarioNoEncontrado();
        }
        Objeto o = getObjeto(objetoId);
        if (o == null) {
            logger.error("no existe el objeto " + objetoId);
            throw new ObjetoNoEncontrado();
        }
        int monedasDevueltas = o.getPrecio() * cantidad;

        try (Connection c = Conexion.getConnection()) {
            // las operaciones van juntas: o se hacen todas o ninguna
            c.setAutoCommit(false);
            try {
                // solo resta si tiene suficientes unidades (la comprobacion y la resta van en una sola sentencia)
                PreparedStatement ps = c.prepareStatement(
                        "UPDATE entrada_inventario SET cantidad = cantidad - ? WHERE usuarioId = ? AND objetoId = ? AND cantidad >= ?");
                ps.setInt(1, cantidad);
                ps.setInt(2, usuarioId);
                ps.setInt(3, objetoId);
                ps.setInt(4, cantidad);
                if (ps.executeUpdate() == 0) {
                    c.rollback();
                    logger.error("el usuario no tiene " + cantidad + " unidades del objeto " + objetoId);
                    throw new ObjetosNoDisponibles();
                }

                // si se queda sin unidades, se quita la entrada del inventario
                ps = c.prepareStatement("DELETE FROM entrada_inventario WHERE usuarioId = ? AND objetoId = ? AND cantidad = 0");
                ps.setInt(1, usuarioId);
                ps.setInt(2, objetoId);
                ps.executeUpdate();

                ps = c.prepareStatement("UPDATE usuario SET monedas = monedas + ? WHERE id = ?");
                ps.setInt(1, monedasDevueltas);
                ps.setInt(2, usuarioId);
                ps.executeUpdate();

                c.commit();
                logger.info("devolucion realizada: " + cantidad + " x objeto " + objetoId + ", +" + monedasDevueltas + " monedas");
                return monedasDevueltas;
            } catch (SQLException e) {
                c.rollback();
                logger.error("devolucion cancelada (rollback)");
                throw e;
            }
        } catch (SQLException e) {
            throw errorBD(e);
        }
    }

    @Override
    public List<EntradaInventario> getInventario(int usuarioId) throws UsuarioNoEncontrado {
        logger.info("getInventario " + usuarioId);
        if (UsuarioManagerImpl.getInstance().getUsuario(usuarioId) == null) {
            logger.error("no existe el usuario " + usuarioId);
            throw new UsuarioNoEncontrado();
        }
        try (Connection c = Conexion.getConnection()) {
            PreparedStatement ps = c.prepareStatement(
                    "SELECT * FROM entrada_inventario WHERE usuarioId = ? ORDER BY objetoId");
            ps.setInt(1, usuarioId);
            ResultSet rs = ps.executeQuery();
            List<EntradaInventario> inventario = new ArrayList<>();
            while (rs.next()) {
                inventario.add(new EntradaInventario(rs.getInt("usuarioId"), rs.getInt("objetoId"), rs.getInt("cantidad")));
            }
            return inventario;
        } catch (SQLException e) {
            throw errorBD(e);
        }
    }

    @Override
    public int numCompras() {
        try (Connection c = Conexion.getConnection()) {
            ResultSet rs = c.prepareStatement("SELECT COUNT(*) FROM compra").executeQuery();
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw errorBD(e);
        }
    }

    @Override
    public void clear() {
        logger.info("clear tienda");
        try (Connection c = Conexion.getConnection()) {
            // el catalogo (tabla objeto) no se toca
            c.prepareStatement("DELETE FROM entrada_inventario").executeUpdate();
            c.prepareStatement("DELETE FROM compra").executeUpdate();
            c.prepareStatement("ALTER TABLE compra AUTO_INCREMENT = 1").executeUpdate();
        } catch (SQLException e) {
            throw errorBD(e);
        }
    }

    private Objeto leerObjeto(ResultSet rs) throws SQLException {
        return new Objeto(rs.getInt("id"), rs.getString("nombre"), rs.getString("descripcion"),
                rs.getInt("precio"), rs.getString("efecto"));
    }

    private RuntimeException errorBD(SQLException e) {
        logger.error("error de base de datos: " + e.getMessage());
        return new RuntimeException("error de base de datos: " + e.getMessage());
    }
}
