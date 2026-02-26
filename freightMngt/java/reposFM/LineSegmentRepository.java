package reposFM;

import domainFM.LineSegmentOld;

import javax.sql.DataSource;
import java.sql.*;
import java.util.*;

/**
 * Repository for retrieving {@link LineSegmentOld} entities from the database.
 * <p>
 * This class uses a {@link javax.sql.DataSource} to obtain connections and execute
 * queries against the LineSegment table.
 */
public class LineSegmentRepository {

    private final DataSource ds;

    /**
     * Constructs a LineSegmentRepository with the given DataSource.
     *
     * @param ds the DataSource to be used for database connections
     */
    public LineSegmentRepository(DataSource ds) {
        this.ds = ds;
    }

    public List<LineSegmentOld> findByLineIdOrdered(int lineId) {
        final String sql = """
        SELECT LineSegmentId, LineId, SeqNo, IsElectrified, LengthM, SpeedLimitKmH, TrackTypeId
        FROM LineSegment WHERE LineId=? ORDER BY SeqNo ASC
    """;
        List<LineSegmentOld> out = new ArrayList<>();
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, lineId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new LineSegmentOld(
                            rs.getInt(1),                // LineSegmentId
                            rs.getInt(2),                // LineId
                            rs.getInt(3),                // SeqNo
                            rs.getInt(4) == 1,           // IsElectrified (convert to boolean)
                            rs.getDouble(5),             // LengthM
                            rs.getInt(6),                // SpeedLimitKmH
                            rs.getInt(7)                 // numberOfTracks (TrackTypeId)
                    ));
                }
            }
            // Debug: print all seqNo values found
            if (out.isEmpty()) {
                System.err.println("No LineSegments found for LineId=" + lineId);
            } else {
                System.out.print("LineSegments for LineId=" + lineId + ": ");
                out.forEach(ls -> System.out.print(ls.seqNo() + " "));
                System.out.println();
            }
            return out;
        } catch (SQLException e) {
            throw new RuntimeException("LineSegmentRepository.findByLineIdOrdered failed", e);
        }
    }
}
