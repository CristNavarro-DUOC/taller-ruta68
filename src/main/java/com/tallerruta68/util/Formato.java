package com.tallerruta68.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formatos de pesos chilenos y fechas para mostrar en pantalla. */
public final class Formato {

    private static final NumberFormat NUMERO = NumberFormat.getIntegerInstance(Locale.of("es", "CL"));
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private Formato() {
    }

    public static String clp(int monto) {
        return "$" + NUMERO.format(monto);
    }

    public static String fecha(LocalDate fecha) {
        return fecha == null ? "" : FECHA.format(fecha);
    }
}
