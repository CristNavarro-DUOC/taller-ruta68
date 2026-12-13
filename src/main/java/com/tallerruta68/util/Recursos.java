package com.tallerruta68.util;

import javafx.scene.image.Image;

import java.net.URL;

/** Acceso a los recursos de la aplicación (vistas FXML, hoja de estilos e imágenes). */
public final class Recursos {

    private static final String BASE = "/com/tallerruta68/";

    private Recursos() {
    }

    public static URL fxml(String nombre) {
        return Recursos.class.getResource(BASE + "view/" + nombre);
    }

    public static String css() {
        return Recursos.class.getResource(BASE + "css/estilos.css").toExternalForm();
    }

    public static Image logo() {
        return new Image(Recursos.class.getResourceAsStream(BASE + "img/logo.png"));
    }
}
