package model;

/**
 * Subclase concreta con atributos propios para solicitudes de Riego.
 */
public class Riego extends OrdenJardineria {
    private String sistema;
    private String sector;

    public Riego(String codigo, String descripcion, int cantidadVisitas,
                 String estado, Solicitante solicitante,
                 String sistema, String sector) {
        super(codigo, descripcion, cantidadVisitas, estado, solicitante);
        this.sistema = sistema;
        this.sector = sector;
    }

    public String getSistema() {
        return sistema;
    }

    public void setSistema(String v) {
        sistema = v;
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String v) {
        sector = v;
    }

    @Override
    public String getTipo() {
        return "Riego";
    }

    @Override
    public String getDetalle() {
        return "sistema " + sistema + ", sector " + sector;
    }

    /**
     * Regla de negocio C2:
     * cantidad de visitas x (tarifa por sistema + recargo por sector).
     * goteo: $2.000; aspersión: $3.500; interior: $0; exterior: $500.
     */
    @Override
    public double calcularValor() {
        double tarifaSistema = 0;
        if ("goteo".equalsIgnoreCase(sistema)) {
            tarifaSistema = 2000;
        } else if ("aspersión".equalsIgnoreCase(sistema) || "aspersion".equalsIgnoreCase(sistema)) {
            tarifaSistema = 3500;
        }

        double recargoSector = 0;
        if ("exterior".equalsIgnoreCase(sector)) {
            recargoSector = 500;
        } else if ("interior".equalsIgnoreCase(sector)) {
            recargoSector = 0;
        }

        return getCantidadVisitas() * (tarifaSistema + recargoSector);
    }

    /**
     * Regla de negocio C3:
     * entrega una descripción de la solicitud con sus datos específicos.
     */
    @Override
    public String obtenerResumen() {
        String nombreSolicitante = getSolicitante() != null ? getSolicitante().getNombre() : "Sin solicitante";
        return String.format("[%s] %s - %s | Visitas: %d | %s | Estado: %s | Solicitante: %s | Valor: $%.0f",
                getCodigo(), getTipo(), getDescripcion(), getCantidadVisitas(),
                getDetalle(), getEstado(), nombreSolicitante, calcularValor());
    }
}
