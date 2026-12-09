package model;

public class Poda extends OrdenJardineria {
    private int plantas;
    private String altura;

    public Poda(String codigo, String descripcion, int cantidadVisitas,
                String estado, Solicitante solicitante,
                int plantas, String altura) {
        super(codigo, descripcion, cantidadVisitas, estado, solicitante);
        setPlantas(plantas);
        setAltura(altura);
    }

    public int getPlantas() {
        return plantas;
    }

    public void setPlantas(int v) {
        if (v < 1 || v > 500) {
            throw new IllegalArgumentException("La cantidad de plantas debe estar entre 1 y 500");
        }
        plantas = v;
    }

    public String getAltura() {
        return altura;
    }

    public void setAltura(String v) {
        if (v == null) {
            throw new IllegalArgumentException("La altura es obligatoria (bajo o alto)");
        }
        String norm = v.trim().toLowerCase();
        if ("baja".equals(norm) || "bajo".equals(norm)) {
            altura = "bajo";
        } else if ("alta".equals(norm) || "alto".equals(norm)) {
            altura = "alto";
        } else {
            throw new IllegalArgumentException("La altura debe ser bajo o alto");
        }
    }

    @Override
    public String getTipo() {
        return "Poda";
    }

    @Override
    public String getDetalle() {
        return plantas + " plantas, altura " + altura;
    }

    @Override
    public double calcularValor() {
        double tarifa = "alto".equals(altura) ? 150 : 50;
        return getCantidadVisitas() * plantas * tarifa;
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
