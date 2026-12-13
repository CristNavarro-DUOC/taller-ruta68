package com.tallerruta68.dao;

import com.tallerruta68.exception.PersistenciaException;
import com.tallerruta68.model.Cliente;

import java.util.Optional;

/** Contrato de acceso a datos de clientes. */
public interface ClienteDAO extends DAO<Cliente, Integer> {

    Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException;
}
