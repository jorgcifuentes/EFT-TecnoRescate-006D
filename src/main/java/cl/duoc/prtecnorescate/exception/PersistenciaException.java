package cl.duoc.prtecnorescate.exception;

/** Se lanza cuando falla el acceso a la base de datos. */
public class PersistenciaException extends RuntimeException {
    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}