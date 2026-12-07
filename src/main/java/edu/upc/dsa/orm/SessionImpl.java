package edu.upc.dsa.orm;

import edu.upc.dsa.orm.util.ObjectHelper;
import edu.upc.dsa.orm.util.QueryHelper;
import org.apache.log4j.Logger;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class SessionImpl implements Session {
    final static Logger logger = Logger.getLogger(SessionImpl.class);

    private final Connection conexion;
    private boolean enTransaccion = false;

    public SessionImpl(Connection conexion) {
        this.conexion = conexion;
    }

    @Override
    public <T> T guardar(T objeto) {
        Class<?> clase = objeto.getClass();
        Field id = ObjectHelper.campoId(clase);
        // id == 0 significa "nuevo": lo pone la BD (AUTO_INCREMENT)
        boolean idGenerado = id != null && ((Number) ObjectHelper.getValor(objeto, id)).intValue() == 0;
        String sql = QueryHelper.insert(clase, !idGenerado);
        logger.info(sql);

        List<Object> valores = new ArrayList<>();
        for (Field f : ObjectHelper.campos(clase)) {
            if (idGenerado && f.equals(id)) continue;
            valores.add(ObjectHelper.aBD(ObjectHelper.getValor(objeto, f)));
        }
        try (PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            poner(ps, valores);
            ps.executeUpdate();
            if (idGenerado) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) ObjectHelper.setValor(objeto, id, rs.getInt(1));
                }
            }
            return objeto;
        } catch (SQLException e) {
            throw error(sql, e);
        }
    }

    @Override
    public <T> T obtener(Class<T> clase, int id) {
        String sql = QueryHelper.selectPorId(clase);
        logger.info(sql + " [" + id + "]");
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leerFila(clase, rs) : null;
            }
        } catch (SQLException e) {
            throw error(sql, e);
        }
    }

    @Override
    public <T> List<T> listar(Class<T> clase) {
        return buscar(clase, Collections.<String, Object>emptyMap());
    }

    @Override
    public <T> List<T> buscar(Class<T> clase, Map<String, Object> filtros) {
        List<String> columnas = new ArrayList<>();
        List<Object> valores = new ArrayList<>();
        for (Map.Entry<String, Object> e : filtros.entrySet()) {
            // campo() falla si el nombre no es un atributo de la clase: nada de texto libre dentro del SQL
            columnas.add(ObjectHelper.campo(clase, e.getKey()).getName());
            valores.add(ObjectHelper.aBD(e.getValue()));
        }
        String sql = QueryHelper.select(clase, columnas);
        logger.info(sql + " " + valores);
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            poner(ps, valores);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> lista = new ArrayList<>();
                while (rs.next()) lista.add(leerFila(clase, rs));
                return lista;
            }
        } catch (SQLException e) {
            throw error(sql, e);
        }
    }

    @Override
    public <T> T buscarUno(Class<T> clase, String campo, Object valor) {
        List<T> lista = buscar(clase, Collections.singletonMap(campo, valor));
        return lista.isEmpty() ? null : lista.get(0);
    }

    @Override
    public void actualizar(Object objeto) {
        Class<?> clase = objeto.getClass();
        Field id = ObjectHelper.campoId(clase);
        String sql = QueryHelper.update(clase);
        logger.info(sql);

        List<Object> valores = new ArrayList<>();
        for (Field f : ObjectHelper.campos(clase)) {
            if (f.equals(id)) continue;
            valores.add(ObjectHelper.aBD(ObjectHelper.getValor(objeto, f)));
        }
        valores.add(ObjectHelper.getValor(objeto, id)); // el id va el ultimo, en el WHERE
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            poner(ps, valores);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw error(sql, e);
        }
    }

    @Override
    public void borrar(Object objeto) {
        Class<?> clase = objeto.getClass();
        String sql = QueryHelper.deletePorId(clase);
        Object id = ObjectHelper.getValor(objeto, ObjectHelper.campoId(clase));
        logger.info(sql + " [" + id + "]");
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setObject(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw error(sql, e);
        }
    }

    @Override
    public int contar(Class<?> clase) {
        String sql = QueryHelper.contar(clase);
        try (PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw error(sql, e);
        }
    }

    @Override
    public void borrarTodo(Class<?> clase) {
        ejecutar(QueryHelper.deleteTodo(clase));
    }

    @Override
    public void reiniciarId(Class<?> clase) {
        ejecutar(QueryHelper.reiniciarId(clase));
    }

    @Override
    public void iniciarTransaccion() {
        try {
            conexion.setAutoCommit(false);
            enTransaccion = true;
        } catch (SQLException e) {
            throw error("setAutoCommit(false)", e);
        }
    }

    @Override
    public void confirmar() {
        try {
            conexion.commit();
            conexion.setAutoCommit(true);
            enTransaccion = false;
        } catch (SQLException e) {
            throw error("commit", e);
        }
    }

    @Override
    public void deshacer() {
        try {
            conexion.rollback();
            conexion.setAutoCommit(true);
            enTransaccion = false;
            logger.info("transaccion deshecha (rollback)");
        } catch (SQLException e) {
            throw error("rollback", e);
        }
    }

    @Override
    public void close() {
        try {
            if (enTransaccion) conexion.rollback();
            conexion.close();
        } catch (SQLException e) {
            logger.error("error al cerrar la sesion: " + e.getMessage());
        }
    }

    private void ejecutar(String sql) {
        logger.info(sql);
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw error(sql, e);
        }
    }

    private void poner(PreparedStatement ps, List<Object> valores) throws SQLException {
        for (int i = 0; i < valores.size(); i++) ps.setObject(i + 1, valores.get(i));
    }

    private <T> T leerFila(Class<T> clase, ResultSet rs) throws SQLException {
        T objeto = ObjectHelper.nuevo(clase);
        for (Field f : ObjectHelper.campos(clase)) {
            ObjectHelper.setValor(objeto, f, ObjectHelper.leer(rs, f));
        }
        return objeto;
    }

    private ORMException error(String sql, SQLException e) {
        logger.error("error de base de datos en [" + sql + "]: " + e.getMessage());
        return new ORMException("error de base de datos: " + e.getMessage(), e);
    }
}
