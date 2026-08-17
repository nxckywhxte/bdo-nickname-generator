package org.nxckywhxte.bdo.nickname.generator.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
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
        String sql = """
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

            if (syllable.classId() == null) {
                statement.setNull(3, Types.INTEGER);
            } else {
                statement.setLong(3, syllable.classId());
            }

            if (syllable.gender() == null) {
                statement.setNull(4, Types.VARCHAR);
            } else {
                statement.setString(4, syllable.gender().name());
            }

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
        PartType partType
    ) throws SQLException {
        String sql = """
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

            if (classId == null) {
                statement.setNull(3, Types.INTEGER);
            } else {
                statement.setLong(3, classId);
            }

            if (gender == null) {
                statement.setNull(4, Types.VARCHAR);
            } else {
                statement.setString(4, gender.name());
            }

            statement.setString(5, partType.name());

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    result.add(mapRow(resultSet));
                }
            }
        }

        return result;
    }

    private Syllable mapRow(ResultSet resultSet) throws SQLException {
        long classIdValue = resultSet.getLong("class_id");
        Long classId = resultSet.wasNull() ? null : classIdValue;

        String genderValue = resultSet.getString("gender");
        Gender gender = genderValue == null ? null : Gender.valueOf(genderValue);

        return new Syllable(
            resultSet.getLong("id"),
            GenerationLanguage.valueOf(resultSet.getString("language")),
            EntityType.valueOf(resultSet.getString("entity_type")),
            classId,
            gender,
            PartType.valueOf(resultSet.getString("part_type")),
            resultSet.getString("text"),
            resultSet.getInt("weight")
        );
    }
}
