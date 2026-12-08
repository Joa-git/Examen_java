package app;

import model.OrdenJardineria;
import model.Poda;
import model.Riego;
import model.Solicitante;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase de prueba en consola para verificar el modelo de negocio C1 a C3.
 */
public class Main {
    public static void main(String[] args) {
        Solicitante solicitante = new Solicitante("ENT-0001", "Parque Central", "contacto@parquecentral.cl");

        List<OrdenJardineria> ordenes = new ArrayList<>();
        ordenes.add(new Poda("JAR-0001", "Poda de árboles altos", 2, "Pendiente", solicitante, 10, "alta"));
        ordenes.add(new Riego("JAR-0002", "Instalación y mantención de riego", 3, "Pendiente", solicitante, "aspersión", "exterior"));

        for (OrdenJardineria orden : ordenes) {
            System.out.println(orden.obtenerResumen());
        }
    }
}
