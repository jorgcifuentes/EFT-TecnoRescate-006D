package cl.duoc.prtecnorescate.util;

import java.util.Locale;

/** Formato de valores monetarios en pesos chilenos. */
public final class Formato {

    private Formato() {
    }

    /** Ejemplo: 12000 -> "$12.000". */
    public static String clp(long valor) {
        return String.format(Locale.of("es", "CL"), "$%,d", valor);
    }
}