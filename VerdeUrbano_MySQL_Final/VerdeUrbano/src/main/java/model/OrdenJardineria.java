package model;

import java.util.regex.Pattern;

public abstract class OrdenJardineria implements Resumible {
    public static final String ESTADO_PENDIENTE = "pendiente";
    public static final String ESTADO_EN_PROCESO = "en proceso";
    public static final String ESTADO_FINALIZADA = "finalizada";

    private static final Pattern PATRON_CODIGO = Pattern.compile("^JAR-\\d{4}$");

    private final String codigo;
    private String descripcion;
    private int cantidadVisitas;
    private String estado;
    private Solicitante solicitante;

    protected OrdenJardineria(String codigo, String descripcion, int cantidadVisitas,
                              String estado, Solicitante solicitante) {
        if (codigo == null || !PATRON_CODIGO.matcher(codigo.trim()).matches()) {
            throw new IllegalArgumentException("Código de solicitud inválido (ej: JAR-0001)");
        }
        this.codigo = codigo.trim();
        setDescripcion(descripcion);
        setCantidadVisitas(cantidadVisitas);
        setEstadoInicialOActual(estado);
        setSolicitante(solicitante);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String v) {
        if (v == null || v.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción es obligatoria");
        }
        descripcion = v.trim();
    }

    public int getCantidadVisitas() {
        return cantidadVisitas;
    }

    public void setCantidadVisitas(int v) {
        if (v < 1 || v > 100) {
            throw new IllegalArgumentException("La cantidad de visitas debe estar entre 1 y 100");
        }
        cantidadVisitas = v;
    }

    public String getEstado() {
        return estado;
    }

    private void setEstadoInicialOActual(String v) {
        if (v == null || v.trim().isEmpty()) {
            this.estado = ESTADO_PENDIENTE;
            return;
        }
        String normalizado = v.trim().toLowerCase();
        if (!ESTADO_PENDIENTE.equals(normalizado)
                && !ESTADO_EN_PROCESO.equals(normalizado)
                && !ESTADO_FINALIZADA.equals(normalizado)) {
            throw new IllegalArgumentException("Estado inválido (pendiente, en proceso o finalizada)");
        }
        this.estado = normalizado;
    }

    public void cambiarEstado(String nuevoEstado) {
        if (nuevoEstado == null || nuevoEstado.trim().isEmpty()) {
            throw new IllegalArgumentException("El estado es obligatorio");
        }
        String destino = nuevoEstado.trim().toLowerCase();
        if (destino.equals(this.estado)) {
            return;
        }
        if (ESTADO_FINALIZADA.equals(this.estado)) {
            throw new IllegalArgumentException("Una solicitud finalizada no puede cambiar de estado");
        }
        if (ESTADO_PENDIENTE.equals(this.estado) && ESTADO_EN_PROCESO.equals(destino)) {
            this.estado = ESTADO_EN_PROCESO;
            return;
        }
        if (ESTADO_EN_PROCESO.equals(this.estado) && ESTADO_FINALIZADA.equals(destino)) {
            this.estado = ESTADO_FINALIZADA;
            return;
        }
        throw new IllegalArgumentException("Solo se permite avanzar al estado siguiente (pendiente -> en proceso -> finalizada)");
    }

    public String getSiguienteEstado() {
        if (ESTADO_PENDIENTE.equals(estado)) {
            return ESTADO_EN_PROCESO;
        }
        if (ESTADO_EN_PROCESO.equals(estado)) {
            return ESTADO_FINALIZADA;
        }
        return null;
    }

    public boolean estaFinalizada() {
        return ESTADO_FINALIZADA.equals(estado);
    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(Solicitante v) {
        if (v == null) {
            throw new IllegalArgumentException("Debe asociar un solicitante");
        }
        if (this.solicitante != null && this.solicitante != v) {
            this.solicitante.removerSolicitud(this);
        }
        this.solicitante = v;
        v.agregarSolicitud(this);
    }

    public abstract String getTipo();

    public abstract String getDetalle();

    public abstract double calcularValor();
}
