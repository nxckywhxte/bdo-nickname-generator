package org.nxckywhxte.bdo.nickname.generator.domain.model;

public record Syllable(
    long id,
    GenerationLanguage language,
    EntityType entityType,
    Long classId,
    Gender gender,
    PartType partType,
    String text,
    int weight) {}
