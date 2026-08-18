package org.nxckywhxte.bdo.nickname.generator;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseConnectionFactory;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseSchema;

public final class TestSchemaHelper {

  private TestSchemaHelper() {}

  public static void createSchema(DatabaseConnectionFactory connectionFactory) throws SQLException {
    try (Connection connection = connectionFactory.create();
        Statement statement = connection.createStatement()) {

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
}
