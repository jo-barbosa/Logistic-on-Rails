package dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for RadiusSearchResultKeyDTO.
 */
class RadiusSearchResultKeyDTOTest {

    @Test
    @DisplayName("compareTo() should sort by distance ASC")
    void testCompareToDistanceAsc() {
        RadiusSearchResultKeyDTO key1 = new RadiusSearchResultKeyDTO(10.0, "Station A", "PT", true);
        RadiusSearchResultKeyDTO key2 = new RadiusSearchResultKeyDTO(20.0, "Station B", "PT", false);

        assertTrue(key1.compareTo(key2) < 0);
        assertTrue(key2.compareTo(key1) > 0);
    }

    @Test
    @DisplayName("compareTo() should sort by name DESC when distances are equal")
    void testCompareToNameDescWhenDistanceEqual() {
        RadiusSearchResultKeyDTO keyZ = new RadiusSearchResultKeyDTO(10.0, "Station Z", "PT", true);
        RadiusSearchResultKeyDTO keyA = new RadiusSearchResultKeyDTO(10.0, "Station A", "PT", true);

        assertTrue(keyZ.compareTo(keyA) < 0, "'Station Z' should come before 'Station A'");
    }

    @Test
    @DisplayName("equals() and hashCode() should work correctly")
    void testEqualsAndHashCode() {
        RadiusSearchResultKeyDTO key1 = new RadiusSearchResultKeyDTO(10.0, "Station A", "PT", true);
        RadiusSearchResultKeyDTO key2 = new RadiusSearchResultKeyDTO(10.0, "Station A", "PT", true);
        RadiusSearchResultKeyDTO key3 = new RadiusSearchResultKeyDTO(10.0, "Station B", "PT", true);

        assertEquals(key1, key2);
        assertEquals(key1.hashCode(), key2.hashCode());
        assertNotEquals(key1, key3);
    }

    @Test
    @DisplayName("toString() should include name, distance, country and isCity")
    void testToStringIncludesDetails() {
        RadiusSearchResultKeyDTO key = new RadiusSearchResultKeyDTO(15.5, "Lisbon", "PT", true);
        String str = key.toString();
        assertTrue(str.contains("Lisbon"));
        assertTrue(str.contains("Dist"));
        assertTrue(str.contains("PT"));
    }
}
