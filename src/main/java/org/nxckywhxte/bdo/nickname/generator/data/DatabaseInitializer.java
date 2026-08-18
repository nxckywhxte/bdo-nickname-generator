package org.nxckywhxte.bdo.nickname.generator.data;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DatabaseInitializer {

  private static final Logger LOG = LoggerFactory.getLogger(DatabaseInitializer.class);

  private final DatabaseConnectionFactory connectionFactory;

  public DatabaseInitializer(DatabaseConnectionFactory connectionFactory) {
    this.connectionFactory = connectionFactory;
  }

  public void initialize() throws SQLException {
    try (Connection connection = connectionFactory.create()) {
      connection.setAutoCommit(false);

      try {
        executeSchema(connection);
        connection.commit();
        LOG.info("Database schema initialized");
      } catch (SQLException ex) {
        rollbackQuietly(connection, ex);
        throw ex;
      }
    }
  }

  private void executeSchema(Connection connection) throws SQLException {
    try (Statement statement = connection.createStatement()) {
      statement.execute(DatabaseSchema.CREATE_CLASSES);
      statement.execute(DatabaseSchema.CREATE_SYLLABLES);
      statement.execute(DatabaseSchema.CREATE_TEMPLATES);
      statement.execute(DatabaseSchema.CREATE_BLACKLIST);
      statement.execute(DatabaseSchema.CREATE_FAVORITES);
      statement.execute(DatabaseSchema.CREATE_SETTINGS);

      statement.execute(DatabaseSchema.CREATE_INDEX_SYLLABLES_LOOKUP);
      statement.execute(DatabaseSchema.CREATE_INDEX_TEMPLATES_LOOKUP);
      statement.execute(DatabaseSchema.CREATE_INDEX_BLACKLIST_WORD);
      statement.execute(DatabaseSchema.CREATE_INDEX_FAVORITES_NAME);
    }
  }

  private void rollbackQuietly(Connection connection, SQLException original) {
    try {
      connection.rollback();
    } catch (SQLException suppressed) {
      original.addSuppressed(suppressed);
    }
  }
}
