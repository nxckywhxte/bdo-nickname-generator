package org.nxckywhxte.bdo.nickname.generator.service;

import java.sql.SQLException;
import java.util.Objects;
import org.nxckywhxte.bdo.nickname.generator.domain.model.*;
import org.nxckywhxte.bdo.nickname.generator.repository.BlacklistRepository;
import org.nxckywhxte.bdo.nickname.generator.repository.ClassRepository;
import org.nxckywhxte.bdo.nickname.generator.repository.SyllableRepository;

public final class DatabaseSeeder {
  private final ClassRepository classRepository;
  private final SyllableRepository syllableRepository;
  private final BlacklistRepository blacklistRepository;

  public DatabaseSeeder(
      ClassRepository classRepository,
      SyllableRepository syllableRepository,
      BlacklistRepository blacklistRepository) {
    Objects.requireNonNull(classRepository, "classRepository must not be null");
    Objects.requireNonNull(syllableRepository, "syllableRepository must not be null");
    Objects.requireNonNull(blacklistRepository, "blacklistRepository must not be null");

    this.classRepository = classRepository;
    this.syllableRepository = syllableRepository;
    this.blacklistRepository = blacklistRepository;
  }

  public void seed() throws SQLException {
    if (!classRepository.findAllActive().isEmpty()) {
      return;
    }
    seedClasses();
    seedSyllables();
    seedBlacklist();
  }

  private void seedBlacklist() throws SQLException {
    blacklistRepository.save(
        new BlacklistedWord(
            0, "badword", BlacklistCategory.PROFANITY, GenerationLanguage.EN, true));
    blacklistRepository.save(
        new BlacklistedWord(0, "offensive", BlacklistCategory.INSULT, GenerationLanguage.EN, true));
    blacklistRepository.save(
        new BlacklistedWord(
            0, "плохоеслово", BlacklistCategory.PROFANITY, GenerationLanguage.RU, true));
    blacklistRepository.save(
        new BlacklistedWord(
            0, "оскорбление", BlacklistCategory.INSULT, GenerationLanguage.RU, true));
  }

  private void seedSyllables() throws SQLException {
    seedEnglishSyllables();
    seedRussianSyllables();
  }

