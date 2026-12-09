package dao;

import model.OrdenJardineria;

import java.util.List;

public interface OrdenJardineriaDAO {
    List<OrdenJardineria> listar();

    OrdenJardineria buscarPorCodigo(String codigo);

    void guardar(OrdenJardineria orden);

    void actualizar(OrdenJardineria orden);

    void eliminar(String codigo);
}
