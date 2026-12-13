package com.tallerruta68.controller;

import com.tallerruta68.config.Configuracion;
import com.tallerruta68.exception.PersistenciaException;
import com.tallerruta68.exception.ReglaNegocioException;
import com.tallerruta68.exception.ValidacionException;
import com.tallerruta68.model.Cliente;
import com.tallerruta68.model.EstadoOrden;
import com.tallerruta68.model.MantencionPreventiva;
import com.tallerruta68.model.NivelComplejidad;
import com.tallerruta68.model.OrdenServicio;
import com.tallerruta68.model.ReparacionMecanica;
import com.tallerruta68.model.RevisionElectrica;
import com.tallerruta68.model.SistemaVehiculo;
import com.tallerruta68.model.TipoAceite;
import com.tallerruta68.model.TipoServicio;
import com.tallerruta68.model.Vehiculo;
import com.tallerruta68.repository.ClienteRepository;
import com.tallerruta68.repository.OrdenServicioRepository;
import com.tallerruta68.util.Alertas;
import com.tallerruta68.util.Campos;
import com.tallerruta68.util.Recursos;
import com.tallerruta68.util.Validador;
import com.tallerruta68.util.Ventanas;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;

/** Vista secundaria: formulario para registrar o editar una orden de servicio. */
public class FormularioOrdenController {

    private OrdenServicioRepository ordenRepo;
    private ClienteRepository clienteRepo;
    private OrdenServicio existente;
    private boolean guardado;

    @FXML
    private Label lblTitulo, lblError;

    @FXML
    private ComboBox<TipoServicio> cmbTipo;

    @FXML
    private ComboBox<Cliente> cmbCliente;

    @FXML
    private ComboBox<EstadoOrden> cmbEstado;

    @FXML
    private ComboBox<TipoAceite> cmbAceite;

    @FXML
    private ComboBox<SistemaVehiculo> cmbSistema;

    @FXML
    private ComboBox<NivelComplejidad> cmbNivel;

    @FXML
    private TextField txtCodigo, txtPatente, txtMarca, txtModelo, txtAnio, txtKilometraje;

    @FXML
    private TextField txtFiltros, txtHoras, txtPuntos;

    @FXML
    private DatePicker dpFecha;

    @FXML
    private GridPane gpMantencion, gpReparacion, gpRevision;

    @FXML
    public void initialize() {
        cmbTipo.getItems().setAll(TipoServicio.values());
        cmbEstado.getItems().setAll(EstadoOrden.values());
        cmbAceite.getItems().setAll(TipoAceite.values());
        cmbSistema.getItems().setAll(SistemaVehiculo.values());
        cmbNivel.getItems().setAll(NivelComplejidad.values());

        // RF6: al elegir el tipo solo quedan habilitados los datos propios de ese tipo
        gpMantencion.disableProperty().bind(cmbTipo.valueProperty().isNotEqualTo(TipoServicio.MANTENCION));
        gpReparacion.disableProperty().bind(cmbTipo.valueProperty().isNotEqualTo(TipoServicio.REPARACION));
        gpRevision.disableProperty().bind(cmbTipo.valueProperty().isNotEqualTo(TipoServicio.REVISION));

        Campos.mayusculas(txtCodigo, 7);
        Campos.mayusculas(txtPatente, 8);
        Campos.limitar(txtMarca, 30);
        Campos.limitar(txtModelo, 30);
        Campos.soloDigitos(txtAnio, 4);
        Campos.soloDigitos(txtKilometraje, 6);
        Campos.soloDigitos(txtFiltros, 1);
        Campos.soloDigitos(txtHoras, 2);
        Campos.soloDigitos(txtPuntos, 2);
    }

