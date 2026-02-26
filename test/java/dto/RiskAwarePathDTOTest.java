package dto;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RiskAwarePathDTOTest {

    @Test
    void testToString_Success() {
        // Arrange
        List<String> pathNames = Arrays.asList("Station A", "Station B", "Station C");
        RiskAwarePathDTO dto = new RiskAwarePathDTO("10", "20", pathNames, 123.456, false);

        // Act
        String result = dto.toString();

        // Assert
        assertTrue(result.contains("Source: 10"));
        assertTrue(result.contains("Target: 20"));
        assertTrue(result.contains("123,46"), "Should format cost to 2 decimal places");
        assertTrue(result.contains("Station A -> Station B -> Station C"));
    }

    @Test
    void testToString_NegativeCycle() {
        // Arrange
        List<String> pathNames = Arrays.asList("LoopA", "LoopB", "LoopA");
        RiskAwarePathDTO dto = new RiskAwarePathDTO("1", "2", pathNames, Double.NEGATIVE_INFINITY, true);

        // Act
        String result = dto.toString();

        // Assert
        assertTrue(result.contains("WARNING"));
        assertTrue(result.contains("Negative Cycle"));
        assertTrue(result.contains("LoopA -> LoopB -> LoopA"));
    }

    @Test
    void testToString_Unreachable() {
        // Arrange
        RiskAwarePathDTO dto = new RiskAwarePathDTO("1", "2", Collections.emptyList(), Double.MAX_VALUE, false);

        // Act
        String result = dto.toString();

        // Assert
        assertTrue(result.contains("No path found"));
    }
}