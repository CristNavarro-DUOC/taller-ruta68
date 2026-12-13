package com.tallerruta68.dao;

import com.tallerruta68.exception.PersistenciaException;

import java.util.List;
import java.util.Optional;

/**
 * Contrato genérico de acceso a datos (patrón DAO).
 *
 * @param <T> tipo de entidad
 * @param <K> tipo de la clave primaria
 */
public interface DAO<T, K> {

    void insertar(T entidad) throws PersistenciaException;

    void actualizar(T entidad) throws PersistenciaException;

    void eliminar(K clave) throws PersistenciaException;

    Optional<T> buscarPorId(K clave) throws PersistenciaException;

    List<T> listarTodos() throws PersistenciaException;
}
