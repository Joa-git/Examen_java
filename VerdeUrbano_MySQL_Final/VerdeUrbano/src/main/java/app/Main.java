package app;

import model.OrdenJardineria;
import model.Poda;
import model.Riego;
import model.Solicitante;

public class Main {
    public static void main(String[] args) {
        Solicitante s1 = new Solicitante("ENT-0001", "Parque Central", "contacto@parquecentral.cl");

        OrdenJardineria o1 = new Poda("JAR-0001", "Poda de árboles altos", 2,
                OrdenJardineria.ESTADO_PENDIENTE, s1, 10, "alto");
        OrdenJardineria o2 = new Riego("JAR-0002", "Instalación y mantención de riego", 3,
                OrdenJardineria.ESTADO_PENDIENTE, s1, "aspersion", "exterior");

        for (OrdenJardineria orden : s1.getSolicitudes()) {
            System.out.println(orden.obtenerResumen());
        }

        o1.cambiarEstado(OrdenJardineria.ESTADO_EN_PROCESO);
        o1.cambiarEstado(OrdenJardineria.ESTADO_FINALIZADA);
        System.out.println("Estado final de o1: " + o1.getEstado());

        try {
            o2.cambiarEstado(OrdenJardineria.ESTADO_FINALIZADA);
        } catch (IllegalArgumentException e) {
            System.out.println("Regla R1 capturada: " + e.getMessage());
        }

        try {
            new Poda("BAD-1", "", 200, "pendiente", s1, 900, "media");
        } catch (IllegalArgumentException e) {
            System.out.println("Validación C7 capturada: " + e.getMessage());
        }
    }
}
