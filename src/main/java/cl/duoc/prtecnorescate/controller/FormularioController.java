package cl.duoc.prtecnorescate.controller;

import cl.duoc.prtecnorescate.exception.EstadoInvalidoException;
import cl.duoc.prtecnorescate.exception.PersistenciaException;
import cl.duoc.prtecnorescate.exception.ValidacionException;
import cl.duoc.prtecnorescate.model.OrdenRecuperacion;
import cl.duoc.prtecnorescate.model.RecuperacionDisco;
import cl.duoc.prtecnorescate.model.RecuperacionMemoria;
import cl.duoc.prtecnorescate.model.Solicitante;
import cl.duoc.prtecnorescate.repository.TecnoRepository;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/** Vista secundaria: registrar (RF1) y editar (RF4) una solicitud. */
public class FormularioController {

    private static final String TIPO_DISCO = "RecuperacionDisco";
    private static final String TIPO_MEMORIA = "RecuperacionMemoria";

    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCantidad;

    @FXML private TextField txtGigabytes;
    @FXML private ComboBox<String> cmbPrioridad;
    @FXML private ComboBox<String> cmbMedio;
    @FXML private ComboBox<String> cmbEntrega;

    @FXML private CheckBox chkNuevoSolicitante;
    @FXML private ComboBox<Solicitante> cmbSolicitante;
    @FXML private TextField txtSolCodigo;
    @FXML private TextField txtSolNombre;
    @FXML private TextField txtSolCorreo;

    @FXML private Label lblError;
    @FXML private Button btnGuardar;

    private TecnoRepository repository;
    private OrdenRecuperacion enEdicion;   // null cuando se registra una solicitud nueva
    private Runnable alGuardar;
    private Stage ventana;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_DISCO, TIPO_MEMORIA));
        cmbPrioridad.setItems(FXCollections.observableArrayList(
                RecuperacionDisco.NORMAL, RecuperacionDisco.URGENTE));
        cmbMedio.setItems(FXCollections.observableArrayList(
                RecuperacionMemoria.USB, RecuperacionMemoria.SD));
        cmbEntrega.setItems(FXCollections.observableArrayList(
                RecuperacionMemoria.DIGITAL, RecuperacionMemoria.COPIA_FISICA));

        cmbPrioridad.getSelectionModel().selectFirst();
        cmbMedio.getSelectionModel().selectFirst();
        cmbEntrega.getSelectionModel().selectFirst();

        // RF6: solo se habilitan los campos del tipo elegido.
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> habilitarCamposDelTipo());
        cmbTipo.getSelectionModel().selectFirst();
        habilitarCamposDelTipo();

        chkNuevoSolicitante.selectedProperty().addListener((obs, anterior, nuevo) -> alternarSolicitante(nuevo));
        alternarSolicitante(false);
    }

    /** Recibe los datos desde la ventana principal (transferencia entre controladores). */
    public void configurar(TecnoRepository repository, OrdenRecuperacion aEditar,
                           Runnable alGuardar, Stage ventana) {
        this.repository = repository;
        this.enEdicion = aEditar;
        this.alGuardar = alGuardar;
        this.ventana = ventana;

        try {
            List<Solicitante> solicitantes = repository.listarSolicitantes();
            cmbSolicitante.setItems(FXCollections.observableArrayList(solicitantes));
            if (solicitantes.isEmpty()) {
                chkNuevoSolicitante.setSelected(true);
            } else {
                cmbSolicitante.getSelectionModel().selectFirst();
            }
        } catch (PersistenciaException e) {
            lblError.setText(e.getMessage());
        }

        if (aEditar != null) {
            precargar(aEditar);
        }
    }

    private void precargar(OrdenRecuperacion orden) {
        lblTitulo.setText("Editar solicitud");
        btnGuardar.setText("Guardar cambios");
        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setDisable(true);            // el código es inmutable (C5)
        txtDescripcion.setText(orden.getDescripcion());
        txtCantidad.setText(String.valueOf(orden.getCantidadEquipos()));
        cmbSolicitante.setValue(orden.getSolicitante());
        cmbTipo.setDisable(true);              // el tipo no cambia al editar

        if (orden instanceof RecuperacionDisco) {
            RecuperacionDisco disco = (RecuperacionDisco) orden;
            cmbTipo.setValue(TIPO_DISCO);
            txtGigabytes.setText(String.valueOf(disco.getGigabytes()));
            cmbPrioridad.setValue(disco.getPrioridad());
        } else if (orden instanceof RecuperacionMemoria) {
            RecuperacionMemoria memoria = (RecuperacionMemoria) orden;
            cmbTipo.setValue(TIPO_MEMORIA);
            cmbMedio.setValue(memoria.getMedio());
            cmbEntrega.setValue(memoria.getEntrega());
        }
    }

    private void habilitarCamposDelTipo() {
        boolean esDisco = TIPO_DISCO.equals(cmbTipo.getValue());
        txtGigabytes.setDisable(!esDisco);
        cmbPrioridad.setDisable(!esDisco);
        cmbMedio.setDisable(esDisco);
        cmbEntrega.setDisable(esDisco);
    }

    private void alternarSolicitante(boolean nuevo) {
        cmbSolicitante.setDisable(nuevo);
        txtSolCodigo.setDisable(!nuevo);
        txtSolNombre.setDisable(!nuevo);
        txtSolCorreo.setDisable(!nuevo);
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            boolean solicitanteNuevo = chkNuevoSolicitante.isSelected();
            OrdenRecuperacion orden = construirOrden(obtenerSolicitante(solicitanteNuevo));

            if (enEdicion == null) {
                repository.registrar(orden, solicitanteNuevo);
            } else {
                repository.actualizar(orden, solicitanteNuevo);
            }
            // Solo se llega aquí si la base de datos confirmó la operación.
            alGuardar.run();
            ventana.close();
        } catch (ValidacionException | EstadoInvalidoException | PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        ventana.close();   // no se escribe nada en la base de datos
    }

    private Solicitante obtenerSolicitante(boolean nuevo) {
        if (nuevo) {
            return new Solicitante(txtSolCodigo.getText(), txtSolNombre.getText(), txtSolCorreo.getText());
        }
        Solicitante elegido = cmbSolicitante.getValue();
        if (elegido == null) {
            throw new ValidacionException("Seleccione un solicitante existente o registre uno nuevo.");
        }
        return elegido;
    }

    /** Solo se leen los campos habilitados del tipo elegido (RF6). */
    private OrdenRecuperacion construirOrden(Solicitante solicitante) {
        String codigo = txtCodigo.getText();
        String descripcion = txtDescripcion.getText();
        int cantidad = leerEntero(txtCantidad, "La cantidad de equipos");
        String estado = enEdicion == null ? OrdenRecuperacion.PENDIENTE : enEdicion.getEstado();

        if (TIPO_DISCO.equals(cmbTipo.getValue())) {
            int gigabytes = leerEntero(txtGigabytes, "Los gigabytes");
            return new RecuperacionDisco(codigo, descripcion, cantidad, solicitante,
                    gigabytes, cmbPrioridad.getValue(), estado);
        }
        return new RecuperacionMemoria(codigo, descripcion, cantidad, solicitante,
                cmbMedio.getValue(), cmbEntrega.getValue(), estado);
    }

    private int leerEntero(TextField campo, String nombre) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException(nombre + " debe ser un número entero.");
        }
    }
}