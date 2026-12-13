package com.tallerruta68;

import com.tallerruta68.exception.ValidacionException;
import com.tallerruta68.model.Cliente;
import com.tallerruta68.model.Garantizable;
import com.tallerruta68.model.MantencionPreventiva;
import com.tallerruta68.model.NivelComplejidad;
import com.tallerruta68.model.OrdenServicio;
import com.tallerruta68.model.ReparacionMecanica;
import com.tallerruta68.model.RevisionElectrica;
import com.tallerruta68.model.SistemaVehiculo;
import com.tallerruta68.model.TipoAceite;
import com.tallerruta68.model.Vehiculo;
import com.tallerruta68.util.Validador;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas del modelo: herencia, polimorfismo, interfaz y validaciones. */
class ModeloTest {

    static Cliente cliente() throws ValidacionException {
        return new Cliente(1, "12345678-5", "Juan Pérez", "912345678");
    }

    static Vehiculo vehiculo() throws ValidacionException {
        return new Vehiculo("KLRT45", "Toyota", "Yaris", 2018);
    }

    @Test
    void costoPolimorficoPorTipo() throws Exception {
        LocalDate hoy = LocalDate.now();
        OrdenServicio m = new MantencionPreventiva("OT-0001", cliente(), vehiculo(), 45000, hoy, TipoAceite.SINTETICO, 2);
        OrdenServicio r = new ReparacionMecanica("OT-0002", cliente(), vehiculo(), 45000, hoy, 3, SistemaVehiculo.FRENOS);
        OrdenServicio e = new RevisionElectrica("OT-0003", cliente(), vehiculo(), 45000, hoy, 5, NivelComplejidad.INTERMEDIO);
        assertEquals(35_000 + 2 * 6_000 + 25_000, m.calcularCosto());
        assertEquals(3 * 20_000 + 15_000, r.calcularCosto());
        assertEquals(18_000 + 5 * 7_000 + 10_000, e.calcularCosto());
        assertEquals(72_000 * 9 / 10, m.calcularCosto(0.10));
    }

    @Test
    void soloMantencionYReparacionTienenGarantia() throws Exception {
        LocalDate hoy = LocalDate.now();
        OrdenServicio m = new MantencionPreventiva("OT-0001", cliente(), vehiculo(), 0, hoy, TipoAceite.MINERAL, 1);
        OrdenServicio e = new RevisionElectrica("OT-0003", cliente(), vehiculo(), 0, hoy, 1, NivelComplejidad.BASICO);
        assertTrue(m instanceof Garantizable);
        assertFalse(e instanceof Garantizable);
        assertEquals(30, ((Garantizable) m).getDiasGarantia());
    }

    @Test
    void rechazaDatosInvalidos() throws Exception {
        LocalDate hoy = LocalDate.now();
        assertThrows(ValidacionException.class, () ->
                new MantencionPreventiva("OT-1", cliente(), vehiculo(), 0, hoy, TipoAceite.MINERAL, 1));
        assertThrows(ValidacionException.class, () ->
                new MantencionPreventiva("OT-0001", cliente(), vehiculo(), 0, hoy, TipoAceite.MINERAL, 9));
        assertThrows(ValidacionException.class, () ->
                new ReparacionMecanica("OT-0001", cliente(), vehiculo(), -5, hoy, 2, SistemaVehiculo.MOTOR));
        assertThrows(ValidacionException.class, () ->
                new ReparacionMecanica("OT-0001", cliente(), vehiculo(), 0, hoy.plusDays(1), 2, SistemaVehiculo.MOTOR));
        assertThrows(ValidacionException.class, () -> new Vehiculo("ABC", "Kia", "Rio", 2020));
        assertThrows(ValidacionException.class, () -> new Vehiculo("KLRT45", "Kia", "Rio", 1970));
    }

    @Test
    void validaRutYTelefono() throws Exception {
        assertEquals("12345678-5", Validador.rut("12.345.678-5"));
        assertThrows(ValidacionException.class, () -> Validador.rut("12345678-4"));
        assertThrows(ValidacionException.class, () -> Validador.telefono("12345"));
        assertEquals("KLRT45", Validador.patente("klrt-45"));
        assertEquals("AB1234", Validador.patente("ab 1234"));
    }
}
