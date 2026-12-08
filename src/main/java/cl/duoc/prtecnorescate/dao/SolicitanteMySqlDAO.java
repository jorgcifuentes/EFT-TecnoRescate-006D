package cl.duoc.prtecnorescate.dao;

import cl.duoc.prtecnorescate.database.DatabaseConnection;
import cl.duoc.prtecnorescate.exception.PersistenciaException;
import cl.duoc.prtecnorescate.model.Solicitante;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SolicitanteMySqlDAO implements SolicitanteDAO {

    @Override
    public List<Solicitante> listar() {
        String sql = "SELECT codigo, nombre, correo FROM solicitante ORDER BY codigo";
        List<Solicitante> lista = new ArrayList<>();
        try (Connection con = DatabaseConnection.abrir();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Solicitante(rs.getString("codigo"), rs.getString("nombre"), rs.getString("correo")));
            }
            return lista;
        } catch (SQLException e) {
            throw DatabaseConnection.traducir("consultar los solicitantes", e);
        }
    }

    @Override
    public Solicitante buscarPorCodigo(String codigo) {
        String sql = "SELECT codigo, nombre, correo FROM solicitante WHERE codigo = ?";
        try (Connection con = DatabaseConnection.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Solicitante(rs.getString("codigo"), rs.getString("nombre"), rs.getString("correo"));
                }
                return null;
            }
        } catch (SQLException e) {
            throw DatabaseConnection.traducir("buscar el solicitante", e);
        }
    }

    @Override
    public void insertar(Solicitante solicitante) {
        String sql = "INSERT INTO solicitante (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (Connection con = DatabaseConnection.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, solicitante.getCodigo());
            ps.setString(2, solicitante.getNombre());
            ps.setString(3, solicitante.getCorreo());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo registrar el solicitante.");
            }
        } catch (SQLException e) {
            throw DatabaseConnection.traducir("registrar el solicitante", e);
        }
    }
}