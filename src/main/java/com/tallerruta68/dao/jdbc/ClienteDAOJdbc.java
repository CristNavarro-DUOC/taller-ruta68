package com.tallerruta68.dao.jdbc;

import com.tallerruta68.dao.ClienteDAO;
import com.tallerruta68.exception.PersistenciaException;
import com.tallerruta68.exception.ValidacionException;
import com.tallerruta68.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementación JDBC (MySQL) del DAO de clientes. Todas las consultas son parametrizadas. */
public class ClienteDAOJdbc implements ClienteDAO {

    private static final String SELECT = "SELECT id, rut, nombre, telefono FROM cliente ";

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    cliente.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw PersistenciaException.desde(e, "registrar el cliente");
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        String sql = "UPDATE cliente SET rut = ?, nombre = ?, telefono = ? WHERE id = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.setInt(4, cliente.getId());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("El cliente ya no existe en la base de datos.");
            }
        } catch (SQLException e) {
            throw PersistenciaException.desde(e, "actualizar el cliente");
        }
    }

    @Override
    public void eliminar(Integer id) throws PersistenciaException {
        String sql = "DELETE FROM cliente WHERE id = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("El cliente ya no existe en la base de datos.");
            }
        } catch (SQLException e) {
            throw PersistenciaException.desde(e, "eliminar el cliente (revisa que no tenga vehículos asociados)");
        }
    }

    @Override
    public Optional<Cliente> buscarPorId(Integer id) throws PersistenciaException {
        return buscarUno(SELECT + "WHERE id = ?", id);
    }

    @Override
    public Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException {
        return buscarUno(SELECT + "WHERE rut = ?", rut);
    }

    private Optional<Cliente> buscarUno(String sql, Object parametro) throws PersistenciaException {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw PersistenciaException.desde(e, "buscar el cliente");
        } catch (ValidacionException e) {
            throw new PersistenciaException("Hay datos inválidos de clientes en la base de datos: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Cliente> listarTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SELECT + "ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapear(rs));
            }
            return clientes;
        } catch (SQLException e) {
            throw PersistenciaException.desde(e, "cargar los clientes");
        } catch (ValidacionException e) {
            throw new PersistenciaException("Hay datos inválidos de clientes en la base de datos: " + e.getMessage(), e);
        }
    }

    private Cliente mapear(ResultSet rs) throws SQLException, ValidacionException {
        return new Cliente(rs.getInt("id"), rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
    }
}
