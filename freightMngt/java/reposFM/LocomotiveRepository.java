package reposFM;

import domainFM.LocomotiveOld;
import dtoFM.LocomotiveWithGauge;
import javax.sql.DataSource;
import java.sql.*;

import java.util.ArrayList;
import java.util.List;


/**
 * Repository for accessing Locomotive records from the database.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Provide methods to find a locomotive by id and list all locomotives.</li>
 *   <li>Map SQL result set rows to {@link LocomotiveOld} instances.</li>
 * </ul>
 *
 * <p>Thread-safety: instances are safe to share between threads as long as the
 * provided {@link DataSource} is thread-safe (typical for connection pools).
 *
 * <p>Example usage:
 * <pre>
 *   LocomotiveRepository repo = new LocomotiveRepository(dataSource);
 *   Locomotive loco = repo.findById(1);
 * </pre>
 */
public class LocomotiveRepository {

    /**
     * DataSource used to obtain database connections.
     */
    private final DataSource ds;

    /**
     * Create a new repository that uses the provided DataSource.
     *
     * @param ds DataSource used for obtaining JDBC connections; must not be null.
     */
    public LocomotiveRepository(DataSource ds) {
        this.ds = ds;
    }


    /**
     * Find a locomotive by its primary key (LocoId).
     *
     * <p>This method executes a SQL query that joins the Locomotive and
     * LocomotiveModel tables and checks for the presence of a corresponding
     * LocomotiveEletric entry to determine whether the locomotive is electric.
     *
     * @param id the primary key (LocoId) of the locomotive to find
     * @return a {@link LocomotiveOld} instance if a row with the given id exists; otherwise {@code null}
     * @throws RuntimeException wrapping any {@link SQLException} that occurs while accessing the database
     */
    /**
     * Finds a Locomotive by its primary key (LocoId).
     * @param id the LocoId
     * @return the Locomotive, or null if not found
     */
    public LocomotiveOld findById(int id) {
        final String sql = """
        SELECT l.LocoId, l.Name, l.ModelId,
               m.GaugeId,
               m.OperationalSpeedKmH, m.MaxSpeed,
               CASE WHEN EXISTS (SELECT 1 FROM LocomotiveElectric e WHERE e.LocoId = l.LocoId)
                    THEN 1 ELSE 0 END AS IsElectric
        FROM Locomotive l
        JOIN LocomotiveModel m ON m.ModelId = l.ModelId
        WHERE l.LocoId = ?
    """;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                boolean isElectric = rs.getInt(7) == 1;
                return new LocomotiveOld(
                        rs.getInt(1),      // id
                        rs.getString(2),   // name
                        rs.getInt(3),      // modelId
                        isElectric,        // electric
                        rs.getInt(4),      // gaugeId
                        rs.getDouble(5),   // operationalSpeedKmH
                        rs.getDouble(6)    // maxSpeedKmH
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException("LocomotiveRepository.findById failed", e);
        }
    }



    /**
     * Retrieve all locomotives from the database ordered by LocoId ascending.
     *
     * @return a {@link List} of {@link LocomotiveOld} instances; empty list when no rows are present
     * @throws RuntimeException wrapping any {@link SQLException} that occurs while accessing the database
     */
    public List<LocomotiveOld> listAll() {
        final String sql = """
      SELECT l.LocoId, l.Name, l.ModelId,
             m.GaugeGaugeId,
             m.OperationalSpeedKmH, m.MaxSpeed,
             CASE WHEN EXISTS (SELECT 1 FROM LocomotiveElectric e WHERE e.LocoId = l.LocoId)
                  THEN 1 ELSE 0 END AS IsElectric
      FROM Locomotive l
      JOIN LocomotiveModel m ON m.ModelId = ModelId
      ORDER BY l.LocoId ASC
      """;
        List<LocomotiveOld> out = new ArrayList<>();
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                boolean isElectric = rs.getInt(7) == 1;
                out.add(new LocomotiveOld(
                        rs.getInt(1),        // id
                        rs.getString(2),     // name
                        rs.getInt(3),        // modelId
                        isElectric,          // electric
                        rs.getInt(4),        // gaugeId
                        rs.getDouble(5),     // operationalSpeedKmH
                        rs.getDouble(6)      // maxSpeedKmH
                ));
            }
            return out;
        } catch (SQLException e) {
            throw new RuntimeException("LocomotiveRepository.listAll failed", e);
        }
    }

    /**
     * Retrieve all locomotives along with their gauge information from the database ordered by LocoId ascending.
     *
     * @return a {@link List} of {@link LocomotiveWithGauge} instances; empty list when no rows are present
     * @throws RuntimeException wrapping any {@link SQLException} that occurs while accessing the database
     */
    public List<LocomotiveWithGauge> listAllWithGauge() {
        final String sql = """
      SELECT
        l.LocoId,
        l.Name,
        CASE
          WHEN EXISTS (SELECT 1 FROM LocomotiveElectric e WHERE e.LocoId = l.LocoId)
          THEN 1 ELSE 0
        END AS IsElectric,
        g.WidthMm,
        g.Name AS GaugeName,
        m.OperationalSpeedKmH,
        m.MaxSpeed
      FROM Locomotive l
      JOIN LocomotiveModel m ON m.ModelId = l.ModelId
      JOIN Gauge g ON g.GaugeId = m.GaugeId
      ORDER BY l.LocoId ASC
      """;

        List<LocomotiveWithGauge> out = new ArrayList<>();
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(new LocomotiveWithGauge(
                        rs.getInt(1),              // id
                        rs.getString(2),           // name
                        rs.getInt(3) == 1,         // electric
                        rs.getInt(4),              // gaugeWidthMm
                        rs.getString(5),           // gaugeName
                        rs.getDouble(6),           // operationalSpeedKmH
                        rs.getDouble(7)            // maxSpeedKmH
                ));
            }
            return out;
        } catch (SQLException e) {
            throw new RuntimeException("LocomotiveRepository.listAllWithGauge failed", e);
        }
    }


}
