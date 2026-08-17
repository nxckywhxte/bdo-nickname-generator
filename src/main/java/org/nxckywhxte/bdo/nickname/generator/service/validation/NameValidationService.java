package org.nxckywhxte.bdo.nickname.generator.service.validation;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationLanguage;
import org.nxckywhxte.bdo.nickname.generator.domain.model.ValidationIssue;
import org.nxckywhxte.bdo.nickname.generator.domain.model.ValidationResult;

public final class NameValidationService {

  private static final int MIN_LENGTH = 2;
  private static final int MAX_LENGTH = 16;

  private static final Pattern CYRILLIC_PATTERN = Pattern.compile("\\p{IsCyrillic}");
  private static final Pattern LATIN_PATTERN = Pattern.compile("\\p{IsLatin}");
  private static final Pattern REPEATED_PATTERN = Pattern.compile("(.)\\1\\1");

  private final BlacklistService blacklistService;

  public NameValidationService(BlacklistService blacklistService) {
    this.blacklistService = blacklistService;
  }

  public ValidationResult validate(String nickname, GenerationLanguage language)
      throws SQLException {
    List<ValidationIssue> issues = new ArrayList<>();

    if (nickname == null || nickname.isEmpty()) {
      issues.add(ValidationIssue.TOO_SHORT);
      return ValidationResult.fail(issues);
    }

    checkLength(nickname, issues);
    checkSpaces(nickname, issues);
    checkSpecialCharacters(nickname, issues);
    checkDigitStart(nickname, issues);
    checkOnlyDigits(nickname, issues);
    checkRepeatedCharacters(nickname, issues);
    checkMixedAlphabets(nickname, issues);
    checkFirstLetterCapital(nickname, issues);
    checkBlacklist(nickname, language, issues);

    if (issues.isEmpty()) {
      return ValidationResult.ok();
    }

    return ValidationResult.fail(issues);
  }

  private void checkLength(String nickname, List<ValidationIssue> issues) {
    if (nickname.length() < MIN_LENGTH) {
      issues.add(ValidationIssue.TOO_SHORT);
    } else if (nickname.length() > MAX_LENGTH) {
      issues.add(ValidationIssue.TOO_LONG);
    }
  }

  private void checkSpaces(String nickname, List<ValidationIssue> issues) {
    if (nickname.contains(" ")) {
      issues.add(ValidationIssue.CONTAINS_SPACE);
    }
  }

  private void checkSpecialCharacters(String nickname, List<ValidationIssue> issues) {
    for (int i = 0; i < nickname.length(); i++) {
      char ch = nickname.charAt(i);

      if (!isAllowedCharacter(ch)) {
        issues.add(ValidationIssue.CONTAINS_SPECIAL_CHARACTER);
        return;
      }
    }
  }

  private boolean isAllowedCharacter(char ch) {
    if (Character.isLetter(ch)) {
      return true;
    }
    return Character.isDigit(ch);
  }

  private void checkDigitStart(String nickname, List<ValidationIssue> issues) {
    if (Character.isDigit(nickname.charAt(0))) {
      issues.add(ValidationIssue.STARTS_WITH_DIGIT);
    }
  }

  private void checkOnlyDigits(String nickname, List<ValidationIssue> issues) {
    boolean allDigits = true;

    for (int i = 0; i < nickname.length(); i++) {
      if (!Character.isDigit(nickname.charAt(i))) {
        allDigits = false;
        break;
      }
    }

    if (allDigits) {
      issues.add(ValidationIssue.ONLY_DIGITS);
    }
  }

  private void checkRepeatedCharacters(String nickname, List<ValidationIssue> issues) {
    if (REPEATED_PATTERN.matcher(nickname).find()) {
      issues.add(ValidationIssue.THREE_OR_MORE_REPEATED_CHARACTERS);
    }
  }

  private void checkMixedAlphabets(String nickname, List<ValidationIssue> issues) {
    boolean hasCyrillic = CYRILLIC_PATTERN.matcher(nickname).find();
    boolean hasLatin = LATIN_PATTERN.matcher(nickname).find();

    if (hasCyrillic && hasLatin) {
      issues.add(ValidationIssue.MIXED_CYRILLIC_AND_LATIN);
    }
  }

  private void checkFirstLetterCapital(String nickname, List<ValidationIssue> issues) {
    char firstChar = nickname.charAt(0);

    if (Character.isLetter(firstChar) && !Character.isUpperCase(firstChar)) {
      issues.add(ValidationIssue.FIRST_LETTER_NOT_CAPITAL);
    }
  }

  private void checkBlacklist(
      String nickname, GenerationLanguage language, List<ValidationIssue> issues)
      throws SQLException {
    if (blacklistService.containsBlacklistedWord(nickname, language)) {
      issues.add(ValidationIssue.BLACKLISTED_WORD);
    }
  }
}
