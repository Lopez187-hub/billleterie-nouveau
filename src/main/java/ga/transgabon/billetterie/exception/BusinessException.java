package ga.transgabon.billetterie.exception;

/** Violation d'une règle de gestion métier. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
