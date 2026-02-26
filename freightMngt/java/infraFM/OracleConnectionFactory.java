package infraFM;

import java.sql.SQLException;
import oracle.jdbc.pool.OracleDataSource;
import javax.sql.DataSource;

/**
 * Factory class to create and configure OracleDataSource instances.
 */
public class OracleConnectionFactory {
    private final DataSource ds;

    /**
     * Constructs an OracleConnectionFactory with the specified connection parameters.
     *
     * @param url      the JDBC URL for the Oracle database
     * @param user     the database user name
     * @param password the database user password
     */
    public OracleConnectionFactory(String url, String user, String password) {
        try {
            OracleDataSource ods = new OracleDataSource();
            ods.setURL(url);              // service-name URL e.g. jdbc:oracle:thin:@//host:1521/service
            ods.setUser(user);
            ods.setPassword(password);
            ods.setImplicitCachingEnabled(true);
            this.ds = ods;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to configure OracleDataSource", e);
        }

    }

    /**
     * Returns the configured DataSource.
     *
     * @return the DataSource instance
     */
    public DataSource getDataSource() {
        return ds;
    }
}
