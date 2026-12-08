package model;

/**
 * Subclase concreta con atributos propios para solicitudes de Poda.
 */
public class Poda extends OrdenJardineria {
    private int plantas;
    private String altura;

    public Poda(String codigo, String descripcion, int cantidadVisitas,
                String estado, Solicitante solicitante,
                int plantas, String altura) {
        super(codigo, descripcion, cantidadVisitas, estado, solicitante);
        this.plantas = plantas;
        this.altura = altura;
    }

    public int getPlantas() {
        return plantas;
    }

    public void setPlantas(int v) {
        plantas = v;
    }

    public String getAltura() {
        return altura;
    }

    public void setAltura(String v) {
        altura = v;
    }

    @Override
    public String getTipo() {
        return "Poda";
    }

    @Override
    public String getDetalle() {
        return plantas + " plantas, altura " + altura;
    }

    /**
     * Regla de negocio C2:
     * cantidad de visitas x plantas x tarifa ($50 para baja, $150 para alta).
     */
    @Override
    public double calcularValor() {
        double tarifa = 0;
        if ("alta".equalsIgnoreCase(altura)) {
            tarifa = 150;
        } else if ("baja".equalsIgnoreCase(altura)) {
            tarifa = 50;
        }
        return getCantidadVisitas() * plantas * tarifa;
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
