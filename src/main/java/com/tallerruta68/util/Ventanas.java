package com.tallerruta68.util;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/** Crea las ventanas secundarias (modales) con el estilo de la aplicación. */
public final class Ventanas {

    private Ventanas() {
    }

    public static Stage crearModal(Parent raiz, String titulo, Window propietaria) {
        Stage ventana = new Stage();
        ventana.initOwner(propietaria);
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.setTitle(titulo);
        ventana.setResizable(false);
        ventana.getIcons().add(Recursos.logo());
        Scene escena = new Scene(raiz);
        escena.getStylesheets().add(Recursos.css());
        ventana.setScene(escena);
        return ventana;
    }
}
