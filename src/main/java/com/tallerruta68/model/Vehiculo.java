package com.tallerruta68.model;

import com.tallerruta68.config.Configuracion;
import com.tallerruta68.exception.ValidacionException;
import com.tallerruta68.util.Validador;

/** Vehículo que ingresa al taller. Se identifica por su patente y pertenece a un cliente. */
public class Vehiculo {

    private String patente;
    private String marca;
    private String modelo;
    private int anio;

    public Vehiculo(String patente, String marca, String modelo, int anio) throws ValidacionException {
        setPatente(patente);
        setMarca(marca);
        setModelo(modelo);
        setAnio(anio);
    }

    public String getPatente() {
        return patente;
    }

    public final void setPatente(String patente) throws ValidacionException {
        this.patente = Validador.patente(patente);
    }

    public String getMarca() {
        return marca;
    }

    public final void setMarca(String marca) throws ValidacionException {
        this.marca = Validador.textoObligatorio(marca, "Marca", 2, 30);
    }

    public String getModelo() {
        return modelo;
    }

    public final void setModelo(String modelo) throws ValidacionException {
        this.modelo = Validador.textoObligatorio(modelo, "Modelo", 1, 30);
    }

    public int getAnio() {
        return anio;
    }

    public final void setAnio(int anio) throws ValidacionException {
        this.anio = Validador.enteroEnRango(anio, "Año del vehículo",
                Configuracion.ANIO_MINIMO_VEHICULO, Configuracion.anioActual());
    }

    @Override
    public String toString() {
        return marca + " " + modelo + " " + anio + " (" + patente + ")";
    }
}
