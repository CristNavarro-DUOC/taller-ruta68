package com.tallerruta68.model;

/** Tipos de orden de servicio que atiende el taller. */
public enum TipoServicio {
    MANTENCION("Mantención preventiva"),
    REPARACION("Reparación mecánica"),
    REVISION("Revisión eléctrica");

    private final String etiqueta;

    TipoServicio(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
