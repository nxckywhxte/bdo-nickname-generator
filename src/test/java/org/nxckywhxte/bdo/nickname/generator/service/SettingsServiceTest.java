package org.nxckywhxte.bdo.nickname.generator.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.sql.SQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.nxckywhxte.bdo.nickname.generator.TestSchemaHelper;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseConnectionFactory;
import org.nxckywhxte.bdo.nickname.generator.domain.model.AppSettings;
import org.nxckywhxte.bdo.nickname.generator.domain.model.EntityType;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationLanguage;
import org.nxckywhxte.bdo.nickname.generator.repository.SettingsRepository;

final class SettingsServiceTest {

  private SettingsService service;
  private SettingsRepository repository;

  @BeforeEach
  void setUp(@TempDir Path tempDir) throws SQLException {
    DatabaseConnectionFactory connectionFactory =
        new DatabaseConnectionFactory(tempDir.resolve("test.db"));

    TestSchemaHelper.createSchema(connectionFactory);

    repository = new SettingsRepository(connectionFactory);
    service = new SettingsService(repository);
  }

  @Test
  void loadSettingsReturnsDefaultsWhenDatabaseIsEmpty() throws SQLException {
    AppSettings settings = service.loadSettings();

    assertThat(settings.uiLanguage()).isEqualTo(GenerationLanguage.RU);
    assertThat(settings.uiTheme()).isEqualTo("dark");
    assertThat(settings.defaultGenerationLanguage()).isEqualTo(GenerationLanguage.RU);
    assertThat(settings.defaultEntityType()).isEqualTo(EntityType.CHARACTER);
    assertThat(settings.defaultNicknameLength()).isEqualTo(12);
  }

  @Test
  void saveAndLoadSettings() throws SQLException {
    AppSettings original =
        new AppSettings(
            GenerationLanguage.EN, "light", GenerationLanguage.EN, EntityType.HORSE, 10);

    service.saveSettings(original);

    AppSettings loaded = service.loadSettings();

    assertThat(loaded.uiLanguage()).isEqualTo(GenerationLanguage.EN);
    assertThat(loaded.uiTheme()).isEqualTo("light");
    assertThat(loaded.defaultGenerationLanguage()).isEqualTo(GenerationLanguage.EN);
    assertThat(loaded.defaultEntityType()).isEqualTo(EntityType.HORSE);
    assertThat(loaded.defaultNicknameLength()).isEqualTo(10);
  }

  @Test
  void saveSettingsUpdatesExistingValues() throws SQLException {
    AppSettings first =
        new AppSettings(
            GenerationLanguage.RU, "dark", GenerationLanguage.RU, EntityType.CHARACTER, 12);

    AppSettings second =
        new AppSettings(GenerationLanguage.EN, "light", GenerationLanguage.EN, EntityType.PET, 8);

    service.saveSettings(first);
    service.saveSettings(second);

    AppSettings loaded = service.loadSettings();

    assertThat(loaded.uiLanguage()).isEqualTo(GenerationLanguage.EN);
    assertThat(loaded.uiTheme()).isEqualTo("light");
    assertThat(loaded.defaultEntityType()).isEqualTo(EntityType.PET);
    assertThat(loaded.defaultNicknameLength()).isEqualTo(8);
  }

  @Test
  void loadSettingsHandlesCorruptedIntValue() throws SQLException {
    repository.save(
        new org.nxckywhxte.bdo.nickname.generator.domain.model.Setting(
            "generation.nickname_length", "not_a_number"));

    AppSettings settings = service.loadSettings();

    assertThat(settings.defaultNicknameLength()).isEqualTo(12);
  }

  @Test
  void loadSettingsHandlesCorruptedEnumValue() throws SQLException {
    repository.save(
        new org.nxckywhxte.bdo.nickname.generator.domain.model.Setting(
            "ui.language", "INVALID_LANGUAGE"));

    AppSettings settings = service.loadSettings();

    assertThat(settings.uiLanguage()).isEqualTo(GenerationLanguage.RU);
  }
}
