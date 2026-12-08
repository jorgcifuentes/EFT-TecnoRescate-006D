package cl.duoc.prtecnorescate.dao;

import cl.duoc.prtecnorescate.model.Solicitante;
import java.util.List;

/** Contrato de persistencia de solicitantes. */
public interface SolicitanteDAO {
    List<Solicitante> listar();

    Solicitante buscarPorCodigo(String codigo);   // devuelve null si no existe

    void insertar(Solicitante solicitante);
}