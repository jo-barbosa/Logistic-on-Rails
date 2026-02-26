package reposFM;

import domainFM.TrainLocomotive;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Repository for accessing TrainLocomotive records from the database.
 */
public class TrainLocomotiveRepository {
    private final DataSource ds;

    public TrainLocomotiveRepository(DataSource ds) {
        this.ds = ds;
    }

    /**
     * Finds all locomotives assigned to a train.
     * @param trainId the TrainId
     * @return list of TrainLocomotive
     */
    public List<TrainLocomotive> findByTrainId(int trainId) {
        final String sql = "SELECT TrainLocomotiveID, TrainId, LocoId, StartDate, EndDate FROM TrainLocomotive WHERE TrainId = ?";
        List<TrainLocomotive> out = new ArrayList<>();
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, trainId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new TrainLocomotive(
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
            throw new RuntimeException("TrainLocomotiveRepository.findByTrainId failed", e);
        }
    }
}
