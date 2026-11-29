/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logisticsfideexpress.dao;

/**
 *
 * @author JETLI
 */
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import logisticsfideexpress.dao.interfaz.IMantenimientoDAO;
import logisticsfideexpress.dao.interfaz.IVehiculoDAO;
import logisticsfideexpress.excepciones.AccesoDatosException;
import logisticsfideexpress.modelo.Mantenimiento;
import logisticsfideexpress.modelo.Vehiculo;
import logisticsfideexpress.modelo.enums.EstadoMantenimiento;
import logisticsfideexpress.modelo.enums.TipoMantenimiento;

/** Acceso a MySQL para la tabla mantenimiento. Es historial: no se da de baja. */
public class MantenimientoDAO implements IMantenimientoDAO {

    private static final String SELECT_BASE
            = "SELECT id_mantenimiento, id_vehiculo, tipo, descripcion, fecha_inicio, fecha_fin, costo, estado "
            + "FROM mantenimiento ";

    private final IVehiculoDAO vehiculos;

    public MantenimientoDAO(IVehiculoDAO vehiculos) {
        this.vehiculos = vehiculos;
    }

    /** Convierte una fila en Mantenimiento; los vehículos ya leídos se reutilizan (caché). */
    private Mantenimiento mapear(ResultSet rs, Map<Integer, Vehiculo> cache) throws SQLException {
        int idVehiculo = rs.getInt("id_vehiculo");
        Vehiculo v = cache.get(idVehiculo);
        if (v == null) {
            v = vehiculos.buscarPorId(idVehiculo);
            cache.put(idVehiculo, v);
        }
        if (v == null) {
            return null;
        }
        Mantenimiento m = new Mantenimiento(rs.getInt("id_mantenimiento"), v,
                TipoMantenimiento.valueOf(rs.getString("tipo")), rs.getString("descripcion"),
                rs.getDate("fecha_inicio").toLocalDate(), rs.getDouble("costo"));
        Date fin = rs.getDate("fecha_fin");
        m.setFechaFin(fin == null ? null : fin.toLocalDate());
        m.setEstado(EstadoMantenimiento.valueOf(rs.getString("estado")));
        return m;
    }

    private List<Mantenimiento> consultar(String condicion, Object... params) {
        List<Mantenimiento> lista = new ArrayList<>();
        Map<Integer, Vehiculo> cache = new HashMap<>();
        try (Connection cn = ConexionBD.obtener();
                PreparedStatement ps = cn.prepareStatement(SELECT_BASE + condicion)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Mantenimiento m = mapear(rs, cache);
                    if (m != null) {
                        lista.add(m);
                    }
                }
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo consultar los mantenimientos. Verifique la conexión con MySQL.", e);
        }
        return lista;
    }

    @Override
    public void guardar(Mantenimiento m) {
        String sql = "INSERT INTO mantenimiento (id_vehiculo, tipo, descripcion, fecha_inicio, fecha_fin, costo, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.obtener();
                PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, m.getVehiculo().getId());
            ps.setString(2, m.getTipo().name());
            ps.setString(3, m.getDescripcion());
            ps.setDate(4, Date.valueOf(m.getFechaInicio()));
            if (m.getFechaFin() == null) {
                ps.setNull(5, Types.DATE);
            } else {
                ps.setDate(5, Date.valueOf(m.getFechaFin()));
            }
            ps.setDouble(6, m.getCosto());
            ps.setString(7, m.getEstado().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    m.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo guardar el mantenimiento. Verifique la conexión con MySQL.", e);
        }
    }

    @Override
    public Mantenimiento buscarPorId(int id) {
        List<Mantenimiento> r = consultar("WHERE id_mantenimiento = ?", id);
        return r.isEmpty() ? null : r.get(0);
    }

    @Override
    public List<Mantenimiento> listar() {
        return consultar("ORDER BY id_mantenimiento DESC");
    }

    /** Lo que cambia al finalizar: fecha de fin, costo y estado. */
    @Override
    public void actualizar(Mantenimiento m) {
        String sql = "UPDATE mantenimiento SET descripcion = ?, fecha_fin = ?, costo = ?, estado = ? "
                + "WHERE id_mantenimiento = ?";
        try (Connection cn = ConexionBD.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, m.getDescripcion());
            if (m.getFechaFin() == null) {
                ps.setNull(2, Types.DATE);
            } else {
                ps.setDate(2, Date.valueOf(m.getFechaFin()));
            }
            ps.setDouble(3, m.getCosto());
            ps.setString(4, m.getEstado().name());
            ps.setInt(5, m.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo actualizar el mantenimiento.", e);
        }
    }

    @Override
    public void darDeBaja(int id) {
        throw new UnsupportedOperationException("Los mantenimientos son historial y no se dan de baja.");
    }

    @Override
    public int siguienteId() {
        try (Connection cn = ConexionBD.obtener();
                PreparedStatement ps = cn.prepareStatement(
                        "SELECT COALESCE(MAX(id_mantenimiento), 0) + 1 FROM mantenimiento");
                ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo obtener el siguiente id.", e);
        }
    }

    @Override
    public List<Mantenimiento> buscarPorVehiculo(int idVehiculo) {
        return consultar("WHERE id_vehiculo = ? ORDER BY id_mantenimiento DESC", idVehiculo);
    }

    @Override
    public List<Mantenimiento> buscar(EstadoMantenimiento estado) {
        return consultar("WHERE estado = ? ORDER BY id_mantenimiento DESC", estado.name());
    }

    @Override
    public Mantenimiento buscarEnCurso(int idVehiculo) {
        List<Mantenimiento> r = consultar("WHERE id_vehiculo = ? AND estado = 'EN_CURSO' LIMIT 1", idVehiculo);
        return r.isEmpty() ? null : r.get(0);
    }
}
