package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

public class Solicitante {
    private static final Pattern PATRON_CODIGO = Pattern.compile("^ENT-\\d{4}$");
    private static final Pattern PATRON_CORREO = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final String codigo;
    private String nombre;
    private String correo;
    private final List<OrdenJardineria> solicitudes;

    public Solicitante(String codigo, String nombre, String correo) {
        if (codigo == null || !PATRON_CODIGO.matcher(codigo.trim()).matches()) {
            throw new IllegalArgumentException("Código de solicitante inválido (ej: ENT-0001)");
        }
        this.codigo = codigo.trim();
        setNombre(nombre);
        setCorreo(correo);
        this.solicitudes = new ArrayList<>();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String v) {
        if (v == null || v.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del solicitante es obligatorio");
        }
        nombre = v.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String v) {
        if (v == null || !PATRON_CORREO.matcher(v.trim()).matches()) {
            throw new IllegalArgumentException("El correo del solicitante es obligatorio y debe ser válido");
        }
        correo = v.trim();
    }

    public List<OrdenJardineria> getSolicitudes() {
        return Collections.unmodifiableList(solicitudes);
    }

    public void agregarSolicitud(OrdenJardineria orden) {
        if (orden == null) {
            throw new IllegalArgumentException("La solicitud no puede ser nula");
        }
        if (orden.getSolicitante() != this) {
            orden.setSolicitante(this);
            return;
        }
        if (!solicitudes.contains(orden)) {
            solicitudes.add(orden);
        }
    }

    void removerSolicitud(OrdenJardineria orden) {
        solicitudes.remove(orden);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Solicitante that)) return false;
        return Objects.equals(codigo, that.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return nombre + " (" + codigo + ")";
    }
}
