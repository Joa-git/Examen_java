package dao;

import conexion.ConexionBD;
import model.Solicitante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SolicitanteMySQLDAO implements SolicitanteDAO {

    @Override
    public List<Solicitante> listar() {
        List<Solicitante> lista = new ArrayList<>();
        String sql = "SELECT ID_SOLICITANTE, NOMBRE, CORREO FROM SOLICITANTE ORDER BY ID_SOLICITANTE";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Solicitante(
                        rs.getString("ID_SOLICITANTE"),
                        rs.getString("NOMBRE"),
                        rs.getString("CORREO")
                ));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar solicitantes: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Solicitante buscarPorCodigo(String codigo) {
        String sql = "SELECT ID_SOLICITANTE, NOMBRE, CORREO FROM SOLICITANTE WHERE ID_SOLICITANTE = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Solicitante(
                            rs.getString("ID_SOLICITANTE"),
                            rs.getString("NOMBRE"),
                            rs.getString("CORREO")
                    );
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar solicitante: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public void guardar(Solicitante solicitante) {
        String sql = "INSERT INTO SOLICITANTE (ID_SOLICITANTE, NOMBRE, CORREO) VALUES (?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, solicitante.getCodigo());
            ps.setString(2, solicitante.getNombre());
            ps.setString(3, solicitante.getCorreo());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar el solicitante en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar solicitante: " + e.getMessage(), e);
        }
    }
}
