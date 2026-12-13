package com.tallerruta68.controller;

import com.tallerruta68.exception.PersistenciaException;
import com.tallerruta68.exception.ReglaNegocioException;
import com.tallerruta68.model.EstadoOrden;
import com.tallerruta68.model.OrdenServicio;
import com.tallerruta68.model.TipoServicio;
import com.tallerruta68.repository.ClienteRepository;
import com.tallerruta68.repository.OrdenServicioRepository;
import com.tallerruta68.util.Alertas;
import com.tallerruta68.util.Formato;
import com.tallerruta68.util.Recursos;
import com.tallerruta68.util.Ventanas;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Vista principal: tabla de órdenes, búsqueda, filtro por tipo e indicadores. */
public class PrincipalController {

    private OrdenServicioRepository ordenRepo;
    private ClienteRepository clienteRepo;

    /** Colección temporal con las órdenes cargadas desde la base de datos. */
    private final ObservableList<OrdenServicio> ordenes = FXCollections.observableArrayList();
    private FilteredList<OrdenServicio> filtradas;

    /** Clases CSS posibles de una fila (una por estado, requisito I2). */
    private final List<String> clasesFila = new ArrayList<>();

    @FXML
    private ImageView imgLogo;

    @FXML
    private TextField txtBuscar;

    @FXML
    private ComboBox<Object> cmbFiltroTipo;

    @FXML
    private TableView<OrdenServicio> tblOrdenes;

    @FXML
    private TableColumn<OrdenServicio, String> colCodigo, colTipo, colPatente, colCliente, colEstado;

    @FXML
    private TableColumn<OrdenServicio, Integer> colCosto;

    @FXML
    private Label lblCantidad, lblTotal, lblMensaje;

