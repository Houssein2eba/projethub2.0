package tn.univ.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Creates JDBC connections from db.properties or environment variables.
 * Environment variables are useful when the application runs in Docker.
 */
public final class DatabaseConnection {
  private static final Properties P = new Properties();

  static {
    // Load configuration once when the class is first used.
    try (InputStream in =
             DatabaseConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
      if (in == null) {
        throw new IllegalStateException("db.properties introuvable");
      }
      P.load(in);
      // Explicitly load the MySQL JDBC driver.
      Class.forName("com.mysql.cj.jdbc.Driver");
    } catch (Exception e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  private DatabaseConnection() {}

  /** Opens a new connection; the caller closes it with try-with-resources. */
  public static Connection getConnection() throws SQLException {
    return DriverManager.getConnection(setting("DB_URL", "db.url"), setting("DB_USER", "db.user"),
        setting("DB_PASSWORD", "db.password"));
  }

  /** Prefer an environment variable, otherwise use the properties file. */
  private static String setting(String environmentVariable, String property) {
    String value = System.getenv(environmentVariable);
    return value != null ? value : P.getProperty(property);
  }
}
