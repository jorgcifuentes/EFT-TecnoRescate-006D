package cl.duoc.prtecnorescate.controller;

import cl.duoc.prtecnorescate.exception.EstadoInvalidoException;
import cl.duoc.prtecnorescate.exception.PersistenciaException;
import cl.duoc.prtecnorescate.model.OrdenRecuperacion;
import cl.duoc.prtecnorescate.model.Resumible;
import cl.duoc.prtecnorescate.repository.TecnoRepository;
import cl.duoc.prtecnorescate.util.Formato;
import java.io.IOException;
import java.util.Optional;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

/** Vista principal: lista, busca, edita, avanza de estado y elimina solicitudes. */
public class MainController {

    private static final String CSS = "/cl/duoc/prtecnorescate/css/estilos.css";
    private static final String FORMULARIO = "/cl/duoc/prtecnorescate/view/form-view.fxml";

    @FXML private TextField txtBuscar;
    @FXML private TableView<OrdenRecuperacion> tabla;
    @FXML private TableColumn<OrdenRecuperacion, String> colCodigo;
    @FXML private TableColumn<OrdenRecuperacion, String> colTipo;
    @FXML private TableColumn<OrdenRecuperacion, String> colEntidad;
    @FXML private TableColumn<OrdenRecuperacion, String> colEstado;
    @FXML private TableColumn<OrdenRecuperacion, Number> colValor;
    @FXML private Label lblDetalle;
    @FXML private Label lblEstado;
    @FXML private Label lblTotal;

    private final ObservableList<OrdenRecuperacion> datos = FXCollections.observableArrayList();
    private FilteredList<OrdenRecuperacion> filtrados;
    private TecnoRepository repository;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colEntidad.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getSolicitante().getNombre() + " (" + d.getValue().getSolicitante().getCodigo() + ")"));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colValor.setCellValueFactory(d -> new SimpleLongProperty(d.getValue().calcularValor()));
        colValor.setCellFactory(columna -> new TableCell<OrdenRecuperacion, Number>() {
            @Override
            protected void updateItem(Number valor, boolean vacio) {
                super.updateItem(valor, vacio);
                setText(vacio || valor == null ? null : Formato.clp(valor.longValue()));
            }
        });

        // RF2 + RF3: ObservableList -> FilteredList (búsqueda) -> SortedList (orden) -> TableView
        filtrados = new FilteredList<>(datos, orden -> true);
        SortedList<OrdenRecuperacion> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);

        txtBuscar.textProperty().addListener((obs, anterior, actual) -> {
            filtrados.setPredicate(orden -> orden.coincideConBusqueda(actual));
            actualizarTotal();
        });
        tabla.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, actual) -> mostrarDetalle(actual));
    }

    /** El repositorio se entrega desde App; el controlador solo conoce al Repository. */
    public void setRepository(TecnoRepository repository) {
        this.repository = repository;
        cargar();
    }

    private void cargar() {
        try {
            datos.setAll(repository.listarOrdenes());
            actualizarTotal();
            mensajeInfo("Se cargaron " + datos.size() + " solicitudes desde la base de datos.");
        } catch (PersistenciaException e) {
            datos.clear();
            actualizarTotal();
            mensajeError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onNueva() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        OrdenRecuperacion seleccion = tabla.getSelectionModel().getSelectedItem();
        if (seleccion == null) {
            mensajeError("Seleccione una solicitud de la tabla para editarla.");
            return;
        }
        if (seleccion.estaFinalizada()) {
            mensajeError("La solicitud " + seleccion.getCodigo() + " está Finalizada y no puede editarse.");
            return;
        }
        abrirFormulario(seleccion);
    }

    @FXML
    private void onAvanzar() {
        OrdenRecuperacion seleccion = tabla.getSelectionModel().getSelectedItem();
        if (seleccion == null) {
            mensajeError("Seleccione una solicitud de la tabla para avanzar su estado.");
            return;
        }
        try {
            String nuevo = repository.avanzarEstado(seleccion.getCodigo());
            cargar();
            mensajeOk("La solicitud " + seleccion.getCodigo() + " ahora está " + nuevo + ".");
        } catch (EstadoInvalidoException | PersistenciaException e) {
            mensajeError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        OrdenRecuperacion seleccion = tabla.getSelectionModel().getSelectedItem();
        if (seleccion == null) {
            mensajeError("Seleccione una solicitud de la tabla para eliminarla.");
            return;
        }
        if (seleccion.estaFinalizada()) {
            mensajeError("La solicitud " + seleccion.getCodigo() + " está Finalizada y no puede eliminarse.");
            return;
        }
        if (!confirmarEliminacion(seleccion)) {
            mensajeInfo("Eliminación cancelada. No se modificó ningún dato.");
            return;
        }
        try {
            repository.eliminar(seleccion.getCodigo());
            cargar();
            mensajeOk("Solicitud " + seleccion.getCodigo() + " eliminada.");
        } catch (EstadoInvalidoException | PersistenciaException e) {
            mensajeError(e.getMessage());
        }
    }

    @FXML
    private void onRecargar() {
        cargar();
    }

    // ---------------------------------------------------------------- navegación

    private void abrirFormulario(OrdenRecuperacion aEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(FORMULARIO));
            Parent raiz = loader.load();
            FormularioController formulario = loader.getController();

            Stage ventana = new Stage();
            formulario.configurar(repository, aEditar, () -> {
                cargar();
                mensajeOk(aEditar == null ? "Solicitud registrada correctamente."
                        : "Solicitud " + aEditar.getCodigo() + " actualizada correctamente.");
            }, ventana);

            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(getClass().getResource(CSS).toExternalForm());
            ventana.setTitle(aEditar == null ? "Nueva solicitud" : "Editar solicitud " + aEditar.getCodigo());
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setScene(escena);
            ventana.showAndWait();
        } catch (IOException e) {
            mensajeError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private boolean confirmarEliminacion(OrdenRecuperacion orden) {
        ButtonType eliminar = new ButtonType("Eliminar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "Se eliminará la solicitud " + orden.getCodigo() + " de " + orden.getSolicitante().getNombre()
                        + ". Esta acción no se puede deshacer.", eliminar, cancelar);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText("¿Eliminar la solicitud " + orden.getCodigo() + "?");
        alerta.getDialogPane().getStylesheets().add(getClass().getResource(CSS).toExternalForm());
        alerta.initOwner(tabla.getScene().getWindow());
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == eliminar;
    }

    // ---------------------------------------------------------------- presentación

    private void mostrarDetalle(OrdenRecuperacion orden) {
        if (orden instanceof Resumible) {
            lblDetalle.setText(((Resumible) orden).obtenerResumen());
        } else {
            lblDetalle.setText("Seleccione una solicitud para ver su resumen.");
        }
    }

    private void actualizarTotal() {
        if (repository == null) {
            return;
        }
        lblTotal.setText("Visibles: " + filtrados.size() + "   Valor total: "
                + Formato.clp(repository.calcularValorTotal(filtrados)));
    }

    private void mensajeOk(String texto) {
        mostrarMensaje(texto, "mensaje-ok");
    }

    private void mensajeError(String texto) {
        mostrarMensaje(texto, "mensaje-error");
    }

    private void mensajeInfo(String texto) {
        mostrarMensaje(texto, "mensaje-info");
    }

    private void mostrarMensaje(String texto, String estilo) {
        lblEstado.getStyleClass().removeAll("mensaje-ok", "mensaje-error", "mensaje-info");
        lblEstado.getStyleClass().add(estilo);
        lblEstado.setText(texto);
    }
}