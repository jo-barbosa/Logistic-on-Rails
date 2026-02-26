package dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import trees.AVL;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for RadiusSearchResultDTO.
 */
class RadiusSearchResultDTOTest {

    @Test
    @DisplayName("Constructor and getters should return correct instances")
    void testConstructorAndGetters() {
        AVL<RadiusSearchResultKeyDTO> fakeAvl = new AVL<>();
        DensitySummaryDTO fakeSummary = new DensitySummaryDTO();

        RadiusSearchResultDTO dto = new RadiusSearchResultDTO(fakeAvl, fakeSummary);

        assertSame(fakeAvl, dto.getStationsByDistance(), "Should return the exact AVL instance");
        assertSame(fakeSummary, dto.getSummary(), "Should return the exact summary instance");
    }

    @Test
    @DisplayName("toString() should include AVL size and summary")
    void testToStringIncludesDetails() {
        AVL<RadiusSearchResultKeyDTO> avl = new AVL<>();
        DensitySummaryDTO summary = new DensitySummaryDTO();
        RadiusSearchResultDTO dto = new RadiusSearchResultDTO(avl, summary);

        String str = dto.toString();
        assertTrue(str.contains("AVL size"), "String should mention AVL size");
        assertTrue(str.contains("Summary"), "String should mention summary");
    }
}