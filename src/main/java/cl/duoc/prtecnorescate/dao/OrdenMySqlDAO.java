package cl.duoc.prtecnorescate.dao;

import cl.duoc.prtecnorescate.database.DatabaseConnection;
import cl.duoc.prtecnorescate.exception.PersistenciaException;
import cl.duoc.prtecnorescate.model.OrdenRecuperacion;
import cl.duoc.prtecnorescate.model.RecuperacionDisco;
import cl.duoc.prtecnorescate.model.RecuperacionMemoria;
import cl.duoc.prtecnorescate.model.Solicitante;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Cada solicitud ocupa una fila en orden_recuperacion y otra en la tabla de su subtipo.
 * Las escrituras en dos tablas se hacen dentro de una transacción (commit / rollback).
 */
public class OrdenMySqlDAO implements OrdenDAO {

    private static final String SELECT_BASE =
            "SELECT o.codigo, o.tipo, o.descripcion, o.cantidad_equipos, o.estado, "
                    + "       s.codigo AS sol_codigo, s.nombre AS sol_nombre, s.correo AS sol_correo, "
                    + "       d.gigabytes, d.prioridad, m.medio, m.entrega "
                    + "FROM orden_recuperacion o "
                    + "INNER JOIN solicitante s ON s.codigo = o.solicitante_codigo "
                    + "LEFT JOIN recuperacion_disco d ON d.orden_codigo = o.codigo "
                    + "LEFT JOIN recuperacion_memoria m ON m.orden_codigo = o.codigo ";

    @Override
    public List<OrdenRecuperacion> listar() {
        String sql = SELECT_BASE + "ORDER BY o.codigo";
        List<OrdenRecuperacion> lista = new ArrayList<>();
        try (Connection con = DatabaseConnection.abrir();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw DatabaseConnection.traducir("consultar las solicitudes", e);
        }
    }

    @Override
    public OrdenRecuperacion buscarPorCodigo(String codigo) {
        String sql = SELECT_BASE + "WHERE o.codigo = ?";
        try (Connection con = DatabaseConnection.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw DatabaseConnection.traducir("buscar la solicitud", e);
        }
    }

