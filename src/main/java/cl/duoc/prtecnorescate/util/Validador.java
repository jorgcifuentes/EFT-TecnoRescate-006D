package cl.duoc.prtecnorescate.util;

import cl.duoc.prtecnorescate.exception.ValidacionException;
import java.util.regex.Pattern;

public final class Validador {

    private static final Pattern CODIGO_ORDEN = Pattern.compile("^REC-\\d{4}$");
    private static final Pattern CODIGO_SOLICITANTE = Pattern.compile("^ENT-\\d{4}$");
    private static final Pattern CORREO =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");

    private Validador() {
    }

    public static String textoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("El campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }

    public static String codigoOrden(String valor) {
        String codigo = textoObligatorio(valor, "código de la solicitud").toUpperCase();
        if (!CODIGO_ORDEN.matcher(codigo).matches()) {
            throw new ValidacionException(
                    "El código de la solicitud debe ser REC- seguido de cuatro dígitos (ej.: REC-0001).");
        }
        return codigo;
    }

    public static String codigoSolicitante(String valor) {
        String codigo = textoObligatorio(valor, "código del solicitante").toUpperCase();
        if (!CODIGO_SOLICITANTE.matcher(codigo).matches()) {
            throw new ValidacionException(
                    "El código del solicitante debe ser ENT- seguido de cuatro dígitos (ej.: ENT-0001).");
        }
        return codigo;
    }

    public static String correo(String valor) {
        String correo = textoObligatorio(valor, "correo del solicitante");
        if (!CORREO.matcher(correo).matches()) {
            throw new ValidacionException("El correo del solicitante no tiene un formato válido.");
        }
        return correo;
    }

    public static int rango(int valor, int minimo, int maximo, String campo) {
        if (valor < minimo || valor > maximo) {
            throw new ValidacionException(campo + " debe estar entre " + minimo + " y " + maximo + ".");
        }
        return valor;
    }
}