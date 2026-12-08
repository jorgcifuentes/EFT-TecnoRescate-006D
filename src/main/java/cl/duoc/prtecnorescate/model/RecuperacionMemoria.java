package cl.duoc.prtecnorescate.model;

import cl.duoc.prtecnorescate.exception.ValidacionException;
import cl.duoc.prtecnorescate.util.Formato;

// Recuperación de memorias: valor = equipos × (tarifa del medio + recargo de entrega)
public class RecuperacionMemoria extends OrdenRecuperacion implements Resumible {

    public static final String USB = "USB";
    public static final String SD = "SD";

    public static final String DIGITAL = "digital";
    public static final String COPIA_FISICA = "copia física";

    private final String medio;
    private final String entrega;

    /** Solicitud nueva: inicia en Pendiente.
    public RecuperacionMemoria(String codigo, String descripcion, int cantidadEquipos,
                               Solicitante solicitante, String medio, String entrega) {
        this(codigo, descripcion, cantidadEquipos, solicitante, medio, entrega, PENDIENTE);
    }

    /** Solicitud reconstruida desde la base de datos o editada (conserva su estado). */
    public RecuperacionMemoria(String codigo, String descripcion, int cantidadEquipos,
                               Solicitante solicitante, String medio, String entrega,
                               String estado) {
        super(codigo, descripcion, cantidadEquipos, solicitante, estado);
        if (!USB.equals(medio) && !SD.equals(medio)) {
            throw new ValidacionException("El medio debe ser USB o SD.");
        }
        if (!DIGITAL.equals(entrega) && !COPIA_FISICA.equals(entrega)) {
            throw new ValidacionException("La entrega debe ser digital o copia física.");
        }
        this.medio = medio;
        this.entrega = entrega;
    }

    public String getMedio() {
        return medio;
    }

    public String getEntrega() {
        return entrega;
    }

    @Override
    public String getTipo() {
        return "RecuperacionMemoria";
    }

    @Override
    public long calcularValor() {
        long tarifaMedio;
        if (SD.equals(medio)) {
            tarifaMedio = 3500;
        } else {
            tarifaMedio = 2000;
        }

        long recargo;
        if (COPIA_FISICA.equals(entrega)) {
            recargo = 500;
        } else {
            recargo = 0;
        }

        return getCantidadEquipos() * (tarifaMedio + recargo);
    }

    @Override
    public String obtenerResumen() {
        return "Recuperación de memoria " + getCodigo() + ": " + getCantidadEquipos() + " equipo(s), "
                + medio + ", entrega " + entrega + ". Entidad: "
                + getSolicitante().getNombre() + ". Estado: " + getEstado()
                + ". Valor: " + Formato.clp(calcularValor()) + ".";
    }
}