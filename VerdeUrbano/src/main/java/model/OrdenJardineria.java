package model;

/**
 * Clase abstracta: atributos comunes y polimorfismo para órdenes de jardinería.
 */
public abstract class OrdenJardineria implements Resumible {
    private String codigo;
    private String descripcion;
    private int cantidadVisitas;
    private String estado;
    private Solicitante solicitante;

    protected OrdenJardineria(String codigo, String descripcion, int cantidadVisitas,
                              String estado, Solicitante solicitante) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadVisitas = cantidadVisitas;
        this.estado = estado;
        this.solicitante = solicitante;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String v) {
        codigo = v;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String v) {
        descripcion = v;
    }

    public int getCantidadVisitas() {
        return cantidadVisitas;
    }

    public void setCantidadVisitas(int v) {
        cantidadVisitas = v;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String v) {
        estado = v;
    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(Solicitante v) {
        solicitante = v;
    }

    public abstract String getTipo();

    public abstract String getDetalle();

    public abstract double calcularValor();
}
