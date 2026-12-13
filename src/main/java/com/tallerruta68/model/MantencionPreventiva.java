package com.tallerruta68.model;

import com.tallerruta68.exception.ValidacionException;
import com.tallerruta68.util.Validador;

import java.time.LocalDate;

/** Mantención preventiva: cambio de aceite y filtros. */
public class MantencionPreventiva extends OrdenServicio implements Garantizable {

    public static final int COSTO_BASE = 35_000;
    public static final int COSTO_POR_FILTRO = 6_000;
    public static final int DIAS_GARANTIA = 30;

    private TipoAceite tipoAceite;
    private int cantidadFiltros;

    public MantencionPreventiva(String codigo, Cliente cliente, Vehiculo vehiculo, int kilometraje, LocalDate fechaIngreso,
                                TipoAceite tipoAceite, int cantidadFiltros) throws ValidacionException {
        super(codigo, cliente, vehiculo, kilometraje, fechaIngreso);
        setTipoAceite(tipoAceite);
        setCantidadFiltros(cantidadFiltros);
    }

    public MantencionPreventiva(String codigo, Cliente cliente, Vehiculo vehiculo, int kilometraje, LocalDate fechaIngreso,
                                EstadoOrden estado, TipoAceite tipoAceite, int cantidadFiltros) throws ValidacionException {
        super(codigo, cliente, vehiculo, kilometraje, fechaIngreso, estado);
        setTipoAceite(tipoAceite);
        setCantidadFiltros(cantidadFiltros);
    }

    public TipoAceite getTipoAceite() {
        return tipoAceite;
    }

    public final void setTipoAceite(TipoAceite tipoAceite) throws ValidacionException {
        this.tipoAceite = Validador.opcionObligatoria(tipoAceite, "el tipo de aceite");
    }

    public int getCantidadFiltros() {
        return cantidadFiltros;
    }

    public final void setCantidadFiltros(int cantidadFiltros) throws ValidacionException {
        this.cantidadFiltros = Validador.enteroEnRango(cantidadFiltros, "Cantidad de filtros", 1, 4);
    }

    @Override
    public TipoServicio getTipo() {
        return TipoServicio.MANTENCION;
    }

    @Override
    public int calcularCosto() {
        return COSTO_BASE + COSTO_POR_FILTRO * cantidadFiltros + tipoAceite.getRecargo();
    }

    @Override
    public String getDetalle() {
        return "Aceite " + tipoAceite.toString().toLowerCase() + ", " + cantidadFiltros + " filtro(s)";
    }

    @Override
    public int getDiasGarantia() {
        return DIAS_GARANTIA;
    }
}