    /**
     * Prepara el formulario.
     *
     * @param existente orden a editar, o null para registrar una nueva
     */
    public void configurar(OrdenServicioRepository ordenRepo, ClienteRepository clienteRepo, OrdenServicio existente) {
        this.ordenRepo = ordenRepo;
        this.clienteRepo = clienteRepo;
        this.existente = existente;
        try {
            cmbCliente.getItems().setAll(clienteRepo.listar());
            if (existente == null) {
                prepararNueva();
            } else {
                prepararEdicion(existente);
            }
        } catch (PersistenciaException e) {
            Alertas.error(e.getMessage());
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void prepararNueva() throws PersistenciaException {
        lblTitulo.setText("Nueva orden de servicio");
        txtCodigo.setText(ordenRepo.sugerirCodigo());
        dpFecha.setValue(LocalDate.now());
        cmbEstado.setValue(EstadoOrden.primero());
        cmbEstado.setDisable(true);
    }

    private void prepararEdicion(OrdenServicio orden) {
        lblTitulo.setText("Editar orden " + orden.getCodigo());
        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setDisable(true);          // RF4: el identificador no es editable
        cmbTipo.setValue(orden.getTipo());
        cmbTipo.setDisable(true);
        // el cliente se selecciona comparando por RUT (equals de Cliente)
        for (Cliente c : cmbCliente.getItems()) {
            if (c.equals(orden.getCliente())) {
                cmbCliente.setValue(c);
            }
        }

        Vehiculo v = orden.getVehiculo();
        txtPatente.setText(v.getPatente());
        txtMarca.setText(v.getMarca());
        txtModelo.setText(v.getModelo());
        txtAnio.setText(String.valueOf(v.getAnio()));
        txtKilometraje.setText(String.valueOf(orden.getKilometraje()));
        dpFecha.setValue(orden.getFechaIngreso());

        if (Configuracion.REGLA_SORTEADA == 1) {
            // R1: solo se puede mantener el estado o pasar al siguiente
            if (orden.getEstado().esUltimo()) {
                cmbEstado.getItems().setAll(orden.getEstado());
            } else {
                cmbEstado.getItems().setAll(orden.getEstado(), orden.getEstado().siguiente());
            }
        }
        cmbEstado.setValue(orden.getEstado());

        if (orden instanceof MantencionPreventiva m) {
            cmbAceite.setValue(m.getTipoAceite());
            txtFiltros.setText(String.valueOf(m.getCantidadFiltros()));
        } else if (orden instanceof ReparacionMecanica r) {
            txtHoras.setText(String.valueOf(r.getHorasTrabajo()));
            cmbSistema.setValue(r.getSistemaAfectado());
        } else if (orden instanceof RevisionElectrica rev) {
            txtPuntos.setText(String.valueOf(rev.getPuntosRevision()));
            cmbNivel.setValue(rev.getNivelComplejidad());
        }
    }

    @FXML
    private void guardar() {
        lblError.setText("");
        try {
            OrdenServicio orden = construirOrden();
            if (existente == null) {
                ordenRepo.registrar(orden);
            } else {
                ordenRepo.actualizar(orden);
            }
            guardado = true;
            cerrar();
        } catch (ValidacionException | ReglaNegocioException e) {
            lblError.setText(e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error(e.getMessage());
        } catch (Exception e) {
            Alertas.errorInesperado(e);
        }
    }

    /** Lee el formulario y crea el objeto del tipo elegido (valida cada dato al construirlo). */
    private OrdenServicio construirOrden() throws ValidacionException {
        TipoServicio tipo = Validador.opcionObligatoria(cmbTipo.getValue(), "el tipo de servicio");
        String codigo = txtCodigo.getText();
        Cliente cliente = Validador.opcionObligatoria(cmbCliente.getValue(), "un cliente");
        Vehiculo vehiculo = new Vehiculo(
                txtPatente.getText(),
                txtMarca.getText(),
                txtModelo.getText(),
                Validador.aEntero(txtAnio.getText(), "Año del vehículo"));
        int kilometraje = Validador.aEntero(txtKilometraje.getText(), "Kilometraje");
        LocalDate fecha = dpFecha.getValue();
        EstadoOrden estado = Validador.opcionObligatoria(cmbEstado.getValue(), "un estado");

        switch (tipo) {
            case MANTENCION:
                return new MantencionPreventiva(codigo, cliente, vehiculo, kilometraje, fecha, estado,
                        Validador.opcionObligatoria(cmbAceite.getValue(), "el tipo de aceite"),
                        Validador.aEntero(txtFiltros.getText(), "Cantidad de filtros"));
            case REPARACION:
                return new ReparacionMecanica(codigo, cliente, vehiculo, kilometraje, fecha, estado,
                        Validador.aEntero(txtHoras.getText(), "Horas de trabajo"),
                        Validador.opcionObligatoria(cmbSistema.getValue(), "el sistema afectado"));
            default:
                return new RevisionElectrica(codigo, cliente, vehiculo, kilometraje, fecha, estado,
                        Validador.aEntero(txtPuntos.getText(), "Puntos de revisión"),
                        Validador.opcionObligatoria(cmbNivel.getValue(), "el nivel de complejidad"));
        }
    }

    @FXML
    private void nuevoCliente() {
        try {
            FXMLLoader loader = new FXMLLoader(Recursos.fxml("formulario-cliente-view.fxml"));
            Parent raiz = loader.load();
            FormularioClienteController controlador = loader.getController();
            controlador.configurar(clienteRepo);
            Stage ventana = Ventanas.crearModal(raiz, "Nuevo cliente", txtCodigo.getScene().getWindow());
            ventana.showAndWait();

            Cliente creado = controlador.getClienteCreado();
            if (creado != null) {
                cmbCliente.getItems().add(creado);
                cmbCliente.setValue(creado);
            }
        } catch (IOException e) {
            Alertas.error("No se pudo abrir el formulario de cliente: " + e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }
}
