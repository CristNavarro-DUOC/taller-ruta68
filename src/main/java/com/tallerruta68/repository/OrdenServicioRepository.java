package com.tallerruta68.repository;

import com.tallerruta68.config.Configuracion;
import com.tallerruta68.dao.OrdenServicioDAO;
import com.tallerruta68.exception.PersistenciaException;
import com.tallerruta68.exception.ReglaNegocioException;
import com.tallerruta68.exception.ValidacionException;
import com.tallerruta68.model.Cliente;
import com.tallerruta68.model.EstadoOrden;
import com.tallerruta68.model.OrdenServicio;
import com.tallerruta68.model.TipoServicio;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository de órdenes de servicio (patrón DAO/Repository).
 * Centraliza las operaciones de gestión y aplica las reglas de negocio; el controlador
 * solo habla con esta clase y ésta delega el acceso a datos en el DAO.
 */
public class OrdenServicioRepository {

    private final OrdenServicioDAO dao;
    private final int regla;

    /** Cantidad de órdenes por cliente (colección temporal, se recalcula en cada listado). */
    private final Map<Integer, Long> ordenesPorCliente = new HashMap<>();

    public OrdenServicioRepository(OrdenServicioDAO dao) {
        this(dao, Configuracion.REGLA_SORTEADA);
    }

    /** Permite elegir la regla de negocio (se usa en las pruebas). */
    public OrdenServicioRepository(OrdenServicioDAO dao, int regla) {
        this.dao = dao;
        this.regla = regla;
    }

    // ------------------------------------------------------------------ consultas

    public List<OrdenServicio> listar() throws PersistenciaException {
        List<OrdenServicio> ordenes = dao.listarTodos();
        ordenesPorCliente.clear();
        for (OrdenServicio orden : ordenes) {
            ordenesPorCliente.merge(orden.getCliente().getId(), 1L, Long::sum);
        }
        return ordenes;
    }

    /** Sugiere el siguiente código libre, por ejemplo OT-0007. */
    public String sugerirCodigo() throws PersistenciaException {
        int siguiente = dao.ultimoCodigo()
                .map(codigo -> Integer.parseInt(codigo.substring(3)) + 1)
                .orElse(1);
        return String.format("OT-%04d", Math.min(siguiente, 9999));
    }

    /** Valor final de una orden: costo del tipo con el descuento de R4 si corresponde. */
    public int calcularValor(OrdenServicio orden) {
        return orden.calcularCosto(descuentoPara(orden.getCliente()));
    }

    /** R4: 10 % de descuento si el cliente tiene tres o más órdenes. */
    public double descuentoPara(Cliente cliente) {
        if (regla != 4) {
            return 0;
        }
        long cantidad = ordenesPorCliente.getOrDefault(cliente.getId(), 0L);
        return cantidad >= Configuracion.ORDENES_PARA_DESCUENTO ? Configuracion.PORCENTAJE_DESCUENTO : 0;
    }

    /** R1: una orden en el último estado no puede editarse (con otras reglas siempre se puede). */
    public boolean puedeEditarse(OrdenServicio orden) {
        return !(regla == 1 && orden.getEstado().esUltimo());
    }

    // ------------------------------------------------------------------ operaciones

    public void registrar(OrdenServicio orden) throws ReglaNegocioException, PersistenciaException {
        if (orden.getEstado() != EstadoOrden.primero()) {
            throw new ReglaNegocioException("Una orden nueva debe registrarse en el estado " + EstadoOrden.primero() + ".");
        }
        if (dao.existeCodigo(orden.getCodigo())) {
            throw new ReglaNegocioException("Ya existe una orden con el código " + orden.getCodigo() + ".");
        }
        if (regla == 2) {
            validarLimiteCliente(orden.getCliente());
        }
        if (regla == 3) {
            validarCapacidad(orden.getTipo());
        }
        dao.insertar(orden);
    }

