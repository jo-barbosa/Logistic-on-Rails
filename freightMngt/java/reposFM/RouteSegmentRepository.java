package reposFM;

import domainFM.RouteSegment;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for accessing RouteSegment records from the database.
 */
public class RouteSegmentRepository {
    private final DataSource ds;

    public RouteSegmentRepository(DataSource ds) {
        this.ds = ds;
    }

    /**
     * Finds all RouteSegments for a given Route, ordered by SeqNo.
     * @param routeId the RouteId
     * @return list of RouteSegment
     */
    public List<RouteSegment> findSegmentsByRouteId(int routeId) {
        final String sql = """
            SELECT RouteSegmentId, LineId, RouteId, SeqNo, StopAtNodB, Direction
            FROM RouteSegment WHERE RouteId = ? ORDER BY SeqNo ASC
        """;
        List<RouteSegment> out = new ArrayList<>();
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, routeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new RouteSegment(
                            rs.getInt(1),         // RouteSegmentId
                            rs.getInt(2),         // LineId
                            rs.getInt(3),         // RouteId
                            rs.getInt(4),         // SeqNo
                            rs.getInt(5) == 1,    // StopAtNodB
                            rs.getString(6)       // Direction
                    ));
                }
            }
            return out;
        } catch (SQLException e) {
            throw new RuntimeException("RouteSegmentRepository.findSegmentsByRouteId failed", e);
        }
    }
}
