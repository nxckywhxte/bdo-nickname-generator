package org.nxckywhxte.bdo.nickname.generator.domain.model;

import java.time.Instant;

public record FavoriteNickname(
    long id,
    String name,
    EntityType entityType,
    GenerationLanguage language,
    Long classId,
    Gender gender,
    Instant createdAt,
    String note) {}
