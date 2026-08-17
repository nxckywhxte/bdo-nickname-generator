package org.nxckywhxte.bdo.nickname.generator.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import org.nxckywhxte.bdo.nickname.generator.data.DatabaseConnectionFactory;
import org.nxckywhxte.bdo.nickname.generator.domain.model.BlacklistCategory;
import org.nxckywhxte.bdo.nickname.generator.domain.model.BlacklistedWord;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationLanguage;

public final class BlacklistRepository {

    private final DatabaseConnectionFactory connectionFactory;

    public BlacklistRepository(DatabaseConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void save(BlacklistedWord word) throws SQLException {
        String sql = """
                INSERT INTO blacklist (word, category, language, active)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = connectionFactory.create();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, word.word());
            statement.setString(2, word.category().name());

            if (word.language() == null) {
                statement.setNull(3, Types.VARCHAR);
            } else {
                statement.setString(3, word.language().name());
            }

            statement.setInt(4, word.active() ? 1 : 0);

            statement.executeUpdate();
        }
    }

    public List<BlacklistedWord> findAllActive() throws SQLException {
        String sql = """
                SELECT id, word, category, language, active
                FROM blacklist
                WHERE active = 1
                """;

        List<BlacklistedWord> result = new ArrayList<>();

        try (Connection connection = connectionFactory.create();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                result.add(mapRow(resultSet));
            }
        }

        return result;
    }

    private BlacklistedWord mapRow(ResultSet resultSet) throws SQLException {
        String languageValue = resultSet.getString("language");
        GenerationLanguage language = languageValue == null
            ? null
            : GenerationLanguage.valueOf(languageValue);

        return new BlacklistedWord(
            resultSet.getLong("id"),
            resultSet.getString("word"),
            BlacklistCategory.valueOf(resultSet.getString("category")),
            language,
            resultSet.getInt("active") == 1
        );
    }
}
