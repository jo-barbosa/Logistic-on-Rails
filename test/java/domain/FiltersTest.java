package domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link Filters} value object.
 *
 * <p>These tests verify the country normalization logic and the helper
 * that checks whether the country filter is set to the special value
 * {@code "ALL"}.</p>
 */
class FiltersTest {

    /**
     * When the constructor receives a null country, it should default to "ALL".
     */
    @Test
    void countryDefaultsToALLWhenNull() {
        Filters f = new Filters(TriState.ANY, TriState.ANY, null);
        assertEquals("ALL", f.country);
    }

    /**
     * The country code provided should be upper-cased by the constructor.
     */
    @Test
    void countryIsUpperCased() {
        Filters f = new Filters(TriState.ANY, TriState.ANY, "pt");
        assertEquals("PT", f.country);
    }

    /**
     * The helper {@link Filters#isCountryAll()} should return true when
     * the country is the special value "ALL".
     */
    @Test
    void isCountryAllHelperWorks() {
        Filters f = new Filters(TriState.ANY, TriState.ANY, "ALL");
        assertTrue(f.isCountryAll());
    }
}
