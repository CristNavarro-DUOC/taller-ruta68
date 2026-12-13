package com.tallerruta68.exception;

import java.sql.SQLException;

/** Error de acceso a la base de datos, con un mensaje claro para el usuario. */
public class PersistenciaException extends Exception {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    /** Traduce un SQLException a un mensaje comprensible. */
    public static PersistenciaException desde(SQLException e, String accion) {
        int codigo = e.getErrorCode();
        String estado = e.getSQLState();
        String detalle;
        if (codigo == 1062) {
            detalle = "Ya existe un registro con ese dato único (código, patente o RUT repetido).";
        } else if (codigo == 1451) {
            detalle = "El registro está siendo usado por otros datos relacionados.";
        } else if (codigo == 1452) {
            detalle = "El dato relacionado seleccionado ya no existe.";
        } else if (codigo == 1045) {
            detalle = "Usuario o contraseña de MySQL incorrectos (revisa ConexionBD.java o las variables DB_USER / DB_PASSWORD).";
        } else if (codigo == 1049) {
            detalle = "La base de datos 'taller_ruta68' no existe. Ejecuta primero sql/taller_ruta68.sql en MySQL Workbench.";
        } else if (codigo == 1146) {
            detalle = "Falta una tabla. Ejecuta de nuevo sql/taller_ruta68.sql en MySQL Workbench.";
        } else if (codigo == 3819 || codigo == 4025) {
            detalle = "Los datos no cumplen las reglas de la base de datos (rangos u opciones permitidas).";
        } else if (codigo == 1406) {
            detalle = "Uno de los textos es demasiado largo.";
        } else if (estado != null && estado.startsWith("08")) {
            detalle = "No se pudo conectar con MySQL. Verifica que el servidor esté encendido en localhost:3306.";
        } else {
            detalle = "Error de base de datos: " + e.getMessage();
        }
        return new PersistenciaException("No se pudo " + accion + ".\n" + detalle, e);
    }
}
