package reposFM;

import domainFM.Wagon;

import javax.sql.DataSource;
import java.sql.*;

/**
 * Repository for accessing Wagon records from the database.
 */
public class WagonRepository {
    private final DataSource ds;

    public WagonRepository(DataSource ds) {
        this.ds = ds;
    }

    /**
     * Finds a Wagon by its primary key.
     * @param id the WagonId
     * @return the Wagon, or null if not found
     */
    public Wagon findById(int id) {
        final String sql = "SELECT WagonId, WagonModelId, CorporationId, WagonTypeId, Nmber, YearInService FROM Wagon WHERE WagonId = ?";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Wagon(
                            rs.getInt(1),
                            rs.getInt(2),
                            rs.getInt(3),
                            rs.getInt(4),
                            rs.getString(5),
                            rs.getInt(6)
                    );
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("WagonRepository.findById failed", e);
        }
    }
}
