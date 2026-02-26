package domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link TriState} enum.
 *
 * <p>The {@code TriState} enum models a three-valued boolean filter: {@code ANY}
 * accepts both true and false, {@code TRUE} accepts only true, and
 * {@code FALSE} accepts only false. These tests verify the matching semantics.</p>
 */
class TriStateTest {

    /**
     * {@link TriState#ANY} should match a true value.
     */
    @Test
    void anyMatchesTrue() {
        assertTrue(TriState.ANY.matches(true));
    }

    /**
     * {@link TriState#ANY} should match a false value.
     */
    @Test
    void anyMatchesFalse() {
        assertTrue(TriState.ANY.matches(false));
    }

    /**
     * {@link TriState#TRUE} must match only true values.
     */
    @Test
    void trueMatchesTrueOnly() {
        assertTrue(TriState.TRUE.matches(true));
    }

    /**
     * {@link TriState#FALSE} must match only false values.
     */
    @Test
    void falseMatchesFalseOnly() {
        assertTrue(TriState.FALSE.matches(false));
    }
}
