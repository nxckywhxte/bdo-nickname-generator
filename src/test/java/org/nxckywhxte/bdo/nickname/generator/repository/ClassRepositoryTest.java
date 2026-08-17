package org.nxckywhxte.bdo.nickname.generator.repository;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseConnectionFactory;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseInitializer;
import org.nxckywhxte.bdo.nickname.generator.domain.model.CharacterClass;

final class ClassRepositoryTest {
  @Test
  void saveAndFindAllActive(@TempDir Path tempDir) throws SQLException {
    DatabaseConnectionFactory connectionFactory =
        new DatabaseConnectionFactory(tempDir.resolve("test.db"));

    DatabaseInitializer initializer = new DatabaseInitializer(connectionFactory);
    initializer.initialize();

    ClassRepository repository = new ClassRepository(connectionFactory);

    repository.save(new CharacterClass(0, "warrior", "Воин", "Warrior", true));

    List<CharacterClass> classes = repository.findAllActive();

    assertThat(classes).hasSize(1);

    CharacterClass savedClass = classes.getFirst();

    assertThat(savedClass.id()).isGreaterThan(0);
    assertThat(savedClass.code()).isEqualTo("warrior");
    assertThat(savedClass.nameRu()).isEqualTo("Воин");
    assertThat(savedClass.nameEn()).isEqualTo("Warrior");
    assertThat(savedClass.active()).isTrue();
  }
}
