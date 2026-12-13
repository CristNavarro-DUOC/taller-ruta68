package com.tallerruta68.config;

import java.time.LocalDate;

/**
 * Parámetros del caso de negocio y de la variante sorteada a la pareja.
 * Los límites son los declarados en la ficha de propuesta (docs/FICHA_PROPUESTA.md).
 */
public final class Configuracion {

    private Configuracion() {
    }

    /**
     * Regla de negocio sorteada (CAMBIAR según lo que asigne el docente):
     * 1 = R1 avance de estado, 2 = R2 límite por cliente,
     * 3 = R3 capacidad por tipo, 4 = R4 descuento por cantidad.
     */
    public static final int REGLA_SORTEADA = 1;

    /** R2: máximo de órdenes por cliente. */
    public static final int MAX_ORDENES_POR_CLIENTE = 4;

    /** R3: capacidad máxima por tipo (sin contar las órdenes en el último estado). */
    public static final int MAX_MANTENCIONES = 8;
    public static final int MAX_REPARACIONES = 6;
    public static final int MAX_REVISIONES = 4;

    /** R4: con esta cantidad de órdenes (o más) se aplica el descuento. */
    public static final int ORDENES_PARA_DESCUENTO = 3;
    public static final double PORCENTAJE_DESCUENTO = 0.10;

    /** Rangos de validación del vehículo. */
    public static final int ANIO_MINIMO_VEHICULO = 1980;
    public static final int KILOMETRAJE_MAXIMO = 999_999;

    public static int anioActual() {
        return LocalDate.now().getYear();
    }
}
