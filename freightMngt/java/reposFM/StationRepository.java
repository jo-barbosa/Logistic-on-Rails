package reposFM;


import domainFM.Station;
import javax.sql.DataSource;
import java.sql.*;

import java.util.ArrayList;
import java.util.List;


/**
 * Repository for accessing Station data in the database.
 * <p>
 * This class encapsulates queries related to stations (line nodes of type STATION)
 * and maps result rows to the domain {@code Station} object.
 * </p>
 */
public class StationRepository {
    private final DataSource ds;
    /**
     * Create a new StationRepository.
     *
     * @param ds DataSource used to obtain database connections
     */
    public StationRepository(DataSource ds) {
        this.ds = ds;
    }

    /**
     * Find a station by its exact name.
     *
     * The method executes a parameterized query against the LineNode table and
     * returns the first matching station mapped to a {@link Station}.
     *
     * @param name the station name to search for (exact match)
     * @return a {@code Station} instance if a matching row is found, otherwise {@code null}
     * @throws RuntimeException if a database access error occurs
     */
    public Station findByName(String name) {
        final String sql = "SELECT NodeId, Name FROM LineNode WHERE Name = ?";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new Station(rs.getInt(1), rs.getString(2));
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("StationRepository.findByName failed", e);
        }
    }

    /**
     * Find a station by its id.
     * @param id the NodeId
     * @return Station or null if not found
     */
    public Station findById(int id) {
        final String sql = "SELECT NodeId, Name FROM LineNode WHERE NodeId = ?";
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new Station(rs.getInt(1), rs.getString(2));
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("StationRepository.findById failed", e);
        }
    }

    /**
     * Retrieve a list of all stations from the database ordered by name.
     *
     * This method queries the LineNode and NodeType tables to filter nodes whose
     * type is 'STATION' (case-insensitive) and returns a list of mapped {@link Station}
     * objects. The returned list will be empty if no stations are present.
     *
     * @return an ordered {@code List<Station>} (never {@code null})
     * @throws RuntimeException if a database access error occurs
     */
    public List<Station> listAllStations() {
        final String sql = """
      
                SELECT ln.NodeId, ln.Name
      FROM LineNode ln
      JOIN NodeType nt ON nt.NodeTypeId = ln.NodeTypeId
      WHERE UPPER(nt.Type) = 'STATION'
      ORDER BY ln.Name ASC
      """;
        List<Station> out = new ArrayList<>();
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(new Station(rs.getInt(1), rs.getString(2)));
            }
            return out;
        } catch (SQLException e) {
            throw new RuntimeException("StationRepository.listAllStations failed", e);
        }
    }
}
