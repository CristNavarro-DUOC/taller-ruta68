package com.tallerruta68.exception;

/** Se lanza cuando una operación incumple una regla de negocio del taller. */
public class ReglaNegocioException extends Exception {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
