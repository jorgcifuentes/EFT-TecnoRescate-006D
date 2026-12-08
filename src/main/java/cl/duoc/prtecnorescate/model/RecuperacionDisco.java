package cl.duoc.prtecnorescate.model;

import cl.duoc.prtecnorescate.exception.ValidacionException;
import cl.duoc.prtecnorescate.util.Formato;
import cl.duoc.prtecnorescate.util.Validador;

/** Recuperación de discos: valor = equipos × gigabytes × tarifa de prioridad. */
public class RecuperacionDisco extends OrdenRecuperacion implements Resumible {

    public static final int GIGABYTES_MINIMO = 1;
    public static final int GIGABYTES_MAXIMO = 500;

    public static final String NORMAL = "normal";
    public static final String URGENTE = "urgente";

    private final int gigabytes;
    private final String prioridad;

    /** Solicitud nueva: inicia en Pendiente. */
    public RecuperacionDisco(String codigo, String descripcion, int cantidadEquipos,
                             Solicitante solicitante, int gigabytes, String prioridad) {
        this(codigo, descripcion, cantidadEquipos, solicitante, gigabytes, prioridad, PENDIENTE);
    }

    /** Solicitud reconstruida desde la base de datos o editada (conserva su estado). */
    public RecuperacionDisco(String codigo, String descripcion, int cantidadEquipos,
                             Solicitante solicitante, int gigabytes, String prioridad,
                             String estado) {
        super(codigo, descripcion, cantidadEquipos, solicitante, estado);
        if (!NORMAL.equals(prioridad) && !URGENTE.equals(prioridad)) {
            throw new ValidacionException("La prioridad debe ser normal o urgente.");
        }
        this.gigabytes = Validador.rango(gigabytes, GIGABYTES_MINIMO, GIGABYTES_MAXIMO, "Los gigabytes");
        this.prioridad = prioridad;
    }

    public int getGigabytes() {
        return gigabytes;
    }

    public String getPrioridad() {
        return prioridad;
    }

    @Override
    public String getTipo() {
        return "RecuperacionDisco";
    }

    @Override
    public long calcularValor() {
        long tarifa;
        if (URGENTE.equals(prioridad)) {
            tarifa = 150;
        } else {
            tarifa = 50;
        }
        return (long) getCantidadEquipos() * gigabytes * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return "Recuperación de disco " + getCodigo() + ": " + getCantidadEquipos() + " equipo(s), "
                + gigabytes + " GB, prioridad " + prioridad + ". Entidad: "
                + getSolicitante().getNombre() + ". Estado: " + getEstado()
                + ". Valor: " + Formato.clp(calcularValor()) + ".";
    }
}