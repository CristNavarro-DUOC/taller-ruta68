package com.tallerruta68.dao.jdbc;

import com.tallerruta68.dao.OrdenServicioDAO;
import com.tallerruta68.exception.PersistenciaException;
import com.tallerruta68.exception.ValidacionException;
import com.tallerruta68.model.Cliente;
import com.tallerruta68.model.EstadoOrden;
import com.tallerruta68.model.MantencionPreventiva;
import com.tallerruta68.model.NivelComplejidad;
import com.tallerruta68.model.OrdenServicio;
import com.tallerruta68.model.ReparacionMecanica;
import com.tallerruta68.model.RevisionElectrica;
import com.tallerruta68.model.SistemaVehiculo;
import com.tallerruta68.model.TipoAceite;
import com.tallerruta68.model.TipoServicio;
import com.tallerruta68.model.Vehiculo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC (MySQL) del DAO de órdenes de servicio.
 * La jerarquía se guarda en una tabla común (orden_servicio) y una tabla por cada tipo.
 * El vehículo se guarda en su propia tabla (vehiculo) para no repetir sus datos en cada orden.
 */
public class OrdenServicioDAOJdbc implements OrdenServicioDAO {

    private static final String SELECT_BASE =
            "SELECT o.codigo, o.tipo, o.kilometraje, o.fecha_ingreso, o.estado, "
            + "v.patente, v.marca, v.modelo, v.anio, "
            + "c.id AS cliente_id, c.rut, c.nombre, c.telefono, "
            + "m.tipo_aceite, m.cantidad_filtros, r.horas_trabajo, r.sistema_afectado, "
            + "e.puntos_revision, e.nivel_complejidad "
            + "FROM orden_servicio o "
            + "JOIN vehiculo v ON v.id = o.id_vehiculo "
            + "JOIN cliente c ON c.id = v.id_cliente "
            + "LEFT JOIN mantencion_preventiva m ON m.codigo = o.codigo "
            + "LEFT JOIN reparacion_mecanica r ON r.codigo = o.codigo "
            + "LEFT JOIN revision_electrica e ON e.codigo = o.codigo ";

    // ------------------------------------------------------------------ consultas