    @FXML
    public void initialize() {
        imgLogo.setImage(Recursos.logo());
        for (EstadoOrden estado : EstadoOrden.values()) {
            clasesFila.add(estado.claseCss());
        }

        // Columnas (RF2): identificador, tipo, entidad relacionada, estado y valor calculado
        colCodigo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTipo().toString()));
        colPatente.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getVehiculo().getPatente()));
        colCliente.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCliente().getNombre()));
        colEstado.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getEstado().toString()));
        colCosto.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(ordenRepo.calcularValor(c.getValue())));
        colCosto.setCellFactory(columna -> new TableCell<OrdenServicio, Integer>() {
            @Override
            protected void updateItem(Integer valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : Formato.clp(valor));
            }
        });

        // I2: cada fila se distingue según el estado de la orden
        tblOrdenes.setRowFactory(tabla -> new TableRow<OrdenServicio>() {
            @Override
            protected void updateItem(OrdenServicio orden, boolean vacia) {
                super.updateItem(orden, vacia);
                getStyleClass().removeAll(clasesFila);
                if (!vacia && orden != null) {
                    getStyleClass().add(orden.getEstado().claseCss());
                }
            }
        });

        // Lista filtrada y ordenable enlazada a la tabla
        filtradas = new FilteredList<>(ordenes, orden -> true);
        SortedList<OrdenServicio> ordenadas = new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(tblOrdenes.comparatorProperty());
        tblOrdenes.setItems(ordenadas);

        // I3: filtro por tipo, combinado con la búsqueda en tiempo real (RF3)
        cmbFiltroTipo.getItems().add("Todos");
        cmbFiltroTipo.getItems().addAll(TipoServicio.values());
        cmbFiltroTipo.setValue("Todos");
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
    }

    /** Entrega los repositorios a la vista (el controlador solo habla con los Repository). */
    public void configurar(OrdenServicioRepository ordenRepo, ClienteRepository clienteRepo) {
        this.ordenRepo = ordenRepo;
        this.clienteRepo = clienteRepo;
    }

    // ------------------------------------------------------------------ datos

    @FXML
    public void cargarDatos() {
        try {
            ordenes.setAll(ordenRepo.listar());
            actualizarIndicadores();
            tblOrdenes.refresh();
        } catch (PersistenciaException e) {
            Alertas.error(e.getMessage());
        } catch (Exception e) {
            Alertas.errorInesperado(e);
        }
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String textoRut = texto.replace(".", "").replace("-", "");
        Object seleccion = cmbFiltroTipo.getValue();

        filtradas.setPredicate(orden -> {
            boolean coincideTipo = !(seleccion instanceof TipoServicio) || orden.getTipo() == seleccion;
            boolean coincideTexto = texto.isEmpty()
                    || orden.getCodigo().toLowerCase().contains(texto)
                    || orden.getCliente().getNombre().toLowerCase().contains(texto)
                    || (!textoRut.isEmpty() && orden.getCliente().getRut().replace("-", "").toLowerCase().contains(textoRut));
            return coincideTipo && coincideTexto;
        });
    }

    /** I4: cantidad de órdenes registradas y suma de su valor calculado. */
    private void actualizarIndicadores() {
        int total = 0;
        for (OrdenServicio orden : ordenes) {
            total += ordenRepo.calcularValor(orden);
        }
        lblCantidad.setText("Órdenes registradas: " + ordenes.size());
        lblTotal.setText("Valor total estimado: " + Formato.clp(total));
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }

    // ------------------------------------------------------------------ acciones

    @FXML
    private void nuevaOrden() {
        abrirFormulario(null);
    }

    @FXML
    private void editarOrden() {
        OrdenServicio seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.advertencia("Selecciona una orden de la tabla para editarla.");
            return;
        }
        if (!ordenRepo.puedeEditarse(seleccionada)) {
            Alertas.advertencia("La orden " + seleccionada.getCodigo() + " está " + seleccionada.getEstado()
                    + " y ya no puede editarse.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void eliminarOrden() {
        OrdenServicio seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.advertencia("Selecciona una orden de la tabla para eliminarla.");
            return;
        }
        if (!Alertas.confirmar("¿Eliminar la orden " + seleccionada.getCodigo() + " ("
                + seleccionada.getCliente().getNombre() + ")?\nEsta acción no se puede deshacer.")) {
            return;
        }
        try {
            ordenRepo.eliminar(seleccionada);
            cargarDatos();
            mostrarMensaje("Orden " + seleccionada.getCodigo() + " eliminada.");
        } catch (ReglaNegocioException e) {
            Alertas.advertencia(e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error(e.getMessage());
        } catch (Exception e) {
            Alertas.errorInesperado(e);
        }
    }

    @FXML
    private void avanzarEstado() {
        OrdenServicio seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.advertencia("Selecciona una orden de la tabla para avanzar su estado.");
            return;
        }
        try {
            ordenRepo.avanzarEstado(seleccionada);
            cargarDatos();
            mostrarMensaje("La orden " + seleccionada.getCodigo() + " avanzó de estado.");
        } catch (ReglaNegocioException e) {
            Alertas.advertencia(e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error(e.getMessage());
        } catch (Exception e) {
            Alertas.errorInesperado(e);
        }
    }

    /** Abre la vista secundaria: orden nueva (null) o edición de la orden seleccionada. */
    private void abrirFormulario(OrdenServicio orden) {
        try {
            FXMLLoader loader = new FXMLLoader(Recursos.fxml("formulario-orden-view.fxml"));
            Parent raiz = loader.load();
            FormularioOrdenController controlador = loader.getController();
            controlador.configurar(ordenRepo, clienteRepo, orden);

            Stage ventana = Ventanas.crearModal(raiz, orden == null ? "Nueva orden" : "Editar orden",
                    tblOrdenes.getScene().getWindow());
            ventana.showAndWait();

            if (controlador.isGuardado()) {
                cargarDatos();
                mostrarMensaje(orden == null ? "Orden registrada correctamente." : "Orden actualizada correctamente.");
            }
        } catch (IOException e) {
            Alertas.error("No se pudo abrir el formulario: " + e.getMessage());
        }
    }
}
