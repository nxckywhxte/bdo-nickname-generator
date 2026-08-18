package org.nxckywhxte.bdo.nickname.generator.service.generation;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationRequest;
import org.nxckywhxte.bdo.nickname.generator.domain.model.PartType;
import org.nxckywhxte.bdo.nickname.generator.domain.model.Syllable;
import org.nxckywhxte.bdo.nickname.generator.repository.SyllableRepository;

public final class SyllableBasedGenerator implements NicknameGenerationStrategy {

  private final SyllableRepository syllableRepository;
  private final Random random;

  public SyllableBasedGenerator(SyllableRepository syllableRepository) {
    this(syllableRepository, System.nanoTime());
  }

  public SyllableBasedGenerator(SyllableRepository syllableRepository, long seed) {
    this.syllableRepository = syllableRepository;
    this.random = new Random(seed);
  }

  @Override
  public String getName() {
    return "syllable-based";
  }

  @Override
  public String generateCandidate(GenerationRequest request) {
    try {
      return buildNickname(request);
    } catch (SQLException ex) {
      return "";
    }
  }

  private String buildNickname(GenerationRequest request) throws SQLException {
    List<Syllable> prefixes =
        syllableRepository.findForGeneration(
            request.language(),
            request.entityType(),
            request.classId(),
            request.gender(),
            PartType.PREFIX);

    List<Syllable> middles =
        syllableRepository.findForGeneration(
            request.language(),
            request.entityType(),
            request.classId(),
            request.gender(),
            PartType.MIDDLE);

    List<Syllable> suffixes =
        syllableRepository.findForGeneration(
            request.language(),
            request.entityType(),
            request.classId(),
            request.gender(),
            PartType.SUFFIX);

    List<Syllable> syllables =
        syllableRepository.findForGeneration(
            request.language(),
            request.entityType(),
            request.classId(),
            request.gender(),
            PartType.SYLLABLE);

    String nickname =
        chooseAssembly(prefixes, middles, suffixes, syllables, request.targetLength());
    return capitalizeFirst(nickname);
  }

  private String chooseAssembly(
      List<Syllable> prefixes,
      List<Syllable> middles,
      List<Syllable> suffixes,
      List<Syllable> syllables,
      int targetLength) {
    List<Integer> strategies = new ArrayList<>();
    strategies.add(0);
    strategies.add(1);
    strategies.add(2);
    strategies.add(3);

    Collections.shuffle(strategies, random);

    for (Integer strategy : strategies) {
      String result =
          switch (strategy) {
            case 0 -> assemblePrefixMiddleSuffix(prefixes, middles, suffixes, targetLength);
            case 1 -> assemblePrefixSuffix(prefixes, suffixes, targetLength);
            case 2 -> assembleSyllables(syllables, targetLength);
            default -> assembleMixed(prefixes, middles, suffixes, syllables, targetLength);
          };

      if (!result.isEmpty()) {
        return result;
      }
    }

    return "";
  }

  private String assemblePrefixMiddleSuffix(
      List<Syllable> prefixes, List<Syllable> middles, List<Syllable> suffixes, int targetLength) {
    StringBuilder result = new StringBuilder();

    Syllable prefix = pickWeighted(prefixes);
    if (prefix != null) {
      result.append(prefix.text());
    }

    Syllable middle = pickWeighted(middles);
    if (middle != null && result.length() + middle.text().length() <= targetLength) {
      result.append(middle.text());
    }

    Syllable suffix = pickWeighted(suffixes);
    if (suffix != null && result.length() + suffix.text().length() <= targetLength) {
      result.append(suffix.text());
    }

    return result.toString();
  }

  private String assemblePrefixSuffix(
      List<Syllable> prefixes, List<Syllable> suffixes, int targetLength) {
    StringBuilder result = new StringBuilder();

    Syllable prefix = pickWeighted(prefixes);
    if (prefix != null) {
      result.append(prefix.text());
    }

    Syllable suffix = pickWeighted(suffixes);
    if (suffix != null && result.length() + suffix.text().length() <= targetLength) {
      result.append(suffix.text());
    }

    return result.toString();
  }

  private String assembleSyllables(List<Syllable> syllables, int targetLength) {
    StringBuilder result = new StringBuilder();
    int syllableCount = 2 + random.nextInt(3);

    for (int i = 0; i < syllableCount; i++) {
      Syllable syllable = pickWeighted(syllables);
      if (syllable == null) {
        break;
      }

      if (result.length() + syllable.text().length() > targetLength) {
        break;
      }

      result.append(syllable.text());
    }

    return result.toString();
  }

  private String assembleMixed(
      List<Syllable> prefixes,
      List<Syllable> middles,
      List<Syllable> suffixes,
      List<Syllable> syllables,
      int targetLength) {
    List<Syllable> all = new ArrayList<>();
    all.addAll(prefixes);
    all.addAll(middles);
    all.addAll(suffixes);
    all.addAll(syllables);

    StringBuilder result = new StringBuilder();
    int parts = 2 + random.nextInt(2);

    for (int i = 0; i < parts; i++) {
      Syllable part = pickWeighted(all);
      if (part == null) {
        break;
      }

      if (result.length() + part.text().length() > targetLength) {
        break;
      }

      result.append(part.text());
    }

    return result.toString();
  }

  private Syllable pickWeighted(List<Syllable> syllables) {
    if (syllables == null || syllables.isEmpty()) {
      return null;
    }

    int totalWeight = 0;
    for (Syllable syllable : syllables) {
      totalWeight += syllable.weight();
    }

    if (totalWeight <= 0) {
      return syllables.get(random.nextInt(syllables.size()));
    }

    int roll = random.nextInt(totalWeight);
    int current = 0;

    for (Syllable syllable : syllables) {
      current += syllable.weight();
      if (roll < current) {
        return syllable;
      }
    }

    return syllables.get(syllables.size() - 1);
  }

  private String capitalizeFirst(String nickname) {
    if (nickname == null || nickname.isEmpty()) {
      return nickname;
    }

    char first = Character.toUpperCase(nickname.charAt(0));
    String rest = nickname.substring(1).toLowerCase(Locale.ROOT);
    return first + rest;
  }
}
