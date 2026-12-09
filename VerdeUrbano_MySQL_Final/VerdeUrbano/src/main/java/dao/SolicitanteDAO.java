package dao;

import model.Solicitante;

import java.util.List;

public interface SolicitanteDAO {
    List<Solicitante> listar();

    Solicitante buscarPorCodigo(String codigo);

    void guardar(Solicitante solicitante);
}
