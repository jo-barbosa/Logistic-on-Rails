package reposFM;

import domainFM.FreightWagonOld;

import javax.sql.DataSource;
import java.sql.*;
import java.util.*;

/**
 * Repository for accessing FreightWagon records from the database.
 */
public class FreightWagonRepository {
    private final DataSource ds;

    public FreightWagonRepository(DataSource ds) {
        this.ds = ds;
    }

    /**
     * Finds all wagons assigned to a freight.
     * @param freightId the FreightId
     * @return list of FreightWagon
     */
    public List<FreightWagonOld> findByFreightId(int freightId) {
        final String sql = "SELECT fw.FreightWagonId, fw.FreightId, fw.WagonId, w.WagonModelId, fw.StartDate, fw.EndDate FROM FreightWagon fw JOIN Wagon w ON fw.WagonId = w.WagonId WHERE fw.FreightId = ?";
        List<FreightWagonOld> out = new ArrayList<>();
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, freightId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new FreightWagonOld(
                            rs.getInt(1),
                            rs.getInt(2),
                            rs.getInt(3),
                            rs.getInt(4),
                            rs.getTimestamp(5).toLocalDateTime(),
                            rs.getTimestamp(6) != null ? rs.getTimestamp(6).toLocalDateTime() : null
                    ));
                }
            }
            return out;
        } catch (SQLException e) {
            throw new RuntimeException("FreightWagonRepository.findByFreightId failed", e);
        }
    }
}
