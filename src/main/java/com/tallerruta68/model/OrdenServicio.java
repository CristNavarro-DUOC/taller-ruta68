package com.tallerruta68.model;

import com.tallerruta68.config.Configuracion;
import com.tallerruta68.exception.ValidacionException;
import com.tallerruta68.util.Validador;

import java.time.LocalDate;

/**
 * Orden de servicio del taller (elemento principal). Clase abstracta: cada tipo de
 * servicio hereda los datos comunes y calcula su propio costo (polimorfismo).
 */
public abstract class OrdenServicio {

    private final String codigo;
    private Cliente cliente;
    private Vehiculo vehiculo;
    private int kilometraje;
    private LocalDate fechaIngreso;
    private EstadoOrden estado;

    /** Orden nueva: se registra en el primer estado. */
    protected OrdenServicio(String codigo, Cliente cliente, Vehiculo vehiculo, int kilometraje,
                            LocalDate fechaIngreso) throws ValidacionException {
        this(codigo, cliente, vehiculo, kilometraje, fechaIngreso, EstadoOrden.primero());
    }

    /** Orden existente, con un estado dado. */
    protected OrdenServicio(String codigo, Cliente cliente, Vehiculo vehiculo, int kilometraje,
                            LocalDate fechaIngreso, EstadoOrden estado) throws ValidacionException {
        this.codigo = Validador.codigoOrden(codigo);
        setCliente(cliente);
        setVehiculo(vehiculo);
        setKilometraje(kilometraje);
        setFechaIngreso(fechaIngreso);
        setEstado(estado);
    }

    /** Tipo de servicio de esta orden. */
    public abstract TipoServicio getTipo();

    /** Costo estimado del servicio según la regla propia de cada tipo. */
    public abstract int calcularCosto();

    /** Resumen de los datos propios del tipo, para mostrar en pantalla. */
    public abstract String getDetalle();

    /** Sobrecarga: costo con un porcentaje de descuento (0.10 = 10 %). */
    public int calcularCosto(double descuento) {
        return (int) Math.round(calcularCosto() * (1 - descuento));
    }

    /** El código no se puede modificar una vez registrado (no existe setCodigo). */
    public String getCodigo() {
        return codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public final void setCliente(Cliente cliente) throws ValidacionException {
        this.cliente = Validador.opcionObligatoria(cliente, "un cliente");
    }

    public Vehiculo getVehiculo() {
        return vehiculo;
    }

    public final void setVehiculo(Vehiculo vehiculo) throws ValidacionException {
        this.vehiculo = Validador.opcionObligatoria(vehiculo, "los datos del vehículo");
    }

    public int getKilometraje() {
        return kilometraje;
    }

    public final void setKilometraje(int kilometraje) throws ValidacionException {
        this.kilometraje = Validador.enteroEnRango(kilometraje, "Kilometraje", 0, Configuracion.KILOMETRAJE_MAXIMO);
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public final void setFechaIngreso(LocalDate fechaIngreso) throws ValidacionException {
        this.fechaIngreso = Validador.fechaNoFutura(fechaIngreso, "fecha de ingreso");
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public final void setEstado(EstadoOrden estado) throws ValidacionException {
        this.estado = Validador.opcionObligatoria(estado, "un estado");
    }

    @Override
    public String toString() {
        return codigo + " - " + getTipo() + " - " + vehiculo.getPatente();
    }
}
