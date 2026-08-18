package org.nxckywhxte.bdo.nickname.generator.domain.model;

public record AppSettings(
    GenerationLanguage uiLanguage,
    String uiTheme,
    GenerationLanguage defaultGenerationLanguage,
    EntityType defaultEntityType,
    int defaultNicknameLength) {
  public AppSettings {
    if (defaultNicknameLength < 2 || defaultNicknameLength > 16) {
      throw new IllegalArgumentException("defaultNicknameLength must be between 2 and 16");
    }
  }

  public static AppSettings defaults() {
    return new AppSettings(
        GenerationLanguage.RU, "dark", GenerationLanguage.RU, EntityType.CHARACTER, 12);
  }
}
