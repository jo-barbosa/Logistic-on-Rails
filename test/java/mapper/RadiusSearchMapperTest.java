package mapper;

import dto.DensitySummaryDTO;
import dto.RadiusSearchResultDTO;
import dto.RadiusSearchResultKeyDTO;
import dto.StationDistDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import trees.AVL;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link RadiusSearchMapper}.
 *
 * Validates:
 * - Mapping from RadiusSearchResultKeyDTO to StationDistDTO
 * - Mapping from AVL + DensitySummaryDTO to RadiusSearchResultDTO
 */
class RadiusSearchMapperTest {

    private final RadiusSearchMapper mapper = new RadiusSearchMapper();

    @Test
    @DisplayName("toStationDistDTO() should correctly map all fields")
    void testToStationDistDTO() {
        // Arrange
        RadiusSearchResultKeyDTO key = new RadiusSearchResultKeyDTO(
                12.34, "Lisbon", "PT", true);

        // Act
        StationDistDTO dto = mapper.toStationDistDTO(key);

        // Assert
        assertNotNull(dto, "Mapped DTO should not be null");
        assertEquals("Lisbon", dto.getName(), "Name should match");
        assertEquals(12.34, dto.getDistanceKm(), 0.001, "Distance should match");
        assertEquals("PT", dto.getCountry(), "Country should match");
        assertTrue(dto.isCity(), "isCity should match");
    }

    @Test
    @DisplayName("toRadiusSearchResultDTO() should wrap AVL and summary correctly")
    void testToRadiusSearchResultDTO() {
        // Arrange
        AVL<RadiusSearchResultKeyDTO> avl = new AVL<>();
        DensitySummaryDTO summary = new DensitySummaryDTO();

        // Act
        RadiusSearchResultDTO resultDTO = mapper.toRadiusSearchResultDTO(avl, summary);

        // Assert
        assertNotNull(resultDTO, "Result DTO should not be null");
        assertSame(avl, resultDTO.getStationsByDistance(), "AVL instance should be preserved");
        assertSame(summary, resultDTO.getSummary(), "Summary instance should be preserved");
    }
}