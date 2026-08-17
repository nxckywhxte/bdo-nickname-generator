package org.nxckywhxte.bdo.nickname.generator.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.nxckywhxte.bdo.nickname.generator.data.DatabaseConnectionFactory;
import org.nxckywhxte.bdo.nickname.generator.domain.model.EntityType;
import org.nxckywhxte.bdo.nickname.generator.domain.model.FavoriteNickname;
import org.nxckywhxte.bdo.nickname.generator.domain.model.Gender;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationLanguage;

public final class FavoriteRepository {

    private final DatabaseConnectionFactory connectionFactory;

    public FavoriteRepository(DatabaseConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void save(FavoriteNickname favorite) throws SQLException {
        String sql = """
                INSERT INTO favorites (
                    name,
                    entity_type,
                    language,
                    class_id,
                    gender,
                    created_at,
                    note
                ) VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = connectionFactory.create();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, favorite.name());
            statement.setString(2, favorite.entityType().name());
            statement.setString(3, favorite.language().name());

            if (favorite.classId() == null) {
                statement.setNull(4, Types.INTEGER);
            } else {
                statement.setLong(4, favorite.classId());
            }

            if (favorite.gender() == null) {
                statement.setNull(5, Types.VARCHAR);
            } else {
                statement.setString(5, favorite.gender().name());
            }

            statement.setString(6, favorite.createdAt().toString());

            if (favorite.note() == null) {
                statement.setNull(7, Types.VARCHAR);
            } else {
                statement.setString(7, favorite.note());
            }

            statement.executeUpdate();
        }
    }

    public List<FavoriteNickname> findAll() throws SQLException {
        String sql = """
                SELECT id, name, entity_type, language, class_id, gender, created_at, note
                FROM favorites
                ORDER BY created_at DESC
                """;

        List<FavoriteNickname> result = new ArrayList<>();

        try (Connection connection = connectionFactory.create();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                result.add(mapRow(resultSet));
            }
        }

        return result;
    }

    public void deleteById(long id) throws SQLException {
        String sql = "DELETE FROM favorites WHERE id = ?";

        try (Connection connection = connectionFactory.create();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            statement.executeUpdate();
        }
    }

    private FavoriteNickname mapRow(ResultSet resultSet) throws SQLException {
        long classIdValue = resultSet.getLong("class_id");
        Long classId = resultSet.wasNull() ? null : classIdValue;

        String genderValue = resultSet.getString("gender");
        Gender gender = genderValue == null ? null : Gender.valueOf(genderValue);

        String note = resultSet.getString("note");

        return new FavoriteNickname(
            resultSet.getLong("id"),
            resultSet.getString("name"),
            EntityType.valueOf(resultSet.getString("entity_type")),
            GenerationLanguage.valueOf(resultSet.getString("language")),
            classId,
            gender,
            Instant.parse(resultSet.getString("created_at")),
            note
        );
    }
}
