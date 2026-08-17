package org.nxckywhxte.bdo.nickname.generator.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.nxckywhxte.bdo.nickname.generator.data.DatabaseConnectionFactory;
import org.nxckywhxte.bdo.nickname.generator.domain.model.Setting;

public final class SettingsRepository {

    private final DatabaseConnectionFactory connectionFactory;

    public SettingsRepository(DatabaseConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void save(Setting setting) throws SQLException {
        String sql = """
                INSERT INTO settings (setting_key, setting_value)
                VALUES (?, ?)
                ON CONFLICT(setting_key) DO UPDATE SET
                    setting_value = excluded.setting_value
                """;

        try (Connection connection = connectionFactory.create();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, setting.key());
            statement.setString(2, setting.value());

            statement.executeUpdate();
        }
    }

    public Optional<Setting> findByKey(String key) throws SQLException {
        String sql = """
                SELECT setting_key, setting_value
                FROM settings
                WHERE setting_key = ?
                """;

        try (Connection connection = connectionFactory.create();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, key);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public List<Setting> findAll() throws SQLException {
        String sql = """
                SELECT setting_key, setting_value
                FROM settings
                """;

        List<Setting> result = new ArrayList<>();

        try (Connection connection = connectionFactory.create();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                result.add(mapRow(resultSet));
            }
        }

        return result;
    }

    private Setting mapRow(ResultSet resultSet) throws SQLException {
        return new Setting(
            resultSet.getString("setting_key"),
            resultSet.getString("setting_value")
        );
    }
}
