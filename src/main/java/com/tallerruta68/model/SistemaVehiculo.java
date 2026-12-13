package com.tallerruta68.model;

/** Sistema del vehículo que se repara, con su recargo por complejidad. */
public enum SistemaVehiculo {
    MOTOR("Motor", 40_000),
    FRENOS("Frenos", 15_000),
    SUSPENSION("Suspensión", 20_000),
    TRANSMISION("Transmisión", 55_000);

    private final String etiqueta;
    private final int recargo;

    SistemaVehiculo(String etiqueta, int recargo) {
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