    public void actualizar(OrdenServicio nueva) throws ReglaNegocioException, PersistenciaException {
        OrdenServicio actual = buscarActual(nueva.getCodigo());
        if (actual.getTipo() != nueva.getTipo()) {
            throw new ReglaNegocioException("No se puede cambiar el tipo de una orden ya registrada.");
        }
        if (regla == 1) {
            validarAvanceDeEstado(actual, nueva.getEstado());
        }
        if (regla == 2 && nueva.getCliente().getId() != actual.getCliente().getId()) {
            validarLimiteCliente(nueva.getCliente());
        }
        if (regla == 3 && actual.getEstado().esUltimo() && !nueva.getEstado().esUltimo()) {
            validarCapacidad(nueva.getTipo());
        }
        dao.actualizar(nueva);
    }

    /** Pasa la orden al siguiente estado del flujo. */
    public void avanzarEstado(OrdenServicio orden) throws ReglaNegocioException, PersistenciaException {
        OrdenServicio actual = buscarActual(orden.getCodigo());
        if (actual.getEstado().esUltimo()) {
            throw new ReglaNegocioException("La orden " + actual.getCodigo() + " ya está en el último estado ("
                    + actual.getEstado() + ").");
        }
        try {
            actual.setEstado(actual.getEstado().siguiente());
        } catch (ValidacionException e) {
            throw new ReglaNegocioException(e.getMessage());
        }
        dao.actualizar(actual);
    }

    public void eliminar(OrdenServicio orden) throws ReglaNegocioException, PersistenciaException {
        OrdenServicio actual = buscarActual(orden.getCodigo());
        if (regla == 1 && actual.getEstado().esUltimo()) {
            throw new ReglaNegocioException("La orden " + actual.getCodigo() + " está " + actual.getEstado()
                    + " y ya no puede eliminarse.");
        }
        dao.eliminar(actual.getCodigo());
    }

    // ------------------------------------------------------------------ reglas

    private OrdenServicio buscarActual(String codigo) throws ReglaNegocioException, PersistenciaException {
        return dao.buscarPorId(codigo)
                .orElseThrow(() -> new ReglaNegocioException("La orden " + codigo
                        + " ya no existe. Presiona Recargar para actualizar la tabla."));
    }

    /** R1: el estado solo avanza al siguiente y una orden en el último estado no se edita. */
    private void validarAvanceDeEstado(OrdenServicio actual, EstadoOrden nuevo) throws ReglaNegocioException {
        if (actual.getEstado().esUltimo()) {
            throw new ReglaNegocioException("La orden " + actual.getCodigo() + " está " + actual.getEstado()
                    + " y ya no puede editarse.");
        }
        if (nuevo != actual.getEstado() && nuevo != actual.getEstado().siguiente()) {
            throw new ReglaNegocioException("El estado solo puede avanzar al siguiente: de " + actual.getEstado()
                    + " a " + actual.getEstado().siguiente() + ".");
        }
    }

    /** R2: un cliente puede tener como máximo la cantidad de órdenes indicada en la ficha. */
    private void validarLimiteCliente(Cliente cliente) throws ReglaNegocioException, PersistenciaException {
        if (dao.contarPorCliente(cliente.getId()) >= Configuracion.MAX_ORDENES_POR_CLIENTE) {
            throw new ReglaNegocioException("El cliente " + cliente.getNombre() + " ya tiene "
                    + Configuracion.MAX_ORDENES_POR_CLIENTE + " órdenes, que es el máximo permitido por cliente.");
        }
    }

    /** R3: cada tipo admite un máximo de órdenes sin entregar. */
    private void validarCapacidad(TipoServicio tipo) throws ReglaNegocioException, PersistenciaException {
        int maximo;
        switch (tipo) {
            case MANTENCION:
                maximo = Configuracion.MAX_MANTENCIONES;
                break;
            case REPARACION:
                maximo = Configuracion.MAX_REPARACIONES;
                break;
            default:
                maximo = Configuracion.MAX_REVISIONES;
                break;
        }
        if (dao.contarActivasPorTipo(tipo) >= maximo) {
            throw new ReglaNegocioException("Se alcanzó la capacidad máxima de " + tipo + ": " + maximo
                    + " órdenes sin entregar. Entrega alguna antes de registrar otra.");
        }
    }
}
