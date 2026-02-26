package reposFM;

import domainFM.TrainOld;

import javax.sql.DataSource;
import java.sql.*;

/**
 * Repository for accessing Train records from the database.
 */
public class TrainRepository {
    private final DataSource ds;

    public TrainRepository(DataSource ds) {
        this.ds = ds;
    }

    /**
     * Finds a Train by its primary key.
     * @param id the TrainId
     * @return the Train, or null if not found
     */
    public TrainOld findById(int id) {
        final String sql = "SELECT TrainId, Code, CorporationId FROM Train WHERE TrainId = ?";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new TrainOld(rs.getInt(1), rs.getString(2), rs.getInt(3));
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("TrainRepository.findById failed", e);
        }
    }
}
