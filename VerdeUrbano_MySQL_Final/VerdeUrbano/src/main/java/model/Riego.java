package model;

public class Riego extends OrdenJardineria {
    private String sistema;
    private String sector;

    public Riego(String codigo, String descripcion, int cantidadVisitas,
                 String estado, Solicitante solicitante,
                 String sistema, String sector) {
        super(codigo, descripcion, cantidadVisitas, estado, solicitante);
        setSistema(sistema);
        setSector(sector);
    }

    public String getSistema() {
        return sistema;
    }

    public void setSistema(String v) {
        if (v == null) {
            throw new IllegalArgumentException("El sistema de riego es obligatorio (goteo o aspersion)");
        }
        String norm = v.trim().toLowerCase();
        if ("aspersion".equals(norm) || "aspersión".equals(norm)) {
            sistema = "aspersion";
        } else if ("goteo".equals(norm)) {
            sistema = "goteo";
        } else {
            throw new IllegalArgumentException("El sistema de riego debe ser goteo o aspersion");
        }
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String v) {
        if (v == null) {
            throw new IllegalArgumentException("El sector es obligatorio (interior o exterior)");
        }
        String norm = v.trim().toLowerCase();
        if (!"interior".equals(norm) && !"exterior".equals(norm)) {
            throw new IllegalArgumentException("El sector debe ser interior o exterior");
        }
        sector = norm;
    }

    @Override
    public String getTipo() {
        return "Riego";
    }

    @Override
    public String getDetalle() {
        return "sistema " + sistema + ", sector " + sector;
    }

    @Override
    public double calcularValor() {
        double tarifaSistema = "aspersion".equals(sistema) ? 3500 : 2000;
        double recargoSector = "exterior".equals(sector) ? 500 : 0;
        return getCantidadVisitas() * (tarifaSistema + recargoSector);
    }

    @Override
    public String obtenerResumen() {
        String nombreSolicitante = getSolicitante().getNombre();
        return getCodigo() + " - " + getTipo()
                + " | " + getDescripcion()
                + " | Visitas: " + getCantidadVisitas()
                + " | " + getDetalle()
                + " | Estado: " + getEstado()
                + " | Solicitante: " + nombreSolicitante
                + " | Valor: $" + (int) calcularValor();
    }
}
