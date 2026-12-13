package com.tallerruta68.model;

import com.tallerruta68.exception.ValidacionException;
import com.tallerruta68.util.Validador;

import java.util.Objects;

/** Cliente del taller (entidad relacionada). Un cliente puede tener muchas órdenes de servicio. */
public class Cliente {

    private int id;
    private String rut;
    private String nombre;
    private String telefono;

    /** Cliente nuevo (aún sin identificador de base de datos). */
    public Cliente(String rut, String nombre, String telefono) throws ValidacionException {
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    /** Cliente existente, leído desde la base de datos. */
    public Cliente(int id, String rut, String nombre, String telefono) throws ValidacionException {
        this(rut, nombre, telefono);
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public final void setRut(String rut) throws ValidacionException {
        this.rut = Validador.rut(rut);
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) throws ValidacionException {
        this.nombre = Validador.nombrePersona(nombre);
    }

    public String getTelefono() {
        return telefono;
    }

    public final void setTelefono(String telefono) throws ValidacionException {
        this.telefono = Validador.telefono(telefono);
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Cliente)) {
            return false;
        }
        return rut.equals(((Cliente) otro).rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
