package com.tallerruta68.exception;

/** Se lanza cuando un dato ingresado no cumple el formato, rango u opciones permitidas. */
public class ValidacionException extends Exception {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
