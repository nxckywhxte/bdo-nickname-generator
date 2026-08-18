package org.nxckywhxte.bdo.nickname.generator.service.export;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.nxckywhxte.bdo.nickname.generator.domain.export.FavoriteExportData;
import org.nxckywhxte.bdo.nickname.generator.domain.model.EntityType;
import org.nxckywhxte.bdo.nickname.generator.domain.model.FavoriteNickname;
import org.nxckywhxte.bdo.nickname.generator.domain.model.Gender;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationLanguage;

public final class FavoritesExportService {
  private static final String APPLICATION_NAME = "BDO Nickname Generator";
  private static final String EXPORT_VERSION = "1.0";
  private final ObjectMapper objectMapper;

  public FavoritesExportService(ObjectMapper objectMapper) {
    this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper cannot be null");
    this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
  }

  public String exportToJson(List<FavoriteNickname> favorites) throws IOException {
    List<FavoriteExportData.FavoriteEntry> entries = new ArrayList<>();

    for (FavoriteNickname favorite : favorites) {
      entries.add(convertToEntry(favorite));
    }

    FavoriteExportData exportData =
        new FavoriteExportData(APPLICATION_NAME, EXPORT_VERSION, Instant.now().toString(), entries);

    return objectMapper.writeValueAsString(exportData);
  }

  public void exportToFile(List<FavoriteNickname> favorites, Path filePath) throws IOException {
    String json = exportToJson(favorites);
    Files.writeString(filePath, json);
  }

  public List<FavoriteNickname> importFromJson(String json) throws IOException {
    FavoriteExportData exportData = objectMapper.readValue(json, FavoriteExportData.class);

    List<FavoriteNickname> favorites = new ArrayList<>();

    for (FavoriteExportData.FavoriteEntry entry : exportData.favorites()) {
      favorites.add(convertToFavorite(entry));
    }

    return favorites;
  }

  public List<FavoriteNickname> importFromFile(Path filePath) throws IOException {
    String json = Files.readString(filePath);
    return importFromJson(json);
  }

  private FavoriteExportData.FavoriteEntry convertToEntry(FavoriteNickname favorite) {
    return new FavoriteExportData.FavoriteEntry(
        favorite.name(),
        favorite.entityType().name(),
        favorite.language().name(),
        null,
        favorite.gender() != null ? favorite.gender().name() : null,
        favorite.createdAt().toString(),
        favorite.note());
  }

  private FavoriteNickname convertToFavorite(FavoriteExportData.FavoriteEntry entry) {
    return new FavoriteNickname(
        0,
        entry.name(),
        EntityType.valueOf(entry.entityType()),
        GenerationLanguage.valueOf(entry.language()),
        null,
        entry.gender() != null ? Gender.valueOf(entry.gender()) : null,
        Instant.parse(entry.createdAt()),
        entry.note());
  }
}
