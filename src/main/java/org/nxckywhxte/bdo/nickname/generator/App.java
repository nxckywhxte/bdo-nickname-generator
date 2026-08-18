package org.nxckywhxte.bdo.nickname.generator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.formdev.flatlaf.FlatDarkLaf;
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
import org.nxckywhxte.bdo.nickname.generator.service.generation.NameGenerationService;
import org.nxckywhxte.bdo.nickname.generator.service.generation.SyllableBasedGenerator;
import org.nxckywhxte.bdo.nickname.generator.service.validation.BlacklistService;
import org.nxckywhxte.bdo.nickname.generator.service.validation.NameValidationService;
import org.nxckywhxte.bdo.nickname.generator.ui.MainFrame;
import org.nxckywhxte.bdo.nickname.generator.ui.viewmodel.GenerationViewModel;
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

      ObjectMapper objectMapper = new ObjectMapper();
      objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

      BlacklistService blacklistService = new BlacklistService(blacklistRepository);
      NameValidationService validationService = new NameValidationService(blacklistService);
      SyllableBasedGenerator generator = new SyllableBasedGenerator(syllableRepository);
      NameGenerationService generationService =
          new NameGenerationService(generator, validationService);

      GenerationViewModel viewModel = new GenerationViewModel(classRepository, generationService);

      FlatDarkLaf.setup();

      javax.swing.SwingUtilities.invokeLater(
          () -> {
            MainFrame mainFrame = new MainFrame(viewModel);
            mainFrame.setVisible(true);
          });

      LOG.info("Application started successfully");
    } catch (IOException | SQLException ex) {
      LOG.error("Application bootstrap failed", ex);
      throw new IllegalStateException("Application bootstrap failed", ex);
    }
  }
}
