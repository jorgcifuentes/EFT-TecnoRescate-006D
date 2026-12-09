package cl.duoc.prtecnorescate.repository;

import cl.duoc.prtecnorescate.dao.OrdenDAO;
import cl.duoc.prtecnorescate.dao.SolicitanteDAO;
import cl.duoc.prtecnorescate.exception.EstadoInvalidoException;
import cl.duoc.prtecnorescate.exception.PersistenciaException;
import cl.duoc.prtecnorescate.exception.ValidacionException;
import cl.duoc.prtecnorescate.model.OrdenRecuperacion;
import cl.duoc.prtecnorescate.model.Solicitante;
import java.util.Collection;
import java.util.List;

/**
 * Punto único de acceso a los datos para los controladores. Depende solo de las
 * interfaces DAO y concentra las reglas que necesitan consultar la base.
 */
public class TecnoRepository {

    private final OrdenDAO ordenDAO;
    private final SolicitanteDAO solicitanteDAO;

    public TecnoRepository(OrdenDAO ordenDAO, SolicitanteDAO solicitanteDAO) {
        this.ordenDAO = ordenDAO;
        this.solicitanteDAO = solicitanteDAO;
    }

    public List<OrdenRecuperacion> listarOrdenes() {
        return ordenDAO.listar();
    }

    public List<Solicitante> listarSolicitantes() {
        return solicitanteDAO.listar();
    }

    /** RF1: registra una solicitud, creando antes el solicitante si es nuevo. */
    public void registrar(OrdenRecuperacion orden, boolean solicitanteNuevo) {
        if (ordenDAO.buscarPorCodigo(orden.getCodigo()) != null) {
            throw new ValidacionException("Ya existe una solicitud con el código " + orden.getCodigo() + ".");
        }
        asegurarSolicitante(orden.getSolicitante(), solicitanteNuevo);
        ordenDAO.insertar(orden);
    }

    /** RF4 + R1: no se puede actualizar una solicitud Finalizada. */
    public void actualizar(OrdenRecuperacion orden, boolean solicitanteNuevo) {
        OrdenRecuperacion actual = obtenerExistente(orden.getCodigo());
        if (actual.estaFinalizada()) {
            throw new EstadoInvalidoException(
                    "La solicitud " + actual.getCodigo() + " está Finalizada y no puede editarse.");
        }
        asegurarSolicitante(orden.getSolicitante(), solicitanteNuevo);
        ordenDAO.actualizar(orden);
    }

    /** RF5 + R1: no se puede eliminar una solicitud Finalizada. */
    public void eliminar(String codigo) {
        OrdenRecuperacion actual = obtenerExistente(codigo);
        if (actual.estaFinalizada()) {
            throw new EstadoInvalidoException(
                    "La solicitud " + codigo + " está Finalizada y no puede eliminarse.");
        }
        ordenDAO.eliminar(codigo);
    }

    /** R1: avanza al estado siguiente y devuelve el nuevo estado. */
    public String avanzarEstado(String codigo) {
        OrdenRecuperacion actual = obtenerExistente(codigo);
        actual.avanzarEstado();   // lanza EstadoInvalidoException si ya está Finalizada
        ordenDAO.actualizar(actual);
        return actual.getEstado();
    }

    /** Suma polimórfica: cada solicitud calcula su valor según su subtipo. */
    public long calcularValorTotal(Collection<? extends OrdenRecuperacion> ordenes) {
        long total = 0;
        for (OrdenRecuperacion orden : ordenes) {
            total += orden.calcularValor();
        }
        return total;
    }

    private OrdenRecuperacion obtenerExistente(String codigo) {
        OrdenRecuperacion orden = ordenDAO.buscarPorCodigo(codigo);
        if (orden == null) {
            throw new PersistenciaException("La solicitud " + codigo + " ya no existe en la base de datos.");
        }
        return orden;
    }

    private void asegurarSolicitante(Solicitante solicitante, boolean nuevo) {
        boolean existe = solicitanteDAO.buscarPorCodigo(solicitante.getCodigo()) != null;
        if (nuevo) {
            if (existe) {
                throw new ValidacionException(
                        "Ya existe un solicitante con el código " + solicitante.getCodigo() + ".");
            }
            solicitanteDAO.insertar(solicitante);
        } else if (!existe) {
            throw new ValidacionException(
                    "El solicitante " + solicitante.getCodigo() + " no existe. Regístrelo como nuevo.");
        }
    }
}