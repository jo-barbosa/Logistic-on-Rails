package domain;

/**
 * Thrown to indicate that a provided filter value is invalid.
 *
 * <p>This exception is used when one of the filter parameters cannot be
 * interpreted or is outside the allowed set (for example an unsupported
 * country code).</p>
 */
public class InvalidFilterException extends RuntimeException {
    @java.io.Serial
    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new InvalidFilterException with the specified detail message.
     *
     * @param message the detail message explaining why the filter is invalid
     */
    public InvalidFilterException(String message) { super(message); }

    /**
     * Constructs a new InvalidFilterException with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause the cause of this exception
     */
    @SuppressWarnings("unused")
    public InvalidFilterException(String message, Throwable cause) { super(message, cause); }
}
