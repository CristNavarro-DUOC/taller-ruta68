package com.tallerruta68.repository;

import com.tallerruta68.dao.ClienteDAO;
import com.tallerruta68.exception.PersistenciaException;
import com.tallerruta68.exception.ReglaNegocioException;
import com.tallerruta68.model.Cliente;

import java.util.List;

/** Repository de clientes: centraliza las operaciones y es lo único que usa el controlador. */
public class ClienteRepository {

    private final ClienteDAO dao;

    public ClienteRepository(ClienteDAO dao) {
        this.dao = dao;
    }

    public List<Cliente> listar() throws PersistenciaException {
        return dao.listarTodos();
    }

    public void registrar(Cliente cliente) throws ReglaNegocioException, PersistenciaException {
        if (dao.buscarPorRut(cliente.getRut()).isPresent()) {
            throw new ReglaNegocioException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }
        dao.insertar(cliente);
    }
}
