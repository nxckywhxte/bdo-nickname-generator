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
import org.nxckywhxte.bdo.nickname.generator.domain.model.NicknameTemplate;

public final class TemplateRepository {

    private final DatabaseConnectionFactory connectionFactory;

    public TemplateRepository(DatabaseConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void save(NicknameTemplate template) throws SQLException {
        String sql = """
                INSERT INTO templates (
                    language,
                    entity_type,
                    class_id,
                    gender,
                    pattern,
                    min_length,
                    max_length,
                    active
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = connectionFactory.create();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, template.language().name());
            statement.setString(2, template.entityType().name());

            if (template.classId() == null) {
                statement.setNull(3, Types.INTEGER);
            } else {
                statement.setLong(3, template.classId());
            }

            if (template.gender() == null) {
                statement.setNull(4, Types.VARCHAR);
            } else {
                statement.setString(4, template.gender().name());
            }

            statement.setString(5, template.pattern());
            statement.setInt(6, template.minLength());
            statement.setInt(7, template.maxLength());
            statement.setInt(8, template.active() ? 1 : 0);

            statement.executeUpdate();
        }
    }

    public List<NicknameTemplate> findActive(
        GenerationLanguage language,
        EntityType entityType,
        Long classId,
        Gender gender
    ) throws SQLException {
        String sql = """
                SELECT id, language, entity_type, class_id, gender, pattern, min_length, max_length, active
                FROM templates
                WHERE active = 1
                  AND language = ?
                  AND entity_type = ?
                  AND (class_id IS NULL OR class_id = ?)
                  AND (gender IS NULL OR gender = ?)
                """;

        List<NicknameTemplate> result = new ArrayList<>();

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

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    result.add(mapRow(resultSet));
                }
            }
        }

        return result;
    }

    private NicknameTemplate mapRow(ResultSet resultSet) throws SQLException {
        long classIdValue = resultSet.getLong("class_id");
        Long classId = resultSet.wasNull() ? null : classIdValue;

        String genderValue = resultSet.getString("gender");
        Gender gender = genderValue == null ? null : Gender.valueOf(genderValue);

        return new NicknameTemplate(
            resultSet.getLong("id"),
            GenerationLanguage.valueOf(resultSet.getString("language")),
            EntityType.valueOf(resultSet.getString("entity_type")),
            classId,
            gender,
            resultSet.getString("pattern"),
            resultSet.getInt("min_length"),
            resultSet.getInt("max_length"),
            resultSet.getInt("active") == 1
        );
    }
}
