package com.tallerruta68.model;

import com.tallerruta68.exception.ValidacionException;
import com.tallerruta68.util.Validador;

import java.time.LocalDate;

/** Reparación mecánica de un sistema del vehículo. */
public class ReparacionMecanica extends OrdenServicio implements Garantizable {

    public static final int VALOR_HORA = 20_000;
    public static final int DIAS_GARANTIA = 90;

    private int horasTrabajo;
    private SistemaVehiculo sistemaAfectado;

    public ReparacionMecanica(String codigo, Cliente cliente, Vehiculo vehiculo, int kilometraje, LocalDate fechaIngreso,
                              int horasTrabajo, SistemaVehiculo sistemaAfectado) throws ValidacionException {
        super(codigo, cliente, vehiculo, kilometraje, fechaIngreso);
        setHorasTrabajo(horasTrabajo);
        setSistemaAfectado(sistemaAfectado);
    }

    public ReparacionMecanica(String codigo, Cliente cliente, Vehiculo vehiculo, int kilometraje, LocalDate fechaIngreso,
                              EstadoOrden estado, int horasTrabajo, SistemaVehiculo sistemaAfectado) throws ValidacionException {
        super(codigo, cliente, vehiculo, kilometraje, fechaIngreso, estado);
        setHorasTrabajo(horasTrabajo);
        setSistemaAfectado(sistemaAfectado);
    }

    public int getHorasTrabajo() {
        return horasTrabajo;
    }

    public final void setHorasTrabajo(int horasTrabajo) throws ValidacionException {
        this.horasTrabajo = Validador.enteroEnRango(horasTrabajo, "Horas de trabajo", 1, 40);
    }

    public SistemaVehiculo getSistemaAfectado() {
        return sistemaAfectado;
    }

    public final void setSistemaAfectado(SistemaVehiculo sistemaAfectado) throws ValidacionException {
        this.sistemaAfectado = Validador.opcionObligatoria(sistemaAfectado, "el sistema afectado");
    }

    @Override
    public TipoServicio getTipo() {
        return TipoServicio.REPARACION;
    }

    @Override
    public int calcularCosto() {
        return horasTrabajo * VALOR_HORA + sistemaAfectado.getRecargo();
    }

    @Override
    public String getDetalle() {
        return sistemaAfectado + ", " + horasTrabajo + " hora(s)";
    }

    @Override
    public int getDiasGarantia() {
        return DIAS_GARANTIA;
    }
}