    @Override
    public void insertar(OrdenRecuperacion orden) {
        String sqlOrden = "INSERT INTO orden_recuperacion "
                + "(codigo, tipo, descripcion, cantidad_equipos, estado, solicitante_codigo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.abrir()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(sqlOrden)) {
                    ps.setString(1, orden.getCodigo());
                    ps.setString(2, orden instanceof RecuperacionDisco ? "DISCO" : "MEMORIA");
                    ps.setString(3, orden.getDescripcion());
                    ps.setInt(4, orden.getCantidadEquipos());
                    ps.setString(5, orden.getEstado());
                    ps.setString(6, orden.getSolicitante().getCodigo());
                    verificarUnaFila(ps.executeUpdate(), "insertar la solicitud");
                }
                if (orden instanceof RecuperacionDisco) {
                    RecuperacionDisco disco = (RecuperacionDisco) orden;
                    String sql = "INSERT INTO recuperacion_disco (orden_codigo, gigabytes, prioridad) VALUES (?, ?, ?)";
                    try (PreparedStatement ps = con.prepareStatement(sql)) {
                        ps.setString(1, disco.getCodigo());
                        ps.setInt(2, disco.getGigabytes());
                        ps.setString(3, disco.getPrioridad());
                        verificarUnaFila(ps.executeUpdate(), "insertar los datos del disco");
                    }
                } else {
                    RecuperacionMemoria memoria = (RecuperacionMemoria) orden;
                    String sql = "INSERT INTO recuperacion_memoria (orden_codigo, medio, entrega) VALUES (?, ?, ?)";
                    try (PreparedStatement ps = con.prepareStatement(sql)) {
                        ps.setString(1, memoria.getCodigo());
                        ps.setString(2, memoria.getMedio());
                        ps.setString(3, memoria.getEntrega());
                        verificarUnaFila(ps.executeUpdate(), "insertar los datos de la memoria");
                    }
                }
                con.commit();
            } catch (SQLException | PersistenciaException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw DatabaseConnection.traducir("guardar la solicitud", e);
        }
    }

    @Override
    public void actualizar(OrdenRecuperacion orden) {
        String sqlOrden = "UPDATE orden_recuperacion "
                + "SET descripcion = ?, cantidad_equipos = ?, estado = ?, solicitante_codigo = ? "
                + "WHERE codigo = ?";
        try (Connection con = DatabaseConnection.abrir()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(sqlOrden)) {
                    ps.setString(1, orden.getDescripcion());
                    ps.setInt(2, orden.getCantidadEquipos());
                    ps.setString(3, orden.getEstado());
                    ps.setString(4, orden.getSolicitante().getCodigo());
                    ps.setString(5, orden.getCodigo());
                    verificarUnaFila(ps.executeUpdate(), "actualizar la solicitud " + orden.getCodigo());
                }
                if (orden instanceof RecuperacionDisco) {
                    RecuperacionDisco disco = (RecuperacionDisco) orden;
                    String sql = "UPDATE recuperacion_disco SET gigabytes = ?, prioridad = ? WHERE orden_codigo = ?";
                    try (PreparedStatement ps = con.prepareStatement(sql)) {
                        ps.setInt(1, disco.getGigabytes());
                        ps.setString(2, disco.getPrioridad());
                        ps.setString(3, disco.getCodigo());
                        verificarUnaFila(ps.executeUpdate(), "actualizar los datos del disco");
                    }
                } else {
                    RecuperacionMemoria memoria = (RecuperacionMemoria) orden;
                    String sql = "UPDATE recuperacion_memoria SET medio = ?, entrega = ? WHERE orden_codigo = ?";
                    try (PreparedStatement ps = con.prepareStatement(sql)) {
                        ps.setString(1, memoria.getMedio());
                        ps.setString(2, memoria.getEntrega());
                        ps.setString(3, memoria.getCodigo());
                        verificarUnaFila(ps.executeUpdate(), "actualizar los datos de la memoria");
                    }
                }
                con.commit();
            } catch (SQLException | PersistenciaException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw DatabaseConnection.traducir("actualizar la solicitud", e);
        }
    }

    @Override
    public void eliminar(String codigo) {
        // El detalle del subtipo se borra solo por ON DELETE CASCADE.
        String sql = "DELETE FROM orden_recuperacion WHERE codigo = ?";
        try (Connection con = DatabaseConnection.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            verificarUnaFila(ps.executeUpdate(), "eliminar la solicitud " + codigo);
        } catch (SQLException e) {
            throw DatabaseConnection.traducir("eliminar la solicitud", e);
        }
    }

    private void verificarUnaFila(int filasAfectadas, String operacion) {
        if (filasAfectadas != 1) {
            throw new PersistenciaException("No se pudo " + operacion + ": no se encontró el registro.");
        }
    }

    /** Construye el subtipo correcto según la columna "tipo". */
    private OrdenRecuperacion mapear(ResultSet rs) throws SQLException {
        Solicitante solicitante = new Solicitante(
                rs.getString("sol_codigo"), rs.getString("sol_nombre"), rs.getString("sol_correo"));
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        int cantidad = rs.getInt("cantidad_equipos");
        String estado = rs.getString("estado");
        String tipo = rs.getString("tipo");

        if ("DISCO".equals(tipo)) {
            return new RecuperacionDisco(codigo, descripcion, cantidad, solicitante,
                    rs.getInt("gigabytes"), rs.getString("prioridad"), estado);
        } else if ("MEMORIA".equals(tipo)) {
            return new RecuperacionMemoria(codigo, descripcion, cantidad, solicitante,
                    rs.getString("medio"), rs.getString("entrega"), estado);
        }
        throw new PersistenciaException("Tipo de solicitud desconocido en la base de datos: " + tipo);
    }
}