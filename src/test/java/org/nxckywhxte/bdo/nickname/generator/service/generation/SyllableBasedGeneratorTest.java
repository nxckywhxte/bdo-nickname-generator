package org.nxckywhxte.bdo.nickname.generator.service.generation;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.sql.SQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseConnectionFactory;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseInitializer;
import org.nxckywhxte.bdo.nickname.generator.domain.model.EntityType;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationLanguage;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationRequest;
import org.nxckywhxte.bdo.nickname.generator.domain.model.PartType;
import org.nxckywhxte.bdo.nickname.generator.domain.model.Syllable;
import org.nxckywhxte.bdo.nickname.generator.repository.SyllableRepository;

final class SyllableBasedGeneratorTest {

  private SyllableBasedGenerator generator;
  private SyllableRepository repository;

  @BeforeEach
  void setUp(@TempDir Path tempDir) throws SQLException {
    DatabaseConnectionFactory connectionFactory =
        new DatabaseConnectionFactory(tempDir.resolve("test.db"));

    DatabaseInitializer initializer = new DatabaseInitializer(connectionFactory);
    initializer.initialize();

    repository = new SyllableRepository(connectionFactory);
    generator = new SyllableBasedGenerator(repository, 42L);
  }

  @Test
  void returnsEmptyStringWhenNoSyllables() {
    GenerationRequest request =
        new GenerationRequest(EntityType.HORSE, GenerationLanguage.EN, 8, null, null);

    String candidate = generator.generateCandidate(request);

    assertThat(candidate).isEmpty();
  }

  @Test
  void generatesCapitalizedNicknameFromSyllables() throws SQLException {
    repository.save(
        new Syllable(
            0, GenerationLanguage.EN, EntityType.HORSE, null, null, PartType.PREFIX, "Moon", 100));
    repository.save(
        new Syllable(
            0, GenerationLanguage.EN, EntityType.HORSE, null, null, PartType.SUFFIX, "Wolf", 100));

    GenerationRequest request =
        new GenerationRequest(EntityType.HORSE, GenerationLanguage.EN, 10, null, null);

    String candidate = generator.generateCandidate(request);

    assertThat(candidate).isNotEmpty();
    assertThat(Character.isUpperCase(candidate.charAt(0))).isTrue();
  }

  @Test
  void respectsTargetLength() throws SQLException {
    repository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.HORSE,
            null,
            null,
            PartType.PREFIX,
            "LongPrefix",
            100));
    repository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.HORSE,
            null,
            null,
            PartType.SUFFIX,
            "Suffix",
            100));

    GenerationRequest request =
        new GenerationRequest(EntityType.HORSE, GenerationLanguage.EN, 8, null, null);

    String candidate = generator.generateCandidate(request);

    assertThat(candidate.length()).isLessThanOrEqualTo(8);
  }
}
