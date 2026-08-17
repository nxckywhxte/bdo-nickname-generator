package org.nxckywhxte.bdo.nickname.generator.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseConnectionFactory;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseInitializer;
import org.nxckywhxte.bdo.nickname.generator.domain.model.EntityType;
import org.nxckywhxte.bdo.nickname.generator.domain.model.Gender;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationLanguage;
import org.nxckywhxte.bdo.nickname.generator.domain.model.NicknameTemplate;

final class TemplateRepositoryTest {

  @Test
  void saveAndFindActive(@TempDir Path tempDir) throws SQLException {
    DatabaseConnectionFactory connectionFactory =
        new DatabaseConnectionFactory(tempDir.resolve("test.db"));

    DatabaseInitializer initializer = new DatabaseInitializer(connectionFactory);
    initializer.initialize();

    TemplateRepository repository = new TemplateRepository(connectionFactory);

    repository.save(
        new NicknameTemplate(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            Gender.MALE,
            "{prefix}{suffix}",
            2,
            16,
            true));

    List<NicknameTemplate> templates =
        repository.findActive(GenerationLanguage.EN, EntityType.CHARACTER, null, Gender.MALE);

    assertThat(templates).hasSize(1);
    assertThat(templates.getFirst().pattern()).isEqualTo("{prefix}{suffix}");
  }
}
