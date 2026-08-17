package org.nxckywhxte.bdo.nickname.generator.service.validation;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import org.nxckywhxte.bdo.nickname.generator.domain.model.BlacklistedWord;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationLanguage;
import org.nxckywhxte.bdo.nickname.generator.repository.BlacklistRepository;

public final class BlacklistService {

  private final BlacklistRepository blacklistRepository;

  public BlacklistService(BlacklistRepository blacklistRepository) {
    this.blacklistRepository = blacklistRepository;
  }

  public boolean containsBlacklistedWord(String nickname, GenerationLanguage language)
      throws SQLException {
    if (nickname == null || nickname.isEmpty()) {
      return false;
    }

    String normalizedNickname = nickname.toLowerCase(Locale.ROOT);
    List<BlacklistedWord> blacklist = blacklistRepository.findAllActive();

    for (BlacklistedWord word : blacklist) {
      if (!word.active()) {
        continue;
      }

      if (!isLanguageMatch(word, language)) {
        continue;
      }

      String normalizedWord = word.word().toLowerCase(Locale.ROOT);

      if (normalizedNickname.contains(normalizedWord)) {
        return true;
      }
    }

    return false;
  }

  private boolean isLanguageMatch(BlacklistedWord word, GenerationLanguage language) {
    if (word.language() == null) {
      return true;
    }

    return word.language() == language;
  }
}
