package cl.duoc.prtecnorescate.exception;

/** Se lanza cuando una operación viola la regla R1 de estados. */
public class EstadoInvalidoException extends RuntimeException {
    public EstadoInvalidoException(String message) {
        super(message);
    }
}
