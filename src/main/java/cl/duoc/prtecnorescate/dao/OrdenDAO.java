package cl.duoc.prtecnorescate.dao;

import cl.duoc.prtecnorescate.model.OrdenRecuperacion;
import java.util.List;

/** Contrato de persistencia de solicitudes (cualquier subtipo). */
public interface OrdenDAO {
    List<OrdenRecuperacion> listar();

    OrdenRecuperacion buscarPorCodigo(String codigo);   // devuelve null si no existe

    void insertar(OrdenRecuperacion orden);

    void actualizar(OrdenRecuperacion orden);

    void eliminar(String codigo);
}