package org.nxckywhxte.bdo.nickname.generator;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import org.nxckywhxte.bdo.nickname.generator.data.DataDirectories;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseConnectionFactory;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class App {
  private static final Logger LOG = LoggerFactory.getLogger(App.class);

  private App() {}

  static void main(String[] args) {
    try {
      Path dataDir = Path.of(System.getProperty("app.data.dir", "data"));
      DataDirectories dataDirectories = new DataDirectories(dataDir);
      dataDirectories.ensureCreated();

      DatabaseConnectionFactory connectionFactory =
          new DatabaseConnectionFactory(dataDirectories.databaseFile());

      DatabaseInitializer initializer = new DatabaseInitializer(connectionFactory);
      initializer.initialize();

      LOG.info("Database initialized at {}", dataDirectories.databaseFile().toAbsolutePath());
    } catch (IOException | SQLException ex) {
      LOG.error("Application bootstrap failed", ex);
      throw new IllegalStateException("Application bootstrap failed", ex);
    }
  }
}