  private void seedEnglishSyllables() throws SQLException {
    // Prefixes
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.PREFIX,
            "Dark",
            100));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.PREFIX,
            "Shadow",
            100));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.PREFIX,
            "Storm",
            90));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.PREFIX,
            "Iron",
            80));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.PREFIX,
            "Night",
            90));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.PREFIX,
            "Moon",
            90));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.PREFIX,
            "Star",
            80));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.PREFIX,
            "Blood",
            70));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.PREFIX,
            "Frost",
            80));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.PREFIX,
            "Fire",
            80));

    // Middles
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.MIDDLE,
            "blade",
            90));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.MIDDLE,
            "wind",
            80));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.MIDDLE,
            "raven",
            70));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.MIDDLE,
            "wolf",
            90));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.MIDDLE,
            "fang",
            80));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.MIDDLE,
            "heart",
            70));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.MIDDLE,
            "spirit",
            60));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.MIDDLE,
            "walker",
            70));

    // Suffixes
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.SUFFIX,
            "born",
            80));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.SUFFIX,
            "bringer",
            70));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.SUFFIX,
            "slayer",
            90));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.SUFFIX,
            "weaver",
            70));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.SUFFIX,
            "dancer",
            80));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.SUFFIX,
            "whisper",
            60));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.SUFFIX,
            "storm",
            70));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.CHARACTER,
            null,
            null,
            PartType.SUFFIX,
            "blade",
            80));

    // Horse syllables
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.EN, EntityType.HORSE, null, null, PartType.PREFIX, "Swift", 100));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.HORSE,
            null,
            null,
            PartType.PREFIX,
            "Thunder",
            90));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.EN, EntityType.HORSE, null, null, PartType.PREFIX, "Silver", 90));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.EN, EntityType.HORSE, null, null, PartType.PREFIX, "Golden", 80));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.EN,
            EntityType.HORSE,
            null,
            null,
            PartType.PREFIX,
            "Midnight",
            80));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.EN, EntityType.HORSE, null, null, PartType.SUFFIX, "runner", 90));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.EN, EntityType.HORSE, null, null, PartType.SUFFIX, "hoof", 80));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.EN, EntityType.HORSE, null, null, PartType.SUFFIX, "mane", 70));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.EN, EntityType.HORSE, null, null, PartType.SUFFIX, "gallop", 60));

    // Pet syllables
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.EN, EntityType.PET, null, null, PartType.PREFIX, "Fluffy", 100));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.EN, EntityType.PET, null, null, PartType.PREFIX, "Tiny", 90));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.EN, EntityType.PET, null, null, PartType.PREFIX, "Sparkle", 80));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.EN, EntityType.PET, null, null, PartType.PREFIX, "Pip", 90));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.EN, EntityType.PET, null, null, PartType.SUFFIX, "paw", 90));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.EN, EntityType.PET, null, null, PartType.SUFFIX, "tail", 80));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.EN, EntityType.PET, null, null, PartType.SUFFIX, "whisker", 70));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.EN, EntityType.PET, null, null, PartType.SUFFIX, "bean", 80));
  }

  private void seedRussianSyllables() throws SQLException {
    // Prefixes
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.PREFIX,
            "Тёмный",
            100));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.PREFIX,
            "Лунный",
            90));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.PREFIX,
            "Громовой",
            80));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.PREFIX,
            "Стальной",
            80));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.PREFIX,
            "Ночной",
            90));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.PREFIX,
            "Огненный",
            80));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.PREFIX,
            "Ледяной",
            80));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.PREFIX,
            "Кровавый",
            70));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.PREFIX,
            "Звёздный",
            80));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.PREFIX,
            "Теневой",
            90));

    // Middles
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.MIDDLE,
            "клинок",
            90));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.MIDDLE,
            "ветер",
            80));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.MIDDLE,
            "волк",
            90));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.MIDDLE,
            "ворон",
            70));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.MIDDLE,
            "клык",
            80));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.MIDDLE,
            "дух",
            70));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.MIDDLE,
            "странник",
            60));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.MIDDLE,
            "сердце",
            70));

    // Suffixes
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.SUFFIX,
            "рождённый",
            70));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.SUFFIX,
            "несущий",
            60));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.SUFFIX,
            "убийца",
            80));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.SUFFIX,
            "плетущий",
            60));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.SUFFIX,
            "танцор",
            70));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.SUFFIX,
            "шёпот",
            60));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.SUFFIX,
            "буря",
            70));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.CHARACTER,
            null,
            null,
            PartType.SUFFIX,
            "клинок",
            80));

    // Horse syllables
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.HORSE,
            null,
            null,
            PartType.PREFIX,
            "Быстрый",
            100));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.HORSE,
            null,
            null,
            PartType.PREFIX,
            "Громовой",
            90));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.HORSE,
            null,
            null,
            PartType.PREFIX,
            "Серебряный",
            90));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.HORSE,
            null,
            null,
            PartType.PREFIX,
            "Золотой",
            80));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.HORSE,
            null,
            null,
            PartType.PREFIX,
            "Полуночный",
            80));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.RU, EntityType.HORSE, null, null, PartType.SUFFIX, "бегун", 90));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.RU, EntityType.HORSE, null, null, PartType.SUFFIX, "копыто", 80));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.RU, EntityType.HORSE, null, null, PartType.SUFFIX, "грива", 70));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.RU, EntityType.HORSE, null, null, PartType.SUFFIX, "галоп", 60));

    // Pet syllables
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.PET,
            null,
            null,
            PartType.PREFIX,
            "Пушистый",
            100));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.PET,
            null,
            null,
            PartType.PREFIX,
            "Крошечный",
            90));
    syllableRepository.save(
        new Syllable(
            0,
            GenerationLanguage.RU,
            EntityType.PET,
            null,
            null,
            PartType.PREFIX,
            "Искристый",
            80));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.RU, EntityType.PET, null, null, PartType.PREFIX, "Пип", 90));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.RU, EntityType.PET, null, null, PartType.SUFFIX, "лапка", 90));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.RU, EntityType.PET, null, null, PartType.SUFFIX, "хвостик", 80));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.RU, EntityType.PET, null, null, PartType.SUFFIX, "усик", 70));
    syllableRepository.save(
        new Syllable(
            0, GenerationLanguage.RU, EntityType.PET, null, null, PartType.SUFFIX, "боб", 80));
  }

  private void seedClasses() throws SQLException {
    classRepository.save(new CharacterClass(0, "warrior", "Воин", "Warrior", Gender.MALE, true));
    classRepository.save(new CharacterClass(0, "ranger", "Лучница", "Ranger", Gender.FEMALE, true));
    classRepository.save(
        new CharacterClass(0, "sorceress", "Колдунья", "Sorceress", Gender.FEMALE, true));
    classRepository.save(
        new CharacterClass(0, "berserker", "Варвар", "Berserker", Gender.MALE, true));
    classRepository.save(new CharacterClass(0, "mystic", "Мистик", "Mystic", Gender.FEMALE, true));
    classRepository.save(new CharacterClass(0, "musa", "Мастер меча", "Musa", Gender.MALE, true));
    classRepository.save(new CharacterClass(0, "maehwa", "Маэва", "Maehwa", Gender.FEMALE, true));
    classRepository.save(
        new CharacterClass(0, "valkyrie", "Валькирия", "Valkyrie", Gender.FEMALE, true));
    classRepository.save(
        new CharacterClass(0, "kunoichi", "Куноичи", "Kunoichi", Gender.FEMALE, true));
    classRepository.save(new CharacterClass(0, "ninja", "Ниндзя", "Ninja", Gender.MALE, true));
    classRepository.save(new CharacterClass(0, "wizard", "Волшебник", "Wizard", Gender.MALE, true));
    classRepository.save(
        new CharacterClass(0, "witch", "Волшебница", "Witch", Gender.FEMALE, true));
    classRepository.save(
        new CharacterClass(0, "dark_knight", "Темный рыцарь", "Dark Knight", Gender.FEMALE, true));
    classRepository.save(
        new CharacterClass(0, "striker", "Страйкер", "Striker", Gender.MALE, true));
    classRepository.save(new CharacterClass(0, "furia", "Фурия", "Furia", Gender.FEMALE, true));
    classRepository.save(new CharacterClass(0, "lahn", "Лан", "Lahn", Gender.FEMALE, true));
    classRepository.save(new CharacterClass(0, "archer", "Лучник", "Archer", Gender.MALE, true));
    classRepository.save(new CharacterClass(0, "shai", "Шай", "Shai", Gender.FEMALE, true));
    classRepository.save(
        new CharacterClass(0, "guardian", "Страж", "Guardian", Gender.FEMALE, true));
    classRepository.save(
        new CharacterClass(0, "hashashin", "Хассашин", "Hashashin", Gender.MALE, true));
    classRepository.save(new CharacterClass(0, "nova", "Нова", "Nova", Gender.FEMALE, true));
    classRepository.save(new CharacterClass(0, "sage", "Мудрец", "Sage", Gender.MALE, true));
    classRepository.save(
        new CharacterClass(0, "corsair", "Корсар", "Corsair", Gender.FEMALE, true));
    classRepository.save(
        new CharacterClass(0, "drakania", "Драканиа", "Drakania", Gender.FEMALE, true));
    classRepository.save(new CharacterClass(0, "woosa", "Уса", "Woosa", Gender.FEMALE, true));
    classRepository.save(new CharacterClass(0, "maegu", "Мэгу", "Maegu", Gender.FEMALE, true));
    classRepository.save(
        new CharacterClass(0, "scholaria", "Сколария", "Scholaria", Gender.FEMALE, true));
    classRepository.save(new CharacterClass(0, "dosa", "Тоса", "Dosa", Gender.MALE, true));
    classRepository.save(
        new CharacterClass(0, "deadeye", "Мертвый глаз", "Deadeye", Gender.FEMALE, true));
    classRepository.save(new CharacterClass(0, "wukong", "Вуконг", "Wukong", Gender.MALE, true));
    classRepository.save(new CharacterClass(0, "seraph", "Сераф", "Seraph", Gender.FEMALE, true));
    classRepository.save(new CharacterClass(0, "agent", "Агент", "Agent", Gender.MALE, true));
  }
}
