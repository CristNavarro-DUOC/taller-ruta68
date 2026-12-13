package com.tallerruta68.dao;

import com.tallerruta68.exception.PersistenciaException;
import com.tallerruta68.model.OrdenServicio;
import com.tallerruta68.model.TipoServicio;

import java.util.Optional;

/** Contrato de acceso a datos de órdenes de servicio (la clave es el código de la orden). */
public interface OrdenServicioDAO extends DAO<OrdenServicio, String> {

    boolean existeCodigo(String codigo) throws PersistenciaException;

    /** Cantidad de órdenes asociadas a un cliente (a través de sus vehículos). */
    int contarPorCliente(int idCliente) throws PersistenciaException;

    /** Cantidad de órdenes de un tipo que aún no están en el último estado. */
    int contarActivasPorTipo(TipoServicio tipo) throws PersistenciaException;

    /** Mayor código registrado (para sugerir el siguiente). */
    Optional<String> ultimoCodigo() throws PersistenciaException;
}
