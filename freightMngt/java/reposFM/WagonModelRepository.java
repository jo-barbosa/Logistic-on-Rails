package reposFM;

import domainFM.WagonModel;

import javax.sql.DataSource;
import java.sql.*;

/**
 * Repository for accessing WagonModel records from the database.
 */
public class WagonModelRepository {
    private final DataSource ds;

    public WagonModelRepository(DataSource ds) {
        this.ds = ds;
    }

    /**
     * Finds a WagonModel by its primary key.
     * @param id the WagonModelId
     * @return the WagonModel, or null if not found
     */
    public WagonModel findById(int id) {
        final String sql = "SELECT WagonModelId, WeightT, PayloadCapacityT FROM WagonModel WHERE WagonModelId = ?";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new WagonModel(
                            rs.getInt(1),
                            rs.getDouble(2),
                            rs.getDouble(3)
                    );
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("WagonModelRepository.findById failed", e);
        }
    }
}
