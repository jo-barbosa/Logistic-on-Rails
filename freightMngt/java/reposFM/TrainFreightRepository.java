package reposFM;

import domainFM.TrainFreight;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Repository for accessing TrainFreight records from the database.
 */
public class TrainFreightRepository {
    private final DataSource ds;

    public TrainFreightRepository(DataSource ds) {
        this.ds = ds;
    }

    /**
     * Finds all freights assigned to a train.
     * @param trainId the TrainId
     * @return list of TrainFreight
     */
    public List<TrainFreight> findByTrainId(int trainId) {
        final String sql = "SELECT TrainFreightId, TrainId, FreightId, StartDate, EndDate FROM TrainFreight WHERE TrainId = ?";
        List<TrainFreight> out = new ArrayList<>();
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, trainId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new TrainFreight(
                            rs.getInt(1),
                            rs.getInt(2),
                            rs.getInt(3),
                            rs.getTimestamp(4).toLocalDateTime(),
                            rs.getTimestamp(5) != null ? rs.getTimestamp(5).toLocalDateTime() : null
                    ));
                }
            }
            return out;
        } catch (SQLException e) {
            throw new RuntimeException("TrainFreightRepository.findByTrainId failed", e);
        }
    }
}