package cl.duoc.prtecnorescate.model;

import cl.duoc.prtecnorescate.exception.EstadoInvalidoException;
import cl.duoc.prtecnorescate.exception.ValidacionException;
import cl.duoc.prtecnorescate.util.Validador;

/** Elemento principal del negocio (C1). Cada subtipo define cómo calcula su valor (C2). */
public abstract class OrdenRecuperacion {

    public static final int CANTIDAD_MINIMA = 1;
    public static final int CANTIDAD_MAXIMA = 100;

    // C6: los tres estados posibles
    public static final String PENDIENTE = "Pendiente";
    public static final String EN_PROCESO = "En proceso";
    public static final String FINALIZADA = "Finalizada";

    private final String codigo;
    private final String descripcion;
    private final int cantidadEquipos;
    private String estado;
    private final Solicitante solicitante;

    /** Solicitud nueva: siempre inicia en Pendiente (C6). */
    protected OrdenRecuperacion(String codigo, String descripcion, int cantidadEquipos,
                                Solicitante solicitante) {
        this(codigo, descripcion, cantidadEquipos, solicitante, PENDIENTE);
    }

    /** Solicitud reconstruida desde la base de datos o editada (conserva su estado). */
    protected OrdenRecuperacion(String codigo, String descripcion, int cantidadEquipos,
                                Solicitante solicitante, String estado) {
        if (solicitante == null) {
            throw new ValidacionException("La solicitud debe pertenecer a un solicitante.");
        }
        if (!PENDIENTE.equals(estado) && !EN_PROCESO.equals(estado) && !FINALIZADA.equals(estado)) {
            throw new ValidacionException("El estado debe ser Pendiente, En proceso o Finalizada.");
        }
        this.codigo = Validador.codigoOrden(codigo);
        this.descripcion = Validador.textoObligatorio(descripcion, "descripción");
        this.cantidadEquipos = Validador.rango(
                cantidadEquipos, CANTIDAD_MINIMA, CANTIDAD_MAXIMA, "La cantidad de equipos");
        this.solicitante = solicitante;
        this.estado = estado;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getCantidadEquipos() {
        return cantidadEquipos;
    }

    public String getEstado() {
        return estado;
    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    public boolean estaFinalizada() {
        return FINALIZADA.equals(estado);
    }

    /** R1: solo se puede avanzar al estado siguiente; Finalizada es definitivo. */
    public void avanzarEstado() {
        if (PENDIENTE.equals(estado)) {
            estado = EN_PROCESO;
        } else if (EN_PROCESO.equals(estado)) {
            estado = FINALIZADA;
        } else {
            throw new EstadoInvalidoException(
                    "La solicitud " + codigo + " ya está Finalizada y no admite cambios de estado.");
        }
    }

    /** Nombre del tipo de solicitud tal como se muestra en la tabla. */
    public abstract String getTipo();

    /** Costo total en pesos chilenos (C2). Cada subtipo lo redefine. */
    public abstract long calcularValor();

    /** Búsqueda en tiempo real por código o nombre de la entidad (RF3). */
    public boolean coincideConBusqueda(String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase();
        return codigo.toLowerCase().contains(buscado)
                || solicitante.getNombre().toLowerCase().contains(buscado);
    }

    /** Sobrecarga: ambos criterios deben coincidir; un criterio vacío se ignora. */
    public boolean coincideConBusqueda(String textoCodigo, String textoEntidad) {
        boolean porCodigo = textoCodigo == null || textoCodigo.isBlank()
                || codigo.toLowerCase().contains(textoCodigo.trim().toLowerCase());
        boolean porEntidad = textoEntidad == null || textoEntidad.isBlank()
                || solicitante.getNombre().toLowerCase().contains(textoEntidad.trim().toLowerCase());
        return porCodigo && porEntidad;
    }

    @Override
    public String toString() {
        return codigo + " - " + getTipo();
    }
}