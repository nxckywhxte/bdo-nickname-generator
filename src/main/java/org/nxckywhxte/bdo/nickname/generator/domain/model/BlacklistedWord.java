package org.nxckywhxte.bdo.nickname.generator.domain.model;

public record BlacklistedWord(
    long id,
    String word,
    BlacklistCategory category,
    GenerationLanguage language,
    boolean active) {}
