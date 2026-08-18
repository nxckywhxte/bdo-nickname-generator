package org.nxckywhxte.bdo.nickname.generator;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import org.nxckywhxte.bdo.nickname.generator.data.DataDirectories;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseConnectionFactory;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseInitializer;
import org.nxckywhxte.bdo.nickname.generator.repository.BlacklistRepository;
import org.nxckywhxte.bdo.nickname.generator.repository.ClassRepository;
import org.nxckywhxte.bdo.nickname.generator.repository.SyllableRepository;
import org.nxckywhxte.bdo.nickname.generator.service.DatabaseSeeder;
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

      ClassRepository classRepository = new ClassRepository(connectionFactory);
      SyllableRepository syllableRepository = new SyllableRepository(connectionFactory);
      BlacklistRepository blacklistRepository = new BlacklistRepository(connectionFactory);

      DatabaseSeeder seeder =
          new DatabaseSeeder(classRepository, syllableRepository, blacklistRepository);
      seeder.seed();

      LOG.info("Application bootstrap completed successfully");
    } catch (IOException | SQLException ex) {
      LOG.error("Application bootstrap failed", ex);
      throw new IllegalStateException("Application bootstrap failed", ex);
    }
  }
}
