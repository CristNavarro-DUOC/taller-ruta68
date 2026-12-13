package com.tallerruta68.model;

import com.tallerruta68.exception.ValidacionException;
import com.tallerruta68.util.Validador;

import java.time.LocalDate;

/** Revisión del sistema eléctrico (no ofrece garantía: no implementa Garantizable). */
public class RevisionElectrica extends OrdenServicio {

    public static final int COSTO_BASE = 18_000;
    public static final int COSTO_POR_PUNTO = 7_000;

    private int puntosRevision;
    private NivelComplejidad nivelComplejidad;

    public RevisionElectrica(String codigo, Cliente cliente, Vehiculo vehiculo, int kilometraje, LocalDate fechaIngreso,
                             int puntosRevision, NivelComplejidad nivelComplejidad) throws ValidacionException {
        super(codigo, cliente, vehiculo, kilometraje, fechaIngreso);
        setPuntosRevision(puntosRevision);
        setNivelComplejidad(nivelComplejidad);
    }

    public RevisionElectrica(String codigo, Cliente cliente, Vehiculo vehiculo, int kilometraje, LocalDate fechaIngreso,
                             EstadoOrden estado, int puntosRevision, NivelComplejidad nivelComplejidad) throws ValidacionException {
        super(codigo, cliente, vehiculo, kilometraje, fechaIngreso, estado);
        setPuntosRevision(puntosRevision);
        setNivelComplejidad(nivelComplejidad);
    }

    public int getPuntosRevision() {
        return puntosRevision;
    }

    public final void setPuntosRevision(int puntosRevision) throws ValidacionException {
        this.puntosRevision = Validador.enteroEnRango(puntosRevision, "Puntos de revisión", 1, 20);
    }

    public NivelComplejidad getNivelComplejidad() {
        return nivelComplejidad;
    }

    public final void setNivelComplejidad(NivelComplejidad nivelComplejidad) throws ValidacionException {
        this.nivelComplejidad = Validador.opcionObligatoria(nivelComplejidad, "el nivel de complejidad");
    }

    @Override
    public TipoServicio getTipo() {
        return TipoServicio.REVISION;
    }

    @Override
    public int calcularCosto() {
        return COSTO_BASE + COSTO_POR_PUNTO * puntosRevision + nivelComplejidad.getRecargo();
    }

    @Override
    public String getDetalle() {
        return puntosRevision + " punto(s), nivel " + nivelComplejidad.toString().toLowerCase();
    }
}
