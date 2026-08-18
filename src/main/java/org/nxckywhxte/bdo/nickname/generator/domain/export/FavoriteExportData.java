package org.nxckywhxte.bdo.nickname.generator.domain.export;

import java.util.List;

public record FavoriteExportData(
    String applicationName, String version, String exportedAt, List<FavoriteEntry> favorites) {

  public FavoriteExportData {
    favorites = List.copyOf(favorites);
  }

  public record FavoriteEntry(
      String name,
      String entityType,
      String language,
      String classCode,
      String gender,
      String createdAt,
      String note) {}
}
