package org.nxckywhxte.bdo.nickname.generator.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseConnectionFactory;
import org.nxckywhxte.bdo.nickname.generator.domain.model.CharacterClass;
import org.nxckywhxte.bdo.nickname.generator.domain.model.Gender;

public final class ClassRepository {

  private final DatabaseConnectionFactory connectionFactory;

  public ClassRepository(DatabaseConnectionFactory connectionFactory) {
    this.connectionFactory = connectionFactory;
  }

  public void save(CharacterClass characterClass) throws SQLException {
    String sql =
        """
                INSERT INTO classes (code, name_ru, name_en, gender, active)
                VALUES (?, ?, ?, ?, ?)
                """;

    try (Connection connection = connectionFactory.create();
        PreparedStatement statement = connection.prepareStatement(sql)) {

      statement.setString(1, characterClass.code());
      statement.setString(2, characterClass.nameRu());
      statement.setString(3, characterClass.nameEn());
      setNullableGender(statement, 4, characterClass.gender());
      statement.setInt(5, characterClass.active() ? 1 : 0);

      statement.executeUpdate();
    }
  }

  public List<CharacterClass> findAllActive() throws SQLException {
    String sql =
        """
                SELECT id, code, name_ru, name_en, gender, active
                FROM classes
                WHERE active = 1
                """;

    List<CharacterClass> result = new ArrayList<>();

    try (Connection connection = connectionFactory.create();
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet resultSet = statement.executeQuery()) {

      while (resultSet.next()) {
        result.add(mapRow(resultSet));
      }
    }

    return result;
  }

  private void setNullableGender(PreparedStatement statement, int index, Gender gender)
      throws SQLException {
    if (gender == null) {
      statement.setNull(index, Types.VARCHAR);
    } else {
      statement.setString(index, gender.name());
    }
  }

  private Gender getNullableGender(ResultSet resultSet, String column) throws SQLException {
    String value = resultSet.getString(column);
    return value == null ? null : Gender.valueOf(value);
  }

  private CharacterClass mapRow(ResultSet resultSet) throws SQLException {
    return new CharacterClass(
        resultSet.getLong("id"),
        resultSet.getString("code"),
        resultSet.getString("name_ru"),
        resultSet.getString("name_en"),
        getNullableGender(resultSet, "gender"),
        resultSet.getInt("active") == 1);
  }
}
