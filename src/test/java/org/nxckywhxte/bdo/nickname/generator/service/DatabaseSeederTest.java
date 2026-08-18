package org.nxckywhxte.bdo.nickname.generator.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.sql.SQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.nxckywhxte.bdo.nickname.generator.TestSchemaHelper;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseConnectionFactory;
import org.nxckywhxte.bdo.nickname.generator.domain.model.EntityType;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationLanguage;
import org.nxckywhxte.bdo.nickname.generator.domain.model.PartType;
import org.nxckywhxte.bdo.nickname.generator.repository.BlacklistRepository;
import org.nxckywhxte.bdo.nickname.generator.repository.ClassRepository;
import org.nxckywhxte.bdo.nickname.generator.repository.SyllableRepository;

final class DatabaseSeederTest {

  private ClassRepository classRepository;
  private SyllableRepository syllableRepository;
  private BlacklistRepository blacklistRepository;
  private DatabaseSeeder seeder;

  @BeforeEach
  void setUp(@TempDir Path tempDir) throws SQLException {
    DatabaseConnectionFactory connectionFactory =
        new DatabaseConnectionFactory(tempDir.resolve("test.db"));

    TestSchemaHelper.createSchema(connectionFactory);

    classRepository = new ClassRepository(connectionFactory);
    syllableRepository = new SyllableRepository(connectionFactory);
    blacklistRepository = new BlacklistRepository(connectionFactory);

    seeder = new DatabaseSeeder(classRepository, syllableRepository, blacklistRepository);
  }

  @Test
  void seedsClasses() throws SQLException {
    seeder.seed();

    assertThat(classRepository.findAllActive()).isNotEmpty();
    assertThat(classRepository.findAllActive().size()).isEqualTo(32);
  }

  @Test
  void seedsSyllablesForAllEntityTypes() throws SQLException {
    seeder.seed();

    assertThat(
            syllableRepository.findForGeneration(
                GenerationLanguage.EN, EntityType.CHARACTER, null, null, PartType.PREFIX))
        .isNotEmpty();

    assertThat(
            syllableRepository.findForGeneration(
                GenerationLanguage.RU, EntityType.CHARACTER, null, null, PartType.PREFIX))
        .isNotEmpty();

    assertThat(
            syllableRepository.findForGeneration(
                GenerationLanguage.EN, EntityType.HORSE, null, null, PartType.PREFIX))
        .isNotEmpty();

    assertThat(
            syllableRepository.findForGeneration(
                GenerationLanguage.EN, EntityType.PET, null, null, PartType.PREFIX))
        .isNotEmpty();
  }

  @Test
  void seedsBlacklist() throws SQLException {
    seeder.seed();

    assertThat(blacklistRepository.findAllActive()).isNotEmpty();
  }

  @Test
  void seedingIsIdempotent() throws SQLException {
    seeder.seed();
    int classCountAfterFirstSeed = classRepository.findAllActive().size();

    seeder.seed();
    int classCountAfterSecondSeed = classRepository.findAllActive().size();

    assertThat(classCountAfterSecondSeed).isEqualTo(classCountAfterFirstSeed);
  }
}
