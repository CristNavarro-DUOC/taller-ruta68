package com.tallerruta68.util;

import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;

import java.util.function.UnaryOperator;

/** Restricciones al escribir en los campos de texto. */
public final class Campos {

    private Campos() {
    }

    /** Solo permite dígitos, con un máximo de caracteres. */
    public static void soloDigitos(TextInputControl campo, int max) {
        UnaryOperator<TextFormatter.Change> filtro =
                c -> c.getControlNewText().matches("\\d{0," + max + "}") ? c : null;
        campo.setTextFormatter(new TextFormatter<>(filtro));
    }

    /** Limita la cantidad de caracteres. */
    public static void limitar(TextInputControl campo, int max) {
        UnaryOperator<TextFormatter.Change> filtro =
                c -> c.getControlNewText().length() <= max ? c : null;
        campo.setTextFormatter(new TextFormatter<>(filtro));
    }

    /** Convierte a mayúsculas mientras se escribe y limita los caracteres. */
    public static void mayusculas(TextInputControl campo, int max) {
        UnaryOperator<TextFormatter.Change> filtro = c -> {
            c.setText(c.getText().toUpperCase());
            return c.getControlNewText().length() <= max ? c : null;
        };
        campo.setTextFormatter(new TextFormatter<>(filtro));
    }
}
