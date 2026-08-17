package org.nxckywhxte.bdo.nickname.generator.domain.model;

public record CharacterClass(
    long id,
    String code,
    String nameRu,
    String nameEn,
    boolean active
) {}
