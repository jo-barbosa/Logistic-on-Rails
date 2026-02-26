package dto;

import domain.Station;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DensitySummaryDTO.
 */
class DensitySummaryDTOTest {

    private Station createStation(String name, String country, boolean isCity) {
        return new Station(name, country, "Europe/Lisbon", "WET/GMT",
                38.0, -9.0, isCity, true, false);
    }

    @Test
    @DisplayName("New summary should be empty")
    void testNewSummaryIsEmpty() {
        DensitySummaryDTO summary = new DensitySummaryDTO();
        assertTrue(summary.getCountryCounts().isEmpty());
        assertTrue(summary.getTypeCounts().isEmpty());
    }

    @Test
    @DisplayName("addStation() should correctly count countries and types")
    void testAddStationCountsCorrectly() {
        DensitySummaryDTO summary = new DensitySummaryDTO();
        summary.addStation(createStation("Lisbon", "PT", true));
        summary.addStation(createStation("Sintra", "PT", false));
        summary.addStation(createStation("Madrid", "ES", true));

        assertEquals(2, summary.getCountryCounts().size());
        assertEquals(2, summary.getTypeCounts().size());
        assertEquals(2, summary.getCountryCounts().get("PT"));
        assertEquals(1, summary.getCountryCounts().get("ES"));
        assertEquals(2, summary.getTypeCounts().get("City"));
        assertEquals(1, summary.getTypeCounts().get("Other"));
    }

    @Test
    @DisplayName("addStation() should handle null station gracefully")
    void testAddStationNull() {
        DensitySummaryDTO summary = new DensitySummaryDTO();
        summary.addStation(null);
        assertTrue(summary.getCountryCounts().isEmpty());
        assertTrue(summary.getTypeCounts().isEmpty());
    }
}