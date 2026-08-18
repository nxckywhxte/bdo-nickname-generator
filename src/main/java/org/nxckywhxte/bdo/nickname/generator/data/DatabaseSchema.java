package org.nxckywhxte.bdo.nickname.generator.data;

public final class DatabaseSchema {
  private DatabaseSchema() {}

  public static final String CREATE_CLASSES =
      """
            CREATE TABLE IF NOT EXISTS classes (
                id INTEGER PRIMARY KEY,
                code TEXT NOT NULL UNIQUE,
                name_ru TEXT NOT NULL,
                name_en TEXT NOT NULL,
                gender TEXT CHECK (gender IN ('MALE', 'FEMALE')),
                active INTEGER NOT NULL DEFAULT 1
            )
            """;

  public static final String CREATE_SYLLABLES =
      """
            CREATE TABLE IF NOT EXISTS syllables (
                id INTEGER PRIMARY KEY,
                language TEXT NOT NULL CHECK (language IN ('RU', 'EN')),
                entity_type TEXT NOT NULL CHECK (entity_type IN ('CHARACTER', 'HORSE', 'PET')),
                class_id INTEGER,
                gender TEXT CHECK (gender IN ('MALE', 'FEMALE')),
                part_type TEXT NOT NULL CHECK (
                    part_type IN ('PREFIX', 'MIDDLE', 'SUFFIX', 'SYLLABLE')
                ),
                text TEXT NOT NULL,
                weight INTEGER NOT NULL DEFAULT 100,
                FOREIGN KEY (class_id) REFERENCES classes(id) ON DELETE CASCADE
            )
            """;

  public static final String CREATE_TEMPLATES =
      """
            CREATE TABLE IF NOT EXISTS templates (
                id INTEGER PRIMARY KEY,
                language TEXT NOT NULL CHECK (language IN ('RU', 'EN')),
                entity_type TEXT NOT NULL CHECK (entity_type IN ('CHARACTER', 'HORSE', 'PET')),
                class_id INTEGER,
                gender TEXT CHECK (gender IN ('MALE', 'FEMALE')),
                pattern TEXT NOT NULL,
                min_length INTEGER NOT NULL DEFAULT 2,
                max_length INTEGER NOT NULL DEFAULT 16,
                active INTEGER NOT NULL DEFAULT 1,
                FOREIGN KEY (class_id) REFERENCES classes(id) ON DELETE CASCADE
            )
            """;

  public static final String CREATE_BLACKLIST =
      """
            CREATE TABLE IF NOT EXISTS blacklist (
                id INTEGER PRIMARY KEY,
                word TEXT NOT NULL,
                category TEXT NOT NULL CHECK (
                    category IN ('PROFANITY', 'POLITICAL', 'ILLEGAL', 'INSULT', 'OTHER')
                ),
                language TEXT CHECK (language IN ('RU', 'EN')),
                active INTEGER NOT NULL DEFAULT 1
            )
            """;

  public static final String CREATE_FAVORITES =
      """
            CREATE TABLE IF NOT EXISTS favorites (
                id INTEGER PRIMARY KEY,
                name TEXT NOT NULL,
                entity_type TEXT NOT NULL CHECK (entity_type IN ('CHARACTER', 'HORSE', 'PET')),
                language TEXT NOT NULL CHECK (language IN ('RU', 'EN')),
                class_id INTEGER,
                gender TEXT CHECK (gender IN ('MALE', 'FEMALE')),
                created_at TEXT NOT NULL,
                note TEXT,
                FOREIGN KEY (class_id) REFERENCES classes(id) ON DELETE SET NULL
            )
            """;

  public static final String CREATE_SETTINGS =
      """
            CREATE TABLE IF NOT EXISTS settings (
                setting_key TEXT PRIMARY KEY,
                setting_value TEXT NOT NULL
            )
            """;

  public static final String CREATE_INDEX_SYLLABLES_LOOKUP =
      """
            CREATE INDEX IF NOT EXISTS idx_syllables_lookup
                ON syllables (language, entity_type, class_id, gender, part_type)
            """;

  public static final String CREATE_INDEX_TEMPLATES_LOOKUP =
      """
            CREATE INDEX IF NOT EXISTS idx_templates_lookup
                ON templates (language, entity_type, class_id, gender)
            """;

  public static final String CREATE_INDEX_BLACKLIST_WORD =
      """
            CREATE INDEX IF NOT EXISTS idx_blacklist_word
                ON blacklist (word)
            """;

  public static final String CREATE_INDEX_FAVORITES_NAME =
      """
            CREATE INDEX IF NOT EXISTS idx_favorites_name
                ON favorites (name)
            """;
}
