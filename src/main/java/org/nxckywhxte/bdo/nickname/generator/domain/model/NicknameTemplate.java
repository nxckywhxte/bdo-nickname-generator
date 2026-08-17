package org.nxckywhxte.bdo.nickname.generator.domain.model;

public record NicknameTemplate(
    long id,
    GenerationLanguage language,
    EntityType entityType,
    Long classId,
    Gender gender,
    String pattern,
    int minLength,
    int maxLength,
    boolean active) {}
