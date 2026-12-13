package com.tallerruta68;

import com.tallerruta68.dao.OrdenServicioDAO;
import com.tallerruta68.model.EstadoOrden;
import com.tallerruta68.model.OrdenServicio;
import com.tallerruta68.model.TipoServicio;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** DAO falso en memoria: permite probar el Repository sin base de datos. */
class OrdenServicioDAOMemoria implements OrdenServicioDAO {

    final List<OrdenServicio> datos = new ArrayList<>();

    @Override
    public void insertar(OrdenServicio orden) {
        datos.add(orden);
    }

    @Override
    public void actualizar(OrdenServicio orden) {
        datos.removeIf(o -> o.getCodigo().equals(orden.getCodigo()));
        datos.add(orden);
    }

    @Override
    public void eliminar(String codigo) {
        datos.removeIf(o -> o.getCodigo().equals(codigo));
    }

    @Override
    public Optional<OrdenServicio> buscarPorId(String codigo) {
        return datos.stream().filter(o -> o.getCodigo().equals(codigo)).findFirst();
    }

    @Override
    public List<OrdenServicio> listarTodos() {
        return new ArrayList<>(datos);
    }

    @Override
    public boolean existeCodigo(String codigo) {
        return buscarPorId(codigo).isPresent();
    }

    @Override
    public int contarPorCliente(int idCliente) {
        return (int) datos.stream().filter(o -> o.getCliente().getId() == idCliente).count();
    }

    @Override
    public int contarActivasPorTipo(TipoServicio tipo) {
        return (int) datos.stream().filter(o -> o.getTipo() == tipo && o.getEstado() != EstadoOrden.ENTREGADA).count();
    }

    @Override
    public Optional<String> ultimoCodigo() {
        return datos.stream().map(OrdenServicio::getCodigo).max(String::compareTo);
    }
}
