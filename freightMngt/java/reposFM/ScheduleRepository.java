package reposFM;

import domainFM.ScheduleOld;

import javax.sql.DataSource;
import java.sql.*;
import java.util.*;

/**
 * Repository for accessing Schedule records from the database.
 */
public class ScheduleRepository {
    private final DataSource ds;

    public ScheduleRepository(DataSource ds) {
        this.ds = ds;
    }

    /**
     * Finds all planned schedules (status = 'Planned').
     * @return list of Schedule
     */
    public List<ScheduleOld> findAllPlanned() {
        final String sql = "SELECT ScheduleId, TrainId, RouteId, DepartureTime, ArrivalTime FROM Schedule WHERE MovingStatusId = 1";
        List<ScheduleOld> out = new ArrayList<>();
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(new ScheduleOld(
                        rs.getInt(1),
                        rs.getInt(2),
                        rs.getInt(3),
                        rs.getTimestamp(4).toLocalDateTime(),
                        rs.getTimestamp(5) != null ? rs.getTimestamp(5).toLocalDateTime() : null
                ));
            }
            return out;
        } catch (SQLException e) {
            throw new RuntimeException("ScheduleRepository.findAllPlanned failed", e);
        }
    }
}
