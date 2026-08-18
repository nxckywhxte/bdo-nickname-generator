package org.nxckywhxte.bdo.nickname.generator.service;

import java.sql.SQLException;
import java.util.Optional;
import org.nxckywhxte.bdo.nickname.generator.domain.model.AppSettings;
import org.nxckywhxte.bdo.nickname.generator.domain.model.EntityType;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationLanguage;
import org.nxckywhxte.bdo.nickname.generator.domain.model.Setting;
import org.nxckywhxte.bdo.nickname.generator.repository.SettingsRepository;

public final class SettingsService {
  private static final String KEY_UI_LANGUAGE = "ui.language";
  private static final String KEY_UI_THEME = "ui.theme";
  private static final String KEY_DEFAULT_GENERATION_LANGUAGE = "generation.language";
  private static final String KEY_DEFAULT_ENTITY_TYPE = "generation.entity_type";
  private static final String KEY_DEFAULT_NICKNAME_LENGTH = "generation.nickname_length";

  private final SettingsRepository settingsRepository;

  public SettingsService(SettingsRepository settingsRepository) {
    this.settingsRepository = settingsRepository;
  }

  public AppSettings loadSettings() throws SQLException {
    GenerationLanguage uiLanguage =
        loadEnumSetting(
            KEY_UI_LANGUAGE, GenerationLanguage.class, AppSettings.defaults().uiLanguage());

    String uiTheme = loadStringSetting(KEY_UI_THEME, AppSettings.defaults().uiTheme());

    GenerationLanguage defaultGenerationLanguage =
        loadEnumSetting(
            KEY_DEFAULT_GENERATION_LANGUAGE,
            GenerationLanguage.class,
            AppSettings.defaults().defaultGenerationLanguage());

    EntityType defaultEntityType =
        loadEnumSetting(
            KEY_DEFAULT_ENTITY_TYPE, EntityType.class, AppSettings.defaults().defaultEntityType());

    int defaultNicknameLength =
        loadIntSetting(KEY_DEFAULT_NICKNAME_LENGTH, AppSettings.defaults().defaultNicknameLength());

    return new AppSettings(
        uiLanguage, uiTheme, defaultGenerationLanguage, defaultEntityType, defaultNicknameLength);
  }

  public void saveSettings(AppSettings settings) throws SQLException {
    saveStringSetting(KEY_UI_LANGUAGE, settings.uiLanguage().name());
    saveStringSetting(KEY_UI_THEME, settings.uiTheme());
    saveStringSetting(KEY_DEFAULT_GENERATION_LANGUAGE, settings.defaultGenerationLanguage().name());
    saveStringSetting(KEY_DEFAULT_ENTITY_TYPE, settings.defaultEntityType().name());
    saveStringSetting(
        KEY_DEFAULT_NICKNAME_LENGTH, String.valueOf(settings.defaultNicknameLength()));
  }

  private String loadStringSetting(String key, String defaultValue) throws SQLException {
    Optional<Setting> setting = settingsRepository.findByKey(key);
    return setting.map(Setting::value).orElse(defaultValue);
  }

  private int loadIntSetting(String key, int defaultValue) throws SQLException {
    Optional<Setting> setting = settingsRepository.findByKey(key);

    if (setting.isEmpty()) {
      return defaultValue;
    }

    try {
      return Integer.parseInt(setting.get().value());
    } catch (NumberFormatException ex) {
      return defaultValue;
    }
  }

  private void saveStringSetting(String key, String value) throws SQLException {
    settingsRepository.save(new Setting(key, value));
  }

  private <T extends Enum<T>> T loadEnumSetting(String key, Class<T> enumType, T defaultValue)
      throws SQLException {
    Optional<Setting> setting = settingsRepository.findByKey(key);

    if (setting.isEmpty()) {
      return defaultValue;
    }

    try {
      return Enum.valueOf(enumType, setting.get().value());
    } catch (IllegalArgumentException ex) {
      return defaultValue;
    }
  }
}
