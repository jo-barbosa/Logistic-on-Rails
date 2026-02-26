package dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StationDistDTOTest {

    @Test
    @DisplayName("Constructor and Getters should work")
    void testConstructorAndGetters() {

        String name = "Test Station";
        double dist = 123.45;
        String country = "PT";
        boolean isCity = true;

        StationDistDTO dto = new StationDistDTO(name, dist, country, isCity);

        assertEquals(name, dto.getName());
        assertEquals(dist, dto.getDistanceKm());
        assertEquals(country, dto.getCountry());
        assertEquals(isCity, dto.isCity());
    }
}