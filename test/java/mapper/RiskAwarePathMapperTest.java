package mapper;

import domain.StationVertex;
import dto.RiskAwarePathDTO;
import org.junit.jupiter.api.Test;
import service.RiskAwarePathService.PathResult;

import java.util.LinkedList;

import static org.junit.jupiter.api.Assertions.*;

class RiskAwarePathMapperTest {

    @Test
    void testToDTO_NormalPath() {
        // Arrange
        LinkedList<StationVertex> path = new LinkedList<>();
        path.add(new StationVertex(1, "A", 0,0,0,0));
        path.add(new StationVertex(2, "B", 0,0,0,0));

        PathResult result = new PathResult(path, 50.0, false);

        // Act
        RiskAwarePathDTO dto = RiskAwarePathMapper.toDTO(result, "1", "2");

        // Assert
        assertNotNull(dto);
        String output = dto.toString();
        assertTrue(output.contains("Source: 1"));
        assertTrue(output.contains("Target: 2"));
        assertTrue(output.contains("Cost (Distance + Penalty): 50,00"));
        assertTrue(output.contains("A -> B"));
    }

    @Test
    void testToDTO_NegativeCycle() {
        // Arrange
        LinkedList<StationVertex> cyclePath = new LinkedList<>();
        cyclePath.add(new StationVertex(3, "C", 0,0,0,0));
        cyclePath.add(new StationVertex(3, "C", 0,0,0,0));

        PathResult result = new PathResult(cyclePath, Double.NEGATIVE_INFINITY, true);

        // Act
        RiskAwarePathDTO dto = RiskAwarePathMapper.toDTO(result, "1", "2");

        // Assert
        String output = dto.toString();
        assertTrue(output.contains("[WARNING] A Negative Cycle was detected!"));
    }

    @Test
    void testToDTO_EmptyPath() {
        // Arrange
        PathResult result = new PathResult(new LinkedList<>(), 0.0, false);

        // Act
        RiskAwarePathDTO dto = RiskAwarePathMapper.toDTO(result, "1", "2");

        // Assert
        String output = dto.toString();
        assertTrue(output.contains("No path found"));
    }
}