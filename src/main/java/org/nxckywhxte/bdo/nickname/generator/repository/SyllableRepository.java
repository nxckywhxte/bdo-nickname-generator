package org.nxckywhxte.bdo.nickname.generator.repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseConnectionFactory;
import org.nxckywhxte.bdo.nickname.generator.domain.model.EntityType;
import org.nxckywhxte.bdo.nickname.generator.domain.model.Gender;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationLanguage;
import org.nxckywhxte.bdo.nickname.generator.domain.model.PartType;
import org.nxckywhxte.bdo.nickname.generator.domain.model.Syllable;

public final class SyllableRepository {

  private final DatabaseConnectionFactory connectionFactory;

  public SyllableRepository(DatabaseConnectionFactory connectionFactory) {
    this.connectionFactory = connectionFactory;
  }

  public void save(Syllable syllable) throws SQLException {
    String sql =
        """
                INSERT INTO syllables (
                    language,
                    entity_type,
                    class_id,
                    gender,
                    part_type,
                    text,
                    weight
                ) VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

    try (Connection connection = connectionFactory.create();
        PreparedStatement statement = connection.prepareStatement(sql)) {

      statement.setString(1, syllable.language().name());
      statement.setString(2, syllable.entityType().name());
      setNullableLong(statement, 3, syllable.classId());
      setNullableEnum(statement, 4, syllable.gender());
      statement.setString(5, syllable.partType().name());
      statement.setString(6, syllable.text());
      statement.setInt(7, syllable.weight());

      statement.executeUpdate();
    }
  }

  public List<Syllable> findForGeneration(
      GenerationLanguage language,
      EntityType entityType,
      Long classId,
      Gender gender,
      PartType partType)
      throws SQLException {
    String sql =
        """
                SELECT id, language, entity_type, class_id, gender, part_type, text, weight
                FROM syllables
                WHERE language = ?
                  AND entity_type = ?
                  AND (class_id IS NULL OR class_id = ?)
                  AND (gender IS NULL OR gender = ?)
                  AND part_type = ?
                """;

    List<Syllable> result = new ArrayList<>();

    try (Connection connection = connectionFactory.create();
        PreparedStatement statement = connection.prepareStatement(sql)) {

      statement.setString(1, language.name());
      statement.setString(2, entityType.name());
      setNullableLong(statement, 3, classId);
      setNullableEnum(statement, 4, gender);
      statement.setString(5, partType.name());

      try (ResultSet resultSet = statement.executeQuery()) {
        while (resultSet.next()) {
          result.add(mapRow(resultSet));
        }
      }
    }

    return result;
  }

  private void setNullableLong(PreparedStatement statement, int index, Long value)
      throws SQLException {
    if (value == null) {
      statement.setNull(index, Types.INTEGER);
    } else {
      statement.setLong(index, value);
    }
  }

  private void setNullableEnum(PreparedStatement statement, int index, Enum<?> value)
      throws SQLException {
    if (value == null) {
      statement.setNull(index, Types.VARCHAR);
    } else {
      statement.setString(index, value.name());
    }
  }

  private Long getNullableLong(ResultSet resultSet, String column) throws SQLException {
    long value = resultSet.getLong(column);
    return resultSet.wasNull() ? null : value;
  }

  private Gender getNullableGender(ResultSet resultSet, String column) throws SQLException {
    String value = resultSet.getString(column);
    return value == null ? null : Gender.valueOf(value);
  }

  private Syllable mapRow(ResultSet resultSet) throws SQLException {
    return new Syllable(
        resultSet.getLong("id"),
        GenerationLanguage.valueOf(resultSet.getString("language")),
        EntityType.valueOf(resultSet.getString("entity_type")),
        getNullableLong(resultSet, "class_id"),
        getNullableGender(resultSet, "gender"),
        PartType.valueOf(resultSet.getString("part_type")),
        resultSet.getString("text"),
        resultSet.getInt("weight"));
  }
}
