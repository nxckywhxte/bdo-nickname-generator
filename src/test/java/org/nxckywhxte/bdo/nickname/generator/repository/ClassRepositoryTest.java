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
import org.nxckywhxte.bdo.nickname.generator.domain.model.CharacterClass;
import org.nxckywhxte.bdo.nickname.generator.domain.model.Gender;

final class ClassRepositoryTest {

  private ClassRepository repository;

  @BeforeEach
  void setUp(@TempDir Path tempDir) throws SQLException {
    DatabaseConnectionFactory connectionFactory =
        new DatabaseConnectionFactory(tempDir.resolve("test.db"));

    TestSchemaHelper.createSchema(connectionFactory);

    repository = new ClassRepository(connectionFactory);
  }

  @Test
  void saveAndFindAllActive() throws SQLException {
    repository.save(new CharacterClass(0, "warrior", "Воин", "Warrior", Gender.MALE, true));

    List<CharacterClass> classes = repository.findAllActive();

    assertThat(classes).hasSize(1);

    CharacterClass savedClass = classes.getFirst();

    assertThat(savedClass.id()).isGreaterThan(0);
    assertThat(savedClass.code()).isEqualTo("warrior");
    assertThat(savedClass.nameRu()).isEqualTo("Воин");
    assertThat(savedClass.nameEn()).isEqualTo("Warrior");
    assertThat(savedClass.gender()).isEqualTo(Gender.MALE);
    assertThat(savedClass.active()).isTrue();
  }
}
