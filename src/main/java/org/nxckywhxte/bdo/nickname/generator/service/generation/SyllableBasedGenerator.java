package org.nxckywhxte.bdo.nickname.generator.service.generation;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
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

  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "SyllableRepository is injected via constructor and is effectively immutable")
  public SyllableBasedGenerator(SyllableRepository syllableRepository, long seed) {
    this.syllableRepository = syllableRepository;
    this.random = new Random(seed);
  }

  public SyllableBasedGenerator(SyllableRepository syllableRepository) {
    this(syllableRepository, System.nanoTime());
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
    List<Syllable> prefixes = findSyllables(request, PartType.PREFIX);
    List<Syllable> middles = findSyllables(request, PartType.MIDDLE);
    List<Syllable> suffixes = findSyllables(request, PartType.SUFFIX);
    List<Syllable> syllables = findSyllables(request, PartType.SYLLABLE);

    String nickname =
        chooseAssembly(prefixes, middles, suffixes, syllables, request.targetLength());
    return capitalizeFirst(nickname);
  }

  private List<Syllable> findSyllables(GenerationRequest request, PartType partType)
      throws SQLException {
    return syllableRepository.findForGeneration(
        request.language(), request.entityType(), request.classId(), request.gender(), partType);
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

    appendIfFits(result, pickWeighted(prefixes), targetLength);
    appendIfFits(result, pickWeighted(middles), targetLength);
    appendIfFits(result, pickWeighted(suffixes), targetLength);

    return result.toString();
  }

  private String assemblePrefixSuffix(
      List<Syllable> prefixes, List<Syllable> suffixes, int targetLength) {
    StringBuilder result = new StringBuilder();

    appendIfFits(result, pickWeighted(prefixes), targetLength);
    appendIfFits(result, pickWeighted(suffixes), targetLength);

    return result.toString();
  }

  private String assembleSyllables(List<Syllable> syllables, int targetLength) {
    StringBuilder result = new StringBuilder();
    int syllableCount = 2 + random.nextInt(3);

    appendParts(result, syllables, syllableCount, targetLength);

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

    appendParts(result, all, parts, targetLength);

    return result.toString();
  }

  private void appendParts(
      StringBuilder result, List<Syllable> parts, int count, int targetLength) {
    for (int i = 0; i < count; i++) {
      Syllable part = pickWeighted(parts);

      if (!appendIfFits(result, part, targetLength)) {
        break;
      }
    }
  }

  private boolean appendIfFits(StringBuilder result, Syllable syllable, int targetLength) {
    if (syllable == null) {
      return false;
    }

    if (result.length() + syllable.text().length() > targetLength) {
      return false;
    }

    result.append(syllable.text());
    return true;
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

    return syllables.getLast();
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
