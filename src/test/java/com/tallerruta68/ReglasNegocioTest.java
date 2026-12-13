package com.tallerruta68;

import com.tallerruta68.config.Configuracion;
import com.tallerruta68.exception.ReglaNegocioException;
import com.tallerruta68.model.Cliente;
import com.tallerruta68.model.EstadoOrden;
import com.tallerruta68.model.OrdenServicio;
import com.tallerruta68.model.ReparacionMecanica;
import com.tallerruta68.model.RevisionElectrica;
import com.tallerruta68.model.NivelComplejidad;
import com.tallerruta68.model.SistemaVehiculo;
import com.tallerruta68.model.Vehiculo;
import com.tallerruta68.repository.OrdenServicioRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de las cuatro reglas de negocio (R1 a R4) del Repository. */
class ReglasNegocioTest {

    private final Cliente cliente = clienteFijo();

    private static Cliente clienteFijo() {
        try {
            return new Cliente(1, "12345678-5", "Juan Pérez", "912345678");
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private OrdenServicio orden(int n, EstadoOrden estado) throws Exception {
        return new ReparacionMecanica(String.format("OT-%04d", n), cliente, new Vehiculo("KLRT45", "Toyota", "Yaris", 2018),
                1000, LocalDate.now(), estado, 2, SistemaVehiculo.MOTOR);
    }

    @Test
    void ordenNuevaDebeIniciarEnPrimerEstado() throws Exception {
        OrdenServicioRepository repo = new OrdenServicioRepository(new OrdenServicioDAOMemoria(), 1);
        assertThrows(ReglaNegocioException.class, () -> repo.registrar(orden(1, EstadoOrden.LISTA)));
        repo.registrar(orden(1, EstadoOrden.INGRESADA));
        assertThrows(ReglaNegocioException.class, () -> repo.registrar(orden(1, EstadoOrden.INGRESADA)),
                "no admite código repetido");
    }

    @Test
    void r1_estadoSoloAvanzaAlSiguienteYUltimoNoSeEditaNiElimina() throws Exception {
        OrdenServicioDAOMemoria dao = new OrdenServicioDAOMemoria();
        OrdenServicioRepository repo = new OrdenServicioRepository(dao, 1);
        repo.registrar(orden(1, EstadoOrden.INGRESADA));

        assertThrows(ReglaNegocioException.class, () -> repo.actualizar(orden(1, EstadoOrden.LISTA)));
        repo.actualizar(orden(1, EstadoOrden.EN_REPARACION));
        repo.avanzarEstado(orden(1, EstadoOrden.EN_REPARACION));
        repo.avanzarEstado(orden(1, EstadoOrden.LISTA));
        assertEquals(EstadoOrden.ENTREGADA, dao.buscarPorId("OT-0001").get().getEstado());

        assertThrows(ReglaNegocioException.class, () -> repo.avanzarEstado(orden(1, EstadoOrden.ENTREGADA)));
        assertThrows(ReglaNegocioException.class, () -> repo.actualizar(orden(1, EstadoOrden.ENTREGADA)));
        assertThrows(ReglaNegocioException.class, () -> repo.eliminar(orden(1, EstadoOrden.ENTREGADA)));
        assertFalse(repo.puedeEditarse(dao.buscarPorId("OT-0001").get()));
    }

    @Test
    void r2_limitePorCliente() throws Exception {
        OrdenServicioRepository repo = new OrdenServicioRepository(new OrdenServicioDAOMemoria(), 2);
        for (int i = 1; i <= Configuracion.MAX_ORDENES_POR_CLIENTE; i++) {
            repo.registrar(orden(i, EstadoOrden.INGRESADA));
        }
        assertThrows(ReglaNegocioException.class,
                () -> repo.registrar(orden(Configuracion.MAX_ORDENES_POR_CLIENTE + 1, EstadoOrden.INGRESADA)));
    }

    @Test
    void r3_capacidadPorTipoNoCuentaEntregadas() throws Exception {
        OrdenServicioDAOMemoria dao = new OrdenServicioDAOMemoria();
        OrdenServicioRepository repo = new OrdenServicioRepository(dao, 3);
        for (int i = 1; i <= Configuracion.MAX_REVISIONES; i++) {
            repo.registrar(new RevisionElectrica(String.format("OT-%04d", i), cliente,
                    new Vehiculo("KLRT45", "Toyota", "Yaris", 2018), 0, LocalDate.now(), 1, NivelComplejidad.BASICO));
        }
        OrdenServicio extra = new RevisionElectrica("OT-0099", cliente, new Vehiculo("KLRT45", "Toyota", "Yaris", 2018),
                0, LocalDate.now(), 1, NivelComplejidad.BASICO);
        assertThrows(ReglaNegocioException.class, () -> repo.registrar(extra));

        // al entregar una, vuelve a haber capacidad
        OrdenServicio primera = dao.buscarPorId("OT-0001").get();
        primera.setEstado(EstadoOrden.ENTREGADA);
        dao.actualizar(primera);
        repo.registrar(extra);
        assertEquals(Configuracion.MAX_REVISIONES + 1, dao.datos.size());
    }

    @Test
    void r4_descuentoConTresOMasOrdenes() throws Exception {
        OrdenServicioDAOMemoria dao = new OrdenServicioDAOMemoria();
        OrdenServicioRepository repo = new OrdenServicioRepository(dao, 4);
        repo.registrar(orden(1, EstadoOrden.INGRESADA));
        repo.registrar(orden(2, EstadoOrden.INGRESADA));
        repo.listar();
        int sinDescuento = repo.calcularValor(dao.buscarPorId("OT-0001").get());
        assertEquals(2 * 20_000 + 40_000, sinDescuento);

        repo.registrar(orden(3, EstadoOrden.INGRESADA));
        repo.listar();
        assertEquals(sinDescuento * 9 / 10, repo.calcularValor(dao.buscarPorId("OT-0001").get()));
        assertTrue(repo.descuentoPara(cliente) > 0);
    }

    @Test
    void sugiereSiguienteCodigo() throws Exception {
        OrdenServicioRepository repo = new OrdenServicioRepository(new OrdenServicioDAOMemoria(), 1);
        assertEquals("OT-0001", repo.sugerirCodigo());
        repo.registrar(orden(7, EstadoOrden.INGRESADA));
        assertEquals("OT-0008", repo.sugerirCodigo());
    }
}
