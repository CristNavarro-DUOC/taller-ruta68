package com.tallerruta68.model;

/** Contrato común de los servicios que ofrecen garantía (mantención y reparación). */
public interface Garantizable {

    /** Días de garantía que entrega el taller por el servicio. */
    int getDiasGarantia();

    default String describirGarantia() {
        return getDiasGarantia() + " días de garantía";
    }
}
