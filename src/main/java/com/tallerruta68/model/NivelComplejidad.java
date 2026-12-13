package com.tallerruta68.model;

/** Complejidad de una revisión eléctrica, con su recargo. */
public enum NivelComplejidad {
    BASICO("Básico", 0),
    INTERMEDIO("Intermedio", 10_000),
    AVANZADO("Avanzado", 25_000);

    private final String etiqueta;
    private final int recargo;

    NivelComplejidad(String etiqueta, int recargo) {
        this.etiqueta = etiqueta;
        this.recargo = recargo;
    }

    public int getRecargo() {
        return recargo;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
