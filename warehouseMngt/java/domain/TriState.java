package domain;

/**
 * TriState represents a three-valued boolean filter used by search and filter APIs.
 *
 * <p>ANY means "do not filter" (matches both {@code true} and {@code false}).
 * TRUE matches only {@code true} values. FALSE matches only {@code false} values.</p>
 *
 * @since 1.0
 */
public enum TriState {
    ANY, TRUE, FALSE;

    /**
     * Returns true if the given value matches this TriState.
     *
     * @param value the boolean value to test
     * @return {@code true} when this TriState accepts the provided value, {@code false} otherwise
     */
    public boolean matches(boolean value) {
        return this == ANY || (this == TRUE && value) || (this == FALSE && !value);
    }
}
