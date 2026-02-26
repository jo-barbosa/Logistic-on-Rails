package reposFM;

import domainFM.RailLineOld;
import javax.sql.DataSource;
import java.sql.*;

/**
 * Repository for accessing RailLine records from the database.
 * <p>
 * This class provides methods to query the underlying RailLine table using a
 * provided JDBC DataSource. Methods return domain objects or null when no
 * matching record is found. SQLExceptions are wrapped in RuntimeExceptions to
 * avoid forcing callers to handle checked SQL exceptions at every call site.
 */
public class RailLineRepository {

    /** JDBC DataSource used to obtain connections to the database. */
    private final DataSource ds;

    /**
     * Construct a RailLineRepository with the given DataSource.
     *
     * @param ds the DataSource to use for database connections
     */
    public RailLineRepository(DataSource ds) {
        this.ds = ds;
    }

    /**
     * Find a direct rail line that connects two nodes.
     * <p>
     * The search is symmetric: a line that has NodeNodeIdA=nodeAId and
     * NodeNodeIdB=nodeBId or vice-versa will be returned. If multiple lines
     * match, this method returns the first one returned by the database.
     *
     * @param nodeAId id of the first node
     * @param nodeBId id of the second node
     * @return a {@link RailLineOld} representing the matching database row, or
     *         {@code null} if no direct line exists between the two nodes
     * @throws RuntimeException if a database error occurs while executing the query
     */
    public RailLineOld findDirectLineBetween(int nodeAId, int nodeBId) {
        final String sql = """
      SELECT LineId, Name, NodeIdA, NodeIdB, GaugeId
      FROM RailLine
      WHERE (NodeIdA=? AND NodeIdB=?)
         OR (NodeIdA=? AND NodeIdB=?)""";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, nodeAId); ps.setInt(2, nodeBId);
            ps.setInt(3, nodeBId); ps.setInt(4, nodeAId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new RailLineOld(rs.getInt(1), rs.getString(2),
                            rs.getInt(3), rs.getInt(4), rs.getInt(5));
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("RailLineRepository.findDirectLineBetween failed", e);
        }
    }

    /**
     * Finds a RailLine by its primary key.
     * @param id the LineId
     * @return the RailLine, or null if not found
     */
    public RailLineOld findById(int id) {
        final String sql = "SELECT LineId, Name, NodeIdA, NodeIdB, GaugeId FROM RailLine WHERE LineId = ?";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new RailLineOld(
                            rs.getInt(1),
                            rs.getString(2),
                            rs.getInt(3),
                            rs.getInt(4),
                            rs.getInt(5)
                    );
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("RailLineRepository.findById failed", e);
        }
    }
}
