package com.tallerruta68.controller;

import com.tallerruta68.exception.PersistenciaException;
import com.tallerruta68.exception.ReglaNegocioException;
import com.tallerruta68.exception.ValidacionException;
import com.tallerruta68.model.Cliente;
import com.tallerruta68.repository.ClienteRepository;
import com.tallerruta68.util.Alertas;
import com.tallerruta68.util.Campos;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/** Vista secundaria para registrar un cliente nuevo desde el formulario de la orden. */
public class FormularioClienteController {

    private ClienteRepository clienteRepo;
    private Cliente clienteCreado;

    @FXML
    private TextField txtRut, txtNombre, txtTelefono;

    @FXML
    private Label lblError;

    @FXML
    public void initialize() {
        Campos.limitar(txtRut, 12);
        Campos.limitar(txtNombre, 60);
        Campos.soloDigitos(txtTelefono, 9);
    }

    public void configurar(ClienteRepository clienteRepo) {
        this.clienteRepo = clienteRepo;
    }

    /** Cliente registrado (null si el usuario canceló). */
    public Cliente getClienteCreado() {
        return clienteCreado;
    }

    @FXML
    private void guardar() {
        lblError.setText("");
        try {
            Cliente cliente = new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
            clienteRepo.registrar(cliente);
            clienteCreado = cliente;
            cerrar();
        } catch (ValidacionException | ReglaNegocioException e) {
            lblError.setText(e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error(e.getMessage());
        } catch (Exception e) {
            Alertas.errorInesperado(e);
        }
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtRut.getScene().getWindow()).close();
    }
}
