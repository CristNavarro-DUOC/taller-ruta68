package com.tallerruta68;

import com.tallerruta68.controller.PrincipalController;
import com.tallerruta68.dao.jdbc.ClienteDAOJdbc;
import com.tallerruta68.dao.jdbc.OrdenServicioDAOJdbc;
import com.tallerruta68.repository.ClienteRepository;
import com.tallerruta68.repository.OrdenServicioRepository;
import com.tallerruta68.util.Alertas;
import com.tallerruta68.util.Recursos;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/** Punto de entrada: arma los repositorios (inyectando los DAO JDBC) y abre la vista principal. */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        try {
            OrdenServicioRepository ordenRepo = new OrdenServicioRepository(new OrdenServicioDAOJdbc());
            ClienteRepository clienteRepo = new ClienteRepository(new ClienteDAOJdbc());

            FXMLLoader loader = new FXMLLoader(Recursos.fxml("principal-view.fxml"));
            Parent raiz = loader.load();
            PrincipalController controlador = loader.getController();
            controlador.configurar(ordenRepo, clienteRepo);

            Scene escena = new Scene(raiz, 1100, 700);
            escena.getStylesheets().add(Recursos.css());

            stage.setTitle("Taller Mecánico Ruta 68 - Órdenes de servicio");
            stage.getIcons().add(Recursos.logo());
            stage.setMinWidth(900);
            stage.setMinHeight(600);
            stage.setScene(escena);
            stage.show();

            // La carga va después de mostrar la ventana para que un error de conexión se vea sobre ella
            Platform.runLater(controlador::cargarDatos);
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            Alertas.error("No se pudo iniciar la aplicación: " + e.getMessage());
            Platform.exit();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
