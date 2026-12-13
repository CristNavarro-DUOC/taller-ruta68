package com.tallerruta68.util;

import com.tallerruta68.exception.ValidacionException;

import java.time.LocalDate;
import java.util.regex.Pattern;

/** Validaciones reutilizables. Cada método devuelve el dato limpio o lanza ValidacionException. */
public final class Validador {

    private static final Pattern NOMBRE = Pattern.compile("^\\p{L}[\\p{L} .'-]*$");
    private static final Pattern TELEFONO = Pattern.compile("^\\d{9}$");
    private static final Pattern PATENTE = Pattern.compile("^([A-Z]{4}\\d{2}|[A-Z]{2}\\d{4})$");
    private static final Pattern CODIGO_ORDEN = Pattern.compile("^OT-\\d{4}$");
    private static final Pattern RUT = Pattern.compile("^\\d{7,8}-?[0-9K]$");
    private static final Pattern ENTERO = Pattern.compile("^-?\\d{1,9}$");

    private Validador() {
    }

    private static String limpiar(String valor) {
        return valor == null ? "" : valor.trim().replaceAll("\\s+", " ");
    }

    /** Texto obligatorio con largo mínimo y máximo. */
    public static String textoObligatorio(String valor, String campo, int min, int max) throws ValidacionException {
        String v = limpiar(valor);
        if (v.isEmpty()) {
            throw new ValidacionException("El campo " + campo + " es obligatorio.");
        }
        if (v.length() < min) {
            throw new ValidacionException("El campo " + campo + " debe tener al menos " + min + " caracteres.");
        }
        if (v.length() > max) {
            throw new ValidacionException("El campo " + campo + " no puede superar los " + max + " caracteres.");
        }
        return v;
    }

    public static String nombrePersona(String valor) throws ValidacionException {
        String v = textoObligatorio(valor, "Nombre", 3, 60);
        if (!NOMBRE.matcher(v).matches()) {
            throw new ValidacionException("El campo Nombre solo puede contener letras, espacios, puntos, apóstrofes y guiones.");
        }
        return v;
    }

    /** Valida RUT chileno con dígito verificador y lo devuelve como 12345678-5. */
    public static String rut(String valor) throws ValidacionException {
        String limpio = valor == null ? "" : valor.replace(".", "").replace(" ", "").toUpperCase();
        if (limpio.isEmpty()) {
            throw new ValidacionException("El campo RUT es obligatorio.");
        }
        if (!RUT.matcher(limpio).matches()) {
            throw new ValidacionException("El RUT no tiene un formato válido (ejemplo: 12345678-5).");
        }
        limpio = limpio.replace("-", "");
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dv = limpio.charAt(limpio.length() - 1);
        if (calcularDv(cuerpo) != dv) {
            throw new ValidacionException("El RUT ingresado no es válido (el dígito verificador no coincide).");
        }
        return cuerpo + "-" + dv;
    }

    static char calcularDv(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return (char) ('0' + resto);
    }

    /** Teléfono de exactamente 9 dígitos. */
    public static String telefono(String valor) throws ValidacionException {
        String v = valor == null ? "" : valor.replaceAll("[\\s-]", "");
        if (v.isEmpty()) {
            throw new ValidacionException("El campo Teléfono es obligatorio.");
        }
        if (!TELEFONO.matcher(v).matches()) {
            throw new ValidacionException("El Teléfono debe tener exactamente 9 dígitos (ejemplo: 912345678).");
        }
        return v;
    }

    /** Patente chilena: ABCD12 (4 letras + 2 números) o AB1234 (2 letras + 4 números). */
    public static String patente(String valor) throws ValidacionException {
        String v = valor == null ? "" : valor.replaceAll("[\\s.-]", "").toUpperCase();
        if (v.isEmpty()) {
            throw new ValidacionException("El campo Patente es obligatorio.");
        }
        if (!PATENTE.matcher(v).matches()) {
            throw new ValidacionException("La Patente no es válida. Usa el formato ABCD12 o AB1234.");
        }
        return v;
    }

    /** Código de orden: OT- seguido de 4 dígitos (ejemplo: OT-0012). */
    public static String codigoOrden(String valor) throws ValidacionException {
        String v = valor == null ? "" : valor.trim().toUpperCase();
        if (v.isEmpty()) {
            throw new ValidacionException("El campo Código es obligatorio.");
        }
        if (!CODIGO_ORDEN.matcher(v).matches()) {
            throw new ValidacionException("El Código debe tener el formato OT-0000 (ejemplo: OT-0012).");
        }
        return v;
    }

    /** Convierte un texto a entero; falla con un mensaje claro si no es numérico. */
    public static int aEntero(String texto, String campo) throws ValidacionException {
        String v = texto == null ? "" : texto.trim();
        if (v.isEmpty()) {
            throw new ValidacionException("El campo " + campo + " es obligatorio.");
        }
        if (!ENTERO.matcher(v).matches()) {
            throw new ValidacionException("El campo " + campo + " debe ser un número entero (sin puntos ni decimales).");
        }
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException e) {
            throw new ValidacionException("El número ingresado en " + campo + " es demasiado grande.");
        }
    }

    /** Verifica que un entero esté dentro del rango permitido. */
    public static int enteroEnRango(int valor, String campo, int min, int max) throws ValidacionException {
        if (valor < min || valor > max) {
            throw new ValidacionException("El campo " + campo + " debe estar entre " + min + " y " + max + ".");
        }
        return valor;
    }

    /** Exige que se haya elegido una opción de una lista cerrada. Ejemplo: "el tipo de aceite". */
    public static <T> T opcionObligatoria(T valor, String descripcion) throws ValidacionException {
        if (valor == null) {
            throw new ValidacionException("Debes seleccionar " + descripcion + ".");
        }
        return valor;
    }

    /** Fecha obligatoria y no futura. */
    public static LocalDate fechaNoFutura(LocalDate fecha, String campo) throws ValidacionException {
        if (fecha == null) {
            throw new ValidacionException("Debes seleccionar la " + campo + ".");
        }
        if (fecha.isAfter(LocalDate.now())) {
            throw new ValidacionException("La " + campo + " no puede ser una fecha futura.");
        }
        return fecha;
    }
}
