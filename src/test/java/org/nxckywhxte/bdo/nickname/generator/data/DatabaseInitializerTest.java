package org.nxckywhxte.bdo.nickname.generator.data;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class DatabaseInitializerTest {

  @Test
  void initializeCreatesRequiredTables(@TempDir Path tempDir) throws SQLException {
    DatabaseConnectionFactory connectionFactory =
        new DatabaseConnectionFactory(tempDir.resolve("test.db"));

    DatabaseInitializer initializer = new DatabaseInitializer(connectionFactory);
    initializer.initialize();

    assertThat(tableExists(connectionFactory, "classes")).isTrue();
    assertThat(tableExists(connectionFactory, "syllables")).isTrue();
    assertThat(tableExists(connectionFactory, "templates")).isTrue();
    assertThat(tableExists(connectionFactory, "blacklist")).isTrue();
    assertThat(tableExists(connectionFactory, "favorites")).isTrue();
    assertThat(tableExists(connectionFactory, "settings")).isTrue();
  }

  private boolean tableExists(DatabaseConnectionFactory connectionFactory, String tableName)
      throws SQLException {
    String sql = "SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name = ?";

    try (Connection connection = connectionFactory.create();
        PreparedStatement statement = connection.prepareStatement(sql)) {

      statement.setString(1, tableName);

      try (ResultSet resultSet = statement.executeQuery()) {
        return resultSet.next() && resultSet.getInt(1) == 1;
      }
    }
  }
}