    @Override
    public List<OrdenServicio> listarTodos() throws PersistenciaException {
        List<OrdenServicio> ordenes = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "ORDER BY o.codigo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ordenes.add(mapear(rs));
            }
            return ordenes;
        } catch (SQLException e) {
            throw PersistenciaException.desde(e, "cargar las órdenes de servicio");
        } catch (ValidacionException | IllegalArgumentException e) {
            throw new PersistenciaException("Hay datos inválidos en la base de datos: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<OrdenServicio> buscarPorId(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "WHERE o.codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw PersistenciaException.desde(e, "buscar la orden de servicio");
        } catch (ValidacionException | IllegalArgumentException e) {
            throw new PersistenciaException("Hay datos inválidos en la base de datos: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        return contar("SELECT COUNT(*) FROM orden_servicio WHERE codigo = ?", codigo) > 0;
    }

    @Override
    public int contarPorCliente(int idCliente) throws PersistenciaException {
        return contar("SELECT COUNT(*) FROM orden_servicio o JOIN vehiculo v ON v.id = o.id_vehiculo "
                + "WHERE v.id_cliente = ?", idCliente);
    }

    @Override
    public int contarActivasPorTipo(TipoServicio tipo) throws PersistenciaException {
        EstadoOrden ultimo = EstadoOrden.values()[EstadoOrden.values().length - 1];
        return contar("SELECT COUNT(*) FROM orden_servicio WHERE tipo = ? AND estado <> ?", tipo.name(), ultimo.name());
    }

    @Override
    public Optional<String> ultimoCodigo() throws PersistenciaException {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement("SELECT MAX(codigo) FROM orden_servicio");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? Optional.ofNullable(rs.getString(1)) : Optional.empty();
        } catch (SQLException e) {
            throw PersistenciaException.desde(e, "obtener el último código");
        }
    }

    /** Ejecuta un COUNT(*) con parámetros (consulta parametrizada). */
    private int contar(String sql, Object... parametros) throws PersistenciaException {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw PersistenciaException.desde(e, "consultar la base de datos");
        }
    }

    // ------------------------------------------------------------------ escritura

    @Override
    public void insertar(OrdenServicio orden) throws PersistenciaException {
        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try {
                int idVehiculo = guardarVehiculo(con, orden, null);
                String sql = "INSERT INTO orden_servicio (codigo, tipo, id_vehiculo, kilometraje, fecha_ingreso, estado) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, orden.getCodigo());
                    ps.setString(2, orden.getTipo().name());
                    ps.setInt(3, idVehiculo);
                    ps.setInt(4, orden.getKilometraje());
                    ps.setObject(5, orden.getFechaIngreso());
                    ps.setString(6, orden.getEstado().name());
                    ps.executeUpdate();
                }
                insertarDetalle(con, orden);
                con.commit();
            } catch (SQLException | PersistenciaException e) {
                ConexionBD.deshacer(con);
                throw e;
            }
        } catch (SQLException e) {
            throw PersistenciaException.desde(e, "registrar la orden de servicio");
        }
    }

    @Override
    public void actualizar(OrdenServicio orden) throws PersistenciaException {
        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try {
                Integer idActual = null;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT id_vehiculo FROM orden_servicio WHERE codigo = ? FOR UPDATE")) {
                    ps.setString(1, orden.getCodigo());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new PersistenciaException("La orden " + orden.getCodigo() + " ya no existe en la base de datos.");
                        }
                        idActual = rs.getInt(1);
                    }
                }
                int idVehiculo = guardarVehiculo(con, orden, idActual);
                String sql = "UPDATE orden_servicio SET id_vehiculo = ?, kilometraje = ?, fecha_ingreso = ?, estado = ? "
                        + "WHERE codigo = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, idVehiculo);
                    ps.setInt(2, orden.getKilometraje());
                    ps.setObject(3, orden.getFechaIngreso());
                    ps.setString(4, orden.getEstado().name());
                    ps.setString(5, orden.getCodigo());
                    ps.executeUpdate();
                }
                actualizarDetalle(con, orden);
                con.commit();
            } catch (SQLException | PersistenciaException e) {
                ConexionBD.deshacer(con);
                throw e;
            }
        } catch (SQLException e) {
            throw PersistenciaException.desde(e, "actualizar la orden de servicio");
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        // Las tablas de detalle se borran en cascada (ON DELETE CASCADE)
        String sql = "DELETE FROM orden_servicio WHERE codigo = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("La orden " + codigo + " ya no existe en la base de datos.");
            }
        } catch (SQLException e) {
            throw PersistenciaException.desde(e, "eliminar la orden de servicio");
        }
    }

    // ------------------------------------------------------------------ auxiliares

    /**
     * Busca el vehículo por patente: si existe lo actualiza y si no lo crea. Devuelve su id.
     * Una patente no puede pasar a otro cliente, salvo que sea el vehículo de la propia orden que se edita.
     *
     * @param idActual id del vehículo que tenía la orden (null si la orden es nueva)
     */
    private int guardarVehiculo(Connection con, OrdenServicio orden, Integer idActual)
            throws SQLException, PersistenciaException {
        Vehiculo v = orden.getVehiculo();
        int idCliente = orden.getCliente().getId();
        Integer id = null;
        int duenoActual = 0;
        try (PreparedStatement ps = con.prepareStatement("SELECT id, id_cliente FROM vehiculo WHERE patente = ?")) {
            ps.setString(1, v.getPatente());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    id = rs.getInt("id");
                    duenoActual = rs.getInt("id_cliente");
                }
            }
        }
        if (id == null) {
            String sql = "INSERT INTO vehiculo (patente, marca, modelo, anio, id_cliente) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, v.getPatente());
                ps.setString(2, v.getMarca());
                ps.setString(3, v.getModelo());
                ps.setInt(4, v.getAnio());
                ps.setInt(5, idCliente);
                ps.executeUpdate();
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    claves.next();
                    return claves.getInt(1);
                }
            }
        }
        if (duenoActual != idCliente && !id.equals(idActual)) {
            throw new PersistenciaException("La patente " + v.getPatente()
                    + " ya está registrada a otro cliente. Revisa la patente o el cliente elegido.");
        }
        String sql = "UPDATE vehiculo SET marca = ?, modelo = ?, anio = ?, id_cliente = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getMarca());
            ps.setString(2, v.getModelo());
            ps.setInt(3, v.getAnio());
            ps.setInt(4, idCliente);
            ps.setInt(5, id);
            ps.executeUpdate();
        }
        return id;
    }

    private void insertarDetalle(Connection con, OrdenServicio orden) throws SQLException {
        if (orden instanceof MantencionPreventiva m) {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO mantencion_preventiva (codigo, tipo_aceite, cantidad_filtros) VALUES (?, ?, ?)")) {
                ps.setString(1, m.getCodigo());
                ps.setString(2, m.getTipoAceite().name());
                ps.setInt(3, m.getCantidadFiltros());
                ps.executeUpdate();
            }
        } else if (orden instanceof ReparacionMecanica r) {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO reparacion_mecanica (codigo, horas_trabajo, sistema_afectado) VALUES (?, ?, ?)")) {
                ps.setString(1, r.getCodigo());
                ps.setInt(2, r.getHorasTrabajo());
                ps.setString(3, r.getSistemaAfectado().name());
                ps.executeUpdate();
            }
        } else if (orden instanceof RevisionElectrica rev) {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO revision_electrica (codigo, puntos_revision, nivel_complejidad) VALUES (?, ?, ?)")) {
                ps.setString(1, rev.getCodigo());
                ps.setInt(2, rev.getPuntosRevision());
                ps.setString(3, rev.getNivelComplejidad().name());
                ps.executeUpdate();
            }
        }
    }

    private void actualizarDetalle(Connection con, OrdenServicio orden) throws SQLException {
        if (orden instanceof MantencionPreventiva m) {
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE mantencion_preventiva SET tipo_aceite = ?, cantidad_filtros = ? WHERE codigo = ?")) {
                ps.setString(1, m.getTipoAceite().name());
                ps.setInt(2, m.getCantidadFiltros());
                ps.setString(3, m.getCodigo());
                ps.executeUpdate();
            }
        } else if (orden instanceof ReparacionMecanica r) {
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE reparacion_mecanica SET horas_trabajo = ?, sistema_afectado = ? WHERE codigo = ?")) {
                ps.setInt(1, r.getHorasTrabajo());
                ps.setString(2, r.getSistemaAfectado().name());
                ps.setString(3, r.getCodigo());
                ps.executeUpdate();
            }
        } else if (orden instanceof RevisionElectrica rev) {
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE revision_electrica SET puntos_revision = ?, nivel_complejidad = ? WHERE codigo = ?")) {
                ps.setInt(1, rev.getPuntosRevision());
                ps.setString(2, rev.getNivelComplejidad().name());
                ps.setString(3, rev.getCodigo());
                ps.executeUpdate();
            }
        }
    }

    /** Convierte una fila en el objeto del tipo que corresponde (polimorfismo). */
    private OrdenServicio mapear(ResultSet rs) throws SQLException, ValidacionException {
        Cliente cliente = new Cliente(rs.getInt("cliente_id"), rs.getString("rut"),
                rs.getString("nombre"), rs.getString("telefono"));
        Vehiculo vehiculo = new Vehiculo(rs.getString("patente"), rs.getString("marca"),
                rs.getString("modelo"), rs.getInt("anio"));
        String codigo = rs.getString("codigo");
        int km = rs.getInt("kilometraje");
        LocalDate fecha = rs.getObject("fecha_ingreso", LocalDate.class);
        EstadoOrden estado = EstadoOrden.valueOf(rs.getString("estado"));

        switch (TipoServicio.valueOf(rs.getString("tipo"))) {
            case MANTENCION:
                return new MantencionPreventiva(codigo, cliente, vehiculo, km, fecha, estado,
                        TipoAceite.valueOf(rs.getString("tipo_aceite")), rs.getInt("cantidad_filtros"));
            case REPARACION:
                return new ReparacionMecanica(codigo, cliente, vehiculo, km, fecha, estado,
                        rs.getInt("horas_trabajo"), SistemaVehiculo.valueOf(rs.getString("sistema_afectado")));
            default:
                return new RevisionElectrica(codigo, cliente, vehiculo, km, fecha, estado,
                        rs.getInt("puntos_revision"), NivelComplejidad.valueOf(rs.getString("nivel_complejidad")));
        }
    }
}
