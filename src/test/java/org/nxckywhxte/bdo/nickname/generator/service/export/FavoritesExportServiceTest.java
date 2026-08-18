package org.nxckywhxte.bdo.nickname.generator.service.export;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.nxckywhxte.bdo.nickname.generator.domain.model.EntityType;
import org.nxckywhxte.bdo.nickname.generator.domain.model.FavoriteNickname;
import org.nxckywhxte.bdo.nickname.generator.domain.model.Gender;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationLanguage;

final class FavoritesExportServiceTest {

  private FavoritesExportService service;

  @BeforeEach
  void setUp() {
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    service = new FavoritesExportService(objectMapper);
  }

  @Test
  void exportToJsonProducesValidJson() throws IOException {
    List<FavoriteNickname> favorites =
        List.of(
            new FavoriteNickname(
                1,
                "MoonWolf",
                EntityType.CHARACTER,
                GenerationLanguage.EN,
                1L,
                Gender.MALE,
                Instant.parse("2026-08-18T12:00:00Z"),
                "Test note"));

    String json = service.exportToJson(favorites);

    assertThat(json).contains("BDO Nickname Generator");
    assertThat(json).contains("MoonWolf");
    assertThat(json).contains("CHARACTER");
    assertThat(json).contains("EN");
    assertThat(json).contains("MALE");
    assertThat(json).contains("Test note");
  }

  @Test
  void importFromJsonRestoresFavorites() throws IOException {
    List<FavoriteNickname> original =
        List.of(
            new FavoriteNickname(
                1,
                "MoonWolf",
                EntityType.CHARACTER,
                GenerationLanguage.EN,
                1L,
                Gender.MALE,
                Instant.parse("2026-08-18T12:00:00Z"),
                "Test note"));

    String json = service.exportToJson(original);
    List<FavoriteNickname> imported = service.importFromJson(json);

    assertThat(imported).hasSize(1);

    FavoriteNickname importedFavorite = imported.getFirst();
    assertThat(importedFavorite.name()).isEqualTo("MoonWolf");
    assertThat(importedFavorite.entityType()).isEqualTo(EntityType.CHARACTER);
    assertThat(importedFavorite.language()).isEqualTo(GenerationLanguage.EN);
    assertThat(importedFavorite.gender()).isEqualTo(Gender.MALE);
    assertThat(importedFavorite.note()).isEqualTo("Test note");
  }

  @Test
  void exportAndImportToFile(@TempDir Path tempDir) throws IOException {
    Path exportFile = tempDir.resolve("favorites.json");

    List<FavoriteNickname> original =
        List.of(
            new FavoriteNickname(
                1,
                "ЛунныйВолк",
                EntityType.CHARACTER,
                GenerationLanguage.RU,
                null,
                null,
                Instant.parse("2026-08-18T12:00:00Z"),
                null));

    service.exportToFile(original, exportFile);

    assertThat(exportFile).exists();

    List<FavoriteNickname> imported = service.importFromFile(exportFile);

    assertThat(imported).hasSize(1);
    assertThat(imported.getFirst().name()).isEqualTo("ЛунныйВолк");
    assertThat(imported.getFirst().language()).isEqualTo(GenerationLanguage.RU);
  }

  @Test
  void handlesEmptyFavoritesList() throws IOException {
    List<FavoriteNickname> favorites = List.of();

    String json = service.exportToJson(favorites);
    List<FavoriteNickname> imported = service.importFromJson(json);

    assertThat(imported).isEmpty();
  }

  @Test
  void handlesNullGenderAndNote() throws IOException {
    List<FavoriteNickname> original =
        List.of(
            new FavoriteNickname(
                1,
                "SwiftRunner",
                EntityType.HORSE,
                GenerationLanguage.EN,
                null,
                null,
                Instant.parse("2026-08-18T12:00:00Z"),
                null));

    String json = service.exportToJson(original);
    List<FavoriteNickname> imported = service.importFromJson(json);

    assertThat(imported).hasSize(1);
    assertThat(imported.getFirst().gender()).isNull();
    assertThat(imported.getFirst().note()).isNull();
  }
}
