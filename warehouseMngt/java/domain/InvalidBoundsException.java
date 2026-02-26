package domain;

/**
 * Thrown to indicate that provided geographic bounds are invalid.
 *
 * <p>This exception is used when latitude/longitude values are out of the
 * allowed range or when min/max bounds are inconsistent (for example,
 * min &gt; max).</p>
 */
public class InvalidBoundsException extends RuntimeException {
    @java.io.Serial
    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new InvalidBoundsException with the specified detail message.
     *
     * @param message the detail message explaining why the bounds are invalid
     */
    public InvalidBoundsException(String message) { super(message); }

    /**
     * Constructs a new InvalidBoundsException with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause the cause of this exception
     */
    @SuppressWarnings("unused")
    public InvalidBoundsException(String message, Throwable cause) { super(message, cause); }
}
