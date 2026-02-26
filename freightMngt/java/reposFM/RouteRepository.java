package reposFM;
import domainFM.RouteOld;
import domainFM.RouteSegment;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for accessing Route and RouteSegment records from the database.
 */
public class RouteRepository {
    private final DataSource ds;

    public RouteRepository(DataSource ds) {
        this.ds = ds;
    }

    /**
     * Finds a Route by its primary key.
     * @param id the RouteId
     * @return the Route, or null if not found
     */
    public RouteOld findById(int id) {
        final String sql = "SELECT RouteId, Name FROM Route WHERE RouteId = ?";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new RouteOld(rs.getInt(1), rs.getString(2));
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("RouteRepository.findById failed", e);
        }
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
                            rs.getInt(1),         // RouteSegmentId (id)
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
            throw new RuntimeException("RouteRepository.findSegmentsByRouteId failed", e);
        }
    }
}