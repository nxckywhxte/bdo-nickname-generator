package org.nxckywhxte.bdo.nickname.generator.service.validation;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.sql.SQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseConnectionFactory;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseInitializer;
import org.nxckywhxte.bdo.nickname.generator.domain.model.BlacklistCategory;
import org.nxckywhxte.bdo.nickname.generator.domain.model.BlacklistedWord;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationLanguage;
import org.nxckywhxte.bdo.nickname.generator.repository.BlacklistRepository;

final class BlacklistServiceTest {

  private BlacklistService service;
  private BlacklistRepository repository;

  @BeforeEach
  void setUp(@TempDir Path tempDir) throws SQLException {
    DatabaseConnectionFactory connectionFactory =
        new DatabaseConnectionFactory(tempDir.resolve("test.db"));

    DatabaseInitializer initializer = new DatabaseInitializer(connectionFactory);
    initializer.initialize();

    repository = new BlacklistRepository(connectionFactory);
    service = new BlacklistService(repository);
  }

  @Test
  void returnsFalseForEmptyBlacklist() throws SQLException {
    assertThat(service.containsBlacklistedWord("MoonWolf", GenerationLanguage.EN)).isFalse();
  }

  @Test
  void returnsTrueWhenNicknameContainsBlacklistedWord() throws SQLException {
    repository.save(
        new BlacklistedWord(
            0, "badword", BlacklistCategory.PROFANITY, GenerationLanguage.EN, true));

    assertThat(service.containsBlacklistedWord("SuperBadwordPlayer", GenerationLanguage.EN))
        .isTrue();
  }

  @Test
  void comparisonIsCaseInsensitive() throws SQLException {
    repository.save(
        new BlacklistedWord(
            0, "BadWord", BlacklistCategory.PROFANITY, GenerationLanguage.EN, true));

    assertThat(service.containsBlacklistedWord("superbadwordplayer", GenerationLanguage.EN))
        .isTrue();
  }

  @Test
  void ignoresBlacklistedWordsForOtherLanguages() throws SQLException {
    repository.save(
        new BlacklistedWord(0, "плохое", BlacklistCategory.PROFANITY, GenerationLanguage.RU, true));

    assertThat(service.containsBlacklistedWord("SuperПлохоеPlayer", GenerationLanguage.EN))
        .isFalse();
  }

  @Test
  void globalBlacklistedWordMatchesAnyLanguage() throws SQLException {
    repository.save(new BlacklistedWord(0, "global", BlacklistCategory.OTHER, null, true));

    assertThat(service.containsBlacklistedWord("SuperGlobalPlayer", GenerationLanguage.EN))
        .isTrue();
    assertThat(service.containsBlacklistedWord("SuperGlobalИгрок", GenerationLanguage.RU)).isTrue();
  }

  @Test
  void returnsFalseForEmptyNickname() throws SQLException {
    repository.save(
        new BlacklistedWord(
            0, "badword", BlacklistCategory.PROFANITY, GenerationLanguage.EN, true));

    assertThat(service.containsBlacklistedWord("", GenerationLanguage.EN)).isFalse();
  }
}
