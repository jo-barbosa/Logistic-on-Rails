package infraFM;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Method;

import javax.sql.DataSource;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link OracleConnectionFactory}.
 *
 * Each test contains a single assertion as requested.
 */
class OracleConnectionFactoryTest {

    private final String url = "jdbc:oracle:thin:@//localhost:1521/xe";
    private final String user = "testuser";
    private final String password = "secret";

    private OracleConnectionFactory factory;
    private DataSource ds;

    @BeforeEach
    void setUp() {
        factory = new OracleConnectionFactory(url, user, password);
        ds = factory.getDataSource();
    }

    @Test
    void dataSourceNotNull() {
        assertNotNull(ds);
    }

    @Test
    void dataSourceIsDataSource() {
        assertTrue(ds instanceof DataSource);
    }

    @Test
    void dataSourceClassNameContainsOracle() {
        assertTrue(ds.getClass().getSimpleName().toLowerCase().contains("oracle"));
    }

    @Test
    void urlIsSetOnDataSource() throws Exception {
        Method m = ds.getClass().getMethod("getURL");
        Object value = m.invoke(ds);
        assertEquals(url, value);
    }

    @Test
    void userIsSetOnDataSource() throws Exception {
        Method m = ds.getClass().getMethod("getUser");
        Object value = m.invoke(ds);
        assertEquals(user, value);
    }

    @Test
    void passwordIsSetOnDataSource() throws Exception {
        try {
            Method m = ds.getClass().getMethod("getPassword");
            Object value = m.invoke(ds);
            assertEquals(password, value);
        } catch (NoSuchMethodException e) {
            // Some DataSource implementations do not expose the password getter for security reasons.
            // Skip the test in that case.
            Assumptions.assumeTrue(false, "getPassword not available on DataSource implementation");
        }
    }
}

