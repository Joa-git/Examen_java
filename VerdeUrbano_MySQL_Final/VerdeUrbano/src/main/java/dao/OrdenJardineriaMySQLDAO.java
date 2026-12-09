package dao;

import conexion.ConexionBD;
import model.OrdenJardineria;
import model.Poda;
import model.Riego;
import model.Solicitante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrdenJardineriaMySQLDAO implements OrdenJardineriaDAO {

    private static final String SQL_LISTAR =
            "SELECT s.ID_SOLICITUD, s.DESCRIPCION, s.ESTADO, s.ID_PODA, s.ID_RIEGO, " +
            "       p.CANT_PLANTAS, p.ALTURA, p.CANT_VISITAS AS PODA_VISITAS, " +
            "       r.SISTEMA, r.SECTOR, r.CANT_VISITAS AS RIEGO_VISITAS, " +
            "       sol.ID_SOLICITANTE, sol.NOMBRE AS SOL_NOMBRE, sol.CORREO AS SOL_CORREO " +
            "FROM SOLICITUD s " +
            "JOIN SOLICITANTE sol ON s.ID_SOLICITANTE = sol.ID_SOLICITANTE " +
            "LEFT JOIN PODA p ON s.ID_PODA = p.ID_PODA " +
            "LEFT JOIN RIEGO r ON s.ID_RIEGO = r.ID_RIEGO " +
            "ORDER BY s.ID_SOLICITUD";

    private static final String SQL_BUSCAR =
            "SELECT s.ID_SOLICITUD, s.DESCRIPCION, s.ESTADO, s.ID_PODA, s.ID_RIEGO, " +
            "       p.CANT_PLANTAS, p.ALTURA, p.CANT_VISITAS AS PODA_VISITAS, " +
            "       r.SISTEMA, r.SECTOR, r.CANT_VISITAS AS RIEGO_VISITAS, " +
            "       sol.ID_SOLICITANTE, sol.NOMBRE AS SOL_NOMBRE, sol.CORREO AS SOL_CORREO " +
            "FROM SOLICITUD s " +
            "JOIN SOLICITANTE sol ON s.ID_SOLICITANTE = sol.ID_SOLICITANTE " +
            "LEFT JOIN PODA p ON s.ID_PODA = p.ID_PODA " +
            "LEFT JOIN RIEGO r ON s.ID_RIEGO = r.ID_RIEGO " +
            "WHERE s.ID_SOLICITUD = ?";

    @Override
    public List<OrdenJardineria> listar() {
        List<OrdenJardineria> lista = new ArrayList<>();
        Map<String, Solicitante> solicitantesCache = new HashMap<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearOrden(rs, solicitantesCache));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar solicitudes desde MySQL: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public OrdenJardineria buscarPorCodigo(String codigo) {
        Map<String, Solicitante> cache = new HashMap<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearOrden(rs, cache);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar solicitud por código: " + e.getMessage(), e);
        }
        return null;
    }

    private OrdenJardineria mapearOrden(ResultSet rs, Map<String, Solicitante> cache) throws SQLException {
        String codSol = rs.getString("ID_SOLICITANTE");
        Solicitante sol = cache.get(codSol);
        if (sol == null) {
            sol = new Solicitante(codSol, rs.getString("SOL_NOMBRE"), rs.getString("SOL_CORREO"));
            cache.put(codSol, sol);
        }

        String codigo = rs.getString("ID_SOLICITUD");
        String descripcion = rs.getString("DESCRIPCION");
        String estado = rs.getString("ESTADO");

        Number idPoda = (Number) rs.getObject("ID_PODA");
        Number idRiego = (Number) rs.getObject("ID_RIEGO");

        if (idPoda != null) {
            int plantas = rs.getInt("CANT_PLANTAS");
            String altura = rs.getString("ALTURA");
            int visitas = rs.getInt("PODA_VISITAS");
            return new Poda(codigo, descripcion, visitas, estado, sol, plantas, altura);
        } else if (idRiego != null) {
            String sistema = rs.getString("SISTEMA");
            String sector = rs.getString("SECTOR");
            int visitas = rs.getInt("RIEGO_VISITAS");
            return new Riego(codigo, descripcion, visitas, estado, sol, sistema, sector);
        }
        throw new PersistenciaException("Solicitud sin registro asociado en PODA o RIEGO: " + codigo);
    }

    private int siguienteId(Connection conn, String columna, String tabla) throws SQLException {
        String sql = "SELECT IFNULL(MAX(" + columna + "), 0) + 1 FROM " + tabla;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    @Override
    public void guardar(OrdenJardineria orden) {
        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Integer idPoda = null;
                Integer idRiego = null;

                if (orden instanceof Poda poda) {
                    idPoda = siguienteId(conn, "ID_PODA", "PODA");
                    String sqlPoda = "INSERT INTO PODA (ID_PODA, CANT_PLANTAS, ALTURA, CANT_VISITAS) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement psPoda = conn.prepareStatement(sqlPoda)) {
                        psPoda.setInt(1, idPoda);
                        psPoda.setInt(2, poda.getPlantas());
                        psPoda.setString(3, poda.getAltura());
                        psPoda.setInt(4, poda.getCantidadVisitas());
                        psPoda.executeUpdate();
                    }
                } else if (orden instanceof Riego riego) {
                    idRiego = siguienteId(conn, "ID_RIEGO", "RIEGO");
                    String sqlRiego = "INSERT INTO RIEGO (ID_RIEGO, SISTEMA, SECTOR, CANT_VISITAS) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement psRiego = conn.prepareStatement(sqlRiego)) {
                        psRiego.setInt(1, idRiego);
                        psRiego.setString(2, riego.getSistema());
                        psRiego.setString(3, riego.getSector());
                        psRiego.setInt(4, riego.getCantidadVisitas());
                        psRiego.executeUpdate();
                    }
                } else {
                    throw new PersistenciaException("Subtipo de orden no soportado.");
                }

                String sqlSolicitud = "INSERT INTO SOLICITUD (ID_SOLICITUD, ID_PODA, ID_RIEGO, DESCRIPCION, ESTADO, PRECIO, ID_SOLICITANTE) VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement psSol = conn.prepareStatement(sqlSolicitud)) {
                    psSol.setString(1, orden.getCodigo());
                    if (idPoda != null) {
                        psSol.setInt(2, idPoda);
                    } else {
                        psSol.setNull(2, Types.INTEGER);
                    }
                    if (idRiego != null) {
                        psSol.setInt(3, idRiego);
                    } else {
                        psSol.setNull(3, Types.INTEGER);
                    }
                    psSol.setString(4, orden.getDescripcion());
                    psSol.setString(5, orden.getEstado());
                    psSol.setDouble(6, orden.calcularValor());
                    psSol.setString(7, orden.getSolicitante().getCodigo());

                    int filas = psSol.executeUpdate();
                    if (filas == 0) {
                        throw new PersistenciaException("No se pudo insertar la solicitud en la base de datos.");
                    }
                }

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof PersistenciaException pe) {
                    throw pe;
                }
                throw new PersistenciaException("Error al guardar la solicitud en MySQL: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error de conexión al guardar la solicitud: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(OrdenJardineria orden) {
        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Integer idPodaActual = null;
                Integer idRiegoActual = null;

                String sqlRefs = "SELECT ID_PODA, ID_RIEGO FROM SOLICITUD WHERE ID_SOLICITUD = ?";
                try (PreparedStatement psRefs = conn.prepareStatement(sqlRefs)) {
                    psRefs.setString(1, orden.getCodigo());
                    try (ResultSet rs = psRefs.executeQuery()) {
                        if (!rs.next()) {
                            throw new PersistenciaException("No se encontró la solicitud para actualizar: " + orden.getCodigo());
                        }
                        Number p = (Number) rs.getObject("ID_PODA");
                        Number r = (Number) rs.getObject("ID_RIEGO");
                        if (p != null) idPodaActual = p.intValue();
                        if (r != null) idRiegoActual = r.intValue();
                    }
                }

                Integer nuevoIdPoda = null;
                Integer nuevoIdRiego = null;

                if (orden instanceof Poda poda) {
                    if (idPodaActual != null) {
                        nuevoIdPoda = idPodaActual;
                        String sqlUpPoda = "UPDATE PODA SET CANT_PLANTAS = ?, ALTURA = ?, CANT_VISITAS = ? WHERE ID_PODA = ?";
                        try (PreparedStatement psUp = conn.prepareStatement(sqlUpPoda)) {
                            psUp.setInt(1, poda.getPlantas());
                            psUp.setString(2, poda.getAltura());
                            psUp.setInt(3, poda.getCantidadVisitas());
                            psUp.setInt(4, nuevoIdPoda);
                            psUp.executeUpdate();
                        }
                    } else {
                        nuevoIdPoda = siguienteId(conn, "ID_PODA", "PODA");
                        String sqlInsPoda = "INSERT INTO PODA (ID_PODA, CANT_PLANTAS, ALTURA, CANT_VISITAS) VALUES (?, ?, ?, ?)";
                        try (PreparedStatement psIns = conn.prepareStatement(sqlInsPoda)) {
                            psIns.setInt(1, nuevoIdPoda);
                            psIns.setInt(2, poda.getPlantas());
                            psIns.setString(3, poda.getAltura());
                            psIns.setInt(4, poda.getCantidadVisitas());
                            psIns.executeUpdate();
                        }
                    }
                } else if (orden instanceof Riego riego) {
                    if (idRiegoActual != null) {
                        nuevoIdRiego = idRiegoActual;
                        String sqlUpRiego = "UPDATE RIEGO SET SISTEMA = ?, SECTOR = ?, CANT_VISITAS = ? WHERE ID_RIEGO = ?";
                        try (PreparedStatement psUp = conn.prepareStatement(sqlUpRiego)) {
                            psUp.setString(1, riego.getSistema());
                            psUp.setString(2, riego.getSector());
                            psUp.setInt(3, riego.getCantidadVisitas());
                            psUp.setInt(4, nuevoIdRiego);
                            psUp.executeUpdate();
                        }
                    } else {
                        nuevoIdRiego = siguienteId(conn, "ID_RIEGO", "RIEGO");
                        String sqlInsRiego = "INSERT INTO RIEGO (ID_RIEGO, SISTEMA, SECTOR, CANT_VISITAS) VALUES (?, ?, ?, ?)";
                        try (PreparedStatement psIns = conn.prepareStatement(sqlInsRiego)) {
                            psIns.setInt(1, nuevoIdRiego);
                            psIns.setString(2, riego.getSistema());
                            psIns.setString(3, riego.getSector());
                            psIns.setInt(4, riego.getCantidadVisitas());
                            psIns.executeUpdate();
                        }
                    }
                }

                String sqlUpSol = "UPDATE SOLICITUD SET ID_PODA = ?, ID_RIEGO = ?, DESCRIPCION = ?, ESTADO = ?, PRECIO = ?, ID_SOLICITANTE = ? WHERE ID_SOLICITUD = ?";
                try (PreparedStatement psSol = conn.prepareStatement(sqlUpSol)) {
                    if (nuevoIdPoda != null) {
                        psSol.setInt(1, nuevoIdPoda);
                    } else {
                        psSol.setNull(1, Types.INTEGER);
                    }
                    if (nuevoIdRiego != null) {
                        psSol.setInt(2, nuevoIdRiego);
                    } else {
                        psSol.setNull(2, Types.INTEGER);
                    }
                    psSol.setString(3, orden.getDescripcion());
                    psSol.setString(4, orden.getEstado());
                    psSol.setDouble(5, orden.calcularValor());
                    psSol.setString(6, orden.getSolicitante().getCodigo());
                    psSol.setString(7, orden.getCodigo());
                    psSol.executeUpdate();
                }

                if (nuevoIdPoda != null && idRiegoActual != null) {
                    try (PreparedStatement psDelR = conn.prepareStatement("DELETE FROM RIEGO WHERE ID_RIEGO = ?")) {
                        psDelR.setInt(1, idRiegoActual);
                        psDelR.executeUpdate();
                    }
                }
                if (nuevoIdRiego != null && idPodaActual != null) {
                    try (PreparedStatement psDelP = conn.prepareStatement("DELETE FROM PODA WHERE ID_PODA = ?")) {
                        psDelP.setInt(1, idPodaActual);
                        psDelP.executeUpdate();
                    }
                }

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof PersistenciaException pe) {
                    throw pe;
                }
                throw new PersistenciaException("Error al actualizar la solicitud en MySQL: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error de conexión al actualizar la solicitud: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) {
        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Integer idPoda = null;
                Integer idRiego = null;

                String sqlRefs = "SELECT ID_PODA, ID_RIEGO FROM SOLICITUD WHERE ID_SOLICITUD = ?";
                try (PreparedStatement psRefs = conn.prepareStatement(sqlRefs)) {
                    psRefs.setString(1, codigo);
                    try (ResultSet rs = psRefs.executeQuery()) {
                        if (!rs.next()) {
                            throw new PersistenciaException("No se encontró la solicitud para eliminar: " + codigo);
                        }
                        Number p = (Number) rs.getObject("ID_PODA");
                        Number r = (Number) rs.getObject("ID_RIEGO");
                        if (p != null) idPoda = p.intValue();
                        if (r != null) idRiego = r.intValue();
                    }
                }

                try (PreparedStatement psDelSol = conn.prepareStatement("DELETE FROM SOLICITUD WHERE ID_SOLICITUD = ?")) {
                    psDelSol.setString(1, codigo);
                    psDelSol.executeUpdate();
                }

                if (idPoda != null) {
                    try (PreparedStatement psDelPoda = conn.prepareStatement("DELETE FROM PODA WHERE ID_PODA = ?")) {
                        psDelPoda.setInt(1, idPoda);
                        psDelPoda.executeUpdate();
                    }
                }
                if (idRiego != null) {
                    try (PreparedStatement psDelRiego = conn.prepareStatement("DELETE FROM RIEGO WHERE ID_RIEGO = ?")) {
                        psDelRiego.setInt(1, idRiego);
                        psDelRiego.executeUpdate();
                    }
                }

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof PersistenciaException pe) {
                    throw pe;
                }
                throw new PersistenciaException("Error al eliminar la solicitud en MySQL: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error de conexión al eliminar la solicitud: " + e.getMessage(), e);
        }
    }
}
