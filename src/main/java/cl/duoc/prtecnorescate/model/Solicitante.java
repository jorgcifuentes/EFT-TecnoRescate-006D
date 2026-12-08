package cl.duoc.prtecnorescate.model;

import cl.duoc.prtecnorescate.util.Validador;
import java.util.Objects;

/** Entidad relacionada. Una entidad tiene 0..N solicitudes (C4). */
public class Solicitante {
    private final String codigo;
    private final String nombre;
    private final String correo;

    public Solicitante(String codigo, String nombre, String correo) {
        this.codigo = Validador.codigoSolicitante(codigo);
        this.nombre = Validador.textoObligatorio(nombre, "nombre del solicitante");
        this.correo = Validador.correo(correo);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    @Override
    public boolean equals(Object otro) {
        return otro instanceof Solicitante s && codigo.equals(s.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
