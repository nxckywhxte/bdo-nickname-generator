package org.nxckywhxte.bdo.nickname.generator.data;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseConnectionFactory {
  private final Path databaseFile;

  public DatabaseConnectionFactory(Path databaseFile) {
    this.databaseFile = databaseFile;
  }

  public Connection create() throws SQLException {
    String url = "jdbc:sqlite:" + databaseFile.toAbsolutePath();
    Connection connection = DriverManager.getConnection(url);
    try (Statement statement = connection.createStatement()) {
      statement.execute("PRAGMA foreign_keys = ON;");
      statement.execute("PRAGMA busy_timeout = 5000;");
      return connection;
    } catch (SQLException ex) {
      closeConnection(connection, ex);
      throw ex;
    }
  }

  private void closeConnection(Connection connection, SQLException original) {
    try {
      connection.close();
    } catch (SQLException suppressed) {
      original.addSuppressed(suppressed);
    }
  }
}
