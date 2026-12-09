package repository;

import dao.OrdenJardineriaDAO;
import dao.SolicitanteDAO;
import model.OrdenJardineria;
import model.Solicitante;

import java.util.List;

public class VerdeUrbanoRepository {
    private final OrdenJardineriaDAO ordenDAO;
    private final SolicitanteDAO solicitanteDAO;

    public VerdeUrbanoRepository(OrdenJardineriaDAO ordenDAO, SolicitanteDAO solicitanteDAO) {
        this.ordenDAO = ordenDAO;
        this.solicitanteDAO = solicitanteDAO;
    }

    public List<OrdenJardineria> listarOrdenes() {
        return ordenDAO.listar();
    }

    public List<Solicitante> listarSolicitantes() {
        return solicitanteDAO.listar();
    }

    public void registrarSolicitante(Solicitante solicitante) {
        if (solicitanteDAO.buscarPorCodigo(solicitante.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe un solicitante con el código " + solicitante.getCodigo());
        }
        solicitanteDAO.guardar(solicitante);
    }

    public void registrarOrden(OrdenJardineria orden) {
        if (ordenDAO.buscarPorCodigo(orden.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe una solicitud con el código " + orden.getCodigo());
        }
        if (!OrdenJardineria.ESTADO_PENDIENTE.equals(orden.getEstado())) {
            throw new IllegalArgumentException("Toda solicitud nueva debe iniciar en estado pendiente");
        }
        if (solicitanteDAO.buscarPorCodigo(orden.getSolicitante().getCodigo()) == null) {
            solicitanteDAO.guardar(orden.getSolicitante());
        }
        ordenDAO.guardar(orden);
    }

    public void actualizarOrden(OrdenJardineria ordenEditada) {
        OrdenJardineria actual = ordenDAO.buscarPorCodigo(ordenEditada.getCodigo());
        if (actual == null) {
            throw new IllegalArgumentException("No existe la solicitud " + ordenEditada.getCodigo());
        }
        if (actual.estaFinalizada()) {
            throw new IllegalArgumentException("Una solicitud finalizada no puede editarse");
        }
        actual.cambiarEstado(ordenEditada.getEstado());

        if (solicitanteDAO.buscarPorCodigo(ordenEditada.getSolicitante().getCodigo()) == null) {
            solicitanteDAO.guardar(ordenEditada.getSolicitante());
        }
        ordenDAO.actualizar(ordenEditada);
    }

    public void avanzarEstadoOrden(OrdenJardineria orden) {
        OrdenJardineria actual = ordenDAO.buscarPorCodigo(orden.getCodigo());
        if (actual == null) {
            throw new IllegalArgumentException("No existe la solicitud " + orden.getCodigo());
        }
        String siguiente = actual.getSiguienteEstado();
        if (siguiente == null) {
            throw new IllegalArgumentException("La solicitud " + actual.getCodigo() + " ya está finalizada");
        }
        actual.cambiarEstado(siguiente);
        ordenDAO.actualizar(actual);
    }

    public void eliminarOrden(OrdenJardineria orden) {
        OrdenJardineria actual = ordenDAO.buscarPorCodigo(orden.getCodigo());
        if (actual == null) {
            throw new IllegalArgumentException("No existe la solicitud " + orden.getCodigo());
        }
        if (actual.estaFinalizada()) {
            throw new IllegalArgumentException("Una solicitud finalizada no puede eliminarse");
        }
        ordenDAO.eliminar(orden.getCodigo());
    }
}
