package club.range.db;

/** Непроверяемое исключение уровня доступа к данным. */
public class DataException extends RuntimeException {
    public DataException(Throwable cause) {
        super(cause.getMessage(), cause);
    }
}
