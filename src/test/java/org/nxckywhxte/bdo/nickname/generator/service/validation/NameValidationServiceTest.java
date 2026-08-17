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
import org.nxckywhxte.bdo.nickname.generator.domain.model.ValidationIssue;
import org.nxckywhxte.bdo.nickname.generator.domain.model.ValidationResult;
import org.nxckywhxte.bdo.nickname.generator.repository.BlacklistRepository;

final class NameValidationServiceTest {

  private NameValidationService service;
  private BlacklistRepository blacklistRepository;

  @BeforeEach
  void setUp(@TempDir Path tempDir) throws SQLException {
    DatabaseConnectionFactory connectionFactory =
        new DatabaseConnectionFactory(tempDir.resolve("test.db"));

    DatabaseInitializer initializer = new DatabaseInitializer(connectionFactory);
    initializer.initialize();

    blacklistRepository = new BlacklistRepository(connectionFactory);
    BlacklistService blacklistService = new BlacklistService(blacklistRepository);
    service = new NameValidationService(blacklistService);
  }

  @Test
  void validEnglishNickname() throws SQLException {
    ValidationResult result = service.validate("MoonWolf", GenerationLanguage.EN);

    assertThat(result.valid()).isTrue();
    assertThat(result.issues()).isEmpty();
  }

  @Test
  void validRussianNickname() throws SQLException {
    ValidationResult result = service.validate("ЛунныйВолк", GenerationLanguage.RU);

    assertThat(result.valid()).isTrue();
    assertThat(result.issues()).isEmpty();
  }

  @Test
  void validNicknameWithDigits() throws SQLException {
    ValidationResult result = service.validate("MoonWolf123", GenerationLanguage.EN);

    assertThat(result.valid()).isTrue();
  }

  @Test
  void tooShortNickname() throws SQLException {
    ValidationResult result = service.validate("A", GenerationLanguage.EN);

    assertThat(result.valid()).isFalse();
    assertThat(result.issues()).contains(ValidationIssue.TOO_SHORT);
  }

  @Test
  void tooLongNickname() throws SQLException {
    ValidationResult result =
        service.validate("VeryLongNicknameExceedingLimit", GenerationLanguage.EN);

    assertThat(result.valid()).isFalse();
    assertThat(result.issues()).contains(ValidationIssue.TOO_LONG);
  }

  @Test
  void nicknameContainsSpace() throws SQLException {
    ValidationResult result = service.validate("Moon Wolf", GenerationLanguage.EN);

    assertThat(result.valid()).isFalse();
    assertThat(result.issues()).contains(ValidationIssue.CONTAINS_SPACE);
  }

  @Test
  void nicknameContainsSpecialCharacter() throws SQLException {
    ValidationResult result = service.validate("Moon!Wolf", GenerationLanguage.EN);

    assertThat(result.valid()).isFalse();
    assertThat(result.issues()).contains(ValidationIssue.CONTAINS_SPECIAL_CHARACTER);
  }

  @Test
  void nicknameStartsWithDigit() throws SQLException {
    ValidationResult result = service.validate("1MoonWolf", GenerationLanguage.EN);

    assertThat(result.valid()).isFalse();
    assertThat(result.issues()).contains(ValidationIssue.STARTS_WITH_DIGIT);
  }

  @Test
  void nicknameIsOnlyDigits() throws SQLException {
    ValidationResult result = service.validate("12345", GenerationLanguage.EN);

    assertThat(result.valid()).isFalse();
    assertThat(result.issues()).contains(ValidationIssue.ONLY_DIGITS);
  }

  @Test
  void nicknameHasThreeRepeatedCharacters() throws SQLException {
    ValidationResult result = service.validate("MoonnnWolf", GenerationLanguage.EN);

    assertThat(result.valid()).isFalse();
    assertThat(result.issues()).contains(ValidationIssue.THREE_OR_MORE_REPEATED_CHARACTERS);
  }

  @Test
  void nicknameHasFourRepeatedCharacters() throws SQLException {
    ValidationResult result = service.validate("MoooonWolf", GenerationLanguage.EN);

    assertThat(result.valid()).isFalse();
    assertThat(result.issues()).contains(ValidationIssue.THREE_OR_MORE_REPEATED_CHARACTERS);
  }

  @Test
  void nicknameMixesCyrillicAndLatin() throws SQLException {
    ValidationResult result = service.validate("MoonВолк", GenerationLanguage.EN);

    assertThat(result.valid()).isFalse();
    assertThat(result.issues()).contains(ValidationIssue.MIXED_CYRILLIC_AND_LATIN);
  }

  @Test
  void nicknameFirstLetterNotCapital() throws SQLException {
    ValidationResult result = service.validate("moonWolf", GenerationLanguage.EN);

    assertThat(result.valid()).isFalse();
    assertThat(result.issues()).contains(ValidationIssue.FIRST_LETTER_NOT_CAPITAL);
  }

  @Test
  void nicknameContainsBlacklistedWord() throws SQLException {
    blacklistRepository.save(
        new BlacklistedWord(
            0, "badword", BlacklistCategory.PROFANITY, GenerationLanguage.EN, true));

    ValidationResult result = service.validate("SuperBadword", GenerationLanguage.EN);

    assertThat(result.valid()).isFalse();
    assertThat(result.issues()).contains(ValidationIssue.BLACKLISTED_WORD);
  }

  @Test
  void nicknameWithMultipleIssues() throws SQLException {
    ValidationResult result = service.validate("1moon волк", GenerationLanguage.EN);

    assertThat(result.valid()).isFalse();
    assertThat(result.issues())
        .contains(
            ValidationIssue.CONTAINS_SPACE,
            ValidationIssue.STARTS_WITH_DIGIT,
            ValidationIssue.MIXED_CYRILLIC_AND_LATIN);
  }
}
