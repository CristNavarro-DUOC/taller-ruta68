package com.tallerruta68.model;

/** Tipo de aceite de una mantención, con su recargo sobre el costo base. */
public enum TipoAceite {
    MINERAL("Mineral", 0),
    SEMISINTETICO("Semisintético", 12_000),
    SINTETICO("Sintético", 25_000);

    private final String etiqueta;
    private final int recargo;

    TipoAceite(String etiqueta, int recargo) {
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
