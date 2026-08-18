package org.nxckywhxte.bdo.nickname.generator.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.nxckywhxte.bdo.nickname.generator.TestSchemaHelper;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseConnectionFactory;
import org.nxckywhxte.bdo.nickname.generator.domain.model.EntityType;
import org.nxckywhxte.bdo.nickname.generator.domain.model.Gender;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationLanguage;
import org.nxckywhxte.bdo.nickname.generator.domain.model.PartType;
import org.nxckywhxte.bdo.nickname.generator.domain.model.Syllable;

final class SyllableRepositoryTest {

  private SyllableRepository repository;

  @BeforeEach
  void setUp(@TempDir Path tempDir) throws SQLException {
    DatabaseConnectionFactory connectionFactory =
        new DatabaseConnectionFactory(tempDir.resolve("test.db"));

    TestSchemaHelper.createSchema(connectionFactory);

    repository = new SyllableRepository(connectionFactory);
  }

  @Test
  void saveAndFindForGeneration() throws SQLException {
    repository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            Gender.FEMALE,
            PartType.PREFIX,
            "Луна",
            100));

    List<Syllable> syllables =
        repository.findForGeneration(
            GenerationLanguage.RU, EntityType.CHARACTER, null, Gender.FEMALE, PartType.PREFIX);

    assertThat(syllables).hasSize(1);
    assertThat(syllables.getFirst().text()).isEqualTo("Луна");
    assertThat(syllables.getFirst().gender()).isEqualTo(Gender.FEMALE);
  }
}
