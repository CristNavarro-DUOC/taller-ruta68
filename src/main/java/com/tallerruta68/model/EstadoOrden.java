package com.tallerruta68.model;

/** Estados de una orden de servicio, en el orden en que avanza el trabajo. */
public enum EstadoOrden {
    INGRESADA("Ingresada"),
    EN_REPARACION("En reparación"),
    LISTA("Lista para retiro"),
    ENTREGADA("Entregada");

    private final String etiqueta;

    EstadoOrden(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** Estado inicial: todas las órdenes se registran en este estado. */
    public static EstadoOrden primero() {
        return values()[0];
    }

    public boolean esUltimo() {
        return this == values()[values().length - 1];
    }

    /** Siguiente estado en el orden definido. Si ya es el último, devuelve el mismo. */
    public EstadoOrden siguiente() {
        return esUltimo() ? this : values()[ordinal() + 1];
    }

    /** Nombre de la clase CSS para pintar las filas de la tabla (requisito I2). */
    public String claseCss() {
        return "fila-" + name().toLowerCase().replace('_', '-');
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
